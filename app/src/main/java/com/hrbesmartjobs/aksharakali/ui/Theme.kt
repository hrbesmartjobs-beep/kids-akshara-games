package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Sky = Color(0xFFE3F2FD)
val Sun = Color(0xFFFFC107)
val Leaf = Color(0xFF43A047)
val Berry = Color(0xFFE53935)
val Ocean = Color(0xFF1E88E5)
val Grape = Color(0xFF8E24AA)
val Ink = Color(0xFF263238)
val CardBack = Color(0xFF5C6BC0)
val SoftGreen = Color(0xFFC8E6C9)
val SoftRed = Color(0xFFFFCDD2)

private val KidsColors = lightColorScheme(
    primary = Ocean,
    secondary = Sun,
    tertiary = Leaf,
    background = Sky,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Ink,
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun KidsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KidsColors, content = content)
}
