package com.hrbesmartjobs.aksharakali.story

/** Which parent's photo goes on a character. */
enum class Role(val malayalam: String, val fileName: String) {
    FATHER("അച്ഛൻ", "father"),
    MOTHER("അമ്മ", "mother"),
}

/** Ear / extra features used to draw each animal around the (photo) face. */
enum class Feature { LONG_EARS, ROUND_EARS, BIG_EARS, TRUNK, SIDE_EARS, POINTED_EARS, FLOPPY_EARS, MANE, SHELL, WINGS, ANTENNAE }

/** Animals that can carry a parent's face. Colors are ARGB. */
enum class Animal(
    val malayalam: String,
    val emoji: String,
    val bodyColor: Long,
    val features: Set<Feature>,
) {
    TORTOISE("ആമ", "🐢", 0xFF66BB6A, setOf(Feature.SHELL)),
    RABBIT("മുയൽ", "🐇", 0xFFF5F5F5, setOf(Feature.LONG_EARS)),
    LION("സിംഹം", "🦁", 0xFFFFB74D, setOf(Feature.MANE)),
    MOUSE("എലി", "🐭", 0xFFB0BEC5, setOf(Feature.ROUND_EARS)),
    ANT("ഉറുമ്പ്", "🐜", 0xFF6D4C41, setOf(Feature.ANTENNAE)),
    DOVE("പ്രാവ്", "🕊️", 0xFFE3F2FD, setOf(Feature.WINGS)),
    ELEPHANT("ആന", "🐘", 0xFF90A4AE, setOf(Feature.BIG_EARS, Feature.TRUNK)),
    MONKEY("കുരങ്ങ്", "🐒", 0xFF8D6E63, setOf(Feature.SIDE_EARS)),
    DOG("പട്ടി", "🐕", 0xFFD7A86E, setOf(Feature.FLOPPY_EARS)),
    CAT("പൂച്ച", "🐈", 0xFFFFCC80, setOf(Feature.POINTED_EARS)),
    CROW("കാക്ക", "🐦", 0xFF37474F, setOf(Feature.WINGS)),
}

/** Background of a page. */
enum class Scene { MEADOW, FOREST, RIVER, HOME, NIGHT, RACE, TREE }

/** Small optional effect shown next to a character, e.g. 💤 or ❤️. */
data class Pose(val effect: String? = null, val faded: Boolean = false)

data class StoryPage(
    val text: String,
    val scene: Scene,
    val showFather: Boolean = true,
    val showMother: Boolean = true,
    val props: List<String> = emptyList(),
    val fatherPose: Pose = Pose(),
    val motherPose: Pose = Pose(),
)

data class Story(
    val id: String,
    val title: String,
    val father: Animal,
    val mother: Animal,
    val pages: List<StoryPage>,
) {
    fun animalFor(role: Role): Animal = if (role == Role.FATHER) father else mother
}
