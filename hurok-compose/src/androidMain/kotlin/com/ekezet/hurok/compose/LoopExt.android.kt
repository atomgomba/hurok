package com.ekezet.hurok.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ekezet.hurok.Action
import com.ekezet.hurok.Loop
import com.ekezet.hurok.test.CoverageIgnore
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Collects state values from this Loop as a [State] in a lifecycle aware manner.
 *
 * The initial value is the loop's latest state. Collection only happens while
 * [lifecycleOwner] is at least in [minActiveState].
 *
 * @param lifecycleOwner the lifecycle owner to observe
 * @param minActiveState the minimum lifecycle state for collecting
 * @param context the coroutine context to collect in
 * @return the loop state as a Compose [State]
 */
@Composable
@CoverageIgnore
fun <TState : Any, TModel : Any, TArgs, TDependency, TAction : Action<TModel, TDependency>> Loop<TState, TModel, TArgs, TDependency, TAction>.collectAsStateWithLifecycle(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    context: CoroutineContext = EmptyCoroutineContext,
): State<TState> =
    state.collectAsStateWithLifecycle(
        initialValue = latestState,
        lifecycleOwner = lifecycleOwner,
        minActiveState = minActiveState,
        context = context,
    )
