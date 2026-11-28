package com.proyectoclaudita.entreno.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val EntrenoColors = darkColorScheme(
    primary = Lavender,
    onPrimary = Night,
    primaryContainer = PlumHigh,
    onPrimaryContainer = Lavender,
    secondary = Lavender,
    onSecondary = Night,
    background = Night,
    onBackground = Mist,
    surface = Plum,
    onSurface = Mist,
    surfaceVariant = PlumHigh,
    onSurfaceVariant = Mist.copy(alpha = 0.7f),
    surfaceContainer = Plum,
    surfaceContainerHigh = PlumHigh,
    outline = Lavender.copy(alpha = 0.4f),
    error = Color(0xFFFF8A80),
)

private val EntrenoTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 64.sp, lineHeight = 72.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
)

/** La app es siempre oscura (RNF-02). */
@Composable
fun EntrenoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EntrenoColors, typography = EntrenoTypography, content = content)
}
