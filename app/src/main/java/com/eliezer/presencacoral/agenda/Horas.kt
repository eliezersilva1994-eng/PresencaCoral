package com.eliezer.presencacoral.agenda

import java.time.LocalTime

/** Lê horários digitados de vários jeitos: "19", "19h", "19:30", "19h30". */
object Horas {
    private val formato = Regex("^\\s*(\\d{1,2})\\s*(?:[:hH]\\s*(\\d{2})?)?\\s*$")

    fun ler(texto: String): LocalTime? {
        if (texto.isBlank()) return null
        val m = formato.matchEntire(texto) ?: return null
        val hora = m.groupValues[1].toInt()
        val minuto = m.groupValues[2].ifEmpty { "0" }.toInt()
        if (hora > 23 || minuto > 59) return null
        return LocalTime.of(hora, minuto)
    }

    fun escrever(h: LocalTime?): String = h?.let { "%02d:%02d".format(it.hour, it.minute) }.orEmpty()
}
