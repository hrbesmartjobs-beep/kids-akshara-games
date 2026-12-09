package com.hrbesmartjobs.aksharakali.audio

/** Plain description of a TTS voice, so the choice can be unit-tested without Android. */
data class VoiceInfo(
    val name: String,
    /** ISO language code, e.g. "ml". Android may report "mal" (ISO-3) on some engines. */
    val language: String,
    val quality: Int,
    val networkRequired: Boolean,
    val notInstalled: Boolean,
)

object VoicePicker {

    private val MALAYALAM_CODES = setOf("ml", "mal")

    fun isMalayalam(language: String): Boolean = language.lowercase() in MALAYALAM_CODES

    /**
     * Picks the best real Malayalam voice, or null if the engine has none.
     * Never returns a voice of another language: speaking Malayalam text with an
     * English voice gives wrong pronunciation, which is worse than silence.
     *
     * Preference: installed > not installed, offline > network, higher quality.
     */
    fun pick(voices: Collection<VoiceInfo>): VoiceInfo? =
        voices
            .filter { isMalayalam(it.language) }
            .sortedWith(
                compareBy<VoiceInfo> { it.notInstalled }
                    .thenBy { it.networkRequired }
                    .thenByDescending { it.quality }
                    .thenBy { it.name }
            )
            .firstOrNull()
}
