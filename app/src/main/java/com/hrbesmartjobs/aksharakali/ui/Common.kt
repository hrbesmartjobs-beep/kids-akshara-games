package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun GameTopBar(title: String, onBack: () -> Unit, trailing: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onBack) {
            Text("⬅", fontSize = 28.sp)
        }
        Text(
            text = title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(trailing, fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
        }
    }
}

@Composable
fun BigButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp),
    ) {
        Text(text, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

fun starText(earned: Int, max: Int): String =
    "⭐".repeat(earned.coerceIn(0, max)) + "☆".repeat((max - earned).coerceIn(0, max))

@Composable
fun ResultView(
    stars: Int,
    maxStars: Int,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
    nextLabel: String? = null,
    onNext: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎉", fontSize = 96.sp)
        Text("മിടുക്ക്!", fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(starText(stars, maxStars), fontSize = 32.sp, textAlign = TextAlign.Center)
        Text("$stars / $maxStars", fontSize = 22.sp)
        Spacer(Modifier.height(32.dp))
        if (nextLabel != null && onNext != null) {
            BigButton(nextLabel, Leaf, onNext)
            Spacer(Modifier.height(12.dp))
        }
        BigButton("🔁 വീണ്ടും കളിക്കാം", Ocean, onPlayAgain)
        Spacer(Modifier.height(12.dp))
        BigButton("🏠 തുടക്കത്തിലേക്ക്", Grape, onHome)
    }
}
