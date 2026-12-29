package com.ekezet.hurok

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

/**
 * Base class that handles unidirectional data flow.
 *
 * @param model the initial model
 * @param renderer transform model into state
 * @param args input arguments
 * @param argsApplyer method to apply new args to the model
 * @param onStart block to run before beginning to collect the loop actions
 * @param dependency dependency container
 * @param effectContext dispatcher for launching effects, [DefaultEffectContext] by default
 * @param TState the type of the state produced by [renderer]
 * @param TModel the type of the model
 * @param TArgs the type of the input arguments
 * @param TDependency the type of the dependency container
 * @param TAction the type of actions this loop accepts
 */
abstract class Loop<out TState : Any, TModel : Any, in TArgs, TDependency, in TAction : Action<TModel, TDependency>>(
    model: TModel,
    private val renderer: Renderer<TState, TModel>,
    args: TArgs? = null,
    private val argsApplyer: ArgsApplyer<TModel, TArgs>? = null,
    private val onStart: ActionEmitter<TModel, TDependency>.() -> Unit = {},
    internal val dependency: TDependency? = null,
    private val effectContext: CoroutineContext = DefaultEffectContext,
) : ActionEmitter<TModel, TDependency> {

    private val currentModel = MutableStateFlow(
        model.run {
            if (argsApplyer == null || args == null) {
                this
            } else {
                with(argsApplyer) { applyArgs(args) }
            }
        },
    )

    /** The state rendered from the current model. */
    val latestState: TState
        get() = renderer.renderState(currentModel.value)

    /**
     * The current state produced by this loop.
     *
     * Consecutive equal states are not emitted again.
     */
    val state: Flow<TState> = currentModel
        .map(renderer::renderState)
        .distinctUntilChanged()

    private val actions = MutableSharedFlow<TAction>()

    private lateinit var _scope: CoroutineScope
    private val scope: CoroutineScope
        @Throws(IllegalArgumentException::class)
        get() = if (!::_scope.isInitialized) {
            error("Loop must be started. Please call launchIn() first!")
        } else {
            _scope
        }

    private var lastArgs: TArgs? = args

    /**
     * Emit an action to be processed by this loop.
     *
     * The action is launched asynchronously in the scope passed to [launchIn].
     *
     * @param action the action to emit
     * @throws IllegalStateException if the loop has not been started with [launchIn] yet
     */
    final override fun emit(action: Action<TModel, TDependency>) {
        scope.launch {
            @Suppress("UNCHECKED_CAST") actions.emit(action as TAction)
        }
    }

    /**
     * Apply new arguments to this loop.
     *
     * Does nothing if [args] is equal to the previously applied arguments.
     *
     * @param args new arguments
     * @return the loop
     * @throws IllegalArgumentException if [argsApplyer] is null
     */
    fun applyArgs(args: TArgs & Any): Loop<TState, TModel, TArgs, TDependency, TAction> {
        requireNotNull(argsApplyer) { "argsApplyer must not be null" }
        if (lastArgs == args) {
            return this
        }
        lastArgs = args
        currentModel.update { model ->
            with(argsApplyer) { model.applyArgs(args) }
        }
        return this
    }

    /**
     * Start the loop in the given scope.
     *
     * Actions and effects are launched in [scope], and [onStart] runs before action
     * collection begins.
     *
     * @param scope the scope used to launch actions and effects
     * @return the coroutine [Job] launched
     */
    @Throws(IllegalArgumentException::class)
    fun launchIn(scope: CoroutineScope): Job {
        _scope = scope
        return actions
            .onStart { onStart() }
            .onEach(::onNextAction)
            .launchIn(scope)
    }

    /**
     * Start the loop in the given scope.
     *
     * @param scope the scope used to launch actions and effects
     * @return the coroutine [Job] launched
     * @see launchIn
     */
    @Suppress("unused")
    @Deprecated(
        message = "Renamed to conform with standard library naming",
        replaceWith = ReplaceWith(expression = "launchIn(scope)")
    )
    @Throws(IllegalArgumentException::class)
    fun startIn(scope: CoroutineScope): Job =
        launchIn(scope)

    /**
     * Attach this loop as a child to another loop.
     *
     * The dependency of the parent loop must implement [HasActionEmitter] for this to work.
     *
     * @param parent loop serving as the parent
     * @throws IllegalArgumentException if [parent] is not a [Loop] whose dependency implements [HasActionEmitter]
     */
    fun attachTo(parent: AnyActionEmitter) {
        val container = (parent as? AnyLoop)?.dependency as? HasActionEmitter
        requireNotNull(container) { "To attach this loop as a child the dependency of the parent must implement ${HasActionEmitter::class.simpleName}" }
        container + this
    }

    private fun onNextAction(action: TAction) {
        val (updatedModel, triggeredEffects) = action.run { proceed(currentModel.value) }
        updatedModel?.let { new -> currentModel.update { new } }
        val effects = triggeredEffects.takeIf { it.isNotEmpty() } ?: return
        scope.launch(effectContext) {
            effects
                .map { effect -> async { effect.run { trigger(dependency) } } }
                .awaitAll()
        }
    }
}

/** Type that represents any [Loop]. */
typealias AnyLoop = Loop<*, *, *, *, *>

/**
 * Default [CoroutineContext] for launching [Effect]s when a [Loop] is created
 * without an explicit effect context.
 *
 * This is the IO dispatcher on Android and JVM, and the Default dispatcher on JS.
 */
expect val DefaultEffectContext: CoroutineContext
