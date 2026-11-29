package com.proyectoclaudita.entreno.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

enum class MuscleArt { CHEST, BACK, LEGS, REST }

fun muscleArtFor(firstMuscleGroup: String?): MuscleArt = when (firstMuscleGroup) {
    null -> MuscleArt.REST
    "Espalda", "Bíceps" -> MuscleArt.BACK
    "Tren inferior" -> MuscleArt.LEGS
    else -> MuscleArt.CHEST
}

/** Ilustración de líneas del grupo muscular, en el estilo del boceto. */
@Composable
fun MuscleIllustration(art: MuscleArt, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = Stroke(width = size.minDimension * 0.035f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (art) {
            MuscleArt.CHEST -> chest(color, stroke)
            MuscleArt.BACK -> back(color, stroke)
            MuscleArt.LEGS -> legs(color, stroke)
            MuscleArt.REST -> rest(color, stroke)
        }
    }
}

private fun DrawScope.p(x: Float, y: Float) = Offset(x * size.width, y * size.height)

/** Dibuja la mitad izquierda y su espejo. */
private fun DrawScope.mirrored(color: Color, stroke: Stroke, build: Path.(mirror: Boolean) -> Unit) {
    for (m in listOf(false, true)) {
        val path = Path().apply { build(m) }
        drawPath(path, color, style = stroke)
    }
}

private fun DrawScope.mx(x: Float, m: Boolean) = (if (m) 1f - x else x) * size.width
private fun DrawScope.my(y: Float) = y * size.height

private fun DrawScope.chest(c: Color, s: Stroke) {
    mirrored(c, s) { m ->
        // trapecio y hombro
        moveTo(mx(0.40f, m), my(0.10f)); lineTo(mx(0.41f, m), my(0.20f))
        moveTo(mx(0.40f, m), my(0.21f)); quadraticTo(mx(0.25f, m), my(0.20f), mx(0.14f, m), my(0.32f))
        quadraticTo(mx(0.08f, m), my(0.40f), mx(0.12f, m), my(0.50f))
        // pectoral
        moveTo(mx(0.20f, m), my(0.36f)); cubicTo(mx(0.28f, m), my(0.26f), mx(0.44f, m), my(0.28f), mx(0.48f, m), my(0.33f))
        moveTo(mx(0.18f, m), my(0.42f)); cubicTo(mx(0.22f, m), my(0.54f), mx(0.40f, m), my(0.56f), mx(0.48f, m), my(0.48f))
        // oblicuos
        moveTo(mx(0.22f, m), my(0.56f)); quadraticTo(mx(0.27f, m), my(0.72f), mx(0.28f, m), my(0.84f))
        moveTo(mx(0.28f, m), my(0.84f)); lineTo(mx(0.40f, m), my(0.95f))
    }
    // abdominales
    val w = 0.09f; val h = 0.085f
    for (row in 0 until 3) {
        val y = 0.57f + row * 0.11f
        drawRoundRect(c, p(0.40f, y), Size(w * size.width, h * size.height), CornerRadius(size.width * 0.03f), style = s)
        drawRoundRect(c, p(0.51f, y), Size(w * size.width, h * size.height), CornerRadius(size.width * 0.03f), style = s)
    }
}

private fun DrawScope.back(c: Color, s: Stroke) {
    mirrored(c, s) { m ->
        // trapecio
        moveTo(mx(0.42f, m), my(0.08f)); quadraticTo(mx(0.36f, m), my(0.20f), mx(0.16f, m), my(0.26f))
        // deltoides
        quadraticTo(mx(0.06f, m), my(0.32f), mx(0.10f, m), my(0.46f))
        // dorsal en V
        moveTo(mx(0.16f, m), my(0.34f)); cubicTo(mx(0.20f, m), my(0.55f), mx(0.30f, m), my(0.70f), mx(0.34f, m), my(0.88f))
        // escápula
        moveTo(mx(0.26f, m), my(0.30f)); quadraticTo(mx(0.36f, m), my(0.42f), mx(0.30f, m), my(0.52f))
        // lumbar
        moveTo(mx(0.42f, m), my(0.68f)); lineTo(mx(0.44f, m), my(0.90f))
    }
    drawLine(c, p(0.5f, 0.16f), p(0.5f, 0.92f), strokeWidth = s.width, cap = StrokeCap.Round)
}

private fun DrawScope.legs(c: Color, s: Stroke) {
    mirrored(c, s) { m ->
        // contorno del muslo y pantorrilla
        moveTo(mx(0.20f, m), my(0.06f)); cubicTo(mx(0.14f, m), my(0.28f), mx(0.22f, m), my(0.48f), mx(0.27f, m), my(0.58f))
        cubicTo(mx(0.20f, m), my(0.70f), mx(0.22f, m), my(0.84f), mx(0.28f, m), my(0.96f))
        moveTo(mx(0.46f, m), my(0.06f)); cubicTo(mx(0.48f, m), my(0.30f), mx(0.44f, m), my(0.48f), mx(0.42f, m), my(0.58f))
        cubicTo(mx(0.46f, m), my(0.72f), mx(0.42f, m), my(0.86f), mx(0.38f, m), my(0.96f))
        // cuádriceps (gota sobre la rodilla)
        moveTo(mx(0.36f, m), my(0.20f)); quadraticTo(mx(0.30f, m), my(0.40f), mx(0.36f, m), my(0.52f))
        moveTo(mx(0.38f, m), my(0.50f)); quadraticTo(mx(0.44f, m), my(0.46f), mx(0.40f, m), my(0.38f))
        // gemelo
        moveTo(mx(0.27f, m), my(0.66f)); quadraticTo(mx(0.32f, m), my(0.74f), mx(0.33f, m), my(0.82f))
    }
}

private fun DrawScope.rest(c: Color, s: Stroke) {
    // luna
    val moon = Path().apply {
        moveTo(size.width * 0.55f, size.height * 0.15f)
        cubicTo(size.width * 0.20f, size.height * 0.18f, size.width * 0.15f, size.height * 0.75f, size.width * 0.55f, size.height * 0.85f)
        cubicTo(size.width * 0.38f, size.height * 0.68f, size.width * 0.38f, size.height * 0.32f, size.width * 0.55f, size.height * 0.15f)
    }
    drawPath(moon, c, style = s)
    // Z z
    fun z(x: Float, y: Float, k: Float) {
        val zp = Path().apply {
            moveTo(size.width * x, size.height * y)
            lineTo(size.width * (x + k), size.height * y)
            lineTo(size.width * x, size.height * (y + k))
            lineTo(size.width * (x + k), size.height * (y + k))
        }
        drawPath(zp, c, style = s)
    }
    z(0.64f, 0.22f, 0.14f)
    z(0.78f, 0.44f, 0.09f)
}
