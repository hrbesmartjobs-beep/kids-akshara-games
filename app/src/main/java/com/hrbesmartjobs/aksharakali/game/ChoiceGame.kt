package com.hrbesmartjobs.aksharakali.game

import kotlin.random.Random

/**
 * How an option is drawn: an emoji, a coloured circle, or a shape.
 */
sealed interface Visual {
    data class Emoji(val emoji: String) : Visual
    data class Swatch(val argb: Long) : Visual
    data class Figure(val shape: ShapeKind, val argb: Long) : Visual
}

enum class ShapeKind(val malayalam: String) {
    CIRCLE("വട്ടം"),
    SQUARE("ചതുരം"),
    TRIANGLE("ത്രികോണം"),
    STAR("നക്ഷത്രം"),
    HEART("ഹൃദയം"),
}

data class ChoiceOption(val id: String, val label: String, val visual: Visual)

data class ChoiceQuestion(
    val prompt: String,
    val options: List<ChoiceOption>,
    val answerId: String,
    /** Said / shown after the correct answer. */
    val explanation: String,
) {
    val answer: ChoiceOption get() = options.first { it.id == answerId }
}

/**
 * Generic "tap the right one" game used by the colour, shape and odd-one-out games.
 * Same rules as the letters game: a star only for a correct first try.
 */
class ChoiceGame(
    val totalRounds: Int = 10,
    private val random: Random = Random.Default,
    private val generator: (Random, ChoiceQuestion?) -> ChoiceQuestion,
) {
    init {
        require(totalRounds > 0) { "totalRounds must be positive" }
    }

    var roundIndex: Int = 0
        private set
    var stars: Int = 0
        private set
    var current: ChoiceQuestion = generator(random, null)
        private set
    var roundSolved: Boolean = false
        private set
    private var missed = false

    val isFinished: Boolean get() = roundIndex >= totalRounds

    fun answer(optionId: String): Boolean {
        check(!isFinished) { "Game already finished" }
        if (roundSolved) return true
        return if (optionId == current.answerId) {
            roundSolved = true
            if (!missed) stars++
            true
        } else {
            missed = true
            false
        }
    }

    fun next() {
        check(roundSolved) { "Current round not solved yet" }
        roundIndex++
        roundSolved = false
        missed = false
        if (!isFinished) current = generator(random, current)
    }
}

/** Question generators with their Malayalam content. */
object Quizzes {

    data class NamedColor(val name: String, val argb: Long)

    val colors: List<NamedColor> = listOf(
        NamedColor("ചുവപ്പ്", 0xFFE53935),
        NamedColor("നീല", 0xFF1E88E5),
        NamedColor("പച്ച", 0xFF43A047),
        NamedColor("മഞ്ഞ", 0xFFFDD835),
        NamedColor("ഓറഞ്ച്", 0xFFFB8C00),
        NamedColor("പിങ്ക്", 0xFFEC407A),
        NamedColor("തവിട്ട്", 0xFF6D4C41),
        NamedColor("കറുപ്പ്", 0xFF212121),
    )

    data class Item(val name: String, val emoji: String)
    data class Category(val plural: String, val isA: String, val items: List<Item>)

    val categories: List<Category> = listOf(
        Category(
            "പഴങ്ങൾ", "പഴമാണ്",
            listOf(Item("ആപ്പിൾ", "🍎"), Item("വാഴപ്പഴം", "🍌"), Item("മുന്തിരി", "🍇"), Item("മാങ്ങ", "🥭"), Item("തണ്ണിമത്തൻ", "🍉"), Item("കൈതച്ചക്ക", "🍍")),
        ),
        Category(
            "മൃഗങ്ങൾ", "മൃഗമാണ്",
            listOf(Item("ആന", "🐘"), Item("സിംഹം", "🦁"), Item("കുരങ്ങ്", "🐒"), Item("പശു", "🐄"), Item("പട്ടി", "🐕"), Item("പൂച്ച", "🐈")),
        ),
        Category(
            "വാഹനങ്ങൾ", "വാഹനമാണ്",
            listOf(Item("കാർ", "🚗"), Item("ബസ്", "🚌"), Item("സൈക്കിൾ", "🚲"), Item("തീവണ്ടി", "🚂"), Item("വിമാനം", "✈️"), Item("കപ്പൽ", "🚢")),
        ),
        Category(
            "പൂക്കൾ", "പൂവാണ്",
            listOf(Item("റോസ്", "🌹"), Item("സൂര്യകാന്തി", "🌻"), Item("താമര", "🪷"), Item("ചെമ്പരത്തി", "🌺"), Item("തുലിപ്", "🌷")),
        ),
    )

    fun colorQuestion(random: Random, previous: ChoiceQuestion?): ChoiceQuestion {
        val target = colors.filter { it.name != previous?.answerId }.random(random)
        val others = colors.filter { it != target }.shuffled(random).take(3)
        val options = (others + target).shuffled(random).map { ChoiceOption(it.name, it.name, Visual.Swatch(it.argb)) }
        return ChoiceQuestion("${target.name} നിറം ഏതാണ്?", options, target.name, "ശരി! ഇതാണ് ${target.name}.")
    }

    fun shapeQuestion(random: Random, previous: ChoiceQuestion?): ChoiceQuestion {
        val target = ShapeKind.entries.filter { it.name != previous?.answerId }.random(random)
        val others = ShapeKind.entries.filter { it != target }.shuffled(random).take(3)
        val paint = colors.filter { it.name != "കറുപ്പ്" }.shuffled(random)
        val options = (others + target).shuffled(random).mapIndexed { i, shape ->
            ChoiceOption(shape.name, shape.malayalam, Visual.Figure(shape, paint[i % paint.size].argb))
        }
        return ChoiceQuestion("${target.malayalam} ഏതാണ്?", options, target.name, "ശരി! ഇതാണ് ${target.malayalam}.")
    }

    fun oddOneOutQuestion(random: Random, previous: ChoiceQuestion?): ChoiceQuestion {
        var question: ChoiceQuestion
        do {
            val (main, odd) = categories.shuffled(random).take(2)
            val group = main.items.shuffled(random).take(3)
            val outsider = odd.items.random(random)
            val options = (group + outsider).shuffled(random).map { ChoiceOption(it.name, it.name, Visual.Emoji(it.emoji)) }
            question = ChoiceQuestion(
                prompt = "കൂട്ടത്തിൽ ചേരാത്തത് ഏത്?",
                options = options,
                answerId = outsider.name,
                explanation = "${outsider.emoji} ${outsider.name} ഒരു ${odd.isA}. ബാക്കിയെല്ലാം ${main.plural}.",
            )
        } while (previous != null && question.answerId == previous.answerId)
        return question
    }
}
