package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.game.FlipResult
import com.hrbesmartjobs.aksharakali.game.MemoryGame
import com.hrbesmartjobs.aksharakali.game.MemoryLevel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MemoryLevelsScreen(onPick: (MemoryLevel) -> Unit, onHome: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        GameTopBar(title = "ഓർമ്മക്കളി", onBack = onHome)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val colors = listOf(Leaf, Ocean, Grape, Berry)
            MemoryGame.LEVELS.forEachIndexed { i, level ->
                BigButton(
                    text = "Level ${level.number}  •  ${level.pairs * 2} കാർഡ്",
                    color = colors[i % colors.size],
                    onClick = { onPick(level) },
                )
            }
        }
    }
}

@Composable
fun MemoryScreen(
    level: MemoryLevel,
    speaker: Speaker,
    onSaveStars: (Int) -> Unit,
    onNextLevel: ((MemoryLevel) -> Unit),
    onHome: () -> Unit,
) {
    var game by remember(level) { mutableStateOf(MemoryGame(level)) }
    var tick by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val complete = remember(game, tick) { game.isComplete }
    if (complete) {
        LaunchedEffect(game) {
            onSaveStars(game.stars())
            speaker.say("മിടുക്ക്! എല്ലാം കണ്ടുപിടിച്ചു")
        }
        val next = MemoryGame.LEVELS.firstOrNull { it.number == level.number + 1 }
        ResultView(
            stars = game.stars(),
            maxStars = 3,
            onPlayAgain = {
                game = MemoryGame(level)
                tick++
            },
            onHome = onHome,
            nextLabel = next?.let { "➡ Level ${it.number}" },
            onNext = next?.let { { onNextLevel(it) } },
        )
        return
    }

    val cards = remember(game, tick) { game.cards }
    val moves = remember(game, tick) { game.moves }

    Column(Modifier.fillMaxSize()) {
        GameTopBar(
            title = "ഓർമ്മക്കളി  L${level.number}",
            onBack = onHome,
            trailing = "👆 $moves",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("ഒരേപോലുള്ള ജോഡി കണ്ടുപിടിക്കൂ!", fontSize = 20.sp)
            Spacer(Modifier.height(4.dp))
            cards.chunked(level.columns).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { card ->
                        val shown = card.faceUp || card.matched
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(
                                    when {
                                        card.matched -> SoftGreen
                                        shown -> Color.White
                                        else -> CardBack
                                    },
                                    RoundedCornerShape(20.dp),
                                )
                                .clickable(enabled = !shown) {
                                    val playing = game
                                    when (playing.flip(card.id)) {
                                        FlipResult.IGNORED -> Unit
                                        FlipResult.FIRST_CARD -> tick++
                                        FlipResult.MATCH -> {
                                            speaker.say("ശരി!")
                                            tick++
                                        }
                                        FlipResult.MISMATCH -> {
                                            tick++
                                            scope.launch {
                                                delay(900)
                                                if (playing === game) {
                                                    playing.hideMismatched()
                                                    tick++
                                                }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (shown) card.picture else "❓", fontSize = 44.sp)
                        }
                    }
                    // Keep the last row's cards the same size as the others.
                    repeat(level.columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
