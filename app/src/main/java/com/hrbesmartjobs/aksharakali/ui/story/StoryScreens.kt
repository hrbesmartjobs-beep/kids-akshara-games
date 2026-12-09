package com.hrbesmartjobs.aksharakali.ui.story

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.game.ParentGate
import com.hrbesmartjobs.aksharakali.story.CropCircle
import com.hrbesmartjobs.aksharakali.story.FaceCrop
import com.hrbesmartjobs.aksharakali.story.Role
import com.hrbesmartjobs.aksharakali.story.Scene
import com.hrbesmartjobs.aksharakali.story.Story
import com.hrbesmartjobs.aksharakali.story.StoryLibrary
import com.hrbesmartjobs.aksharakali.story.StoryPage
import com.hrbesmartjobs.aksharakali.story.StoryPlayback
import com.hrbesmartjobs.aksharakali.ui.BigButton
import com.hrbesmartjobs.aksharakali.ui.Berry
import com.hrbesmartjobs.aksharakali.ui.GameTopBar
import com.hrbesmartjobs.aksharakali.ui.Grape
import com.hrbesmartjobs.aksharakali.ui.Ink
import com.hrbesmartjobs.aksharakali.ui.Leaf
import com.hrbesmartjobs.aksharakali.ui.Ocean
import com.hrbesmartjobs.aksharakali.ui.Sun
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/** Saved parent faces (null = not set). */
data class ParentFaces(val father: ImageBitmap? = null, val mother: ImageBitmap? = null) {
    fun forRole(role: Role): ImageBitmap? = if (role == Role.FATHER) father else mother
    val anySet: Boolean get() = father != null || mother != null
}

// ---------------------------------------------------------------- story list

@Composable
fun StoryListScreen(
    faces: ParentFaces,
    onOpen: (Story) -> Unit,
    onParents: () -> Unit,
    onHome: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "കഥക്കളി", onBack = onHome)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Button(
                onClick = onParents,
                colors = ButtonDefaults.buttonColors(containerColor = Sun),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (faces.anySet) "👨‍👩 അച്ഛന്റെയും അമ്മയുടെയും ഫോട്ടോ മാറ്റാം"
                    else "👨‍👩 അച്ഛന്റെയും അമ്മയുടെയും ഫോട്ടോ ചേർക്കൂ",
                    color = Ink,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                )
            }
            StoryLibrary.stories.forEach { story ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .clickable { onOpen(story) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimalCharacter(story.father, faces.father, Modifier.size(72.dp))
                    AnimalCharacter(story.mother, faces.mother, Modifier.size(72.dp))
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(story.title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${story.father.malayalam} = അച്ഛൻ  •  ${story.mother.malayalam} = അമ്മ",
                            fontSize = 14.sp,
                            color = Ink.copy(alpha = 0.7f),
                        )
                    }
                    Text("▶", fontSize = 28.sp, color = Ocean)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- player

@Composable
fun StoryPlayerScreen(
    story: Story,
    faces: ParentFaces,
    speaker: Speaker,
    onFinished: () -> Unit,
    onBack: () -> Unit,
) {
    val playback = remember(story.id) { StoryPlayback(story) }
    var tick by remember { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(true) }
    var reported by remember(story.id) { mutableStateOf(false) }

    val index = remember(playback, tick) { playback.index }
    val finished = remember(playback, tick) { playback.finished }

    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    if (finished) {
        LaunchedEffect(Unit) {
            if (!reported) {
                reported = true
                onFinished()
            }
            speaker.say("കഥ കഴിഞ്ഞു!")
        }
        StoryEnd(
            story = story,
            faces = faces,
            onReplay = { playback.restart(); tick++ },
            onBack = onBack,
        )
        return
    }

    val page = story.pages[index]
    LaunchedEffect(index, autoPlay) {
        if (!autoPlay) {
            speaker.say(page.text)
            return@LaunchedEffect
        }
        val done = CompletableDeferred<Unit>()
        val spoke = speaker.say(page.text) { done.complete(Unit) }
        if (spoke) {
            withTimeoutOrNull(30_000) { done.await() }
        } else {
            delay(StoryPlayback.silentReadMillis(page.text))
        }
        delay(900)
        playback.next()
        tick++
    }

    Column(Modifier.fillMaxSize()) {
        GameTopBar(
            title = story.title,
            onBack = onBack,
            trailing = "${index + 1}/${playback.pageCount}",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StoryStage(story, page, faces)
            Text(
                text = page.text,
                fontSize = 22.sp,
                lineHeight = 34.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(16.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundControl("⏮", enabled = index > 0) { autoPlay = false; playback.previous(); tick++ }
                RoundControl(if (autoPlay) "⏸" else "▶") { autoPlay = !autoPlay }
                RoundControl("🔊") { speaker.say(page.text) }
                RoundControl("⏭") { autoPlay = false; playback.next(); tick++ }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RoundControl(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(if (enabled) Color.White else Color.White.copy(alpha = 0.4f))
            .border(3.dp, Ocean.copy(alpha = 0.4f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 28.sp)
    }
}

@Composable
private fun StoryEnd(story: Story, faces: ParentFaces, onReplay: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row {
            AnimalCharacter(story.father, faces.father, Modifier.size(140.dp))
            AnimalCharacter(story.mother, faces.mother, Modifier.size(140.dp))
        }
        Text("കഥ കഴിഞ്ഞു! 🎉", fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("⭐ +1", fontSize = 24.sp)
        Spacer(Modifier.height(24.dp))
        BigButton("🔁 വീണ്ടും കേൾക്കാം", Ocean, onReplay)
        Spacer(Modifier.height(12.dp))
        BigButton("📚 മറ്റൊരു കഥ", Grape, onBack)
    }
}

/** The picture area: scene background, props and the two characters. */
@Composable
private fun StoryStage(story: Story, page: StoryPage, faces: ParentFaces) {
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "bobValue",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(24.dp)),
    ) {
        SceneBackground(page.scene)
        if (page.props.isNotEmpty()) {
            Text(
                page.props.joinToString(" "),
                fontSize = 40.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
            )
        }
        CharacterSlot(
            visible = page.showFather,
            alignment = Alignment.BottomStart,
            bobPx = (bob * 10).roundToInt(),
        ) {
            AnimalCharacter(story.father, faces.father, Modifier.fillMaxSize())
            page.fatherPose.effect?.let { Text(it, fontSize = 32.sp, modifier = Modifier.align(Alignment.TopEnd)) }
        }
        CharacterSlot(
            visible = page.showMother,
            alignment = Alignment.BottomEnd,
            bobPx = ((1f - bob) * 10).roundToInt(),
        ) {
            AnimalCharacter(story.mother, faces.mother, Modifier.fillMaxSize())
            page.motherPose.effect?.let { Text(it, fontSize = 32.sp, modifier = Modifier.align(Alignment.TopStart)) }
        }
    }
}

@Composable
private fun BoxScope.CharacterSlot(
    visible: Boolean,
    alignment: Alignment,
    bobPx: Int,
    content: @Composable BoxScope.() -> Unit,
) {
    if (!visible) return
    Box(
        modifier = Modifier
            .align(alignment)
            .fillMaxWidth(0.48f)
            .aspectRatio(1f)
            .padding(8.dp)
            .offset { IntOffset(0, -bobPx) },
        content = content,
    )
}

@Composable
private fun SceneBackground(scene: Scene) {
    val (sky, ground) = when (scene) {
        Scene.NIGHT -> Color(0xFF1A237E) to Color(0xFF33691E)
        Scene.RIVER -> Color(0xFFB3E5FC) to Color(0xFF4FC3F7)
        Scene.HOME -> Color(0xFFFFF3E0) to Color(0xFFBCAAA4)
        Scene.FOREST -> Color(0xFFC8E6C9) to Color(0xFF388E3C)
        else -> Color(0xFFB3E5FC) to Color(0xFF7CB342)
    }
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(sky, sky.copy(alpha = 0.7f))))
        drawRect(ground, topLeft = Offset(0f, size.height * 0.68f))
        when (scene) {
            Scene.NIGHT -> {
                drawCircle(Color(0xFFFFF59D), radius = size.minDimension * 0.07f, center = Offset(size.width * 0.85f, size.height * 0.15f))
                for (i in 0 until 8) {
                    drawCircle(Color.White, radius = 3f, center = Offset(size.width * (0.08f + i * 0.1f), size.height * (0.08f + (i % 3) * 0.08f)))
                }
            }
            Scene.HOME -> {
                drawRect(Color(0xFFFFCC80), topLeft = Offset(size.width * 0.05f, size.height * 0.08f), size = androidx.compose.ui.geometry.Size(size.width * 0.9f, size.height * 0.6f))
                drawRect(Color(0xFF90CAF9), topLeft = Offset(size.width * 0.4f, size.height * 0.15f), size = androidx.compose.ui.geometry.Size(size.width * 0.2f, size.height * 0.18f))
            }
            Scene.FOREST, Scene.TREE -> {
                val xs = if (scene == Scene.TREE) listOf(0.5f) else listOf(0.15f, 0.5f, 0.85f)
                for (x in xs) {
                    drawRect(Color(0xFF6D4C41), topLeft = Offset(size.width * x - 12f, size.height * 0.35f), size = androidx.compose.ui.geometry.Size(24f, size.height * 0.35f))
                    drawCircle(Color(0xFF2E7D32), radius = size.minDimension * 0.16f, center = Offset(size.width * x, size.height * 0.32f))
                }
            }
            Scene.RACE -> {
                for (i in 0 until 10) {
                    drawLine(Color.White, Offset(size.width * i / 10f, size.height * 0.84f), Offset(size.width * (i + 0.5f) / 10f, size.height * 0.84f), strokeWidth = 6f)
                }
            }
            Scene.RIVER -> {
                drawRect(Color(0xFF8BC34A), topLeft = Offset(0f, size.height * 0.6f), size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.08f))
            }
            Scene.MEADOW -> {
                drawCircle(Color(0xFFFFEB3B), radius = size.minDimension * 0.08f, center = Offset(size.width * 0.12f, size.height * 0.15f))
            }
        }
    }
}

// ---------------------------------------------------------------- parents setup

@Composable
fun ParentSetupScreen(
    faces: ParentFaces,
    busy: Boolean,
    onPick: (Role) -> Unit,
    onDelete: (Role) -> Unit,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "അച്ഛനും അമ്മയും", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "🔒 ഫോട്ടോകൾ ഈ phone-ൽ മാത്രം സൂക്ഷിക്കും. എവിടേക്കും അയക്കില്ല.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Role.entries.forEach { role ->
                val face = faces.forRole(role)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(role.malayalam, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFECEFF1)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (face != null) {
                            Canvas(Modifier.fillMaxSize()) {
                                drawImage(face, dstSize = IntSize(size.width.toInt(), size.height.toInt()))
                            }
                        } else {
                            Text(if (role == Role.FATHER) "👨" else "👩", fontSize = 72.sp)
                        }
                    }
                    BigButton(
                        text = if (face == null) "📷 ഫോട്ടോ തിരഞ്ഞെടുക്കൂ" else "📷 ഫോട്ടോ മാറ്റൂ",
                        color = if (busy) Color.Gray else Ocean,
                        onClick = { if (!busy) onPick(role) },
                    )
                    if (face != null) {
                        TextButton(onClick = { onDelete(role) }) {
                            Text("🗑 ഫോട്ടോ നീക്കം ചെയ്യൂ", color = Berry, fontSize = 18.sp)
                        }
                    }
                }
            }
            if (busy) Text("⏳ മുഖം കണ്ടുപിടിക്കുന്നു…", fontSize = 18.sp)
        }
    }
}

/**
 * Shows the automatically found face circle; the parent can drag / pinch the photo
 * (or use the buttons) to fix it, then save.
 */
@Composable
fun FaceAdjustScreen(
    role: Role,
    photo: ImageBitmap,
    initial: CropCircle,
    onAuto: () -> CropCircle,
    onSave: (CropCircle) -> Unit,
    onCancel: () -> Unit,
) {
    val w = photo.width
    val h = photo.height
    var crop by remember(photo) { mutableStateOf(FaceCrop.clamp(initial, w, h)) }
    var viewportPx by remember { mutableFloatStateOf(1f) }

    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "${role.malayalam}: മുഖം ശരിയാക്കൂ", onBack = onCancel)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "മുഖം വട്ടത്തിനുള്ളിൽ വരുന്ന പോലെ വിരൽ കൊണ്ട് നീക്കുക, രണ്ടു വിരൽ കൊണ്ട് zoom ചെയ്യുക.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .widthIn(max = 420.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .onSizeChanged { viewportPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(photo) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            var c = FaceCrop.pan(crop, pan.x, pan.y, viewportPx, w, h)
                            c = FaceCrop.zoom(c, zoom, w, h)
                            crop = c
                        }
                    },
            ) {
                val left = (crop.cx - crop.r).roundToInt().coerceIn(0, w - 1)
                val top = (crop.cy - crop.r).roundToInt().coerceIn(0, h - 1)
                val side = (crop.r * 2).roundToInt().coerceIn(1, minOf(w - left, h - top))
                drawImage(
                    image = photo,
                    srcOffset = IntOffset(left, top),
                    srcSize = IntSize(side, side),
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                )
                val shade = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(Offset.Zero, size))
                    addOval(Rect(center, size.minDimension / 2f))
                }
                drawPath(shade, Color.Black.copy(alpha = 0.55f))
                drawCircle(Color.White, radius = size.minDimension / 2f - 3f, style = Stroke(width = 6f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallAction("➖") { crop = FaceCrop.zoom(crop, 0.9f, w, h) }
                SmallAction("➕") { crop = FaceCrop.zoom(crop, 1.1f, w, h) }
                SmallAction("🤖 Auto") { crop = onAuto() }
            }
            BigButton("✅ ശരി, സേവ് ചെയ്യൂ", Leaf, onClick = { onSave(crop) })
            BigButton("✖ വേണ്ട", Grape, onCancel)
        }
    }
}

@Composable
private fun SmallAction(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
    ) {
        Text(label, color = Ink, fontSize = 20.sp)
    }
}

// ---------------------------------------------------------------- parent gate

/** A small sum children of 3–6 can't usually solve, so only grown-ups open the photo settings. */
@Composable
fun ParentGateScreen(onPass: () -> Unit, onCancel: () -> Unit) {
    var gate by remember { mutableStateOf(ParentGate.create()) }
    var wrong by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "മുതിർന്നവർക്ക് മാത്രം", onBack = onCancel)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("🔒", fontSize = 64.sp)
            Text("${gate.a} + ${gate.b} = ?", fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                gate.options.forEach { value ->
                    Button(
                        onClick = {
                            if (gate.check(value)) {
                                onPass()
                            } else {
                                wrong = true
                                gate = ParentGate.create()
                            }
                        },
                        modifier = Modifier.weight(1f).height(64.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(value.toString(), fontSize = 24.sp)
                    }
                }
            }
            if (wrong) Text("തെറ്റി. വീണ്ടും നോക്കൂ.", color = Berry, fontSize = 18.sp)
        }
    }
}
