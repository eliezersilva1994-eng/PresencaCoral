package com.eliezer.presencacoral.agenda

import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import java.time.LocalDate
import java.time.LocalTime

/** Regras do calendário: junta a semana base com o que foi gravado no banco. */
object Agenda {

    /** Ensaio da semana base para a data, ainda não gravado (ou null se não houver). */
    fun ensaioBase(data: LocalDate): Evento? {
        val naipes = AgendaPadrao.naipesPrevistos(data)
        if (naipes.isEmpty()) return null
        return Evento(
            id = Evento.idBase(data),
            data = data,
            tipo = TipoEvento.ENSAIO,
            naipes = naipes,
            inicio = AgendaPadrao.inicioPadrao,
            fim = AgendaPadrao.fimPadrao,
            local = "Conservatório"
        )
    }

    /**
     * Eventos de um dia: os gravados no banco e, se o regente não alterou o
     * ensaio da semana base, também esse ensaio. Em ordem de horário.
     */
    fun eventosDoDia(data: LocalDate, gravados: List<Evento>): List<Evento> {
        val doDia = gravados.filter { it.data == data }
        val base = if (doDia.none { it.ehBase }) listOfNotNull(ensaioBase(data)) else emptyList()
        return (doDia + base)
            .sortedWith(compareBy<Evento>({ it.inicio ?: LocalTime.MIN }, { it.tipo.ordinal }))
    }

    /** Eventos do mês inteiro, dia a dia. */
    fun eventosDoPeriodo(inicio: LocalDate, fim: LocalDate, gravados: List<Evento>): List<Evento> =
        generateSequence(inicio) { it.plusDays(1) }
            .takeWhile { !it.isAfter(fim) }
            .flatMap { eventosDoDia(it, gravados).asSequence() }
            .toList()

    /** Nome do evento como aparece na planilha ("Vozes GRAVES", "Apresentação - Teatro"...). */
    fun rotulo(evento: Evento): String = when (evento.tipo) {
        TipoEvento.APRESENTACAO ->
            if (evento.titulo.isBlank()) "Apresentação" else "Apresentação - ${evento.titulo}"
        TipoEvento.SEM_ENSAIO -> evento.motivo?.rotulo ?: "Sem ensaio"
        TipoEvento.ENSAIO -> evento.titulo.ifBlank { rotuloDosNaipes(evento.naipes) }
    }

    fun rotuloDosNaipes(naipes: Set<Naipe>): String = when (naipes) {
        Naipe.TODOS -> "Ensaio GERAL"
        Naipe.AGUDAS -> "Vozes AGUDAS"
        Naipe.GRAVES -> "Vozes GRAVES"
        Naipe.MULHERES -> "Ensaio MULHERES"
        Naipe.HOMENS -> "Ensaio HOMENS"
        else -> "Ensaio " + naipes.sortedBy { it.ordinal }.joinToString(" + ") { it.rotulo.uppercase() }
    }

    /** Integrante foi convocado para o evento? (só faz sentido para ensaios e apresentações) */
    fun convocado(evento: Evento, naipe: Naipe): Boolean =
        evento.tipo != TipoEvento.SEM_ENSAIO && !evento.cancelado && naipe in evento.naipes
}
