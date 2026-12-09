package com.hrbesmartjobs.aksharakali

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.audio.VoiceStatus
import com.hrbesmartjobs.aksharakali.game.CountingLevel
import com.hrbesmartjobs.aksharakali.game.MemoryGame
import com.hrbesmartjobs.aksharakali.game.StarStore
import com.hrbesmartjobs.aksharakali.story.CropCircle
import com.hrbesmartjobs.aksharakali.story.ParentPhotos
import com.hrbesmartjobs.aksharakali.story.Role
import com.hrbesmartjobs.aksharakali.story.StoryLibrary
import com.hrbesmartjobs.aksharakali.ui.CountingLevelsScreen
import com.hrbesmartjobs.aksharakali.ui.CountingScreen
import com.hrbesmartjobs.aksharakali.ui.HomeScreen
import com.hrbesmartjobs.aksharakali.ui.KidsTheme
import com.hrbesmartjobs.aksharakali.ui.LetterScreen
import com.hrbesmartjobs.aksharakali.ui.MemoryLevelsScreen
import com.hrbesmartjobs.aksharakali.ui.MemoryScreen
import com.hrbesmartjobs.aksharakali.ui.QuizKind
import com.hrbesmartjobs.aksharakali.ui.QuizScreen
import com.hrbesmartjobs.aksharakali.ui.Sky
import com.hrbesmartjobs.aksharakali.ui.story.FaceAdjustScreen
import com.hrbesmartjobs.aksharakali.ui.story.ParentFaces
import com.hrbesmartjobs.aksharakali.ui.story.ParentGateScreen
import com.hrbesmartjobs.aksharakali.ui.story.ParentSetupScreen
import com.hrbesmartjobs.aksharakali.ui.story.StoryListScreen
import com.hrbesmartjobs.aksharakali.ui.story.StoryPlayerScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A photo the parent just picked, waiting for face adjustment. */
private class FaceEdit(val role: Role, val photo: Bitmap, val initial: CropCircle)

class MainActivity : ComponentActivity() {

    private var voiceStatus by mutableStateOf(VoiceStatus.LOADING)
    private var voiceDescription by mutableStateOf("")
    private var speaker by mutableStateOf<Speaker?>(null)
    private var totalStars by mutableIntStateOf(0)
    private lateinit var starStore: StarStore
    private var faces by mutableStateOf(ParentFaces())
    private var editing by mutableStateOf<FaceEdit?>(null)
    private var photoBusy by mutableStateOf(false)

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

    private suspend fun loadFaces(): ParentFaces = withContext(Dispatchers.IO) {
        ParentFaces(
            father = ParentPhotos.loadFace(this@MainActivity, Role.FATHER)?.asImageBitmap(),
            mother = ParentPhotos.loadFace(this@MainActivity, Role.MOTHER)?.asImageBitmap(),
        )
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()

    @Composable
    private fun App() {
        // Screen route kept as a simple string so it survives rotation.
        var route by rememberSaveable { mutableStateOf(ROUTE_HOME) }
        var pickingRole by rememberSaveable { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        val sp = speaker ?: return
        val goHome = { route = ROUTE_HOME }

        LaunchedEffect(Unit) { faces = loadFaces() }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            val role = pickingRole?.let { name -> Role.entries.firstOrNull { it.name == name } }
            pickingRole = null
            if (uri == null || role == null) return@rememberLauncherForActivityResult
            photoBusy = true
            scope.launch {
                val edit = withContext(Dispatchers.Default) {
                    ParentPhotos.decodeForEditing(this@MainActivity, uri)?.let { bmp ->
                        FaceEdit(role, bmp, ParentPhotos.detectFace(bmp))
                    }
                }
                photoBusy = false
                if (edit == null) {
                    toast("ഫോട്ടോ തുറക്കാൻ കഴിഞ്ഞില്ല")
                } else {
                    editing = edit
                    route = ROUTE_FACE
                }
            }
        }

        if (route != ROUTE_HOME) {
            BackHandler {
                route = when {
                    route == ROUTE_FACE -> { editing = null; ROUTE_PARENTS }
                    route == ROUTE_GATE || route == ROUTE_PARENTS || route.startsWith(ROUTE_STORY_PREFIX) -> ROUTE_STORIES
                    else -> ROUTE_HOME
                }
            }
        }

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
                onStories = { route = ROUTE_STORIES },
                onQuiz = { route = "$ROUTE_QUIZ_PREFIX${it.name}" },
            )

            route.startsWith(ROUTE_QUIZ_PREFIX) -> {
                val kind = QuizKind.entries.firstOrNull { it.name == route.removePrefix(ROUTE_QUIZ_PREFIX) }
                if (kind == null) {
                    LaunchedEffect(route) { route = ROUTE_HOME }
                } else {
                    QuizScreen(kind, sp, ::saveStars, goHome)
                }
            }

            route == ROUTE_STORIES -> StoryListScreen(
                faces = faces,
                onOpen = { route = "$ROUTE_STORY_PREFIX${it.id}" },
                onParents = { route = ROUTE_GATE },
                onHome = goHome,
            )

            route.startsWith(ROUTE_STORY_PREFIX) -> {
                val story = StoryLibrary.byId(route.removePrefix(ROUTE_STORY_PREFIX))
                if (story == null) {
                    LaunchedEffect(route) { route = ROUTE_STORIES }
                } else {
                    StoryPlayerScreen(
                        story = story,
                        faces = faces,
                        speaker = sp,
                        onFinished = { saveStars(1) },
                        onBack = { route = ROUTE_STORIES },
                    )
                }
            }

            route == ROUTE_GATE -> ParentGateScreen(
                onPass = { route = ROUTE_PARENTS },
                onCancel = { route = ROUTE_STORIES },
            )

            route == ROUTE_PARENTS -> ParentSetupScreen(
                faces = faces,
                busy = photoBusy,
                onPick = { role ->
                    pickingRole = role.name
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onDelete = { role ->
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { ParentPhotos.delete(this@MainActivity, role) }
                        if (!ok) toast("ഫോട്ടോ നീക്കം ചെയ്യാൻ കഴിഞ്ഞില്ല")
                        faces = loadFaces()
                    }
                },
                onBack = { route = ROUTE_STORIES },
            )

            route == ROUTE_FACE -> {
                val edit = editing
                if (edit == null) {
                    LaunchedEffect(route) { route = ROUTE_PARENTS }
                } else {
                    val image = remember(edit) { edit.photo.asImageBitmap() }
                    FaceAdjustScreen(
                        role = edit.role,
                        photo = image,
                        initial = edit.initial,
                        onAuto = { ParentPhotos.detectFace(edit.photo) },
                        onSave = { crop ->
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    ParentPhotos.saveFace(this@MainActivity, edit.role, edit.photo, crop)
                                }
                                if (!ok) toast("ഫോട്ടോ സേവ് ചെയ്യാൻ കഴിഞ്ഞില്ല")
                                faces = loadFaces()
                                editing = null
                                route = ROUTE_PARENTS
                            }
                        },
                        onCancel = {
                            editing = null
                            route = ROUTE_PARENTS
                        },
                    )
                }
            }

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
        const val ROUTE_STORIES = "stories"
        const val ROUTE_QUIZ_PREFIX = "quiz:"
        const val ROUTE_STORY_PREFIX = "story:"
        const val ROUTE_GATE = "parent_gate"
        const val ROUTE_PARENTS = "parents"
        const val ROUTE_FACE = "face"
    }
}
