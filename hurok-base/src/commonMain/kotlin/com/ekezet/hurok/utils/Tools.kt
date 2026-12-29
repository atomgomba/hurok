package com.ekezet.hurok.utils

import com.ekezet.hurok.Action
import com.ekezet.hurok.Loop
import com.ekezet.hurok.Renderer

/**
 * Render a given [com.ekezet.hurok.Loop] into a state.
 *
 * @param constructor a [com.ekezet.hurok.Loop] constructor reference
 * @param model model used for rendering
 * @param renderer [com.ekezet.hurok.Renderer] instance used for rendering
 * @return a state based on the input arguments
 * @see Renderer.renderState
 */
@Deprecated("Just create a Renderer instance and call renderState() instead")
inline fun <TState : Any, TModel : Any, TArgs, TDependency, TAction : Action<TModel, TDependency>, TRenderer : Renderer<TState, TModel>, TLoop : Loop<TState, TModel, TArgs, TDependency, TAction>> renderState(
    constructor: (model: TModel, renderer: TRenderer, args: TArgs?) -> TLoop,
    model: TModel,
    renderer: TRenderer,
): TState = constructor(model, renderer, null).latestState
