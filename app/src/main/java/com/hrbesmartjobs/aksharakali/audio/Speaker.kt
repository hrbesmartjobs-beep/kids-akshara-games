package com.hrbesmartjobs.aksharakali.audio

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

enum class VoiceStatus { LOADING, READY, MISSING_MALAYALAM, NO_ENGINE }

/**
 * Wraps Android Text-to-Speech for Malayalam.
 * Everything runs on-device; no audio or text leaves the phone.
 * If Malayalam voice data is missing the games still work silently.
 */
class Speaker(context: Context, private val onStatus: (VoiceStatus) -> Unit) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null

    var status: VoiceStatus = VoiceStatus.LOADING
        private set(value) {
            field = value
            onStatus(value)
        }

    init {
        tts = try {
            TextToSpeech(appContext) { result -> onInit(result) }
        } catch (e: RuntimeException) {
            Log.w(TAG, "TTS engine unavailable", e)
            status = VoiceStatus.NO_ENGINE
            null
        }
    }

    private fun onInit(result: Int) {
        val engine = tts
        if (result != TextToSpeech.SUCCESS || engine == null) {
            status = VoiceStatus.NO_ENGINE
            return
        }
        val lang = engine.setLanguage(MALAYALAM)
        status = if (lang == TextToSpeech.LANG_MISSING_DATA || lang == TextToSpeech.LANG_NOT_SUPPORTED) {
            VoiceStatus.MISSING_MALAYALAM
        } else {
            engine.setSpeechRate(0.85f) // a little slower for small children
            VoiceStatus.READY
        }
    }

    /** Speaks [text], interrupting anything currently being said. Silent if no voice. */
    fun say(text: String) {
        if (status != VoiceStatus.READY) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt-${System.nanoTime()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        private const val TAG = "Speaker"
        private val MALAYALAM: Locale = Locale.forLanguageTag("ml-IN")

        /** Opens the system screen to download voice data. Returns false if unavailable. */
        fun openVoiceInstall(context: Context): Boolean {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return try {
                context.startActivity(intent)
                true
            } catch (e: ActivityNotFoundException) {
                Log.w(TAG, "No activity to install TTS data", e)
                false
            }
        }
    }
}
