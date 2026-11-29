package com.proyectoclaudita.entreno.ui.session

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proyectoclaudita.entreno.domain.SetReference
import com.proyectoclaudita.entreno.domain.formatClock
import com.proyectoclaudita.entreno.domain.formatKg
import com.proyectoclaudita.entreno.ui.components.WheelPicker
import kotlin.math.roundToInt

private const val MAX_WEIGHT_KG = 300.0
private const val MAX_REPS = 50

@Composable
fun SessionScreen(onExit: () -> Unit, viewModel: SessionViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var confirmExit by remember { mutableStateOf(false) }

    // La pantalla no se apaga durante la sesión (RNF-06).
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = s.phase != Phase.FINISHED) { confirmExit = true }

    Box(Modifier.fillMaxSize()) {
        when (s.phase) {
            Phase.LOADING -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            Phase.INTRO -> Intro(s.routineTitle, viewModel::skipIntro)
            Phase.CHOOSE_VARIANT -> ChooseVariant(s, viewModel)
            Phase.READY, Phase.IN_SET, Phase.RESTING -> SetScreen(s, viewModel, onRequestExit = { confirmExit = true })
            Phase.FINISHED -> Finished(s, onExit)
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("¿Salir del entrenamiento?") },
            text = { Text("Puedes terminarlo ahora y guardar lo que hiciste, o descartarlo.") },
            confirmButton = {
                TextButton(onClick = { confirmExit = false; viewModel.finishNow() }) { Text("Terminar y guardar") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { confirmExit = false; viewModel.discard(); onExit() }) { Text("Descartar") }
                    TextButton(onClick = { confirmExit = false }) { Text("Seguir") }
                }
            },
        )
    }
}

// ---------- Animación de inicio (RF-06)

@Composable
private fun Intro(title: String, onSkip: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val scale by animateFloatAsState(if (started) 1f else 0.6f, tween(900), label = "intro")
    Column(
        Modifier.fillMaxSize().clickable(onClick = onSkip),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "¡A entrenar!",
            modifier = Modifier.scale(scale),
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

// ---------- Variante (RF-07a)

@Composable
private fun ChooseVariant(s: SessionUiState, vm: SessionViewModel) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        ExerciseHeader(s)
        Spacer(Modifier.height(24.dp))
        Text("¿Qué variante haces hoy?", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        s.variants.forEach { v ->
            val selected = v.id == s.selectedVariantId
            val colors = if (selected) ButtonDefaults.buttonColors()
            else ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
            Button(onClick = { vm.selectVariant(v.id) }, colors = colors, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(v.name)
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = vm::confirmVariant, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Continuar") }
        TextButton(onClick = vm::skipExercise, modifier = Modifier.fillMaxWidth()) { Text("Saltar ejercicio") }
    }
}

@Composable
private fun ExerciseHeader(s: SessionUiState) {
    Text(
        "Ejercicio ${s.exerciseIndex + 1} de ${s.exerciseCount}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(s.exerciseName, style = MaterialTheme.typography.headlineMedium)
    s.variantName?.let { Text(it, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary) }
}

// ---------- Pantalla de la serie (RF-12)

@Composable
private fun SetScreen(s: SessionUiState, vm: SessionViewModel, onRequestExit: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { ExerciseHeader(s) }
            TextButton(onClick = onRequestExit) { Text("Salir") }
        }
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Serie ${s.setNumber} de ${s.totalSets}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (s.phase == Phase.READY) {
                OutlinedButton(onClick = { vm.changeTotalSets(-1) }, enabled = s.totalSets > s.setNumber) { Text("−") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { vm.changeTotalSets(1) }, enabled = s.totalSets < 10) { Text("+") }
            }
        }
        Text(
            referenceText(s.reference) + " · Objetivo ${s.repMin}–${s.repMax} reps",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))

        if (s.phase == Phase.RESTING) {
            RestTimer(s, vm)
            Spacer(Modifier.height(16.dp))
            Text(
                "Registra lo que hiciste",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        } else if (s.phase == Phase.IN_SET) {
            Text(
                "En serie…",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }

        Pickers(s, vm)
        Spacer(Modifier.height(24.dp))

        when (s.phase) {
            Phase.READY -> {
                Button(onClick = vm::startSet, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text("Comenzar serie") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = vm::skipSet) { Text("Saltar serie") }
                    TextButton(onClick = vm::skipExercise) { Text("Saltar ejercicio") }
                }
            }
            Phase.IN_SET -> {
                Button(onClick = vm::finishSet, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text("Terminar serie") }
            }
            Phase.RESTING -> {
                val label = when {
                    !s.isLastSet -> "Siguiente serie"
                    s.isLastExercise -> "Terminar entrenamiento"
                    else -> "Siguiente ejercicio"
                }
                Button(onClick = vm::continueAfterRest, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text(label) }
            }
            else -> Unit
        }
    }
}

private fun referenceText(ref: SetReference?): String =
    if (ref == null || !ref.fromHistory) "Primera vez: ajusta el peso"
    else "Última vez: ${formatKg(ref.weightKg)} kg × ${ref.reps}"

@Composable
private fun Pickers(s: SessionUiState, vm: SessionViewModel) {
    val step = s.weightStep
    val weightCount = (MAX_WEIGHT_KG / step).roundToInt() + 1
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        WheelPicker(
            count = weightCount,
            selectedIndex = (s.weightKg / step).roundToInt().coerceIn(0, weightCount - 1),
            onSelectedIndexChange = { vm.setWeight(it * step) },
            label = { formatKg(it * step) },
            title = "Peso (kg)",
            modifier = Modifier.weight(1f),
        )
        WheelPicker(
            count = MAX_REPS + 1,
            selectedIndex = s.reps.coerceIn(0, MAX_REPS),
            onSelectedIndexChange = vm::setReps,
            label = { it.toString() },
            title = "Reps",
            modifier = Modifier.weight(1f),
        )
    }
}

// ---------- Descanso (RF-10, RF-23)

@Composable
private fun RestTimer(s: SessionUiState, vm: SessionViewModel) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { if (s.restTotalSec == 0) 0f else s.restRemainingSec / s.restTotalSec.toFloat() },
                modifier = Modifier.size(200.dp),
                strokeWidth = 10.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            if (s.restDone) {
                Text("¡Listo!", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            } else {
                Text(formatClock(s.restRemainingSec), style = MaterialTheme.typography.displayLarge)
            }
        }
        Spacer(Modifier.height(12.dp))
        if (!s.restDone) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { vm.adjustRest(-15) }) { Text("−15 s") }
                OutlinedButton(onClick = vm::togglePause) { Text(if (s.restPaused) "Reanudar" else "Pausar") }
                OutlinedButton(onClick = { vm.adjustRest(15) }) { Text("+15 s") }
            }
        }
    }
}

// ---------- Resumen de la sesión (RF-25)

@Composable
private fun Finished(s: SessionUiState, onExit: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Sesión terminada", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text("${s.routineTitle} · ${s.durationMinutes} min", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (s.results.isEmpty()) Text("No se registraron series.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            s.results.forEach { ex ->
                Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(ex.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        if (ex.skipped && ex.sets.none { !it.skipped }) {
                            Text("Omitido", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        ex.sets.forEach { set ->
                            val line = if (set.skipped) "Serie ${set.setNumber}: omitida"
                            else "Serie ${set.setNumber}: ${formatKg(set.weightKg)} kg × ${set.reps} ${trendArrow(set)}"
                            Text(line, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onExit, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Volver al inicio") }
    }
}

private fun trendArrow(set: SetResult): String {
    val ref = set.reference ?: return ""
    if (!ref.fromHistory) return "· nuevo"
    return when {
        set.weightKg > ref.weightKg -> "↑"
        set.weightKg < ref.weightKg -> "↓"
        set.reps > ref.reps -> "↑"
        set.reps < ref.reps -> "↓"
        else -> "="
    }
}
