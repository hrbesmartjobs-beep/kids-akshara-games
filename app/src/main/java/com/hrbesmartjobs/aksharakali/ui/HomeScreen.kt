package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrbesmartjobs.aksharakali.audio.VoiceStatus

@Composable
fun HomeScreen(
    totalStars: Int,
    voiceStatus: VoiceStatus,
    voiceDescription: String,
    onInstallVoice: () -> Unit,
    onTestVoice: () -> Unit,
    onLetters: () -> Unit,
    onMemory: () -> Unit,
    onCounting: () -> Unit,
    onStories: () -> Unit,
    onQuiz: (QuizKind) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🐘", fontSize = 72.sp)
        Text("അക്ഷരക്കളി", fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Text("⭐ $totalStars", fontSize = 26.sp)
        Spacer(Modifier.height(16.dp))

        if (voiceStatus == VoiceStatus.MISSING_MALAYALAM || voiceStatus == VoiceStatus.NO_ENGINE) {
            VoiceBanner(voiceStatus, onInstallVoice)
            Spacer(Modifier.height(16.dp))
        }

        BigButton("📖 കഥക്കളി\n(അച്ഛനും അമ്മയും കഥയിൽ!)", Berry, onStories)
        Spacer(Modifier.height(16.dp))
        BigButton("🔤 അക്ഷരക്കളി\n(3–6 വയസ്സ്)", Ocean, onLetters)
        Spacer(Modifier.height(16.dp))
        BigButton("🃏 ഓർമ്മക്കളി\n(4–8 വയസ്സ്)", Grape, onMemory)
        Spacer(Modifier.height(16.dp))
        BigButton("🔢 എണ്ണക്കളി\n(5–8 വയസ്സ്)", Leaf, onCounting)
        val quizColors = listOf(Color(0xFFFB8C00), Color(0xFF00897B), Color(0xFF5E35B1))
        QuizKind.entries.forEachIndexed { i, kind ->
            Spacer(Modifier.height(16.dp))
            BigButton("${kind.emoji} ${kind.title}", quizColors[i % quizColors.size], { onQuiz(kind) })
        }

        Spacer(Modifier.height(24.dp))
        if (voiceStatus == VoiceStatus.READY) {
            TextButton(onClick = onTestVoice) {
                Text("🔊 ശബ്ദം പരിശോധിക്കാം", fontSize = 18.sp)
            }
        }
        // Small technical line so a parent can report which voice the phone uses.
        Text(
            text = "ശബ്ദം: ${voiceStatusLabel(voiceStatus)}" +
                if (voiceDescription.isNotBlank()) "\n$voiceDescription" else "",
            fontSize = 12.sp,
            color = Ink.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
        )
    }
}

private fun voiceStatusLabel(status: VoiceStatus): String = when (status) {
    VoiceStatus.LOADING -> "തയ്യാറാകുന്നു…"
    VoiceStatus.READY -> "മലയാളം ✅"
    VoiceStatus.MISSING_MALAYALAM -> "മലയാളം voice ഇല്ല"
    VoiceStatus.NO_ENGINE -> "ലഭ്യമല്ല"
}

@Composable
private fun VoiceBanner(status: VoiceStatus, onInstallVoice: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF8E1), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (status == VoiceStatus.NO_ENGINE) {
                "🔇 ഈ ഫോണിൽ ശബ്ദം ലഭ്യമല്ല. ശബ്ദമില്ലാതെ കളിക്കാം."
            } else {
                "🔇 മലയാളം ശബ്ദം install ചെയ്താൽ അക്ഷരങ്ങൾ കേൾക്കാം."
            },
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onInstallVoice,
            colors = ButtonDefaults.buttonColors(containerColor = Sun),
        ) {
            Text("🔊 ശബ്ദം install ചെയ്യൂ", color = Ink, fontSize = 18.sp)
        }
    }
}
