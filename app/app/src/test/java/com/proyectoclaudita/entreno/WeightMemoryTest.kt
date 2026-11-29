package com.proyectoclaudita.entreno

import com.proyectoclaudita.entreno.data.db.SetLogEntity
import com.proyectoclaudita.entreno.data.db.SetStatus
import com.proyectoclaudita.entreno.domain.SetReference
import com.proyectoclaudita.entreno.domain.WeightMemory
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightMemoryTest {
    private var nextId = 1L
    private fun set(sessionExerciseId: Long, n: Int, kg: Double, reps: Int) =
        SetLogEntity(nextId++, sessionExerciseId, n, kg, reps, SetStatus.DONE, 0)

    @Test fun primeraVezEmpiezaEnCeroYRepMin() {
        assertEquals(SetReference(0.0, 8, false), WeightMemory.referenceFor(emptyList(), 1, 8))
    }

    @Test fun cadaSerieRecuperaSuPropioPeso() {
        // Lunes: 70 / 65 / 60 → el jueves precarga lo mismo, serie por serie.
        val lunes = listOf(set(10, 1, 70.0, 8), set(10, 2, 65.0, 10), set(10, 3, 60.0, 12))
        assertEquals(70.0, WeightMemory.referenceFor(lunes, 1, 8).weightKg, 0.0)
        assertEquals(65.0, WeightMemory.referenceFor(lunes, 2, 8).weightKg, 0.0)
        assertEquals(60.0, WeightMemory.referenceFor(lunes, 3, 8).weightKg, 0.0)
        assertEquals(12, WeightMemory.referenceFor(lunes, 3, 8).reps)
    }

    @Test fun usaLaSesionMasReciente() {
        // Jueves (más reciente) subió a 72,5 → el lunes siguiente precarga 72,5.
        val history = listOf(set(20, 1, 72.5, 8), set(10, 1, 70.0, 8))
        assertEquals(72.5, WeightMemory.referenceFor(history, 1, 8).weightKg, 0.0)
    }

    @Test fun serieSaltadaUsaUltimoValorDeEsaSerie() {
        // Última sesión solo hizo la serie 1; la serie 2 viene de la sesión anterior.
        val history = listOf(set(20, 1, 72.5, 8), set(10, 1, 70.0, 8), set(10, 2, 65.0, 10))
        assertEquals(65.0, WeightMemory.referenceFor(history, 2, 8).weightKg, 0.0)
    }

    @Test fun serieExtraCopiaLaUltimaRegistrada() {
        val history = listOf(set(10, 1, 70.0, 8), set(10, 2, 65.0, 10), set(10, 3, 60.0, 12))
        assertEquals(SetReference(60.0, 12, true), WeightMemory.referenceFor(history, 4, 8))
    }
}
