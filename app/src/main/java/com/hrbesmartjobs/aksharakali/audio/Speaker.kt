package com.hrbesmartjobs.aksharakali.audio

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

enum class VoiceStatus { LOADING, READY, MISSING_MALAYALAM, NO_ENGINE }

/**
 * Wraps Android Text-to-Speech for Malayalam.
 *
 * Why this is careful: many phones ship a manufacturer TTS engine as default, and some
 * engines accept "ml-IN" but then read Malayalam text with an English voice. So we
 *  1. ask for Google's engine first (it has a real Malayalam voice),
 *  2. explicitly select a voice whose language is Malayalam,
 *  3. stay silent (and show the install banner) if no real Malayalam voice exists.
 *
 * Everything runs on-device; the app itself sends nothing over the internet.
 */
class Speaker(context: Context, private val onStatus: (VoiceStatus) -> Unit) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val doneCallbacks = java.util.concurrent.ConcurrentHashMap<String, () -> Unit>()

    var status: VoiceStatus = VoiceStatus.LOADING
        private set(value) {
            field = value
            onStatus(value)
        }

    /** Short technical description for the "test voice" screen, e.g. "com.google.android.tts · ml-in-x-…". */
    var description: String = ""
        private set

    init {
        tts = try {
            // Passing the Google engine package: if it isn't installed Android uses the default engine.
            TextToSpeech(appContext, { result -> onInit(result) }, GOOGLE_TTS)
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
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) = finish(utteranceId)
            @Deprecated("Deprecated in Android API")
            override fun onError(utteranceId: String?) = finish(utteranceId)
            override fun onError(utteranceId: String?, errorCode: Int) = finish(utteranceId)
            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                // Interrupted by a newer say()/stop(): drop the callback, don't advance.
                if (utteranceId != null) doneCallbacks.remove(utteranceId)
            }
        })
        status = try {
            if (selectMalayalamVoice(engine)) {
                engine.setSpeechRate(0.85f) // a little slower for small children
                VoiceStatus.READY
            } else {
                VoiceStatus.MISSING_MALAYALAM
            }
        } catch (e: RuntimeException) {
            // Some engines throw from getVoices()/setVoice(); never crash the game for audio.
            Log.w(TAG, "Could not configure Malayalam voice", e)
            VoiceStatus.MISSING_MALAYALAM
        }
    }

    /** Returns true only if the engine is now set to a genuine Malayalam voice. */
    private fun selectMalayalamVoice(engine: TextToSpeech): Boolean {
        val engineName = engine.defaultEngine ?: "?"
        val voices: Set<Voice> = engine.voices.orEmpty()
        val infos = voices.associateBy { it.toInfo() }
        val best = VoicePicker.pick(infos.keys)

        if (best != null && !best.notInstalled) {
            val voice = infos.getValue(best)
            if (engine.setVoice(voice) == TextToSpeech.SUCCESS) {
                description = "$engineName · ${voice.name}"
                return true
            }
        }

        // Fallback for engines that don't list voices: set the language, then verify
        // the engine really switched to a Malayalam voice before trusting it.
        val lang = engine.setLanguage(MALAYALAM)
        val current = engine.voice
        val ok = lang >= TextToSpeech.LANG_AVAILABLE &&
            current != null &&
            VoicePicker.isMalayalam(current.locale.language) &&
            !current.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        description = "$engineName · ${current?.name ?: "no voice"}"
        Log.i(TAG, "Malayalam voice ok=$ok ($description), voices listed=${voices.size}")
        return ok
    }

    /** Speaks [text], interrupting anything currently being said. Silent if no Malayalam voice. */
    fun say(text: String) {
        say(text, onDone = null)
    }

    /**
     * Speaks [text]; [onDone] runs on the main thread when it finishes normally.
     * Returns false (and never calls [onDone]) if nothing could be spoken,
     * so the caller can fall back to a timer.
     */
    fun say(text: String, onDone: (() -> Unit)?): Boolean {
        val engine = tts
        if (status != VoiceStatus.READY || engine == null) return false
        doneCallbacks.clear()
        val id = "utt-${System.nanoTime()}"
        if (onDone != null) doneCallbacks[id] = onDone
        val ok = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
        if (!ok) doneCallbacks.remove(id)
        return ok
    }

    private fun finish(utteranceId: String?) {
        val cb = utteranceId?.let { doneCallbacks.remove(it) } ?: return
        mainHandler.post(cb)
    }

    fun stop() {
        doneCallbacks.clear()
        tts?.stop()
    }

    fun shutdown() {
        doneCallbacks.clear()
        mainHandler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        private const val TAG = "Speaker"
        const val GOOGLE_TTS = "com.google.android.tts"
        private val MALAYALAM: Locale = Locale.forLanguageTag("ml-IN")

        private fun Voice.toInfo() = VoiceInfo(
            name = name,
            language = locale.language,
            quality = quality,
            networkRequired = isNetworkConnectionRequired,
            notInstalled = features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED),
        )

        /**
         * Opens the screen to download voice data, preferring Google's engine
         * (it has a Malayalam voice). Returns false if nothing can handle it.
         */
        fun openVoiceInstall(context: Context): Boolean {
            val base = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val attempts = listOf(Intent(base).setPackage(GOOGLE_TTS), base)
            for (intent in attempts) {
                try {
                    context.startActivity(intent)
                    return true
                } catch (e: ActivityNotFoundException) {
                    Log.w(TAG, "No activity for ${intent.`package` ?: "default"} TTS install", e)
                }
            }
            return false
        }
    }
}
