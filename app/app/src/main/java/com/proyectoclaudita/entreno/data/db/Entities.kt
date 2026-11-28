package com.proyectoclaudita.entreno.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "exercise", indices = [Index(value = ["name"], unique = true)])
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val defaultSets: Int = 3,
    val repMin: Int = 8,
    val repMax: Int = 12,
    val weightStepKg: Double = 2.5,
    /** null = usa el descanso general de Ajustes. */
    val restSeconds: Int? = null,
)

@Entity(
    tableName = "exercise_variant",
    foreignKeys = [ForeignKey(ExerciseEntity::class, ["id"], ["exerciseId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("exerciseId")],
)
data class ExerciseVariantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val name: String,
    val position: Int,
)

@Entity(tableName = "routine", indices = [Index(value = ["dayOfWeek"], unique = true)])
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** 1 = lunes … 7 = domingo (java.time.DayOfWeek.value). */
    val dayOfWeek: Int,
    val title: String,
)

@Entity(
    tableName = "routine_exercise",
    primaryKeys = ["routineId", "position"],
    foreignKeys = [
        ForeignKey(RoutineEntity::class, ["id"], ["routineId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ExerciseEntity::class, ["id"], ["exerciseId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("exerciseId")],
)
data class RoutineExerciseEntity(
    val routineId: Long,
    val exerciseId: Long,
    val position: Int,
)

enum class SessionStatus { IN_PROGRESS, DONE, DISCARDED }
enum class SetStatus { DONE, SKIPPED }

@Entity(
    tableName = "workout_session",
    foreignKeys = [ForeignKey(RoutineEntity::class, ["id"], ["routineId"])],
    indices = [Index("routineId"), Index("status")],
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val status: SessionStatus = SessionStatus.IN_PROGRESS,
)

@Entity(
    tableName = "session_exercise",
    foreignKeys = [
        ForeignKey(WorkoutSessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ExerciseEntity::class, ["id"], ["exerciseId"]),
        ForeignKey(ExerciseVariantEntity::class, ["id"], ["variantId"]),
    ],
    indices = [Index("sessionId"), Index("exerciseId"), Index("variantId")],
)
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val variantId: Long?,
    val position: Int,
    val skipped: Boolean = false,
)

/** Historial de solo inserción (RF-17). */
@Entity(
    tableName = "set_log",
    foreignKeys = [ForeignKey(SessionExerciseEntity::class, ["id"], ["sessionExerciseId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["sessionExerciseId", "setNumber"], unique = true)],
)
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionExerciseId: Long,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val status: SetStatus,
    val completedAt: Long,
)
