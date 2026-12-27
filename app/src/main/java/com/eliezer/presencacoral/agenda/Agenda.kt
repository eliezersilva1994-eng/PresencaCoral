package com.eliezer.presencacoral.agenda

import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.MotivoSemEnsaio
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import java.time.LocalDate
import java.time.LocalTime

/** Regras do calendário: junta a semana base com o que foi gravado no banco. */
object Agenda {

    /** Ensaio da semana base para a data (sem olhar feriados e recessos), ou null se não houver. */
    fun ensaioBase(data: LocalDate, config: ConfigAgenda = ConfigAgenda.PADRAO): Evento? {
        if (!config.semanaBaseVale(data)) return null
        val naipes = AgendaPadrao.naipesPrevistos(data)
        if (naipes.isEmpty()) return null
        return Evento(
            id = Evento.idBase(data),
            data = data,
            tipo = TipoEvento.ENSAIO,
            naipes = naipes,
            inicio = config.inicio,
            fim = config.fim,
            local = config.local
        )
    }

    /** O que a semana base prevê para o dia: feriado, recesso, ensaio ou nada. */
    fun previstoNoDia(data: LocalDate, config: ConfigAgenda = ConfigAgenda.PADRAO): Evento? {
        val feriado = Feriados.nome(data)
        if (feriado != null) {
            return Evento(Evento.idBase(data), data, TipoEvento.SEM_ENSAIO, motivo = MotivoSemEnsaio.FERIADO, titulo = feriado)
        }
        val ensaio = ensaioBase(data, config) ?: return null
        val recesso = config.recessoEm(data)
        if (recesso != null) {
            return Evento(ensaio.id, data, TipoEvento.SEM_ENSAIO, motivo = MotivoSemEnsaio.RECESSO, titulo = recesso.nome)
        }
        return ensaio
    }

    /**
     * Eventos de um dia: os gravados no banco e, se o regente não alterou o
     * dia, o que a semana base prevê. Em ordem de horário.
     */
    fun eventosDoDia(data: LocalDate, gravados: List<Evento>, config: ConfigAgenda = ConfigAgenda.PADRAO): List<Evento> {
        val doDia = gravados.filter { it.data == data }
        val base = if (doDia.none { it.ehBase }) listOfNotNull(previstoNoDia(data, config)) else emptyList()
        return (doDia + base)
            .sortedWith(compareBy<Evento>({ it.inicio ?: LocalTime.MIN }, { it.tipo.ordinal }))
    }

    /** Eventos de um período, dia a dia. */
    fun eventosDoPeriodo(
        inicio: LocalDate,
        fim: LocalDate,
        gravados: List<Evento>,
        config: ConfigAgenda = ConfigAgenda.PADRAO
    ): List<Evento> =
        generateSequence(inicio) { it.plusDays(1) }
            .takeWhile { !it.isAfter(fim) }
            .flatMap { eventosDoDia(it, gravados, config).asSequence() }
            .toList()

    /** Nome do evento como aparece na planilha ("Vozes GRAVES", "Apresentação - Teatro"...). */
    fun rotulo(evento: Evento): String = when (evento.tipo) {
        TipoEvento.APRESENTACAO ->
            if (evento.titulo.isBlank()) "Apresentação" else "Apresentação - ${evento.titulo}"
        TipoEvento.SEM_ENSAIO -> {
            val motivo = evento.motivo?.rotulo ?: "Sem ensaio"
            if (evento.titulo.isBlank()) motivo else "$motivo - ${evento.titulo}"
        }
        TipoEvento.ENSAIO -> evento.titulo.ifBlank { rotuloDosNaipes(evento.naipes) }
    }

    fun rotuloDosNaipes(naipes: Set<Naipe>): String = when (naipes) {
        Naipe.TODOS -> "Ensaio GERAL"
        Naipe.AGUDAS -> "Vozes AGUDAS"
        Naipe.GRAVES -> "Vozes GRAVES"
        Naipe.MULHERES -> "Ensaio MULHERES"
        Naipe.HOMENS -> "Ensaio HOMENS"
        emptySet<Naipe>() -> "Ensaio"
        else -> "Ensaio " + naipes.sortedBy { it.ordinal }.joinToString(" + ") { it.rotulo.uppercase() }
    }

    /** Eventos que contam no relatório e na presença (ensaios e apresentações não cancelados). */
    fun contaPresenca(evento: Evento): Boolean =
        evento.tipo != TipoEvento.SEM_ENSAIO && !evento.cancelado

    /** Integrante foi convocado para o evento? */
    fun convocado(evento: Evento, naipe: Naipe): Boolean =
        contaPresenca(evento) && naipe in evento.naipes
}
