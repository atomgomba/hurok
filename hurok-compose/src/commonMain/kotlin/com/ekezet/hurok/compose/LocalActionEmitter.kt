@file:CoverageIgnore

package com.ekezet.hurok.compose

import androidx.compose.runtime.compositionLocalOf
import com.ekezet.hurok.AnyActionEmitter
import com.ekezet.hurok.test.CoverageIgnore

/**
 * Locally scoped [com.ekezet.hurok.ActionEmitter] in the composition.
 *
 * Provided by [LoopView] with the loop as value, and `null` outside of it.
 */
val LocalActionEmitter = compositionLocalOf<AnyActionEmitter?> { null }
