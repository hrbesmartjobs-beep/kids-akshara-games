package com.hrbesmartjobs.aksharakali.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {

    @Test
    fun everyWordStartsWithItsLetter() {
        Content.letters.forEach {
            assertTrue("${it.word} should start with ${it.letter}", it.word.startsWith(it.letter))
        }
    }

    @Test
    fun lettersAreUniqueAndComplete() {
        val letters = Content.letters.map { it.letter }
        assertEquals(letters.size, letters.toSet().size)
        Content.letters.forEach {
            assertTrue(it.word.isNotBlank())
            assertTrue(it.emoji.isNotBlank())
        }
        val emojis = Content.letters.map { it.emoji }
        assertEquals("pictures must not repeat", emojis.size, emojis.toSet().size)
    }

    @Test
    fun enoughMemoryPictures() {
        assertTrue(Content.memoryPictures.distinct().size >= MemoryGame.MAX_PAIRS)
    }

    @Test
    fun numberWordsCoverZeroToTen() {
        assertEquals(11, Content.numberWords.size)
        assertEquals("ഒന്ന്", Content.numberWords[1])
        assertEquals("പത്ത്", Content.numberWords[10])
    }
}
