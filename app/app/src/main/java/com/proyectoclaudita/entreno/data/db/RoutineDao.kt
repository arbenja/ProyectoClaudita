package com.proyectoclaudita.entreno.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class RoutineExerciseRow(
    val position: Int,
    val exerciseId: Long,
    val name: String,
    val muscleGroup: String,
)

@Dao
interface RoutineDao {
    @Query("SELECT COUNT(*) FROM routine")
    suspend fun countRoutines(): Int

    @Query("SELECT * FROM routine ORDER BY dayOfWeek")
    fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine WHERE dayOfWeek = :day LIMIT 1")
    fun observeRoutineForDay(day: Int): Flow<RoutineEntity?>

    @Query("SELECT * FROM routine WHERE id = :id")
    suspend fun routineById(id: Long): RoutineEntity?

    @Query(
        """
        SELECT re.position AS position, e.id AS exerciseId, e.name AS name, e.muscleGroup AS muscleGroup
        FROM routine_exercise re JOIN exercise e ON e.id = re.exerciseId
        WHERE re.routineId = :routineId ORDER BY re.position
        """
    )
    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseRow>>

    @Query(
        """
        SELECT e.* FROM routine_exercise re JOIN exercise e ON e.id = re.exerciseId
        WHERE re.routineId = :routineId ORDER BY re.position
        """
    )
    suspend fun exercisesForRoutine(routineId: Long): List<ExerciseEntity>

    @Query("SELECT * FROM exercise_variant WHERE exerciseId = :exerciseId ORDER BY position")
    suspend fun variantsFor(exerciseId: Long): List<ExerciseVariantEntity>

    @Query("UPDATE exercise SET defaultSets = :sets WHERE id = :exerciseId")
    suspend fun updateDefaultSets(exerciseId: Long, sets: Int)

    @Insert suspend fun insertExercise(e: ExerciseEntity): Long
    @Insert suspend fun insertVariants(v: List<ExerciseVariantEntity>)
    @Insert suspend fun insertRoutine(r: RoutineEntity): Long
    @Insert suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    @Query("SELECT id FROM exercise WHERE name = :name LIMIT 1")
    suspend fun exerciseIdByName(name: String): Long?
}
