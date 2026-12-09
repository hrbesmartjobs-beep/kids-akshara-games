package com.hrbesmartjobs.aksharakali.story

/** Page navigation for the story player (pure Kotlin, unit-tested). */
class StoryPlayback(val story: Story) {

    init {
        require(story.pages.isNotEmpty()) { "Story ${story.id} has no pages" }
    }

    var index: Int = 0
        private set

    /** Becomes true once the reader has moved past the last page. */
    var finished: Boolean = false
        private set

    val page: StoryPage get() = story.pages[index]
    val isFirst: Boolean get() = index == 0
    val isLast: Boolean get() = index == story.pages.lastIndex
    val pageNumber: Int get() = index + 1
    val pageCount: Int get() = story.pages.size

    /** Next page; on the last page it marks the story finished. */
    fun next() {
        if (isLast) finished = true else index++
    }

    fun previous() {
        if (finished) {
            finished = false
        } else if (index > 0) {
            index--
        }
    }

    fun restart() {
        index = 0
        finished = false
    }

    companion object {
        /** Fallback reading time when no voice is available: ~90 ms per character, 3–12 s. */
        fun silentReadMillis(text: String): Long =
            (text.length * 90L + 1500L).coerceIn(3_000L, 12_000L)
    }
}
