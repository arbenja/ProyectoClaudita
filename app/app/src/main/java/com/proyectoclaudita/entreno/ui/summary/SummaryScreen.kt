package com.proyectoclaudita.entreno.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proyectoclaudita.entreno.domain.ExerciseBest
import com.proyectoclaudita.entreno.domain.PeriodStats
import com.proyectoclaudita.entreno.domain.PeriodType
import com.proyectoclaudita.entreno.domain.Trend
import com.proyectoclaudita.entreno.domain.formatKg
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayFormat = DateTimeFormatter.ofPattern("EEE d MMM", Locale.forLanguageTag("es"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(viewModel: SummaryViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val summary = s.summary

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Resumen", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                PeriodType.entries.forEachIndexed { i, type ->
                    SegmentedButton(
                        selected = s.period.type == type,
                        onClick = { viewModel.setType(type) },
                        shape = SegmentedButtonDefaults.itemShape(i, PeriodType.entries.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primary,
                            activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) { Text(type.label) }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::previous) { Icon(Icons.Filled.KeyboardArrowLeft, "Anterior") }
                Text(
                    s.period.label,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = viewModel::next, enabled = s.canGoNext) { Icon(Icons.Filled.KeyboardArrowRight, "Siguiente") }
            }
        }

        if (summary == null) return@LazyColumn

        if (summary.stats.sessions == 0) {
            item {
                Text(
                    "No hay entrenamientos en este periodo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                    textAlign = TextAlign.Center,
                )
            }
            return@LazyColumn
        }

        item { StatsGrid(summary.stats, summary.previousStats, s.period.type) }

        item { SectionTitle("Mejor serie por ejercicio") }
        items(summary.exercises, key = { it.name }) { ExerciseRow(it) }

        item { SectionTitle("Entrenamientos") }
        items(summary.sessions, key = { it.sessionId }) { line ->
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(line.title, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            line.date.format(dayFormat).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("${line.sets} series · ${formatKg(line.volumeKg)} kg", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(cur: PeriodStats, prev: PeriodStats, type: PeriodType) {
    val prevLabel = when (type) {
        PeriodType.DAY -> "vs. día anterior"
        PeriodType.WEEK -> "vs. semana anterior"
        PeriodType.MONTH -> "vs. mes anterior"
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Entrenamientos", cur.sessions.toString(), Modifier.weight(1f))
            Stat("Series", cur.sets.toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("Repeticiones", cur.reps.toString(), Modifier.weight(1f))
            Stat(
                "Volumen (kg)",
                formatKg(cur.volumeKg),
                Modifier.weight(1f),
                footnote = volumeChange(cur.volumeKg, prev.volumeKg)?.let { "$it $prevLabel" },
            )
        }
    }
}

private fun volumeChange(cur: Double, prev: Double): String? {
    if (prev <= 0.0) return null
    val pct = ((cur - prev) / prev * 100).toInt()
    return if (pct >= 0) "+$pct %" else "$pct %"
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier, footnote: String? = null) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium, modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            footnote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun ExerciseRow(e: ExerciseBest) {
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.name, style = MaterialTheme.typography.bodyLarge)
                val prev = if (e.previousWeightKg != null) "Antes: ${formatKg(e.previousWeightKg)} kg × ${e.previousReps}" else "Sin datos del periodo anterior"
                Text(prev, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${formatKg(e.weightKg)} kg × ${e.reps}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                when (e.trend) {
                    Trend.UP -> "  ↑"
                    Trend.DOWN -> "  ↓"
                    Trend.SAME -> "  ="
                    Trend.NEW -> ""
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}
