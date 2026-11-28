package com.proyectoclaudita.entreno

import com.proyectoclaudita.entreno.data.seed.WeeklyRoutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyRoutineTest {
    private fun day(d: Int) = WeeklyRoutine.routines.first { it.dayOfWeek == d }

    @Test fun cincoDiasDeLunesAViernes() {
        assertEquals(listOf(1, 2, 3, 4, 5), WeeklyRoutine.routines.map { it.dayOfWeek })
    }

    @Test fun todosLosEjerciciosDeLasRutinasExisten() {
        val names = WeeklyRoutine.exercises.map { it.name }.toSet()
        WeeklyRoutine.routines.flatMap { it.exercises }.forEach { assertTrue(it, it in names) }
    }

    @Test fun nombresDeEjerciciosUnicos() {
        val names = WeeklyRoutine.exercises.map { it.name }
        assertEquals(names.size, names.toSet().size)
    }

    @Test fun lunesYJuevesCompartenPechoYTriceps() {
        assertEquals(day(4).exercises, day(1).exercises.take(6))
    }

    @Test fun hombrosAlFinalLunesMiercolesViernes() {
        val hombros = listOf("Press militar", "Elevaciones laterales con polea", "Cable Rear Delt Fly")
        listOf(1, 3, 5).forEach { assertEquals(hombros, day(it).exercises.takeLast(3)) }
    }

    @Test fun conteoDeEjerciciosPorDia() {
        assertEquals(listOf(9, 7, 9, 6, 10), WeeklyRoutine.routines.map { it.exercises.size })
    }
}
