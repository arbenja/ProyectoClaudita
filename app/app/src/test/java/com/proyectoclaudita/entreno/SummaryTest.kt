package com.proyectoclaudita.entreno

import com.proyectoclaudita.entreno.data.db.HistoryRow
import com.proyectoclaudita.entreno.domain.Period
import com.proyectoclaudita.entreno.domain.PeriodType
import com.proyectoclaudita.entreno.domain.SummaryCalculator
import com.proyectoclaudita.entreno.domain.Trend
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class SummaryTest {
    private fun row(session: Long, name: String, kg: Double, reps: Int, n: Int = 1) =
        HistoryRow(session, 0, 0, "Pecho y tríceps", 1, name, null, n, kg, reps)

    @Test fun semanaEmpiezaEnLunes() {
        val p = Period.of(PeriodType.WEEK, LocalDate.of(2026, 11, 29)) // domingo
        assertEquals(LocalDate.of(2026, 11, 23), p.start)
        assertEquals(LocalDate.of(2026, 11, 30), p.endExclusive)
    }

    @Test fun mesYAnterior() {
        val p = Period.of(PeriodType.MONTH, LocalDate.of(2026, 11, 29))
        assertEquals(LocalDate.of(2026, 11, 1), p.start)
        assertEquals(LocalDate.of(2026, 10, 1), p.previous().start)
    }

    @Test fun estadisticasYTendencia() {
        val cur = listOf(row(1, "Press", 70.0, 8), row(1, "Press", 65.0, 10, 2), row(2, "Press", 72.5, 6))
        val prev = listOf(row(0, "Press", 70.0, 8))
        val s = SummaryCalculator.summarize(cur, prev, ZoneOffset.UTC)
        assertEquals(2, s.stats.sessions)
        assertEquals(3, s.stats.sets)
        assertEquals(70.0 * 8 + 65.0 * 10 + 72.5 * 6, s.stats.volumeKg, 0.001)
        assertEquals(72.5, s.exercises.single().weightKg, 0.0)
        assertEquals(Trend.UP, s.exercises.single().trend)
    }
}
