package com.hrbesmartjobs.aksharakali.game

/** One Malayalam letter with a word that starts with it and a picture (emoji). */
data class LetterItem(val letter: String, val word: String, val emoji: String)

/** Something the child can count. [name] is used in "എത്ര [name] ഉണ്ട്?". */
data class CountItem(val name: String, val emoji: String)

object Content {

    // NOTE for reviewers: every word must start with its letter (checked by unit tests).
    // A native speaker should still review spelling/pronunciation before release.
    val letters: List<LetterItem> = listOf(
        LetterItem("അ", "അണ്ണാൻ", "🐿️"),
        LetterItem("ആ", "ആന", "🐘"),
        LetterItem("ഇ", "ഇല", "🍃"),
        LetterItem("ഈ", "ഈച്ച", "🪰"),
        LetterItem("ഉ", "ഉറുമ്പ്", "🐜"),
        LetterItem("എ", "എലി", "🐭"),
        LetterItem("ഏ", "ഏണി", "🪜"),
        LetterItem("ഐ", "ഐസ്ക്രീം", "🍦"),
        LetterItem("ഒ", "ഒട്ടകം", "🐪"),
        LetterItem("ഓ", "ഓന്ത്", "🦎"),
        LetterItem("ക", "കപ്പൽ", "🚢"),
        LetterItem("ച", "ചായ", "☕"),
        LetterItem("ജ", "ജിറാഫ്", "🦒"),
        LetterItem("ഞ", "ഞണ്ട്", "🦀"),
        LetterItem("ത", "തത്ത", "🦜"),
        LetterItem("ന", "നക്ഷത്രം", "⭐"),
        LetterItem("പ", "പൂച്ച", "🐈"),
        LetterItem("ബ", "ബസ്", "🚌"),
        LetterItem("മ", "മാങ്ങ", "🥭"),
        LetterItem("റ", "റോസ്", "🌹"),
        LetterItem("വ", "വാഴപ്പഴം", "🍌"),
        LetterItem("ശ", "ശംഖ്", "🐚"),
        LetterItem("സ", "സിംഹം", "🦁"),
        LetterItem("ഹ", "ഹെലികോപ്റ്റർ", "🚁"),
    )

    /** Pictures used on memory cards. Needs at least [MemoryGame.MAX_PAIRS] entries. */
    val memoryPictures: List<String> = listOf(
        "🐘", "🦁", "🐒", "🐟", "🦜", "🐢", "🐈", "🐕",
        "🥭", "🍌", "🍎", "🍇", "🍉", "🍍", "🥥", "🍓",
    )

    val countItems: List<CountItem> = listOf(
        CountItem("മാങ്ങ", "🥭"),
        CountItem("ആപ്പിൾ", "🍎"),
        CountItem("പന്ത്", "⚽"),
        CountItem("നക്ഷത്രം", "⭐"),
        CountItem("മീൻ", "🐟"),
    )

    /** Malayalam number words 0..10, index = number. */
    val numberWords: List<String> = listOf(
        "പൂജ്യം", "ഒന്ന്", "രണ്ട്", "മൂന്ന്", "നാല്", "അഞ്ച്",
        "ആറ്", "ഏഴ്", "എട്ട്", "ഒമ്പത്", "പത്ത്",
    )
}
