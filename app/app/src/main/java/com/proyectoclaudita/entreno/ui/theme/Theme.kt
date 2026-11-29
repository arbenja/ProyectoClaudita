package com.proyectoclaudita.entreno.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EntrenoColors = darkColorScheme(
    primary = Lavender,
    onPrimary = Night,
    primaryContainer = PlumHigh,
    onPrimaryContainer = Lavender,
    secondary = Lavender,
    onSecondary = Night,
    secondaryContainer = Violet,
    onSecondaryContainer = Mist,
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

private val EntrenoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(24.dp),
)

/** La app es siempre oscura (RNF-02). */
@Composable
fun EntrenoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EntrenoColors, typography = EntrenoTypography, shapes = EntrenoShapes, content = content)
}
