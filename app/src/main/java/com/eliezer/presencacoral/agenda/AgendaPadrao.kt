package com.eliezer.presencacoral.agenda

import com.eliezer.presencacoral.data.Naipe
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

/**
 * Semana base do coral. Vale para toda semana em que o regente não
 * cadastrou exceções. Sábado e domingo ficam livres (sem ensaio previsto).
 */
object AgendaPadrao {

    /**
     * Primeiro dia em que a semana base vale. Antes disso (recesso de janeiro),
     * o calendário só mostra o que for cadastrado à mão.
     */
    val inicioDosEnsaios: LocalDate = LocalDate.of(2027, 2, 1)

    val localPadrao = "Sede do Coral"

    val inicioPadrao: LocalTime = LocalTime.of(19, 0)
    val fimPadrao: LocalTime = LocalTime.of(21, 0)

    val semanaBase: Map<DayOfWeek, Set<Naipe>> = mapOf(
        DayOfWeek.MONDAY to Naipe.AGUDAS,
        DayOfWeek.TUESDAY to Naipe.GRAVES,
        DayOfWeek.WEDNESDAY to Naipe.AGUDAS,
        DayOfWeek.THURSDAY to Naipe.GRAVES,
        DayOfWeek.FRIDAY to Naipe.TODOS // ensaio geral
    )

    /** Naipes previstos para a data pela semana base (vazio no fim de semana). */
    fun naipesPrevistos(data: LocalDate): Set<Naipe> =
        semanaBase[data.dayOfWeek].orEmpty()

    /** Segunda-feira da semana que contém a data. */
    fun inicioDaSemana(data: LocalDate): LocalDate =
        data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Dias com ensaio previsto na semana da data, em ordem. */
    fun gerarSemana(qualquerDia: LocalDate): Map<LocalDate, Set<Naipe>> {
        val segunda = inicioDaSemana(qualquerDia)
        return (0L..6L)
            .map { segunda.plusDays(it) }
            .mapNotNull { dia -> naipesPrevistos(dia).takeIf { it.isNotEmpty() }?.let { dia to it } }
            .toMap()
    }

    /** Um ensaio é geral quando todos os naipes participam. */
    fun ehGeral(naipes: Set<Naipe>): Boolean = naipes.containsAll(Naipe.TODOS)
}
