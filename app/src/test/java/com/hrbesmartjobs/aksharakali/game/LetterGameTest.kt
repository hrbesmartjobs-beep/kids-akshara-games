package com.hrbesmartjobs.aksharakali.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LetterGameTest {

    private fun wrongOption(game: LetterGame) =
        game.currentRound.options.first { it != game.currentRound.target }

    @Test
    fun roundHasDistinctOptionsIncludingTarget() {
        repeat(200) { seed ->
            val game = LetterGame(random = Random(seed))
            val round = game.currentRound
            assertEquals(3, round.options.size)
            assertTrue(round.target in round.options)
            assertEquals(3, round.options.map { it.letter }.toSet().size)
        }
    }

    @Test
    fun perfectGameGivesAllStars() {
        val game = LetterGame(totalRounds = 10, random = Random(1))
        repeat(10) {
            assertTrue(game.answer(game.currentRound.target))
            game.next()
        }
        assertTrue(game.isFinished)
        assertEquals(10, game.stars)
    }

    @Test
    fun wrongFirstTryLosesStarButCanStillFinishRound() {
        val game = LetterGame(totalRounds = 2, random = Random(2))
        assertFalse(game.answer(wrongOption(game)))
        assertFalse(game.roundSolved)
        assertTrue(game.answer(game.currentRound.target))
        assertEquals(0, game.stars)
        game.next()
        assertTrue(game.answer(game.currentRound.target))
        assertEquals(1, game.stars)
    }

    @Test
    fun answeringAgainAfterSolvedGivesNoExtraStar() {
        val game = LetterGame(random = Random(3))
        game.answer(game.currentRound.target)
        game.answer(game.currentRound.target)
        assertEquals(1, game.stars)
    }

    @Test(expected = IllegalStateException::class)
    fun cannotSkipUnsolvedRound() {
        LetterGame(random = Random(4)).next()
    }

    @Test
    fun sameLetterNeverTwiceInARow() {
        val game = LetterGame(totalRounds = 300, random = Random(5))
        var previous = game.currentRound.target
        repeat(299) {
            game.answer(game.currentRound.target)
            game.next()
            assertNotEquals(previous, game.currentRound.target)
            previous = game.currentRound.target
        }
    }

    @Test(expected = IllegalStateException::class)
    fun cannotAnswerAfterFinish() {
        val game = LetterGame(totalRounds = 1, random = Random(6))
        game.answer(game.currentRound.target)
        game.next()
        game.answer(game.currentRound.target)
    }
}
