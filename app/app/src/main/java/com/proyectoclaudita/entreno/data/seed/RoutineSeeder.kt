package com.proyectoclaudita.entreno.data.seed

import androidx.room.withTransaction
import com.proyectoclaudita.entreno.data.db.EntrenoDatabase
import com.proyectoclaudita.entreno.data.db.ExerciseEntity
import com.proyectoclaudita.entreno.data.db.ExerciseVariantEntity
import com.proyectoclaudita.entreno.data.db.RoutineEntity
import com.proyectoclaudita.entreno.data.db.RoutineExerciseEntity
import javax.inject.Inject
import javax.inject.Singleton

/** Carga la rutina semanal la primera vez que se abre la app (E1.3). */
@Singleton
class RoutineSeeder @Inject constructor(private val db: EntrenoDatabase) {

    suspend fun seedIfEmpty() {
        val dao = db.routineDao()
        db.withTransaction {
            if (dao.countRoutines() > 0) return@withTransaction
            val ids = mutableMapOf<String, Long>()
            for (ex in WeeklyRoutine.exercises) {
                val id = dao.insertExercise(ExerciseEntity(name = ex.name, muscleGroup = ex.muscleGroup))
                ids[ex.name] = id
                if (ex.variants.isNotEmpty()) {
                    dao.insertVariants(ex.variants.mapIndexed { i, v ->
                        ExerciseVariantEntity(exerciseId = id, name = v, position = i)
                    })
                }
            }
            for (r in WeeklyRoutine.routines) {
                val routineId = dao.insertRoutine(RoutineEntity(dayOfWeek = r.dayOfWeek, title = r.title))
                dao.insertRoutineExercises(r.exercises.mapIndexed { i, name ->
                    RoutineExerciseEntity(routineId, ids.getValue(name), i)
                })
            }
        }
    }
}
