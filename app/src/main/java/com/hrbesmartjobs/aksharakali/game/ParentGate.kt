package com.hrbesmartjobs.aksharakali.game

import kotlin.random.Random

/**
 * Simple grown-up check before the photo settings (Google Play Families: keep
 * parent-only features behind a gate). Sums like 14 + 7 are beyond most 3–6 year olds.
 */
data class ParentGate(val a: Int, val b: Int, val options: List<Int>) {
    val answer: Int get() = a + b

    fun check(value: Int): Boolean = value == answer

    companion object {
        fun create(random: Random = Random.Default): ParentGate {
            val a = random.nextInt(11, 20)
            val b = random.nextInt(5, 10)
            val answer = a + b
            val wrong = listOf(-3, -2, -1, 1, 2, 3).shuffled(random).take(2).map { answer + it }
            return ParentGate(a, b, (wrong + answer).shuffled(random))
        }
    }
}
