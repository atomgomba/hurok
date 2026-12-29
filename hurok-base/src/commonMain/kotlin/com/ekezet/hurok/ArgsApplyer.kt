package com.ekezet.hurok

/**
 * Applies arguments to a model.
 *
 * @param TModel the type of the [Loop] model
 * @param TArgs the type of the arguments
 */
fun interface ArgsApplyer<TModel : Any, in TArgs> {
    /**
     * Applies the given arguments to this model.
     *
     * @param args the arguments to apply
     * @return the model with the arguments applied
     */
    fun TModel.applyArgs(args: TArgs & Any): TModel
}