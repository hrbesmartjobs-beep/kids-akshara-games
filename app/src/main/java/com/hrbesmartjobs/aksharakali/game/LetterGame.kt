package com.hrbesmartjobs.aksharakali.game

import kotlin.random.Random

data class LetterRound(val target: LetterItem, val options: List<LetterItem>)

/**
 * അക്ഷരക്കളി: show a letter, child taps the matching picture.
 * Pure Kotlin so it can be unit-tested without a device.
 */
class LetterGame(
    private val items: List<LetterItem> = Content.letters,
    val totalRounds: Int = 10,
    private val optionCount: Int = 3,
    private val random: Random = Random.Default,
) {
    init {
        require(optionCount >= 2) { "Need at least 2 options" }
        require(items.size >= optionCount) { "Not enough letters for $optionCount options" }
        require(totalRounds > 0) { "totalRounds must be positive" }
    }

    var roundIndex: Int = 0
        private set
    var stars: Int = 0
        private set
    var currentRound: LetterRound = newRound(previous = null)
        private set

    /** True once the current round was answered correctly (wrong taps allow retry). */
    var roundSolved: Boolean = false
        private set
    private var missedThisRound = false

    val isFinished: Boolean get() = roundIndex >= totalRounds

    /** Returns true if [choice] is correct. A star is earned only on first try. */
    fun answer(choice: LetterItem): Boolean {
        check(!isFinished) { "Game already finished" }
        if (roundSolved) return true
        val correct = choice == currentRound.target
        if (correct) {
            roundSolved = true
            if (!missedThisRound) stars++
        } else {
            missedThisRound = true
        }
        return correct
    }

    /** Move to the next round. Only allowed after the round is solved. */
    fun next() {
        check(roundSolved) { "Current round not solved yet" }
        roundIndex++
        roundSolved = false
        missedThisRound = false
        if (!isFinished) currentRound = newRound(previous = currentRound.target)
    }

    private fun newRound(previous: LetterItem?): LetterRound {
        val candidates = items.filter { it != previous }
        val target = candidates[random.nextInt(candidates.size)]
        val distractors = items.filter { it.letter != target.letter }
            .shuffled(random)
            .take(optionCount - 1)
        return LetterRound(target, (distractors + target).shuffled(random))
    }
}
