package com.hrbesmartjobs.aksharakali.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ChoiceGameTest {

    private val generators: Map<String, (Random, ChoiceQuestion?) -> ChoiceQuestion> = mapOf(
        "colors" to Quizzes::colorQuestion,
        "shapes" to Quizzes::shapeQuestion,
        "odd" to Quizzes::oddOneOutQuestion,
    )

    private fun assertValid(q: ChoiceQuestion) {
        assertEquals(4, q.options.size)
        assertEquals(4, q.options.map { it.id }.toSet().size)
        assertEquals(1, q.options.count { it.id == q.answerId })
        assertTrue(q.prompt.isNotBlank() && q.explanation.isNotBlank())
    }

    @Test
    fun everyGeneratorMakesValidQuestionsAndNeverRepeatsAnswerTwiceInARow() {
        generators.forEach { (name, gen) ->
            repeat(30) { seed ->
                val random = Random(seed)
                var prev: ChoiceQuestion? = null
                repeat(40) {
                    val q = gen(random, prev)
                    assertValid(q)
                    if (prev != null) assertNotEquals("$name repeated answer", prev!!.answerId, q.answerId)
                    prev = q
                }
            }
        }
    }

    @Test
    fun oddOneOutHasExactlyThreeFromOneCategory() {
        repeat(200) { seed ->
            val q = Quizzes.oddOneOutQuestion(Random(seed), null)
            val categoryOf = q.options.associate { opt ->
                opt.id to Quizzes.categories.indexOfFirst { c -> c.items.any { it.name == opt.id } }
            }
            val answerCat = categoryOf.getValue(q.answerId)
            val others = q.options.filter { it.id != q.answerId }.map { categoryOf.getValue(it.id) }
            assertEquals(1, others.toSet().size)
            assertNotEquals(answerCat, others.first())
        }
    }

    @Test
    fun itemNamesAreUniqueAcrossCategories() {
        val names = Quizzes.categories.flatMap { c -> c.items.map { it.name } }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun colorQuestionUsesColorName() {
        val q = Quizzes.colorQuestion(Random(1), null)
        assertEquals("${q.answerId} നിറം ഏതാണ്?", q.prompt)
        assertTrue(q.options.all { it.visual is Visual.Swatch })
    }

    @Test
    fun starOnlyForFirstTryAndGameEnds() {
        val game = ChoiceGame(totalRounds = 2, random = Random(5), generator = Quizzes::shapeQuestion)
        val wrong = game.current.options.first { it.id != game.current.answerId }.id
        assertFalse(game.answer(wrong))
        assertTrue(game.answer(game.current.answerId))
        game.next()
        assertTrue(game.answer(game.current.answerId))
        game.next()
        assertTrue(game.isFinished)
        assertEquals(1, game.stars)
    }

    @Test(expected = IllegalStateException::class)
    fun cannotSkipUnsolved() {
        ChoiceGame(random = Random(2), generator = Quizzes::colorQuestion).next()
    }
}
