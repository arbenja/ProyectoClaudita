package com.proyectoclaudita.entreno.domain

import com.proyectoclaudita.entreno.data.db.SetLogEntity

data class SetReference(val weightKg: Double, val reps: Int, val fromHistory: Boolean)

/**
 * Memoria de pesos (RF-15, RF-16, RF-16b/c/d). Aplica a todos los ejercicios:
 * cada número de serie toma los valores de la última sesión terminada en que se hizo
 * ese ejercicio con esa variante, sea el día que sea.
 */
object WeightMemory {

    /**
     * @param history series DONE del ejercicio+variante, de la sesión más reciente a la más antigua
     *   (ver SessionDao.doneSetsFor).
     */
    fun referenceFor(history: List<SetLogEntity>, setNumber: Int, repMin: Int): SetReference {
        if (history.isEmpty()) return SetReference(0.0, repMin, fromHistory = false)

        val lastSessionExercise = history.first().sessionExerciseId
        val lastSession = history.filter { it.sessionExerciseId == lastSessionExercise }

        // 1. Misma serie en la última sesión.
        lastSession.firstOrNull { it.setNumber == setNumber }?.let { return it.toRef() }
        // 2. Esa serie se saltó o no existía: último valor registrado para ese número de serie.
        history.firstOrNull { it.setNumber == setNumber }?.let { return it.toRef() }
        // 3. Serie nueva: copia la última serie registrada de la última sesión.
        lastSession.maxByOrNull { it.setNumber }?.let { return it.toRef() }

        return SetReference(0.0, repMin, fromHistory = false)
    }

    private fun SetLogEntity.toRef() = SetReference(weightKg, reps, fromHistory = true)
}
