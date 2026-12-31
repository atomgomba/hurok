package com.ekezet.hurok

import com.ekezet.hurok.Action.Next
import com.ekezet.hurok.test.CoverageIgnore

/**
 * Action is used to mutate the model and/or trigger effects.
 *
 * For example:
 *
 * ```kotlin
 * data object OnDetailsExpandClick : HelpScreenAction {
 *     override fun proceed(model: HelpScreenModel) =
 *         next(model.copy(showDetails = !model.showDetails))
 * }
 * ```
 *
 * Or using [SAM](https://kotlinlang.org/docs/fun-interfaces.html):
 *
 * ```kotlin
 * val OnDetailExpandClick = HelpScreenAction { model ->
 *     next(model.copy(showDetails = !model.showDetails))
 * }
 * ```
 *
 * @param TModel the type of the [Loop] model
 * @param TDependency the type of the [Loop]'s dependency
 * @see next
 * @see skip
 * @see trigger
 */
@CoverageIgnore
fun interface Action<TModel : Any, TDependency> {
    /**
     * Represents the result of an [Action].
     */
    data class Next<TModel : Any, TDependency>(
        /**
         * The updated model or `null` to make no changes.
         */
        val model: TModel? = null,

        /**
         * Any optional effects that may be triggered.
         */
        val effects: Set<Effect<TModel, TDependency>> = emptySet(),
    )

    /**
     * Execute this [Action].
     *
     * @param model the current model
     * @return the result as a [Next] instance
     */
    fun proceed(model: TModel): Next<TModel, TDependency>
}

/**
 * Shorthand for returning an action result without any changes or effects triggered.
 *
 * For example:
 *
 * ```kotlin
 * data object OnLoginButtonClick : MainScreenAction {
 *     override fun proceed(model: MainScreenModel) =
 *         if (model.username.isBlank() || model.password.isBlank()) {
 *             skip
 *         } else {
 *             next(model.copy(loading = true), StartLogin(model.username, model.password))
 *         }
 * }
 * ```
 *
 * @see next
 * @see trigger
 */
@Suppress("UnusedReceiverParameter")
@get:CoverageIgnore
val <TModel : Any, TDependency> Action<TModel, TDependency>.skip: Next<TModel, TDependency>
    get() = Next()

/**
 * Shorthand for returning an action result with an optional change to the model and any triggered effects.
 *
 * @param model the updated model or `null` to make no changes
 * @param effects any effects to trigger
 * @return the result as a [Next] instance
 *
 * For example:
 *
 * ```kotlin
 * data object OnLoginButtonClick : MainScreenAction {
 *     override fun proceed(model: MainScreenModel) =
 *         if (username.isBlank() || password.isBlank()) {
 *             skip
 *         } else {
 *             outcome(copy(loading = true), StartLogin(username, password))
 *         }
 * }
 * ```
 */
@Suppress("UnusedReceiverParameter")
@CoverageIgnore
fun <TModel : Any, TDependency> Action<TModel, TDependency>.next(
    model: TModel? = null,
    vararg effects: Effect<TModel, TDependency>,
): Next<TModel, TDependency> =
    Next(
        model = model,
        effects = effects.toSet(),
    )

/**
 * Shorthand for returning an action result with triggered effects only.
 *
 * @param effects any effects to trigger
 * @return the result as a [Next] instance
 *
 * For example:
 *
 * ```kotlin
 * data object OnSwipeRefresh : DetailScreenAction {
 *     override fun DetailScreenModel.proceed() =
 *         trigger(ReloadUserDetails)
 * }
 * ```
 */
@Suppress("UnusedReceiverParameter")
@CoverageIgnore
fun <TModel : Any, TDependency> Action<TModel, TDependency>.trigger(vararg effects: Effect<TModel, TDependency>): Next<TModel, TDependency> =
    Next(effects = effects.toSet())

/** Alias for [Next], allowing action results to be constructed as `next(model, effects)`. */
typealias next<TModel, TDependency> = Next<TModel, TDependency>
