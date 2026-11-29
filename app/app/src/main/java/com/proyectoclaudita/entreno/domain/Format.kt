package com.proyectoclaudita.entreno.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val symbols = DecimalFormatSymbols(Locale.forLanguageTag("es"))
private val kgFormat = DecimalFormat("#,##0.##", symbols)

/** 72.5 -> "72,5", 12340.0 -> "12.340". */
fun formatKg(kg: Double): String = kgFormat.format(kg)

fun formatClock(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}
