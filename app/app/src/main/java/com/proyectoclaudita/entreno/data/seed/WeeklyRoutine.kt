package com.proyectoclaudita.entreno.data.seed

/** Rutina del INFORME DE ENTRENAMIENTO SEMANAL. Datos puros, sin Android, para poder probarlos. */
data class SeedExercise(val name: String, val muscleGroup: String, val variants: List<String> = emptyList())
data class SeedRoutine(val dayOfWeek: Int, val title: String, val exercises: List<String>)

object WeeklyRoutine {
    private const val PECHO = "Pecho"
    private const val TRICEPS = "Tríceps"
    private const val HOMBROS = "Hombros"
    private const val ESPALDA = "Espalda"
    private const val BICEPS = "Bíceps"
    private const val PIERNAS = "Tren inferior"

    val exercises: List<SeedExercise> = listOf(
        SeedExercise("Press de banca con barra olímpica", PECHO),
        SeedExercise("Press de banca inclinado", PECHO),
        SeedExercise("Aperturas de pecho", PECHO, listOf("Pec Deck", "Aperturas en máquina")),
        SeedExercise("Fondos en paralelas", TRICEPS),
        SeedExercise("Extensión de tríceps en polea", TRICEPS),
        SeedExercise("Extensión de tríceps tras cabeza con polea", TRICEPS),
        SeedExercise("Press militar", HOMBROS),
        SeedExercise("Elevaciones laterales con polea", HOMBROS),
        SeedExercise("Cable Rear Delt Fly", HOMBROS),
        SeedExercise("Jalón al pecho con polea, agarre prono", ESPALDA),
        SeedExercise("Jalón al pecho con polea, agarre neutro", ESPALDA),
        SeedExercise("Pullover con polea", ESPALDA),
        SeedExercise("Remo con agarre cerrado", ESPALDA),
        SeedExercise("Curl predicador", BICEPS),
        SeedExercise("Curl martillo", BICEPS, listOf("Curl unilateral en polea", "Curl con mancuernas")),
        SeedExercise("Curl con barra Z", BICEPS),
        SeedExercise("Prensa de piernas", PIERNAS),
        SeedExercise("Extensión de cuádriceps", PIERNAS),
        SeedExercise("Curl femoral sentado", PIERNAS),
        SeedExercise("Máquina de aductores", PIERNAS),
        SeedExercise("Máquina de abductores", PIERNAS),
        SeedExercise("Hip Thrust", PIERNAS),
    )

    private val pechoTriceps = listOf(
        "Press de banca con barra olímpica",
        "Press de banca inclinado",
        "Aperturas de pecho",
        "Fondos en paralelas",
        "Extensión de tríceps en polea",
        "Extensión de tríceps tras cabeza con polea",
    )
    private val espaldaBiceps = listOf(
        "Jalón al pecho con polea, agarre prono",
        "Jalón al pecho con polea, agarre neutro",
        "Pullover con polea",
        "Remo con agarre cerrado",
        "Curl predicador",
        "Curl martillo",
        "Curl con barra Z",
    )
    private val hombros = listOf("Press militar", "Elevaciones laterales con polea", "Cable Rear Delt Fly")
    private val trenInferior = listOf(
        "Prensa de piernas",
        "Extensión de cuádriceps",
        "Curl femoral sentado",
        "Máquina de aductores",
        "Máquina de abductores",
        "Hip Thrust",
    )

    val routines: List<SeedRoutine> = listOf(
        SeedRoutine(1, "Pecho, tríceps y hombros", pechoTriceps + hombros),
        SeedRoutine(2, "Espalda y bíceps", espaldaBiceps),
        SeedRoutine(3, "Tren inferior y hombros", trenInferior + hombros),
        SeedRoutine(4, "Pecho y tríceps", pechoTriceps),
        SeedRoutine(5, "Espalda, bíceps y hombros", espaldaBiceps + hombros),
    )
}
