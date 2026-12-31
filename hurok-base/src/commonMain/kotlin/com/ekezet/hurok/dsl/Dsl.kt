@file:CoverageIgnore

package com.ekezet.hurok.dsl

import com.ekezet.hurok.Action
import com.ekezet.hurok.ActionEmitter
import com.ekezet.hurok.ArgsApplyer
import com.ekezet.hurok.DefaultEffectContext
import com.ekezet.hurok.Loop
import com.ekezet.hurok.LoopBuilder
import com.ekezet.hurok.Renderer
import com.ekezet.hurok.test.CoverageIgnore
import kotlin.coroutines.CoroutineContext
import kotlin.jvm.JvmName

/**
 * Base scope for building a [Loop] with the loop builder DSL.
 *
 * @param TState the type of the state produced by the loop
 * @param TModel the type of the loop model
 * @param TArgs the type of the input arguments
 * @param TDependency the type of the dependency container
 */
@ExperimentalLoopBuilderApi
sealed class AbstractLoopBuilderScope<TState : Any, TModel : Any, TArgs, TDependency> {
    /** The initial model of the loop. Must be set before the loop is built. */
    lateinit var initModel: TModel

    /** The dependency container of the loop. */
    abstract var dependency: TDependency

    /** Dispatcher for launching effects, [DefaultEffectContext] by default. */
    var effectContext: CoroutineContext = DefaultEffectContext

    internal lateinit var renderer: Renderer<TState, TModel>
    internal var onStartEmitter: ActionEmitter<TModel, TDependency>.() -> Unit = {}

    /**
     * Set the block to run before the loop begins collecting actions.
     *
     * @param block block to run with the loop as receiver
     */
    fun onStart(block: ActionEmitter<TModel, TDependency>.() -> Unit) {
        onStartEmitter = block
    }

    /**
     * Set the renderer used to transform the model into state.
     *
     * Must be set before the loop is built.
     *
     * @param block the renderer to use
     */
    fun onRender(block: Renderer<TState, TModel>) {
        renderer = block
    }
}

/**
 * DSL receiver for setting how arguments are applied to the model.
 *
 * @param TModel the type of the loop model
 * @param TArgs the type of the arguments
 */
@ExperimentalLoopBuilderApi
class ArgsApplyerDsl<TModel : Any, TArgs : Any> {
    internal lateinit var argsApplyer: ArgsApplyer<TModel, TArgs>

    /**
     * Set the [ArgsApplyer] used to apply new arguments to the model.
     *
     * @param block the args applyer to use
     */
    operator fun invoke(block: ArgsApplyer<TModel, TArgs>) {
        argsApplyer = block
    }
}

/**
 * Scope for building a [Loop] without arguments or a dependency.
 *
 * @param TState the type of the state produced by the loop
 * @param TModel the type of the loop model
 * @see pureLoop
 */
@ExperimentalLoopBuilderApi
class LoopBuilderScope<TState : Any, TModel : Any> : AbstractLoopBuilderScope<TState, TModel, Unit, Unit>() {
    override var dependency: Unit = Unit
}

/**
 * Scope for building a [Loop] with a dependency and without arguments.
 *
 * @param TState the type of the state produced by the loop
 * @param TModel the type of the loop model
 * @param TDependency the type of the dependency container
 * @see loop
 */
@ExperimentalLoopBuilderApi
class LoopBuilderScopeWithDependency<TState : Any, TModel : Any, TDependency : Any> :
    AbstractLoopBuilderScope<TState, TModel, Unit, TDependency>() {
    override lateinit var dependency: TDependency
}

/**
 * Scope for building a [Loop] with arguments and without a dependency.
 *
 * @param TState the type of the state produced by the loop
 * @param TModel the type of the loop model
 * @param TArgs the type of the input arguments
 * @see pureLoop
 */
@ExperimentalLoopBuilderApi
class LoopBuilderScopeWithArgs<TState : Any, TModel : Any, TArgs : Any> :
    AbstractLoopBuilderScope<TState, TModel, TArgs, Unit>() {
    override var dependency: Unit = Unit

    /** Set how arguments are applied to the model. Must be set before the loop is built. */
    val onApplyArgs = ArgsApplyerDsl<TModel, TArgs>()
}

/**
 * Scope for building a [Loop] with both arguments and a dependency.
 *
 * @param TState the type of the state produced by the loop
 * @param TModel the type of the loop model
 * @param TArgs the type of the input arguments
 * @param TDependency the type of the dependency container
 * @see loop
 */
@ExperimentalLoopBuilderApi
class LoopBuilderScopeWithArgsAndDependency<TState : Any, TModel : Any, TArgs : Any, TDependency : Any> :
    AbstractLoopBuilderScope<TState, TModel, TArgs, TDependency>() {
    override lateinit var dependency: TDependency

    /** Set how arguments are applied to the model. Must be set before the loop is built. */
    val onApplyArgs = ArgsApplyerDsl<TModel, TArgs>()
}

/**
 * Build a [Loop] without arguments or a dependency.
 *
 * [AbstractLoopBuilderScope.initModel] and [AbstractLoopBuilderScope.onRender] must be set in [block].
 *
 * @param block builder block configuring the loop
 * @return a builder creating a new loop on each [LoopBuilder.build] call
 */
@OptIn(ExperimentalLoopBuilderApi::class)
fun <TState : Any, TModel : Any> pureLoop(block: LoopBuilderScope<TState, TModel>.() -> Unit): LoopBuilder<TState, TModel, Unit, Unit, Action<TModel, Unit>> {
    val scope = LoopBuilderScope<TState, TModel>()
    scope.block()
    return LoopBuilder {
        object : Loop<TState, TModel, Unit, Unit, Action<TModel, Unit>>(
            model = checkNotNull(scope.initModel) { "initModel is null" },
            renderer = checkNotNull(scope.renderer) { "renderer is null" },
            onStart = scope.onStartEmitter,
            effectContext = scope.effectContext,
        ) {}
    }
}

/**
 * Build a [Loop] with arguments and without a dependency.
 *
 * [AbstractLoopBuilderScope.initModel], [AbstractLoopBuilderScope.onRender] and
 * [LoopBuilderScopeWithArgs.onApplyArgs] must be set in [block].
 *
 * @param block builder block configuring the loop
 * @return a builder creating a new loop on each [LoopBuilder.build] call
 */
@OptIn(ExperimentalLoopBuilderApi::class)
@JvmName("pureLoopWithArgs")
fun <TState : Any, TModel : Any, TArgs : Any> pureLoop(block: LoopBuilderScopeWithArgs<TState, TModel, TArgs>.() -> Unit): LoopBuilder<TState, TModel, TArgs, Unit, Action<TModel, Unit>> {
    val scope = LoopBuilderScopeWithArgs<TState, TModel, TArgs>()
    scope.block()
    return LoopBuilder { args ->
        object : Loop<TState, TModel, TArgs, Unit, Action<TModel, Unit>>(
            model = scope.initModel,
            renderer = scope.renderer,
            onStart = scope.onStartEmitter,
            args = args,
            argsApplyer = scope.onApplyArgs.argsApplyer,
            effectContext = scope.effectContext,
        ) {}
    }
}

/**
 * Build a [Loop] with a dependency and without arguments.
 *
 * [AbstractLoopBuilderScope.initModel], [AbstractLoopBuilderScope.onRender] and
 * [AbstractLoopBuilderScope.dependency] must be set in [block].
 *
 * @param block builder block configuring the loop
 * @return a builder creating a new loop on each [LoopBuilder.build] call
 */
@OptIn(ExperimentalLoopBuilderApi::class)
fun <TState : Any, TModel : Any, TDependency : Any> loop(block: LoopBuilderScopeWithDependency<TState, TModel, TDependency>.() -> Unit): LoopBuilder<TState, TModel, Unit, TDependency, Action<TModel, TDependency>> {
    val scope = LoopBuilderScopeWithDependency<TState, TModel, TDependency>()
    scope.block()
    return LoopBuilder {
        object : Loop<TState, TModel, Unit, TDependency, Action<TModel, TDependency>>(
            model = scope.initModel,
            renderer = scope.renderer,
            onStart = scope.onStartEmitter,
            dependency = scope.dependency,
            effectContext = scope.effectContext,
        ) {}
    }
}

/**
 * Build a [Loop] with both arguments and a dependency.
 *
 * [AbstractLoopBuilderScope.initModel], [AbstractLoopBuilderScope.onRender],
 * [AbstractLoopBuilderScope.dependency] and [LoopBuilderScopeWithArgsAndDependency.onApplyArgs]
 * must be set in [block].
 *
 * @param block builder block configuring the loop
 * @return a builder creating a new loop on each [LoopBuilder.build] call
 */
@OptIn(ExperimentalLoopBuilderApi::class)
@JvmName("loopWithArgs")
fun <TState : Any, TModel : Any, TArgs : Any, TDependency : Any> loop(block: LoopBuilderScopeWithArgsAndDependency<TState, TModel, TArgs, TDependency>.() -> Unit): LoopBuilder<TState, TModel, TArgs, TDependency, Action<TModel, TDependency>> {
    val scope = LoopBuilderScopeWithArgsAndDependency<TState, TModel, TArgs, TDependency>()
    scope.block()
    return LoopBuilder { args ->
        object : Loop<TState, TModel, TArgs, TDependency, Action<TModel, TDependency>>(
            model = scope.initModel,
            renderer = scope.renderer,
            dependency = scope.dependency,
            onStart = scope.onStartEmitter,
            args = args,
            argsApplyer = scope.onApplyArgs.argsApplyer,
            effectContext = scope.effectContext,
        ) {}
    }
}
