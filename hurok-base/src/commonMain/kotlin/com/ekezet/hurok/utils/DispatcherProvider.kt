package com.ekezet.hurok.utils

import com.ekezet.hurok.test.CoverageIgnore
import kotlinx.coroutines.CoroutineDispatcher

/**
 * Multiplatform coroutine dispatcher provider.
 *
 * This must be implemented for each platform.
 */
@CoverageIgnore
expect object DispatcherProvider {
    /** The main dispatcher of the platform. */
    val Main: CoroutineDispatcher

    /** The default dispatcher, optimized for CPU-intensive work. */
    val Default: CoroutineDispatcher

    /**
     * The IO dispatcher, optimized for blocking IO work.
     *
     * Not available on JS, where accessing this property throws.
     */
    val IO: CoroutineDispatcher

    /** The unconfined dispatcher, which runs coroutines in the caller thread until the first suspension point. */
    val Unconfined: CoroutineDispatcher
}

/** Alias for [DispatcherProvider]. */
typealias Dispatchers = DispatcherProvider
