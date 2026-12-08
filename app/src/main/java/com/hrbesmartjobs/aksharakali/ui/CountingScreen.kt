package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.game.Content
import com.hrbesmartjobs.aksharakali.game.CountingGame
import com.hrbesmartjobs.aksharakali.game.CountingLevel

@Composable
fun CountingLevelsScreen(onPick: (CountingLevel) -> Unit, onHome: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "എണ്ണക്കളി", onBack = onHome)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val colors = listOf(Leaf, Ocean, Grape)
            CountingLevel.entries.forEachIndexed { i, level ->
                BigButton(
                    text = "Level ${i + 1}  •  ${level.title}",
                    color = colors[i % colors.size],
                    onClick = { onPick(level) },
                )
            }
        }
    }
}

@Composable
fun CountingScreen(
    level: CountingLevel,
    speaker: Speaker,
    onSaveStars: (Int) -> Unit,
    onHome: () -> Unit,
) {
    var game by remember(level) { mutableStateOf(CountingGame(level)) }
    var tick by remember { mutableIntStateOf(0) }
    var wrongPick by remember { mutableStateOf<Int?>(null) }

    val finished = remember(game, tick) { game.isFinished }
    if (finished) {
        LaunchedEffect(game) {
            onSaveStars(game.stars)
            speaker.say("മിടുക്ക്! വഴി മുഴുവൻ നടന്നു")
        }
        ResultView(
            stars = game.stars,
            maxStars = game.totalSteps,
            onPlayAgain = {
                game = CountingGame(level)
                wrongPick = null
                tick++
            },
            onHome = onHome,
        )
        return
    }

    val q = remember(game, tick) { game.current }
    val step = remember(game, tick) { game.step }

    LaunchedEffect(q) { speaker.say(q.questionText) }

    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "എണ്ണക്കളി", onBack = onHome, trailing = "⭐ ${game.stars}")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PathView(step = step, total = game.totalSteps)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ItemGroup(q.item.emoji, q.left)
                if (q.isAddition) {
                    Text("+", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Berry)
                    ItemGroup(q.item.emoji, q.right)
                }
            }

            Text(q.questionText, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                q.options.forEach { value ->
                    BigButton(
                        text = value.toString(),
                        color = if (value == wrongPick) Berry else Ocean,
                        onClick = {
                            if (game.isFinished) return@BigButton
                            if (game.answer(value)) {
                                wrongPick = null
                                speaker.say("${Content.numberWords[value]}! ശരി")
                                tick++
                            } else {
                                wrongPick = value
                                speaker.say("വീണ്ടും എണ്ണി നോക്കൂ")
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** The walking path: 🐘 moves one step for each correct answer, 🏁 is the goal. */
@Composable
private fun PathView(step: Int, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SoftGreen, RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0..total) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = when {
                        i == step -> "🐘"
                        i == total -> "🏁"
                        i < step -> "🌸"
                        else -> "•"
                    },
                    fontSize = if (i == step) 30.sp else 20.sp,
                )
            }
        }
    }
}

/** Shows [count] copies of [emoji] in rows of 5 so small children can count easily. */
@Composable
private fun ItemGroup(emoji: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        (1..count).chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { _ -> Text(emoji, fontSize = 40.sp) }
            }
        }
    }
}
