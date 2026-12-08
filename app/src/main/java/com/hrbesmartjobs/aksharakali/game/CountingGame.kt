package com.hrbesmartjobs.aksharakali.game

import kotlin.random.Random

/**
 * One counting question. For addition, [left] + [right] = [answer];
 * for simple counting, [right] is 0 and [left] == [answer].
 */
data class CountQuestion(
    val item: CountItem,
    val left: Int,
    val right: Int,
    val options: List<Int>,
) {
    val answer: Int get() = left + right
    val isAddition: Boolean get() = right > 0
    val questionText: String get() = "എത്ര ${item.name} ഉണ്ട്?"
}

enum class CountingLevel(val title: String) {
    COUNT_TO_5("1 മുതൽ 5 വരെ"),
    COUNT_TO_10("1 മുതൽ 10 വരെ"),
    ADD_TO_10("കൂട്ടൽ (+)"),
}

/**
 * Counting Adventure: a character walks [totalSteps] steps;
 * each correct answer moves it one step forward.
 */
class CountingGame(
    val level: CountingLevel,
    val totalSteps: Int = 8,
    private val items: List<CountItem> = Content.countItems,
    private val random: Random = Random.Default,
) {
    init {
        require(totalSteps > 0) { "totalSteps must be positive" }
        require(items.isNotEmpty()) { "Need count items" }
    }

    var step: Int = 0
        private set
    var stars: Int = 0
        private set
    var current: CountQuestion = newQuestion(previous = null)
        private set
    private var missedThisQuestion = false

    val isFinished: Boolean get() = step >= totalSteps

    /** Returns true if correct; correct answers advance immediately. */
    fun answer(value: Int): Boolean {
        check(!isFinished) { "Game already finished" }
        if (value != current.answer) {
            missedThisQuestion = true
            return false
        }
        if (!missedThisQuestion) stars++
        missedThisQuestion = false
        step++
        if (!isFinished) current = newQuestion(previous = current)
        return true
    }

    private fun newQuestion(previous: CountQuestion?): CountQuestion {
        val item = items[random.nextInt(items.size)]
        var left: Int
        var right: Int
        do {
            when (level) {
                CountingLevel.COUNT_TO_5 -> { left = random.nextInt(1, 6); right = 0 }
                CountingLevel.COUNT_TO_10 -> { left = random.nextInt(1, 11); right = 0 }
                CountingLevel.ADD_TO_10 -> {
                    left = random.nextInt(1, 6)
                    right = random.nextInt(1, 11 - left).coerceAtMost(5)
                }
            }
        } while (previous != null && previous.left == left && previous.right == right)
        val answer = left + right
        return CountQuestion(item, left, right, makeOptions(answer))
    }

    /** 3 distinct options in 1..10 including the answer, shuffled. */
    private fun makeOptions(answer: Int): List<Int> {
        val pool = (1..10).filter { it != answer }
            .sortedBy { kotlin.math.abs(it - answer) }
            .take(4)
            .shuffled(random)
            .take(2)
        return (pool + answer).shuffled(random)
    }
}
