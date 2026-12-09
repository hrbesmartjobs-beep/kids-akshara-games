package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.game.ChoiceGame
import com.hrbesmartjobs.aksharakali.game.ChoiceOption
import com.hrbesmartjobs.aksharakali.game.ShapeKind
import com.hrbesmartjobs.aksharakali.game.Visual
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/** The three "tap the right one" games. */
enum class QuizKind(val title: String, val emoji: String) {
    COLORS("നിറക്കളി", "🎨"),
    SHAPES("രൂപക്കളി", "🔺"),
    ODD_ONE_OUT("ചേരാത്തത് ഏത്?", "🧐"),
}

fun newQuizGame(kind: QuizKind): ChoiceGame = when (kind) {
    QuizKind.COLORS -> ChoiceGame(generator = com.hrbesmartjobs.aksharakali.game.Quizzes::colorQuestion)
    QuizKind.SHAPES -> ChoiceGame(generator = com.hrbesmartjobs.aksharakali.game.Quizzes::shapeQuestion)
    QuizKind.ODD_ONE_OUT -> ChoiceGame(totalRounds = 8, generator = com.hrbesmartjobs.aksharakali.game.Quizzes::oddOneOutQuestion)
}

@Composable
fun QuizScreen(kind: QuizKind, speaker: Speaker, onSaveStars: (Int) -> Unit, onHome: () -> Unit) {
    var game by remember(kind) { mutableStateOf(newQuizGame(kind)) }
    var tick by remember { mutableIntStateOf(0) }
    var wrongId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val finished = remember(game, tick) { game.isFinished }
    if (finished) {
        LaunchedEffect(game) {
            onSaveStars(game.stars)
            speaker.say("മിടുക്ക്! കളി കഴിഞ്ഞു")
        }
        ResultView(
            stars = game.stars,
            maxStars = game.totalRounds,
            onPlayAgain = { game = newQuizGame(kind); wrongId = null; tick++ },
            onHome = onHome,
        )
        return
    }

    val q = remember(game, tick) { game.current }
    val solved = remember(game, tick) { game.roundSolved }
    val roundNo = remember(game, tick) { game.roundIndex + 1 }

    LaunchedEffect(q) { speaker.say(q.prompt) }

    Column(Modifier.fillMaxSize()) {
        GameTopBar(
            title = "${kind.title}  $roundNo/${game.totalRounds}",
            onBack = onHome,
            trailing = "⭐ ${game.stars}",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = q.prompt,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable { speaker.say(q.prompt) },
            )
            q.options.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { option ->
                        OptionCard(
                            option = option,
                            highlight = when {
                                solved && option.id == q.answerId -> SoftGreen
                                option.id == wrongId -> SoftRed
                                else -> Color.White
                            },
                            showLabel = solved || kind == QuizKind.ODD_ONE_OUT,
                            modifier = Modifier.weight(1f),
                        ) {
                            if (game.roundSolved) return@OptionCard
                            if (game.answer(option.id)) {
                                wrongId = null
                                speaker.say(q.explanation)
                                tick++
                                val playing = game
                                scope.launch {
                                    delay(2200)
                                    if (playing === game && playing.roundSolved && !playing.isFinished) {
                                        playing.next()
                                        tick++
                                    }
                                }
                            } else {
                                wrongId = option.id
                                speaker.say("വീണ്ടും നോക്കൂ")
                            }
                        }
                    }
                }
            }
            if (solved) {
                Text(q.explanation, fontSize = 22.sp, textAlign = TextAlign.Center, color = Leaf)
            }
        }
    }
}

@Composable
private fun OptionCard(
    option: ChoiceOption,
    highlight: Color,
    showLabel: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .background(highlight, RoundedCornerShape(24.dp))
            .border(3.dp, Ocean.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            when (val v = option.visual) {
                is Visual.Emoji -> Text(v.emoji, fontSize = 64.sp)
                is Visual.Swatch -> Canvas(Modifier.fillMaxSize(0.8f)) {
                    drawCircle(Color(v.argb))
                    drawCircle(Color.Black.copy(alpha = 0.15f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
                }
                is Visual.Figure -> Canvas(Modifier.fillMaxSize(0.8f)) { drawShape(v.shape, Color(v.argb)) }
            }
        }
        Text(
            text = if (showLabel) option.label else " ",
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
        )
    }
}

private fun DrawScope.drawShape(shape: ShapeKind, color: Color) {
    val s = size.minDimension
    val c = center
    when (shape) {
        ShapeKind.CIRCLE -> drawCircle(color, radius = s * 0.45f)
        ShapeKind.SQUARE -> drawRect(color, topLeft = Offset(c.x - s * 0.4f, c.y - s * 0.4f), size = Size(s * 0.8f, s * 0.8f))
        ShapeKind.TRIANGLE -> drawPath(
            Path().apply {
                moveTo(c.x, c.y - s * 0.45f)
                lineTo(c.x + s * 0.47f, c.y + s * 0.38f)
                lineTo(c.x - s * 0.47f, c.y + s * 0.38f)
                close()
            },
            color,
        )
        ShapeKind.STAR -> drawPath(
            Path().apply {
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) s * 0.48f else s * 0.2f
                    val a = Math.toRadians(-90.0 + i * 36.0)
                    val x = c.x + r * cos(a).toFloat()
                    val y = c.y + r * sin(a).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            },
            color,
        )
        ShapeKind.HEART -> drawPath(
            Path().apply {
                moveTo(c.x, c.y + s * 0.4f)
                cubicTo(c.x - s * 0.6f, c.y - s * 0.05f, c.x - s * 0.25f, c.y - s * 0.55f, c.x, c.y - s * 0.2f)
                cubicTo(c.x + s * 0.25f, c.y - s * 0.55f, c.x + s * 0.6f, c.y - s * 0.05f, c.x, c.y + s * 0.4f)
                close()
            },
            color,
        )
    }
}
