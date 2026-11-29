package com.proyectoclaudita.entreno.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proyectoclaudita.entreno.data.db.RoutineExerciseRow
import com.proyectoclaudita.entreno.data.db.SetLogEntity
import com.proyectoclaudita.entreno.domain.formatKg
import com.proyectoclaudita.entreno.ui.theme.Lavender
import com.proyectoclaudita.entreno.ui.theme.Mist
import com.proyectoclaudita.entreno.ui.theme.Night
import com.proyectoclaudita.entreno.ui.theme.Violet
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun HomeScreen(onStart: (routineId: Long) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()

    if (s.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(Modifier.fillMaxSize()) {
        DayPills(s, viewModel::selectDay)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "hero") {
                HeroSection(s, onSwipe = { delta -> viewModel.selectDay(s.selectedDay + delta) })
            }
            item(key = "cta") {
                val routine = s.routine
                if (routine != null) {
                    PillButton("Comenzar entrenamiento", onClick = { onStart(routine.id) })
                } else {
                    Text(
                        "Hoy toca descansar. Si quieres entrenar igual, elige un día arriba o desliza el círculo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
            itemsIndexed(s.exercises, key = { _, e -> "${s.selectedDay}-${e.position}" }) { i, e ->
                ExerciseCard(index = i, exercise = e, loadLast = viewModel::lastSets)
            }
        }
    }
}

// ---------- Días

@Composable
private fun DayPills(s: HomeUiState, onSelect: (Int) -> Unit) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (s.selectedDay - 2).coerceAtLeast(0))
    LaunchedEffect(s.selectedDay) { listState.animateScrollToItem((s.selectedDay - 2).coerceAtLeast(0)) }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(7) { idx ->
            val day = idx + 1
            val selected = day == s.selectedDay
            val bg by animateColorAsState(if (selected) Lavender else Violet, tween(250), label = "pill")
            val fg by animateColorAsState(if (selected) Night else Mist, tween(250), label = "pillText")
            val scale by animateFloatAsState(if (selected) 1.06f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "pillScale")
            Box(
                Modifier
                    .scale(scale)
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .clickable { onSelect(day) }
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    DAY_NAMES[idx] + if (day == s.today) " •" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = fg,
                )
            }
        }
    }
}

// ---------- Círculo central

@Composable
private fun HeroSection(s: HomeUiState, onSwipe: (Int) -> Unit) {
    var dragTotal by remember { mutableStateOf(0f) }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .pointerInput(s.selectedDay) {
                detectHorizontalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onHorizontalDrag = { _, amount -> dragTotal += amount },
                    onDragEnd = {
                        if (abs(dragTotal) > 120f) onSwipe(if (dragTotal < 0) 1 else -1)
                        dragTotal = 0f
                    },
                )
            },
    ) {
        val hero = HeroData(
            day = s.selectedDay,
            title = s.routine?.title ?: "Día de descanso",
            art = muscleArtFor(s.exercises.firstOrNull()?.muscleGroup),
        )
        AnimatedContent(
            targetState = hero,
            transitionSpec = {
                val dir = if (targetState.day >= initialState.day) 1 else -1
                (slideInHorizontally(tween(350)) { it * dir / 3 } + fadeIn(tween(350)) + scaleIn(tween(350), initialScale = 0.85f))
                    .togetherWith(slideOutHorizontally(tween(250)) { -it * dir / 3 } + fadeOut(tween(250)) + scaleOut(tween(250), targetScale = 0.85f))
            },
            contentKey = { it.day },
            label = "hero",
        ) { data ->
            HeroCircle(title = data.title, art = data.art)
        }
    }
}

private data class HeroData(val day: Int, val title: String, val art: MuscleArt)

// ---------- Botón

@Composable
private fun PillButton(text: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "btn")
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(Lavender)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text.uppercase(), style = MaterialTheme.typography.labelLarge, color = Night)
    }
}

// ---------- Ejercicios

@Composable
private fun ExerciseCard(index: Int, exercise: RoutineExerciseRow, loadLast: suspend (Long) -> List<SetLogEntity>) {
    var expanded by rememberSaveable(exercise.exerciseId) { mutableStateOf(false) }
    val arrow by animateFloatAsState(if (expanded) 90f else 0f, tween(250), label = "arrow")

    // Entrada escalonada de la lista.
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(40L * index)
        appear.animateTo(1f, tween(300))
    }

    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = appear.value
                translationY = (1f - appear.value) * 40f
            }
            .clip(MaterialTheme.shapes.small)
            .background(Violet)
            .clickable { expanded = !expanded }
            .animateContentSize(tween(250))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${index + 1}. ${exercise.name}", style = MaterialTheme.typography.bodyLarge, color = Mist)
                Text(exercise.muscleGroup, style = MaterialTheme.typography.bodySmall, color = Mist.copy(alpha = 0.6f))
            }
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = if (expanded) "Ocultar" else "Ver pesos",
                tint = Mist,
                modifier = Modifier.size(32.dp).rotate(arrow),
            )
        }
        if (expanded) {
            val last by produceState<List<SetLogEntity>?>(null, exercise.exerciseId) { value = loadLast(exercise.exerciseId) }
            Spacer(Modifier.height(10.dp))
            LastTime(last)
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun LastTime(sets: List<SetLogEntity>?) {
    when {
        sets == null -> Unit
        sets.isEmpty() -> Text(
            "Aún sin registros. La primera vez empiezas desde 0 kg.",
            style = MaterialTheme.typography.bodyMedium,
            color = Mist.copy(alpha = 0.7f),
        )
        else -> Column {
            Text("Última vez", style = MaterialTheme.typography.labelMedium, color = Lavender)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sets.forEach { set ->
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Night.copy(alpha = 0.45f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            "S${set.setNumber}  ${formatKg(set.weightKg)} kg × ${set.reps}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                    }
                }
            }
        }
    }
}
