package com.hrbesmartjobs.aksharakali.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MemoryGameTest {

    private fun pairOf(game: MemoryGame, picture: String) =
        game.cards.filter { it.picture == picture }.map { it.id }

    @Test
    fun everyLevelDealsExactPairs() {
        MemoryGame.LEVELS.forEach { level ->
            val game = MemoryGame(level, random = Random(level.number))
            assertEquals(level.pairs * 2, game.cards.size)
            game.cards.groupBy { it.picture }.values.forEach { assertEquals(2, it.size) }
            assertEquals(game.cards.indices.toList(), game.cards.map { it.id })
        }
    }

    @Test
    fun perfectPlayGetsThreeStars() {
        val level = MemoryGame.LEVELS.last()
        val game = MemoryGame(level, random = Random(7))
        game.cards.map { it.picture }.distinct().forEach { pic ->
            val (a, b) = pairOf(game, pic)
            assertEquals(FlipResult.FIRST_CARD, game.flip(a))
            assertEquals(FlipResult.MATCH, game.flip(b))
        }
        assertTrue(game.isComplete)
        assertEquals(level.pairs, game.moves)
        assertEquals(3, game.stars())
    }

    @Test
    fun mismatchBlocksTapsUntilHidden() {
        val game = MemoryGame(MemoryGame.LEVELS[1], random = Random(8))
        val first = game.cards[0]
        val other = game.cards.first { it.picture != first.picture }
        val third = game.cards.first { it.id != first.id && it.id != other.id }

        game.flip(first.id)
        assertEquals(FlipResult.MISMATCH, game.flip(other.id))
        assertTrue(game.waitingToHide)
        assertEquals(FlipResult.IGNORED, game.flip(third.id))

        game.hideMismatched()
        assertFalse(game.waitingToHide)
        assertTrue(game.cards.none { it.faceUp })
        assertEquals(1, game.moves)
    }

    @Test
    fun tappingSameOrMatchedCardIsIgnored() {
        val game = MemoryGame(MemoryGame.LEVELS[0], random = Random(9))
        val pic = game.cards[0].picture
        val (a, b) = pairOf(game, pic)
        game.flip(a)
        assertEquals(FlipResult.IGNORED, game.flip(a))
        game.flip(b)
        assertEquals(FlipResult.IGNORED, game.flip(a))
        assertEquals(FlipResult.IGNORED, game.flip(999))
    }

    @Test
    fun starsDropWithManyMoves() {
        val level = MemoryGame.LEVELS[0] // 2 pairs
        val game = MemoryGame(level, random = Random(10))
        val pics = game.cards.map { it.picture }.distinct()
        val p0 = pairOf(game, pics[0])
        val p1 = pairOf(game, pics[1])
        // 4 wasted moves, then solve: 6 moves total > pairs * 2 = 4 -> 1 star
        repeat(4) {
            assertEquals(FlipResult.FIRST_CARD, game.flip(p0[0]))
            assertEquals(FlipResult.MISMATCH, game.flip(p1[0]))
            game.hideMismatched()
        }
        game.flip(p0[0]); game.flip(p0[1])
        game.flip(p1[0]); game.flip(p1[1])
        assertEquals(6, game.moves)
        assertEquals(1, game.stars())
    }

    @Test
    fun noStarsBeforeComplete() {
        assertEquals(0, MemoryGame(MemoryGame.LEVELS[0], random = Random(11)).stars())
    }
}
