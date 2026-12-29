package com.ekezet.hurok.test

import com.ekezet.hurok.Action
import com.ekezet.hurok.ActionEmitter
import com.ekezet.hurok.Effect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.coroutines.CoroutineContext
import kotlin.test.assertContentEquals
import kotlin.test.assertTrue

/**
 * Base class for Effect tests.
 *
 * Implements [CoroutineScope] by delegating to the test scope.
 *
 * @param testContext context for the test scope
 * @param testScope scope delegated to, created from [testContext] by default
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class EffectTest(
    testContext: CoroutineContext = UnconfinedTestDispatcher(),
    private val testScope: CoroutineScope = TestScope(testContext),
) : CoroutineScope by testScope {

    /**
     * Run the effect using the dependency for asserting the result.
     *
     * The effect runs to completion before this returns. Actions it emits are
     * collected by the returned asserter.
     *
     * @param effect the effect to run
     * @return asserter for the emitted actions
     */
    infix fun <TModel : Any, TDependency> TDependency.runWith(
        effect: Effect<TModel, TDependency>,
    ) = EmitAsserter<TModel, TDependency>().apply {
        runBlocking {
            effect.run { trigger(this@runWith) }
        }
    }
}

/**
 * Action emitter used for testing.
 *
 * Collects emitted actions for later assertions.
 *
 * @param TModel the type of the loop model
 * @param TDependency the type of the loop dependency
 */
class EmitAsserter<TModel : Any, TDependency> internal constructor() : ActionEmitter<TModel, TDependency> {
    private val emitted: MutableList<Action<TModel, TDependency>> = mutableListOf()

    override fun emit(action: Action<TModel, TDependency>) {
        emitted.add(action)
    }

    /**
     * Assert the actions emitted so far, in emission order.
     *
     * @param actions the expected emitted actions
     * @param message optional assertion failure message
     */
    fun assertActions(actions: List<Action<TModel, TDependency>>, message: String? = null) {
        assertContentEquals(actions, emitted, message)
    }

    /**
     * Assert that no actions were emitted.
     *
     * @param message optional assertion failure message
     */
    fun assertNoActions(message: String? = null) {
        assertTrue(emitted.isEmpty(), message)
    }
}

/**
 * Assert emitted actions by the [Effect].
 *
 * @param block assertions to run on the asserter
 */
inline infix fun <TModel : Any, TDependency> EmitAsserter<TModel, TDependency>.matches(
    crossinline block: EmitAsserter<TModel, TDependency>.() -> Unit,
) {
    block()
}