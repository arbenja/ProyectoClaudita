package com.proyectoclaudita.entreno.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Una serie registrada con su contexto, para el historial y los resúmenes. */
data class HistoryRow(
    val sessionId: Long,
    val startedAt: Long,
    val finishedAt: Long?,
    val routineTitle: String,
    val exerciseId: Long,
    val exerciseName: String,
    val variantName: String?,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
)

@Dao
interface SessionDao {
    @Insert suspend fun insertSession(s: WorkoutSessionEntity): Long
    @Insert suspend fun insertSessionExercise(se: SessionExerciseEntity): Long

    /** Guarda o corrige una serie de la sesión en curso (única por sessionExerciseId + setNumber). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetLog(log: SetLogEntity): Long

    @Query("UPDATE session_exercise SET skipped = 1 WHERE id = :id")
    suspend fun markExerciseSkipped(id: Long)

    @Query("UPDATE workout_session SET status = :status, finishedAt = :finishedAt WHERE id = :id")
    suspend fun closeSession(id: Long, status: SessionStatus, finishedAt: Long)

    @Query("UPDATE workout_session SET status = 'DISCARDED' WHERE status = 'IN_PROGRESS'")
    suspend fun discardInProgress()

    /** Última variante usada en un ejercicio (RF-07a). */
    @Query(
        """
        SELECT variantId FROM session_exercise
        WHERE exerciseId = :exerciseId AND variantId IS NOT NULL
        ORDER BY id DESC LIMIT 1
        """
    )
    suspend fun lastVariantFor(exerciseId: Long): Long?

    /**
     * Series DONE de un ejercicio+variante en sesiones terminadas, de la más reciente a la más antigua.
     * Base de la memoria de pesos (Arquitectura §4).
     */
    @Query(
        """
        SELECT s.* FROM set_log s
        JOIN session_exercise se ON se.id = s.sessionExerciseId
        JOIN workout_session ws ON ws.id = se.sessionId
        WHERE se.exerciseId = :exerciseId AND se.variantId IS :variantId
          AND ws.status = 'DONE' AND s.status = 'DONE'
        ORDER BY ws.finishedAt DESC, s.setNumber ASC
        """
    )
    suspend fun doneSetsFor(exerciseId: Long, variantId: Long?): List<SetLogEntity>

    /** Series DONE de la última sesión terminada en que se hizo el ejercicio (cualquier variante). */
    @Query(
        """
        SELECT s.* FROM set_log s
        WHERE s.status = 'DONE' AND s.sessionExerciseId = (
            SELECT se.id FROM session_exercise se
            JOIN workout_session ws ON ws.id = se.sessionId
            WHERE se.exerciseId = :exerciseId AND ws.status = 'DONE'
              AND EXISTS (SELECT 1 FROM set_log x WHERE x.sessionExerciseId = se.id AND x.status = 'DONE')
            ORDER BY ws.finishedAt DESC LIMIT 1
        )
        ORDER BY s.setNumber
        """
    )
    suspend fun lastSetsForExercise(exerciseId: Long): List<SetLogEntity>

    @Query(
        """
        SELECT ws.id AS sessionId, ws.startedAt AS startedAt, ws.finishedAt AS finishedAt,
               r.title AS routineTitle, e.id AS exerciseId, e.name AS exerciseName,
               v.name AS variantName, s.setNumber AS setNumber, s.weightKg AS weightKg, s.reps AS reps
        FROM set_log s
        JOIN session_exercise se ON se.id = s.sessionExerciseId
        JOIN workout_session ws ON ws.id = se.sessionId
        JOIN routine r ON r.id = ws.routineId
        JOIN exercise e ON e.id = se.exerciseId
        LEFT JOIN exercise_variant v ON v.id = se.variantId
        WHERE ws.status = 'DONE' AND s.status = 'DONE'
          AND ws.startedAt >= :fromMillis AND ws.startedAt < :toMillis
        ORDER BY ws.startedAt, se.position, s.setNumber
        """
    )
    fun observeHistory(fromMillis: Long, toMillis: Long): Flow<List<HistoryRow>>
}
