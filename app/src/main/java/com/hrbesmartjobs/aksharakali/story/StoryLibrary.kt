package com.hrbesmartjobs.aksharakali.story

/**
 * Stories retold simply in Malayalam. Fables (Aesop / Panchatantra) are public domain;
 * the wording here is original. A native speaker should review before release.
 *
 * In every story the father's photo goes on [Story.father] and the mother's on [Story.mother].
 */
object StoryLibrary {

    private val SLEEP = Pose(effect = "💤")
    private val LOVE = Pose(effect = "❤️")
    private val HAPPY = Pose(effect = "😄")
    private val SCARED = Pose(effect = "😨")
    private val THIRSTY = Pose(effect = "💧")

    val stories: List<Story> = listOf(
        Story(
            id = "tortoise_hare",
            title = "ആമയും മുയലും",
            father = Animal.TORTOISE,
            mother = Animal.RABBIT,
            pages = listOf(
                StoryPage("ഒരു കാട്ടിൽ അച്ഛൻ ആമയും അമ്മ മുയലും താമസിച്ചിരുന്നു.", Scene.MEADOW, props = listOf("🌸", "☀️")),
                StoryPage("ഒരു ദിവസം അമ്മ മുയൽ പറഞ്ഞു: “നമുക്ക് ഒരു ഓട്ടമത്സരം നടത്താം!” അച്ഛൻ ആമ സമ്മതിച്ചു.", Scene.MEADOW, motherPose = HAPPY),
                StoryPage("ഓട്ടം തുടങ്ങി. അമ്മ മുയൽ വേഗത്തിൽ ഓടി, ഒരുപാട് ദൂരം മുന്നിലെത്തി.", Scene.RACE, showFather = false, props = listOf("💨")),
                StoryPage("“ആമ ഇനിയും ഒരുപാട് പിന്നിലാണ്,” എന്ന് പറഞ്ഞ് മുയൽ ഒരു മരത്തണലിൽ കിടന്നുറങ്ങി.", Scene.TREE, showFather = false, motherPose = SLEEP),
                StoryPage("അച്ഛൻ ആമ നിർത്താതെ പതുക്കെ പതുക്കെ നടന്നുകൊണ്ടേയിരുന്നു.", Scene.RACE, showMother = false, props = listOf("🐾")),
                StoryPage("മുയൽ ഉണർന്നപ്പോഴേക്കും ആമ ലക്ഷ്യത്തിലെത്തിയിരുന്നു! ആമ ജയിച്ചു.", Scene.RACE, props = listOf("🏁", "🏆"), fatherPose = HAPPY),
                StoryPage("അമ്മ മുയൽ ചിരിച്ചുകൊണ്ട് അച്ഛൻ ആമയെ കെട്ടിപ്പിടിച്ചു. പതുക്കെയാണെങ്കിലും നിർത്താതെ ശ്രമിച്ചാൽ ജയിക്കാം.", Scene.MEADOW, fatherPose = LOVE, motherPose = LOVE),
            ),
        ),
        Story(
            id = "lion_mouse",
            title = "സിംഹവും എലിയും",
            father = Animal.LION,
            mother = Animal.MOUSE,
            pages = listOf(
                StoryPage("കാട്ടിലെ രാജാവായ അച്ഛൻ സിംഹം ഒരു മരച്ചുവട്ടിൽ ഉറങ്ങുകയായിരുന്നു.", Scene.FOREST, showMother = false, fatherPose = SLEEP),
                StoryPage("കുഞ്ഞൻ അമ്മ എലി അറിയാതെ സിംഹത്തിന്റെ മൂക്കിലൂടെ ഓടി. സിംഹം ഉണർന്നു!", Scene.FOREST, motherPose = SCARED),
                StoryPage("“എന്നെ വിട്ടയക്കൂ, ഒരു ദിവസം ഞാൻ സഹായിക്കാം,” എലി പറഞ്ഞു. സിംഹം ചിരിച്ചുകൊണ്ട് എലിയെ വിട്ടു.", Scene.FOREST, fatherPose = HAPPY),
                StoryPage("കുറച്ച് ദിവസം കഴിഞ്ഞ് സിംഹം ഒരു വലയിൽ കുടുങ്ങിപ്പോയി.", Scene.FOREST, showMother = false, props = listOf("🕸️"), fatherPose = SCARED),
                StoryPage("സിംഹത്തിന്റെ കരച്ചിൽ കേട്ട് എലി ഓടിയെത്തി. കുഞ്ഞുപല്ലുകൾ കൊണ്ട് എലി വല കടിച്ചുമുറിച്ചു.", Scene.FOREST, props = listOf("🕸️", "✂️")),
                StoryPage("സിംഹം രക്ഷപ്പെട്ടു! അന്നുമുതൽ അവർ നല്ല കൂട്ടുകാരായി. ചെറിയവർക്കും വലിയ സഹായം ചെയ്യാൻ കഴിയും.", Scene.MEADOW, fatherPose = LOVE, motherPose = LOVE),
            ),
        ),
        Story(
            id = "ant_dove",
            title = "ഉറുമ്പും പ്രാവും",
            father = Animal.ANT,
            mother = Animal.DOVE,
            pages = listOf(
                StoryPage("ഒരു ചൂടുള്ള ദിവസം ദാഹിച്ചുവലഞ്ഞ അച്ഛൻ ഉറുമ്പ് പുഴക്കരയിലെത്തി.", Scene.RIVER, showMother = false, props = listOf("☀️"), fatherPose = THIRSTY),
                StoryPage("വെള്ളം കുടിക്കുന്നതിനിടെ ഉറുമ്പ് കാൽതെറ്റി പുഴയിൽ വീണു!", Scene.RIVER, showMother = false, props = listOf("🌊"), fatherPose = SCARED),
                StoryPage("മരക്കൊമ്പിലിരുന്ന അമ്മ പ്രാവ് അത് കണ്ടു. പ്രാവ് ഒരു ഇല പറിച്ച് വെള്ളത്തിലിട്ടു.", Scene.RIVER, props = listOf("🍃")),
                StoryPage("ഉറുമ്പ് ഇലയിൽ കയറി സുരക്ഷിതമായി കരയിലെത്തി. “നന്ദി, പ്രാവേ!”", Scene.RIVER, props = listOf("🍃"), fatherPose = HAPPY),
                StoryPage("പിന്നീട് ഒരു വേടൻ പ്രാവിനെ പിടിക്കാൻ വന്നു. ഉറുമ്പ് വേടന്റെ കാലിൽ ഒന്ന് കടിച്ചു!", Scene.FOREST, props = listOf("🥾"), motherPose = SCARED),
                StoryPage("“അയ്യോ!” വേടൻ ചാടി. ആ ശബ്ദം കേട്ട് പ്രാവ് പറന്ന് രക്ഷപ്പെട്ടു. നന്മ ചെയ്താൽ നന്മ തിരിച്ചുകിട്ടും.", Scene.MEADOW, fatherPose = LOVE, motherPose = LOVE),
            ),
        ),
        Story(
            id = "elephant_monkey",
            title = "ആനയും കുരങ്ങും",
            father = Animal.ELEPHANT,
            mother = Animal.MONKEY,
            pages = listOf(
                StoryPage("അച്ഛൻ ആനയും അമ്മ കുരങ്ങും നല്ല കൂട്ടുകാരായിരുന്നു.", Scene.FOREST, fatherPose = HAPPY, motherPose = HAPPY),
                StoryPage("ഒരു ദിവസം അവർ ഒരു വലിയ മാവ് കണ്ടു. മുകളിൽ നിറയെ പഴുത്ത മാങ്ങകൾ!", Scene.TREE, props = listOf("🥭", "🥭")),
                StoryPage("ആനയ്ക്ക് മുകളിലേക്ക് എത്തുന്നില്ല. അമ്മ കുരങ്ങ് ചാടിച്ചാടി മരത്തിൽ കയറി മാങ്ങകൾ പറിച്ചിട്ടു.", Scene.TREE, props = listOf("🥭", "🥭", "🥭")),
                StoryPage("തിരിച്ചുപോകുമ്പോൾ മുന്നിൽ ഒരു പുഴ. കുരങ്ങിന് നീന്താൻ അറിയില്ല.", Scene.RIVER, props = listOf("🌊"), motherPose = SCARED),
                StoryPage("അച്ഛൻ ആന കുരങ്ങിനെ മുതുകിലിരുത്തി പുഴ കടത്തി.", Scene.RIVER, props = listOf("🌊"), motherPose = HAPPY),
                StoryPage("രണ്ടുപേരും മാങ്ങ പങ്കിട്ട് കഴിച്ചു. ഒരുമിച്ച് നിന്നാൽ എന്തും എളുപ്പമാണ്.", Scene.MEADOW, props = listOf("🥭"), fatherPose = LOVE, motherPose = LOVE),
            ),
        ),
        Story(
            id = "dog_cat",
            title = "പട്ടിയും പൂച്ചയും",
            father = Animal.DOG,
            mother = Animal.CAT,
            pages = listOf(
                StoryPage("ഒരു വീട്ടിൽ അച്ഛൻ പട്ടിയും അമ്മ പൂച്ചയും സന്തോഷത്തോടെ താമസിച്ചിരുന്നു.", Scene.HOME),
                StoryPage("ഒരു രാത്രി വലിയ മഴ പെയ്തു. ഇടിമിന്നൽ കണ്ട് അമ്മ പൂച്ച പേടിച്ചുപോയി.", Scene.NIGHT, props = listOf("⛈️"), motherPose = SCARED),
                StoryPage("അച്ഛൻ പട്ടി അടുത്തുവന്നിരുന്നു: “പേടിക്കേണ്ട, ഞാൻ കൂടെയുണ്ട്.”", Scene.NIGHT, props = listOf("🌧️"), fatherPose = LOVE),
                StoryPage("പട്ടി ഒരു പാട്ട് പാടി. പൂച്ചയുടെ പേടി മാറി, പൂച്ച ചിരിച്ചു.", Scene.NIGHT, props = listOf("🎵"), motherPose = HAPPY),
                StoryPage("രാവിലെ മഴ മാറി. മാനത്ത് ഒരു മഴവില്ല് വിരിഞ്ഞു!", Scene.MEADOW, props = listOf("🌈", "☀️")),
                StoryPage("പേടിക്കുമ്പോൾ കൂടെ നിൽക്കുന്നവരാണ് യഥാർത്ഥ കൂട്ടുകാർ.", Scene.HOME, fatherPose = LOVE, motherPose = LOVE),
            ),
        ),
        Story(
            id = "thirsty_crows",
            title = "ബുദ്ധിയുള്ള കാക്കകൾ",
            father = Animal.CROW,
            mother = Animal.CROW,
            pages = listOf(
                StoryPage("ഒരു ചൂടുള്ള ദിവസം അച്ഛൻ കാക്കയ്ക്കും അമ്മ കാക്കയ്ക്കും വല്ലാതെ ദാഹിച്ചു.", Scene.MEADOW, props = listOf("☀️"), fatherPose = THIRSTY, motherPose = THIRSTY),
                StoryPage("അവർ ഒരു കുടം കണ്ടു. പക്ഷേ വെള്ളം കുടത്തിന്റെ അടിയിൽ മാത്രം!", Scene.MEADOW, props = listOf("🏺")),
                StoryPage("അമ്മ കാക്കയ്ക്ക് ഒരു ബുദ്ധി തോന്നി: “നമുക്ക് കല്ലുകൾ ഇടാം!”", Scene.MEADOW, props = listOf("💡"), motherPose = HAPPY),
                StoryPage("രണ്ടുപേരും ഓരോ കല്ലായി കൊത്തിയെടുത്ത് കുടത്തിലിട്ടു.", Scene.MEADOW, props = listOf("🪨", "🏺")),
                StoryPage("വെള്ളം പതുക്കെ മുകളിലേക്ക് പൊങ്ങിവന്നു!", Scene.MEADOW, props = listOf("🏺", "💧")),
                StoryPage("അവർ വയറുനിറയെ വെള്ളം കുടിച്ചു. ബുദ്ധിയോടെ ശ്രമിച്ചാൽ വഴി കണ്ടെത്താം.", Scene.MEADOW, fatherPose = LOVE, motherPose = LOVE),
            ),
        ),
    )

    fun byId(id: String): Story? = stories.firstOrNull { it.id == id }
}
