package com.hrbesmartjobs.aksharakali.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CountingGameTest {

    private fun playMany(level: CountingLevel, check: (CountQuestion) -> Unit) {
        repeat(50) { seed ->
            val game = CountingGame(level, totalSteps = 20, random = Random(seed))
            while (!game.isFinished) {
                check(game.current)
                game.answer(game.current.answer)
            }
        }
    }

    private fun assertValidOptions(q: CountQuestion) {
        assertEquals(3, q.options.size)
        assertEquals(3, q.options.toSet().size)
        assertTrue(q.answer in q.options)
        assertTrue(q.options.all { it in 1..10 })
    }

    @Test
    fun countTo5StaysInRange() = playMany(CountingLevel.COUNT_TO_5) { q ->
        assertTrue(q.left in 1..5)
        assertFalse(q.isAddition)
        assertValidOptions(q)
    }

    @Test
    fun countTo10StaysInRange() = playMany(CountingLevel.COUNT_TO_10) { q ->
        assertTrue(q.left in 1..10)
        assertFalse(q.isAddition)
        assertValidOptions(q)
    }

    @Test
    fun additionSumsAtMostTen() = playMany(CountingLevel.ADD_TO_10) { q ->
        assertTrue(q.isAddition)
        assertTrue(q.left in 1..5 && q.right in 1..5)
        assertTrue(q.answer <= 10)
        assertValidOptions(q)
    }

    @Test
    fun wrongAnswerDoesNotAdvanceAndCostsStar() {
        val game = CountingGame(CountingLevel.COUNT_TO_10, totalSteps = 2, random = Random(1))
        val wrong = game.current.options.first { it != game.current.answer }
        assertFalse(game.answer(wrong))
        assertEquals(0, game.step)
        assertTrue(game.answer(game.current.answer))
        assertEquals(1, game.step)
        assertEquals(0, game.stars)
        assertTrue(game.answer(game.current.answer))
        assertTrue(game.isFinished)
        assertEquals(1, game.stars)
    }

    @Test
    fun questionTextIsMalayalam() {
        val game = CountingGame(CountingLevel.COUNT_TO_5, random = Random(2))
        assertEquals("എത്ര ${game.current.item.name} ഉണ്ട്?", game.current.questionText)
    }

    @Test(expected = IllegalStateException::class)
    fun cannotAnswerAfterFinish() {
        val game = CountingGame(CountingLevel.COUNT_TO_5, totalSteps = 1, random = Random(3))
        game.answer(game.current.answer)
        game.answer(1)
    }
}
