package com.hrbesmartjobs.aksharakali.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoicePickerTest {

    private fun v(
        name: String,
        lang: String,
        quality: Int = 300,
        network: Boolean = false,
        notInstalled: Boolean = false,
    ) = VoiceInfo(name, lang, quality, network, notInstalled)

    @Test
    fun neverPicksANonMalayalamVoice() {
        val voices = listOf(v("en-us-x-sfg", "en", quality = 500), v("hi-in-x-hia", "hi"))
        assertNull(VoicePicker.pick(voices))
    }

    @Test
    fun emptyListGivesNull() {
        assertNull(VoicePicker.pick(emptyList()))
    }

    @Test
    fun picksMalayalamAmongOtherLanguages() {
        val voices = listOf(v("en-us-x-sfg", "en", quality = 500), v("ml-in-x-mlf-local", "ml"))
        assertEquals("ml-in-x-mlf-local", VoicePicker.pick(voices)?.name)
    }

    @Test
    fun acceptsIso3LanguageCode() {
        assertEquals("mal-voice", VoicePicker.pick(listOf(v("mal-voice", "mal")))?.name)
        assertTrue(VoicePicker.isMalayalam("ML"))
    }

    @Test
    fun prefersInstalledThenOfflineThenQuality() {
        val voices = listOf(
            v("ml-not-installed", "ml", quality = 500, notInstalled = true),
            v("ml-network", "ml", quality = 500, network = true),
            v("ml-local-low", "ml", quality = 200),
            v("ml-local-high", "ml", quality = 400),
        )
        assertEquals("ml-local-high", VoicePicker.pick(voices)?.name)
    }

    @Test
    fun networkVoiceUsedWhenNoOfflineVoice() {
        val voices = listOf(
            v("ml-not-installed", "ml", notInstalled = true),
            v("ml-network", "ml", network = true),
        )
        assertEquals("ml-network", VoicePicker.pick(voices)?.name)
    }

    @Test
    fun onlyUninstalledVoiceIsReportedAsSuch() {
        val picked = VoicePicker.pick(listOf(v("ml-x", "ml", notInstalled = true)))
        assertTrue(picked!!.notInstalled)
    }
}
