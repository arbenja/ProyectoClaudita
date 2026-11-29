package com.proyectoclaudita.entreno.ui.home

import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import com.proyectoclaudita.entreno.R
import com.proyectoclaudita.entreno.ui.theme.Lavender
import com.proyectoclaudita.entreno.ui.theme.Night

/**
 * Círculo lavanda con el título de la rutina curvado arriba y la ilustración al centro (boceto de Inicio).
 */
@Composable
fun HeroCircle(title: String, art: MuscleArt, modifier: Modifier = Modifier) {
    val breathing = rememberInfiniteTransition(label = "breathing")
    val scale by breathing.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale",
    )

    Box(modifier.fillMaxWidth().aspectRatio(1f).scale(scale), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().background(Lavender, CircleShape))
        CurvedTitle(title.uppercase(), Night, Modifier.fillMaxSize())
        MuscleIllustration(art, Night, Modifier.fillMaxSize(0.46f))
    }
}

@Composable
private fun CurvedTitle(text: String, color: Color, modifier: Modifier) {
    val context = LocalContext.current
    val typeface = remember { ResourcesCompat.getFont(context, R.font.poppins_semibold) }
    Canvas(modifier) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color.toArgb()
            this.typeface = typeface
            letterSpacing = 0.06f
            textSize = size.minDimension * 0.085f
        }
        // Arco interior que ocupa la mitad superior del círculo.
        val inset = size.minDimension * 0.14f
        val oval = RectF(inset, inset, size.width - inset, size.height - inset)
        val radius = oval.width() / 2f
        val sweep = 200f
        val arcLength = (Math.PI * radius * sweep / 180f).toFloat()
        // Achica el texto si no cabe.
        while (paint.measureText(text) > arcLength * 0.92f && paint.textSize > 10f) paint.textSize *= 0.94f
        val path = android.graphics.Path().apply { addArc(oval, 270f - sweep / 2f, sweep) }
        val hOffset = (arcLength - paint.measureText(text)) / 2f
        drawIntoCanvas { it.nativeCanvas.drawTextOnPath(text, path, hOffset, 0f, paint) }
    }
}
