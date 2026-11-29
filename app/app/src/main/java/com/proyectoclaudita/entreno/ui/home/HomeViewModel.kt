package com.proyectoclaudita.entreno.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyectoclaudita.entreno.data.db.RoutineEntity
import com.proyectoclaudita.entreno.data.db.RoutineExerciseRow
import com.proyectoclaudita.entreno.data.repository.RoutineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

val DAY_NAMES = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

data class HomeUiState(
    val loading: Boolean = true,
    val today: Int = 1,
    val selectedDay: Int = 1,
    val routines: List<RoutineEntity> = emptyList(),
    val routine: RoutineEntity? = null,
    val exercises: List<RoutineExerciseRow> = emptyList(),
) {
    val dayName: String get() = DAY_NAMES[selectedDay - 1]
    val isToday: Boolean get() = selectedDay == today
}

/** Inicio: rutina del día (RF-04) y opción de elegir otra (RF-04a). */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(repo: RoutineRepository) : ViewModel() {

    private val today = LocalDate.now().dayOfWeek.value
    private val selectedDay = MutableStateFlow(today)

    private val selectedRoutine = selectedDay.flatMapLatest { day ->
        repo.routineForDay(day).flatMapLatest { routine ->
            if (routine == null) flowOf<Pair<RoutineEntity?, List<RoutineExerciseRow>>>(null to emptyList())
            else repo.exercisesOf(routine.id).map { routine to it }
        }
    }

    val state: StateFlow<HomeUiState> =
        combine(repo.routines(), selectedDay, selectedRoutine) { routines, day, (routine, exercises) ->
            HomeUiState(
                loading = false,
                today = today,
                selectedDay = day,
                routines = routines,
                routine = routine,
                exercises = exercises,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(today = today, selectedDay = today))

    fun selectDay(day: Int) {
        selectedDay.value = day
    }
}
