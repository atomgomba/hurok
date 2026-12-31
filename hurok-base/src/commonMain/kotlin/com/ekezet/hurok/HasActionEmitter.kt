package com.ekezet.hurok

/**
 * Can be used to attach child emitters when implemented by a [Loop] dependency.
 */
interface HasActionEmitter {
    /**
     * Add a child emitter to this dependency.
     *
     * Called by [Loop.attachTo] when a child loop attaches to a parent loop.
     *
     * @param other the child emitter to add
     */
    operator fun plus(other: AnyActionEmitter)
}
