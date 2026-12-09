package com.hrbesmartjobs.aksharakali

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.audio.VoiceStatus
import com.hrbesmartjobs.aksharakali.game.CountingLevel
import com.hrbesmartjobs.aksharakali.game.MemoryGame
import com.hrbesmartjobs.aksharakali.game.StarStore
import com.hrbesmartjobs.aksharakali.ui.CountingLevelsScreen
import com.hrbesmartjobs.aksharakali.ui.CountingScreen
import com.hrbesmartjobs.aksharakali.ui.HomeScreen
import com.hrbesmartjobs.aksharakali.ui.KidsTheme
import com.hrbesmartjobs.aksharakali.ui.LetterScreen
import com.hrbesmartjobs.aksharakali.ui.MemoryLevelsScreen
import com.hrbesmartjobs.aksharakali.ui.MemoryScreen
import com.hrbesmartjobs.aksharakali.ui.Sky

class MainActivity : ComponentActivity() {

    private var voiceStatus by mutableStateOf(VoiceStatus.LOADING)
    private var voiceDescription by mutableStateOf("")
    private var speaker by mutableStateOf<Speaker?>(null)
    private var totalStars by mutableIntStateOf(0)
    private lateinit var starStore: StarStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        starStore = StarStore(this)
        totalStars = starStore.total()
        speaker = newSpeaker()

        setContent {
            KidsTheme {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Sky)
                        .safeDrawingPadding(),
                ) {
                    App()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Coming back from the voice-download screen: try Malayalam again.
        val current = speaker
        if (current != null && voiceStatus == VoiceStatus.MISSING_MALAYALAM) {
            current.shutdown()
            voiceStatus = VoiceStatus.LOADING
            speaker = newSpeaker()
        }
    }

    override fun onStop() {
        super.onStop()
        speaker?.stop()
    }

    override fun onDestroy() {
        speaker?.shutdown()
        speaker = null
        super.onDestroy()
    }

    private fun newSpeaker(): Speaker {
        var created: Speaker? = null
        val s = Speaker(this) { status ->
            voiceStatus = status
            voiceDescription = created?.description.orEmpty()
        }
        created = s
        voiceDescription = s.description
        return s
    }

    private fun saveStars(stars: Int) {
        totalStars = starStore.add(stars)
    }

    @Composable
    private fun App() {
        // Screen route kept as a simple string so it survives rotation.
        var route by rememberSaveable { mutableStateOf(ROUTE_HOME) }
        val sp = speaker ?: return
        val goHome = { route = ROUTE_HOME }

        if (route != ROUTE_HOME) BackHandler(onBack = goHome)

        when {
            route == ROUTE_HOME -> HomeScreen(
                totalStars = totalStars,
                voiceStatus = voiceStatus,
                voiceDescription = voiceDescription,
                onTestVoice = { sp.say("ആന. മാങ്ങ. പൂച്ച. ഒന്ന്, രണ്ട്, മൂന്ന്.") },
                onInstallVoice = {
                    if (!Speaker.openVoiceInstall(this)) {
                        Toast.makeText(this, "ശബ്ദം install ചെയ്യാൻ കഴിഞ്ഞില്ല", Toast.LENGTH_LONG).show()
                    }
                },
                onLetters = { route = ROUTE_LETTERS },
                onMemory = { route = ROUTE_MEMORY_LEVELS },
                onCounting = { route = ROUTE_COUNT_LEVELS },
            )

            route == ROUTE_LETTERS -> LetterScreen(sp, ::saveStars, goHome)

            route == ROUTE_MEMORY_LEVELS -> MemoryLevelsScreen(
                onPick = { route = "$ROUTE_MEMORY_PREFIX${it.number}" },
                onHome = goHome,
            )

            route.startsWith(ROUTE_MEMORY_PREFIX) -> {
                val number = route.removePrefix(ROUTE_MEMORY_PREFIX).toIntOrNull()
                val level = MemoryGame.LEVELS.firstOrNull { it.number == number }
                if (level == null) {
                    LaunchedEffect(route) { route = ROUTE_HOME }
                } else {
                    MemoryScreen(
                        level = level,
                        speaker = sp,
                        onSaveStars = ::saveStars,
                        onNextLevel = { route = "$ROUTE_MEMORY_PREFIX${it.number}" },
                        onHome = goHome,
                    )
                }
            }

            route == ROUTE_COUNT_LEVELS -> CountingLevelsScreen(
                onPick = { route = "$ROUTE_COUNT_PREFIX${it.name}" },
                onHome = goHome,
            )

            route.startsWith(ROUTE_COUNT_PREFIX) -> {
                val name = route.removePrefix(ROUTE_COUNT_PREFIX)
                val level = CountingLevel.entries.firstOrNull { it.name == name }
                if (level == null) {
                    LaunchedEffect(route) { route = ROUTE_HOME }
                } else {
                    CountingScreen(level, sp, ::saveStars, goHome)
                }
            }

            else -> LaunchedEffect(route) { route = ROUTE_HOME }
        }
    }

    private companion object {
        const val ROUTE_HOME = "home"
        const val ROUTE_LETTERS = "letters"
        const val ROUTE_MEMORY_LEVELS = "memory"
        const val ROUTE_MEMORY_PREFIX = "memory:"
        const val ROUTE_COUNT_LEVELS = "count"
        const val ROUTE_COUNT_PREFIX = "count:"
    }
}
