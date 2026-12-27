package com.eliezer.presencacoral.compartilhar

import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class MensagensTest {

    @Test
    fun mensagemDaApresentacaoTemOsDetalhes() {
        val e = Evento(
            "x", LocalDate.of(2027, 2, 20), TipoEvento.APRESENTACAO, Naipe.TODOS, "Teatro da UFU",
            inicio = LocalTime.of(20, 0), local = "Teatro Municipal", roupa = "Preto",
            horarios = mapOf(Evento.HORA_CHEGADA to "18:00"), repertorio = listOf("Ave Maria")
        )
        val texto = Mensagens.doEvento(e)
        assertTrue(texto.contains("*Apresentação - Teatro da UFU*"))
        assertTrue(texto.contains("Roupa: Preto"))
        assertTrue(texto.contains("Chegada: 18:00"))
        assertTrue(texto.contains("Início: 20h"))
        assertTrue(texto.contains("• Ave Maria"))
        assertTrue(texto.contains("google.com/maps"))
    }

    @Test
    fun mensagemDaSemanaListaOsDias() {
        val segunda = LocalDate.of(2027, 2, 1)
        val eventos = (0L..6L).flatMap { Agenda.eventosDoDia(segunda.plusDays(it), emptyList()) }
        val texto = Mensagens.daSemana(segunda, eventos)
        assertTrue(texto.contains("01/02 a 07/02"))
        assertTrue(texto.contains("Vozes AGUDAS, 19h às 21h"))
        assertTrue(texto.contains("Ensaio GERAL"))
    }
}
