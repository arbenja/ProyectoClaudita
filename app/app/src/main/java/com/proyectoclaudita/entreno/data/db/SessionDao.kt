package com.proyectoclaudita.entreno.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Consultas de sesiones e historial. La memoria de pesos (E5) se construye sobre estas. */
@Dao
interface SessionDao {
    @Insert suspend fun insertSession(s: WorkoutSessionEntity): Long
    @Insert suspend fun insertSessionExercise(se: SessionExerciseEntity): Long
    @Insert suspend fun insertSetLog(log: SetLogEntity): Long

    @Query("UPDATE workout_session SET status = :status, finishedAt = :finishedAt WHERE id = :id")
    suspend fun closeSession(id: Long, status: SessionStatus, finishedAt: Long)

    @Query("SELECT * FROM workout_session WHERE status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    suspend fun inProgressSession(): WorkoutSessionEntity?

    /**
     * Series DONE de un ejercicio+variante en sesiones terminadas, de la más reciente a la más antigua.
     * Base del algoritmo de memoria de pesos (Arquitectura §4).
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
}
