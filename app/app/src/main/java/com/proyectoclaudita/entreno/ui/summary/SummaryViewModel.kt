package com.proyectoclaudita.entreno.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyectoclaudita.entreno.data.db.SessionDao
import com.proyectoclaudita.entreno.domain.Period
import com.proyectoclaudita.entreno.domain.PeriodSummary
import com.proyectoclaudita.entreno.domain.PeriodType
import com.proyectoclaudita.entreno.domain.SummaryCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

data class SummaryUiState(
    val period: Period,
    val canGoNext: Boolean,
    val summary: PeriodSummary? = null,
)

/** Resumen diario, semanal y mensual. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SummaryViewModel @Inject constructor(private val sessionDao: SessionDao) : ViewModel() {

    private val period = MutableStateFlow(Period.of(PeriodType.WEEK, LocalDate.now()))

    val state: StateFlow<SummaryUiState> = period.flatMapLatest { p ->
        val prev = p.previous()
        combine(
            sessionDao.observeHistory(p.startMillis(), p.endMillis()),
            sessionDao.observeHistory(prev.startMillis(), prev.endMillis()),
        ) { current, previous ->
            SummaryUiState(p, canGoNext(p), SummaryCalculator.summarize(current, previous))
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SummaryUiState(period.value, canGoNext(period.value)),
    )

    fun setType(type: PeriodType) = period.update { Period.of(type, it.start.coerceToToday()) }
    fun previous() = period.update { it.previous() }
    fun next() = period.update { if (canGoNext(it)) it.next() else it }

    private fun canGoNext(p: Period) = !p.endExclusive.isAfter(LocalDate.now())

    private fun LocalDate.coerceToToday(): LocalDate {
        val today = LocalDate.now()
        // Al cambiar de Semana/Mes a Día, ir a hoy si el periodo actual lo contiene.
        return if (period.value.contains(today)) today else this
    }
}
