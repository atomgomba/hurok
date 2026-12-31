package com.ekezet.hurok.dsl

/** Marks the experimental loop builder DSL API, which could be changed or removed in the future. */
@RequiresOptIn(message = "This API is experimental. It could be changed or removed in the future.")
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
annotation class ExperimentalLoopBuilderApi
