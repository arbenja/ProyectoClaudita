package com.proyectoclaudita.entreno.ui.session

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyectoclaudita.entreno.data.db.ExerciseEntity
import com.proyectoclaudita.entreno.data.db.ExerciseVariantEntity
import com.proyectoclaudita.entreno.data.db.RoutineDao
import com.proyectoclaudita.entreno.data.db.SessionDao
import com.proyectoclaudita.entreno.data.db.SessionExerciseEntity
import com.proyectoclaudita.entreno.data.db.SessionStatus
import com.proyectoclaudita.entreno.data.db.SetLogEntity
import com.proyectoclaudita.entreno.data.db.SetStatus
import com.proyectoclaudita.entreno.data.db.WorkoutSessionEntity
import com.proyectoclaudita.entreno.data.settings.Haptics
import com.proyectoclaudita.entreno.data.settings.SettingsRepository
import com.proyectoclaudita.entreno.domain.SetReference
import com.proyectoclaudita.entreno.domain.WeightMemory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class Phase { LOADING, INTRO, CHOOSE_VARIANT, READY, IN_SET, RESTING, FINISHED }

data class SetResult(
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val skipped: Boolean,
    val reference: SetReference?,
)

data class ExerciseResult(val name: String, val skipped: Boolean, val sets: List<SetResult>)

data class SessionUiState(
    val phase: Phase = Phase.LOADING,
    val routineTitle: String = "",
    val exerciseIndex: Int = 0,
    val exerciseCount: Int = 0,
    val exerciseName: String = "",
    val variants: List<ExerciseVariantEntity> = emptyList(),
    val selectedVariantId: Long? = null,
    val variantName: String? = null,
    val setNumber: Int = 1,
    val totalSets: Int = 3,
    val weightKg: Double = 0.0,
    val reps: Int = 8,
    val weightStep: Double = 2.5,
    val repMin: Int = 8,
    val repMax: Int = 12,
    val reference: SetReference? = null,
    val restTotalSec: Int = 90,
    val restRemainingSec: Int = 0,
    val restPaused: Boolean = false,
    val results: List<ExerciseResult> = emptyList(),
    val durationMinutes: Long = 0,
) {
    val isLastSet: Boolean get() = setNumber >= totalSets
    val isLastExercise: Boolean get() = exerciseIndex >= exerciseCount - 1
    val restDone: Boolean get() = phase == Phase.RESTING && restRemainingSec <= 0
}

/** Sesión guiada (E4), memoria de pesos (E5) y temporizador de descanso (E6). */
@HiltViewModel
class SessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val routineDao: RoutineDao,
    private val sessionDao: SessionDao,
    private val settings: SettingsRepository,
    private val haptics: Haptics,
) : ViewModel() {

    private val routineId: Long = checkNotNull(savedStateHandle.get<Long>("routineId"))

    private val _state = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private var sessionId = 0L
    private var startedAt = 0L
    private var exercises: List<ExerciseEntity> = emptyList()
    private var current: ExerciseEntity? = null
    private var sessionExerciseId: Long? = null
    private var history: List<SetLogEntity> = emptyList()
    private val currentSets = sortedMapOf<Int, SetResult>()
    private val results = mutableListOf<ExerciseResult>()
    private var defaultRest = 90
    private var vibrate = true
    private var timerJob: Job? = null
    private var restEndsAt = 0L

    init {
        viewModelScope.launch {
            val prefs = settings.settings.first()
            defaultRest = prefs.restSeconds
            vibrate = prefs.vibrate

            sessionDao.discardInProgress()
            val routine = routineDao.routineById(routineId)
            exercises = routineDao.exercisesForRoutine(routineId)
            startedAt = System.currentTimeMillis()
            sessionId = sessionDao.insertSession(WorkoutSessionEntity(routineId = routineId, startedAt = startedAt))

            _state.update {
                it.copy(phase = Phase.INTRO, routineTitle = routine?.title.orEmpty(), exerciseCount = exercises.size)
            }
            delay(1_500)
            if (_state.value.phase == Phase.INTRO) beginExercise(0)
        }
    }

    // ---------- Inicio y ejercicios

    fun skipIntro() {
        if (_state.value.phase == Phase.INTRO) viewModelScope.launch { beginExercise(0) }
    }

    private suspend fun beginExercise(index: Int) {
        if (index >= exercises.size) {
            finish()
            return
        }
        val ex = exercises[index]
        current = ex
        sessionExerciseId = null
        currentSets.clear()
        val variants = routineDao.variantsFor(ex.id)
        _state.update {
            it.copy(
                exerciseIndex = index,
                exerciseName = ex.name,
                variants = variants,
                variantName = null,
                selectedVariantId = null,
                weightStep = ex.weightStepKg,
                repMin = ex.repMin,
                repMax = ex.repMax,
                totalSets = ex.defaultSets,
                setNumber = 1,
            )
        }
        if (variants.isEmpty()) {
            startExercise(null)
        } else {
            val last = sessionDao.lastVariantFor(ex.id)?.takeIf { id -> variants.any { it.id == id } }
            _state.update { it.copy(phase = Phase.CHOOSE_VARIANT, selectedVariantId = last ?: variants.first().id) }
        }
    }

    fun selectVariant(id: Long) = _state.update { it.copy(selectedVariantId = id) }

    fun confirmVariant() {
        if (_state.value.phase != Phase.CHOOSE_VARIANT) return
        viewModelScope.launch { startExercise(_state.value.selectedVariantId) }
    }

    private suspend fun startExercise(variantId: Long?) {
        val ex = current ?: return
        sessionExerciseId = sessionDao.insertSessionExercise(
            SessionExerciseEntity(sessionId = sessionId, exerciseId = ex.id, variantId = variantId, position = _state.value.exerciseIndex)
        )
        history = sessionDao.doneSetsFor(ex.id, variantId)
        val variantName = _state.value.variants.firstOrNull { it.id == variantId }?.name
        _state.update { it.copy(variantName = variantName) }
        loadSet(1)
    }

    private fun loadSet(n: Int) {
        val ex = current ?: return
        val ref = WeightMemory.referenceFor(history, n, ex.repMin)
        _state.update {
            it.copy(phase = Phase.READY, setNumber = n, weightKg = ref.weightKg, reps = ref.reps, reference = ref)
        }
    }

    // ---------- Valores de la serie

    fun setWeight(kg: Double) = _state.update { it.copy(weightKg = kg) }
    fun setReps(reps: Int) = _state.update { it.copy(reps = reps) }

    /** Agregar o quitar series del ejercicio actual (RF-20). */
    fun changeTotalSets(delta: Int) = _state.update {
        it.copy(totalSets = (it.totalSets + delta).coerceIn(maxOf(1, it.setNumber), 10))
    }

    // ---------- Controles de la serie (RF-08)

    fun startSet() {
        if (_state.value.phase == Phase.READY) _state.update { it.copy(phase = Phase.IN_SET) }
    }

    fun finishSet() {
        val s = _state.value
        if (s.phase != Phase.IN_SET) return
        viewModelScope.launch { saveSet(SetStatus.DONE) }
        startRest(current?.restSeconds ?: defaultRest)
    }

    fun skipSet() {
        val s = _state.value
        if (s.phase != Phase.READY && s.phase != Phase.IN_SET) return
        viewModelScope.launch {
            saveSet(SetStatus.SKIPPED)
            advanceAfterSet()
        }
    }

    fun skipExercise() {
        val phase = _state.value.phase
        if (phase == Phase.LOADING || phase == Phase.INTRO || phase == Phase.FINISHED) return
        viewModelScope.launch {
            cancelTimer()
            sessionExerciseId?.let { sessionDao.markExerciseSkipped(it) }
            results += ExerciseResult(displayName(), skipped = true, sets = currentSets.values.toList())
            beginExercise(_state.value.exerciseIndex + 1)
        }
    }

    /** Fin del descanso: guarda lo corregido y pasa a la siguiente serie o ejercicio. */
    fun continueAfterRest() {
        if (_state.value.phase != Phase.RESTING) return
        viewModelScope.launch {
            cancelTimer()
            saveSet(SetStatus.DONE)
            advanceAfterSet()
        }
    }

    private suspend fun advanceAfterSet() {
        val s = _state.value
        if (s.setNumber < s.totalSets) {
            loadSet(s.setNumber + 1)
        } else {
            completeExercise()
            beginExercise(s.exerciseIndex + 1)
        }
    }

    private suspend fun completeExercise() {
        val ex = current ?: return
        val s = _state.value
        if (s.totalSets != ex.defaultSets) routineDao.updateDefaultSets(ex.id, s.totalSets)
        results += ExerciseResult(displayName(), skipped = false, sets = currentSets.values.toList())
    }

    private suspend fun saveSet(status: SetStatus) {
        val seId = sessionExerciseId ?: return
        val s = _state.value
        sessionDao.upsertSetLog(
            SetLogEntity(
                sessionExerciseId = seId,
                setNumber = s.setNumber,
                weightKg = s.weightKg,
                reps = s.reps,
                status = status,
                completedAt = System.currentTimeMillis(),
            )
        )
        currentSets[s.setNumber] = SetResult(s.setNumber, s.weightKg, s.reps, status == SetStatus.SKIPPED, s.reference)
    }

    private fun displayName(): String {
        val s = _state.value
        return if (s.variantName != null) "${s.exerciseName} (${s.variantName})" else s.exerciseName
    }

    // ---------- Temporizador (RF-10, RF-22, RF-23, RF-24)

    private fun startRest(seconds: Int) {
        restEndsAt = System.currentTimeMillis() + seconds * 1_000L
        _state.update { it.copy(phase = Phase.RESTING, restTotalSec = seconds, restRemainingSec = seconds, restPaused = false) }
        runTimer()
    }

    private fun runTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = ((restEndsAt - System.currentTimeMillis() + 999) / 1_000).toInt()
                if (remaining <= 0) {
                    _state.update { it.copy(restRemainingSec = 0) }
                    if (vibrate) haptics.restFinished()
                    break
                }
                _state.update { it.copy(restRemainingSec = remaining) }
                delay(200)
            }
        }
    }

    fun togglePause() {
        val s = _state.value
        if (s.phase != Phase.RESTING || s.restDone) return
        if (s.restPaused) {
            restEndsAt = System.currentTimeMillis() + s.restRemainingSec * 1_000L
            _state.update { it.copy(restPaused = false) }
            runTimer()
        } else {
            cancelTimer()
            _state.update { it.copy(restPaused = true) }
        }
    }

    fun adjustRest(deltaSeconds: Int) {
        val s = _state.value
        if (s.phase != Phase.RESTING || s.restDone) return
        if (s.restPaused) {
            _state.update { it.copy(restRemainingSec = (it.restRemainingSec + deltaSeconds).coerceAtLeast(1)) }
        } else {
            restEndsAt += deltaSeconds * 1_000L
            _state.update { it.copy(restTotalSec = (it.restTotalSec + deltaSeconds).coerceAtLeast(1)) }
        }
    }

    private fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    // ---------- Cierre (RF-25, RF-26)

    /** Termina la sesión ahora, guardando lo hecho hasta el momento. */
    fun finishNow() {
        viewModelScope.launch {
            cancelTimer()
            if (_state.value.phase == Phase.RESTING) saveSet(SetStatus.DONE)
            if (currentSets.isNotEmpty()) completeExercise()
            finish()
        }
    }

    fun discard() {
        cancelTimer()
        viewModelScope.launch {
            withContext(NonCancellable) {
                if (sessionId != 0L) sessionDao.closeSession(sessionId, SessionStatus.DISCARDED, System.currentTimeMillis())
            }
        }
    }

    private suspend fun finish() {
        cancelTimer()
        val now = System.currentTimeMillis()
        sessionDao.closeSession(sessionId, SessionStatus.DONE, now)
        _state.update {
            it.copy(phase = Phase.FINISHED, results = results.toList(), durationMinutes = (now - startedAt) / 60_000)
        }
    }

    override fun onCleared() {
        cancelTimer()
        super.onCleared()
    }
}
