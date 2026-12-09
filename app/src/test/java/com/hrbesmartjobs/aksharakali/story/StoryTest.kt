package com.hrbesmartjobs.aksharakali.story

import com.hrbesmartjobs.aksharakali.game.ParentGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StoryLibraryTest {

    @Test
    fun atLeastSixStoriesWithUniqueIdsAndTitles() {
        val stories = StoryLibrary.stories
        assertTrue(stories.size >= 6)
        assertEquals(stories.size, stories.map { it.id }.toSet().size)
        assertEquals(stories.size, stories.map { it.title }.toSet().size)
    }

    @Test
    fun everyStoryIsCompleteAndUsesBothParents() {
        StoryLibrary.stories.forEach { story ->
            assertTrue("${story.id} too short", story.pages.size >= 5)
            story.pages.forEach { assertTrue("${story.id} blank page", it.text.isNotBlank()) }
            assertTrue("${story.id}: father never shown", story.pages.any { it.showFather })
            assertTrue("${story.id}: mother never shown", story.pages.any { it.showMother })
            assertTrue("${story.id}: every page needs someone", story.pages.all { it.showFather || it.showMother })
            val text = story.pages.joinToString(" ") { it.text }
            assertTrue("${story.id} never says അച്ഛൻ", "അച്ഛൻ" in text)
            assertTrue("${story.id} never says അമ്മ", "അമ്മ" in text)
            // Last page shows both parents together.
            assertTrue(story.pages.last().showFather && story.pages.last().showMother)
        }
    }

    @Test
    fun tortoiseAndHareHasFatherTortoiseMotherRabbit() {
        val s = StoryLibrary.byId("tortoise_hare")
        assertNotNull(s)
        assertEquals(Animal.TORTOISE, s!!.animalFor(Role.FATHER))
        assertEquals(Animal.RABBIT, s.animalFor(Role.MOTHER))
    }
}

class StoryPlaybackTest {

    private val story = StoryLibrary.stories.first()

    @Test
    fun walksThroughAllPagesThenFinishes() {
        val p = StoryPlayback(story)
        assertTrue(p.isFirst)
        repeat(story.pages.size - 1) { p.next() }
        assertTrue(p.isLast)
        assertFalse(p.finished)
        p.next()
        assertTrue(p.finished)
        assertEquals(story.pages.lastIndex, p.index)
    }

    @Test
    fun previousStopsAtFirstAndLeavesFinishedState() {
        val p = StoryPlayback(story)
        p.previous()
        assertEquals(0, p.index)
        repeat(story.pages.size) { p.next() }
        assertTrue(p.finished)
        p.previous()
        assertFalse(p.finished)
        assertEquals(story.pages.lastIndex, p.index)
        p.restart()
        assertEquals(0, p.index)
    }

    @Test
    fun silentReadTimeIsBounded() {
        assertEquals(3_000L, StoryPlayback.silentReadMillis("ab"))
        assertEquals(12_000L, StoryPlayback.silentReadMillis("x".repeat(1000)))
    }
}

class FaceCropTest {

    private fun inside(c: CropCircle, w: Int, h: Int) =
        c.cx - c.r >= -0.01f && c.cy - c.r >= -0.01f && c.cx + c.r <= w + 0.01f && c.cy + c.r <= h + 0.01f

    @Test
    fun faceCircleIsBelowEyesAndSizedByEyeDistance() {
        val c = FaceCrop.fromEyes(500f, 400f, 100f, 1000, 1200)
        assertEquals(500f, c.cx, 0.01f)
        assertEquals(445f, c.cy, 0.01f)
        assertEquals(170f, c.r, 0.01f)
    }

    @Test
    fun faceNearEdgeIsPushedInside() {
        val c = FaceCrop.fromEyes(10f, 10f, 100f, 800, 600)
        assertTrue(inside(c, 800, 600))
    }

    @Test
    fun fallbackIsInsideImage() {
        listOf(100 to 100, 1600 to 900, 900 to 1600, 3 to 3).forEach { (w, h) ->
            assertTrue(inside(FaceCrop.fallback(w, h), w, h))
        }
    }

    @Test
    fun zoomInShrinksCircleWithinLimits() {
        val start = CropCircle(500f, 500f, 200f)
        assertEquals(100f, FaceCrop.zoom(start, 2f, 1000, 1000).r, 0.01f)
        assertEquals(500f, FaceCrop.zoom(start, 0.1f, 1000, 1000).r, 0.01f) // max = half the short side
        assertEquals(60f, FaceCrop.zoom(start, 100f, 1000, 1000).r, 0.01f) // min = 6%
        assertEquals(start, FaceCrop.zoom(start, Float.NaN, 1000, 1000))
    }

    @Test
    fun dragMovesCircleOppositeToFinger() {
        val start = CropCircle(500f, 500f, 100f)
        // viewport 200px shows 200 image px -> 1:1
        val moved = FaceCrop.pan(start, 50f, -20f, 200f, 1000, 1000)
        assertEquals(450f, moved.cx, 0.01f)
        assertEquals(520f, moved.cy, 0.01f)
        val clamped = FaceCrop.pan(start, -10_000f, 0f, 200f, 1000, 1000)
        assertTrue(inside(clamped, 1000, 1000))
    }
}

class ParentGateTest {
    @Test
    fun hasThreeDistinctOptionsIncludingAnswer() {
        repeat(200) { seed ->
            val g = ParentGate.create(Random(seed))
            assertEquals(3, g.options.toSet().size)
            assertTrue(g.answer in g.options)
            assertTrue(g.check(g.answer))
            assertFalse(g.check(g.answer + 1))
            assertTrue(g.answer >= 16)
        }
    }
}
