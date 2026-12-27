package com.eliezer.presencacoral.agenda

import java.time.LocalDate
import java.time.MonthDay

/**
 * Feriados nacionais e pontos facultativos que costumam parar os ensaios.
 * Feriados municipais de Uberlândia e recessos do conservatório são
 * marcados pelo regente no próprio calendário.
 */
object Feriados {

    private val fixos = mapOf(
        MonthDay.of(1, 1) to "Confraternização Universal",
        MonthDay.of(4, 21) to "Tiradentes",
        MonthDay.of(5, 1) to "Dia do Trabalho",
        MonthDay.of(9, 7) to "Independência do Brasil",
        MonthDay.of(10, 12) to "Nossa Senhora Aparecida",
        MonthDay.of(11, 2) to "Finados",
        MonthDay.of(11, 15) to "Proclamação da República",
        MonthDay.of(11, 20) to "Dia da Consciência Negra",
        MonthDay.of(12, 25) to "Natal"
    )

    /** Nome do feriado na data, ou null. */
    fun nome(data: LocalDate): String? {
        fixos[MonthDay.from(data)]?.let { return it }
        val pascoa = pascoa(data.year)
        return when (data) {
            pascoa.minusDays(48), pascoa.minusDays(47) -> "Carnaval"
            pascoa.minusDays(2) -> "Sexta-feira Santa"
            pascoa.plusDays(60) -> "Corpus Christi"
            else -> null
        }
    }

    /** Domingo de Páscoa (algoritmo de Meeus/Jones/Butcher). */
    fun pascoa(ano: Int): LocalDate {
        val a = ano % 19
        val b = ano / 100
        val c = ano % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val mes = (h + l - 7 * m + 114) / 31
        val dia = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(ano, mes, dia)
    }
}
