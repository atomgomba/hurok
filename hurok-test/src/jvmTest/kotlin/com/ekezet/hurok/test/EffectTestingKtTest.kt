package com.ekezet.hurok.test

import kotlin.test.Test
import kotlin.test.assertFailsWith

class EffectTestingKtTest {
    @Test
    fun runWithFailure() {
        val testDependency = TestDependency()
        val testEffect = TestEffect { TODO("Not yet implemented") }

        val subject = object : EffectTest() {}

        assertFailsWith(NotImplementedError::class) {
            with(subject) {
                testDependency runWith testEffect matches {

                }
            }
        }
    }
}