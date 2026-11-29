package com.proyectoclaudita.entreno.domain

import com.proyectoclaudita.entreno.data.db.HistoryRow
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class PeriodType(val label: String) { DAY("Día"), WEEK("Semana"), MONTH("Mes") }

private val ES: Locale = Locale.forLanguageTag("es")

/** Un día, una semana (lunes a domingo) o un mes calendario. */
data class Period(val type: PeriodType, val start: LocalDate) {

    val endExclusive: LocalDate
        get() = when (type) {
            PeriodType.DAY -> start.plusDays(1)
            PeriodType.WEEK -> start.plusWeeks(1)
            PeriodType.MONTH -> start.plusMonths(1)
        }

    fun previous(): Period = when (type) {
        PeriodType.DAY -> copy(start = start.minusDays(1))
        PeriodType.WEEK -> copy(start = start.minusWeeks(1))
        PeriodType.MONTH -> copy(start = start.minusMonths(1))
    }

    fun next(): Period = copy(start = endExclusive)

    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && date.isBefore(endExclusive)

    fun startMillis(zone: ZoneId = ZoneId.systemDefault()) = start.atStartOfDay(zone).toInstant().toEpochMilli()
    fun endMillis(zone: ZoneId = ZoneId.systemDefault()) = endExclusive.atStartOfDay(zone).toInstant().toEpochMilli()

    val label: String
        get() = when (type) {
            PeriodType.DAY -> start.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES)).capitalized()
            PeriodType.WEEK -> {
                val end = endExclusive.minusDays(1)
                val f = DateTimeFormatter.ofPattern("d MMM", ES)
                "${start.format(f)} – ${end.format(f)}"
            }
            PeriodType.MONTH -> start.format(DateTimeFormatter.ofPattern("MMMM yyyy", ES)).capitalized()
        }

    companion object {
        fun of(type: PeriodType, date: LocalDate): Period = when (type) {
            PeriodType.DAY -> Period(type, date)
            PeriodType.WEEK -> Period(type, date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)))
            PeriodType.MONTH -> Period(type, date.withDayOfMonth(1))
        }
    }
}

data class PeriodStats(val sessions: Int, val sets: Int, val reps: Int, val volumeKg: Double)

enum class Trend { UP, SAME, DOWN, NEW }

/** Mejor serie de un ejercicio en el periodo, comparada con el periodo anterior. */
data class ExerciseBest(
    val name: String,
    val weightKg: Double,
    val reps: Int,
    val previousWeightKg: Double?,
    val previousReps: Int?,
    val trend: Trend,
)

data class SessionLine(val sessionId: Long, val date: LocalDate, val title: String, val sets: Int, val volumeKg: Double)

data class PeriodSummary(
    val stats: PeriodStats,
    val previousStats: PeriodStats,
    val exercises: List<ExerciseBest>,
    val sessions: List<SessionLine>,
)

object SummaryCalculator {

    fun summarize(current: List<HistoryRow>, previous: List<HistoryRow>, zone: ZoneId = ZoneId.systemDefault()): PeriodSummary {
        val prevBest = bestByExercise(previous)
        val exercises = bestByExercise(current).map { (key, best) ->
            val prev = prevBest[key]
            ExerciseBest(
                name = key,
                weightKg = best.weightKg,
                reps = best.reps,
                previousWeightKg = prev?.weightKg,
                previousReps = prev?.reps,
                trend = trend(best, prev),
            )
        }
        val sessions = current.groupBy { it.sessionId }.map { (id, rows) ->
            SessionLine(
                sessionId = id,
                date = Instant.ofEpochMilli(rows.first().startedAt).atZone(zone).toLocalDate(),
                title = rows.first().routineTitle,
                sets = rows.size,
                volumeKg = rows.sumOf { it.weightKg * it.reps },
            )
        }
        return PeriodSummary(stats(current), stats(previous), exercises, sessions)
    }

    fun stats(rows: List<HistoryRow>) = PeriodStats(
        sessions = rows.map { it.sessionId }.distinct().size,
        sets = rows.size,
        reps = rows.sumOf { it.reps },
        volumeKg = rows.sumOf { it.weightKg * it.reps },
    )

    private fun key(r: HistoryRow) = if (r.variantName != null) "${r.exerciseName} (${r.variantName})" else r.exerciseName

    /** Mejor serie = mayor peso; a igual peso, más repeticiones. Mantiene el orden de aparición. */
    private fun bestByExercise(rows: List<HistoryRow>): Map<String, HistoryRow> {
        val out = LinkedHashMap<String, HistoryRow>()
        for (r in rows) {
            val k = key(r)
            val cur = out[k]
            if (cur == null || r.weightKg > cur.weightKg || (r.weightKg == cur.weightKg && r.reps > cur.reps)) out[k] = r
        }
        return out
    }

    private fun trend(best: HistoryRow, prev: HistoryRow?): Trend = when {
        prev == null -> Trend.NEW
        best.weightKg > prev.weightKg -> Trend.UP
        best.weightKg < prev.weightKg -> Trend.DOWN
        best.reps > prev.reps -> Trend.UP
        best.reps < prev.reps -> Trend.DOWN
        else -> Trend.SAME
    }
}

private fun String.capitalized() = replaceFirstChar { it.titlecase(ES) }
