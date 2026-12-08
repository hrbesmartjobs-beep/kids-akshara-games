package com.hrbesmartjobs.aksharakali.game

import kotlin.random.Random

data class MemoryCard(
    val id: Int,
    val picture: String,
    val faceUp: Boolean = false,
    val matched: Boolean = false,
)

enum class FlipResult { IGNORED, FIRST_CARD, MATCH, MISMATCH }

/** Level settings: number of pairs and grid columns. */
data class MemoryLevel(val number: Int, val pairs: Int, val columns: Int)

/**
 * Memory Cards: find matching pairs.
 * After a MISMATCH the UI waits a moment and then calls [hideMismatched].
 */
class MemoryGame(
    val level: MemoryLevel,
    pictures: List<String> = Content.memoryPictures,
    random: Random = Random.Default,
) {
    init {
        require(level.pairs in 2..MAX_PAIRS) { "pairs must be 2..$MAX_PAIRS" }
        require(pictures.distinct().size >= level.pairs) { "Not enough distinct pictures" }
    }

    var cards: List<MemoryCard> = pictures.distinct()
        .shuffled(random)
        .take(level.pairs)
        .flatMap { listOf(it, it) }
        .shuffled(random)
        .mapIndexed { index, pic -> MemoryCard(id = index, picture = pic) }
        private set

    var moves: Int = 0
        private set

    /** True while two unmatched cards are face up; taps are ignored until hidden. */
    val waitingToHide: Boolean
        get() = cards.count { it.faceUp && !it.matched } == 2

    val isComplete: Boolean get() = cards.all { it.matched }

    fun flip(id: Int): FlipResult {
        val card = cards.getOrNull(id) ?: return FlipResult.IGNORED
        if (waitingToHide || card.faceUp || card.matched) return FlipResult.IGNORED

        cards = cards.map { if (it.id == id) it.copy(faceUp = true) else it }
        val open = cards.filter { it.faceUp && !it.matched }
        if (open.size < 2) return FlipResult.FIRST_CARD

        moves++
        val (a, b) = open
        return if (a.picture == b.picture) {
            cards = cards.map {
                if (it.id == a.id || it.id == b.id) it.copy(matched = true) else it
            }
            FlipResult.MATCH
        } else {
            FlipResult.MISMATCH
        }
    }

    fun hideMismatched() {
        cards = cards.map { if (it.faceUp && !it.matched) it.copy(faceUp = false) else it }
    }

    /** 3 stars for near-perfect memory, 2 for good, 1 for finishing. */
    fun stars(): Int {
        if (!isComplete) return 0
        return when {
            moves <= level.pairs + 2 -> 3
            moves <= level.pairs * 2 -> 2
            else -> 1
        }
    }

    companion object {
        const val MAX_PAIRS = 8

        val LEVELS: List<MemoryLevel> = listOf(
            MemoryLevel(number = 1, pairs = 2, columns = 2),
            MemoryLevel(number = 2, pairs = 3, columns = 3),
            MemoryLevel(number = 3, pairs = 6, columns = 3),
            MemoryLevel(number = 4, pairs = 8, columns = 4),
        )
    }
}
