package com.proyectoclaudita.entreno.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyectoclaudita.entreno.data.db.RoutineExerciseRow
import com.proyectoclaudita.entreno.data.repository.RoutineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class RestDay(val dayName: String) : HomeUiState
    data class Today(val dayName: String, val title: String, val exercises: List<RoutineExerciseRow>) : HomeUiState
}

/** Pantalla de inicio: muestra la rutina del día (RF-04). Versión inicial de E3.1. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(repo: RoutineRepository) : ViewModel() {

    private val today = LocalDate.now().dayOfWeek
    private val dayName = today.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"))
        .replaceFirstChar { it.titlecase(Locale.forLanguageTag("es")) }

    val state: StateFlow<HomeUiState> = repo.routineForDay(today.value)
        .flatMapLatest { routine ->
            if (routine == null) flowOf(HomeUiState.RestDay(dayName))
            else repo.exercisesOf(routine.id).map { HomeUiState.Today(dayName, routine.title, it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)
}
