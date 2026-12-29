package com.ekezet.hurok.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import com.ekezet.hurok.Action
import com.ekezet.hurok.Loop
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Collects the state of a [Loop] as a Compose [State].
 *
 * Implementations must be composable. See [LoopStateCollectors] for the built-in collectors.
 *
 * @param TState the type of the state produced by the loop
 * @param TModel the type of the loop model
 * @param TArgs the type of the loop arguments
 * @param TDependency the type of the loop dependency
 * @param TAction the type of actions the loop accepts
 */
fun interface LoopStateCollector<TState : Any, TModel : Any, TArgs, TDependency, TAction : Action<TModel, TDependency>> {
    /**
     * Collect the state of [loop].
     *
     * @param loop the loop to collect state from
     * @return the loop state as a Compose [State]
     */
    @Composable
    operator fun invoke(loop: Loop<TState, TModel, TArgs, TDependency, TAction>): State<TState>
}

/** Namespace for the built-in [LoopStateCollector] factories. */
object LoopStateCollectors

/**
 * Create a [LoopStateCollector] that collects loop state with [collectAsState].
 *
 * This is the default collector used by [LoopView].
 *
 * @param context the coroutine context to collect in
 * @return a collector using [collectAsState]
 */
@Suppress("UnusedReceiverParameter", "FunctionName")
fun <TState : Any, TModel : Any, TArgs, TDependency, TAction : Action<TModel, TDependency>> LoopStateCollectors.Standard(
    context: CoroutineContext = EmptyCoroutineContext
) =
    LoopStateCollector<TState, TModel, TArgs, TDependency, TAction> { it.collectAsState(context) }
