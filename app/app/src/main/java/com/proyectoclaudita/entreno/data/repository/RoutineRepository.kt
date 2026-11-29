package com.proyectoclaudita.entreno.data.repository

import com.proyectoclaudita.entreno.data.db.RoutineDao
import com.proyectoclaudita.entreno.data.db.RoutineEntity
import com.proyectoclaudita.entreno.data.db.RoutineExerciseRow
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineRepository @Inject constructor(private val dao: RoutineDao) {
    fun routines(): Flow<List<RoutineEntity>> = dao.observeRoutines()
    fun routineForDay(dayOfWeek: Int): Flow<RoutineEntity?> = dao.observeRoutineForDay(dayOfWeek)
    fun exercisesOf(routineId: Long): Flow<List<RoutineExerciseRow>> = dao.observeRoutineExercises(routineId)
}
