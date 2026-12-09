package com.hrbesmartjobs.aksharakali.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.hrbesmartjobs.aksharakali.R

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

/**
 * Manjari (SIL Open Font License) is bundled so Malayalam conjuncts and chillu letters
 * (എൻ്റെ / എന്റെ, ക്ഷ, ൽ ...) render correctly on every phone, including ones whose
 * system font shapes Malayalam badly.
 */
val Manjari = FontFamily(
    Font(R.font.manjari_regular, FontWeight.Normal),
    Font(R.font.manjari_bold, FontWeight.Bold),
)

private fun TextStyle.manjari() = copy(fontFamily = Manjari)

private val KidsTypography: Typography = Typography().run {
    copy(
        displayLarge = displayLarge.manjari(),
        displayMedium = displayMedium.manjari(),
        displaySmall = displaySmall.manjari(),
        headlineLarge = headlineLarge.manjari(),
        headlineMedium = headlineMedium.manjari(),
        headlineSmall = headlineSmall.manjari(),
        titleLarge = titleLarge.manjari(),
        titleMedium = titleMedium.manjari(),
        titleSmall = titleSmall.manjari(),
        bodyLarge = bodyLarge.manjari(),
        bodyMedium = bodyMedium.manjari(),
        bodySmall = bodySmall.manjari(),
        labelLarge = labelLarge.manjari(),
        labelMedium = labelMedium.manjari(),
        labelSmall = labelSmall.manjari(),
    )
}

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
    MaterialTheme(colorScheme = KidsColors, typography = KidsTypography, content = content)
}
