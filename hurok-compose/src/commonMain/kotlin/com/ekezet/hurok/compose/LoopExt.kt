package com.ekezet.hurok.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import com.ekezet.hurok.Action
import com.ekezet.hurok.Loop
import com.ekezet.hurok.test.CoverageIgnore
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Collects state values from this Loop as a [State].
 *
 * The initial value is the loop's latest state.
 *
 * @param context the coroutine context to collect in
 * @return the loop state as a Compose [State]
 */
@Composable
@CoverageIgnore
fun <TState : Any, TModel : Any, TArgs : TModel, TDependency, TAction : Action<TModel, TDependency>> Loop<TState, TModel, TArgs, TDependency, TAction>.collectAsState(
    context: CoroutineContext = EmptyCoroutineContext,
): State<TState> =
    state.collectAsState(initial = latestState, context = context)
