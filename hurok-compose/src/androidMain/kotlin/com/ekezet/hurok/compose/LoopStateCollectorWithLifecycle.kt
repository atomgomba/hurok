@file:CoverageIgnore

package com.ekezet.hurok.compose

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ekezet.hurok.Action
import com.ekezet.hurok.test.CoverageIgnore
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Create a [LoopStateCollector] that collects loop state in a lifecycle aware manner.
 *
 * @param lifecycleOwner the lifecycle owner to observe
 * @param minActiveState the minimum lifecycle state for collecting
 * @param context the coroutine context to collect in
 * @return a collector using [collectAsStateWithLifecycle]
 * @see LoopStateCollectors.Standard
 */
@SuppressLint("ComposableNaming")
@Suppress("UnusedReceiverParameter", "FunctionName")
@Composable
fun <TState : Any, TModel : Any, TArgs, TDependency, TAction : Action<TModel, TDependency>> LoopStateCollectors.WithLifecycle(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    context: CoroutineContext = EmptyCoroutineContext,
) =
    LoopStateCollector<TState, TModel, TArgs, TDependency, TAction> {
        it.collectAsStateWithLifecycle(
            lifecycleOwner = lifecycleOwner,
            minActiveState = minActiveState,
            context = context,
        )
    }
