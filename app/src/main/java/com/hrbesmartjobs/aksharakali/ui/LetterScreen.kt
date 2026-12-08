package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrbesmartjobs.aksharakali.audio.Speaker
import com.hrbesmartjobs.aksharakali.game.LetterGame
import com.hrbesmartjobs.aksharakali.game.LetterItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LetterScreen(speaker: Speaker, onSaveStars: (Int) -> Unit, onHome: () -> Unit) {
    var game by remember { mutableStateOf(LetterGame()) }
    // Bumped after every change to the (plain Kotlin) game object to refresh the UI.
    var tick by remember { mutableIntStateOf(0) }
    var wrongPick by remember { mutableStateOf<LetterItem?>(null) }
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
            onPlayAgain = {
                game = LetterGame()
                wrongPick = null
                tick++
            },
            onHome = onHome,
        )
        return
    }

    val round = remember(game, tick) { game.currentRound }
    val solved = remember(game, tick) { game.roundSolved }
    val roundNo = remember(game, tick) { game.roundIndex + 1 }

    LaunchedEffect(round) { speaker.say(round.target.letter) }

    Column(Modifier.fillMaxSize()) {
        GameTopBar(
            title = "അക്ഷരക്കളി  $roundNo/${game.totalRounds}",
            onBack = onHome,
            trailing = "⭐ ${game.stars}",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Box(
                modifier = Modifier
                    .background(Color.White, RoundedCornerShape(32.dp))
                    .clickable { speaker.say(round.target.letter) }
                    .padding(horizontal = 48.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(round.target.letter, fontSize = 120.sp, fontWeight = FontWeight.Bold, color = Ocean)
            }
            TextButton(onClick = { speaker.say(round.target.letter) }) {
                Text("🔊 കേൾക്കാം", fontSize = 20.sp)
            }
            Text(
                text = if (solved) "${round.target.letter} → ${round.target.word} ${round.target.emoji}"
                else "ഈ അക്ഷരം ഏത് ചിത്രത്തിലാണ്?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                round.options.forEach { item ->
                    val bg = when {
                        solved && item == round.target -> SoftGreen
                        item == wrongPick -> SoftRed
                        else -> Color.White
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(bg, RoundedCornerShape(24.dp))
                            .border(3.dp, Ocean.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                            .clickable(enabled = !solved) {
                                if (game.roundSolved) return@clickable
                                if (game.answer(item)) {
                                    wrongPick = null
                                    speaker.say("ശരി! ${item.letter}, ${item.word}")
                                    tick++
                                    val playing = game
                                    scope.launch {
                                        delay(1800)
                                        if (playing === game && playing.roundSolved) {
                                            playing.next()
                                            tick++
                                        }
                                    }
                                } else {
                                    wrongPick = item
                                    speaker.say("വീണ്ടും നോക്കൂ")
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(item.emoji, fontSize = 56.sp)
                    }
                }
            }
        }
    }
}
