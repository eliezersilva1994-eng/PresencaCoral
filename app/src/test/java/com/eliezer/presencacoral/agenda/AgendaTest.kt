package com.eliezer.presencacoral.agenda

import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.MotivoSemEnsaio
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AgendaTest {

    private fun nov(dia: Int) = LocalDate.of(2026, 11, dia)

    @Test
    fun diaSemAlteracaoMostraOEnsaioDaSemanaBase() {
        val eventos = Agenda.eventosDoDia(nov(3), emptyList()) // terça
        assertEquals(1, eventos.size)
        assertTrue(eventos[0].ehBase)
        assertEquals(Naipe.GRAVES, eventos[0].naipes)
    }

    @Test
    fun fimDeSemanaSemNadaGravadoFicaVazio() {
        assertTrue(Agenda.eventosDoDia(nov(29), emptyList()).isEmpty()) // domingo
    }

    @Test
    fun recessoSubstituiOEnsaioDaSemanaBase() {
        val recesso = Evento(Evento.idBase(nov(2)), nov(2), TipoEvento.SEM_ENSAIO, motivo = MotivoSemEnsaio.FERIADO)
        val eventos = Agenda.eventosDoDia(nov(2), listOf(recesso))
        assertEquals(listOf(recesso), eventos)
    }

    @Test
    fun apresentacaoSeSomaAoEnsaioDoDia() {
        val apresentacao = Evento("x", nov(4), TipoEvento.APRESENTACAO, Naipe.TODOS, "Teatro da UFU", inicio = LocalTime.of(20, 0))
        val eventos = Agenda.eventosDoDia(nov(4), listOf(apresentacao))
        assertEquals(2, eventos.size)
        assertTrue(eventos[0].ehBase)          // ensaio das 19h vem primeiro
        assertEquals("x", eventos[1].id)
    }

    @Test
    fun rotulosIguaisAosDaPlanilha() {
        assertEquals("Vozes GRAVES", Agenda.rotuloDosNaipes(Naipe.GRAVES))
        assertEquals("Vozes AGUDAS", Agenda.rotuloDosNaipes(Naipe.AGUDAS))
        assertEquals("Ensaio GERAL", Agenda.rotuloDosNaipes(Naipe.TODOS))
        assertEquals("Ensaio MULHERES", Agenda.rotuloDosNaipes(Naipe.MULHERES))
        assertEquals("Ensaio HOMENS", Agenda.rotuloDosNaipes(Naipe.HOMENS))
        val apresentacao = Evento("x", nov(24), TipoEvento.APRESENTACAO, titulo = "Teatro da UFU")
        assertEquals("Apresentação - Teatro da UFU", Agenda.rotulo(apresentacao))
    }

    @Test
    fun convocacaoRespeitaNaipesECancelamento() {
        val graves = Agenda.ensaioBase(nov(3))!!
        assertTrue(Agenda.convocado(graves, Naipe.BAIXO))
        assertFalse(Agenda.convocado(graves, Naipe.SOPRANO))
        assertFalse(Agenda.convocado(graves.copy(cancelado = true), Naipe.BAIXO))
    }

    @Test
    fun ordemDoRelatorioEhBCSTEAlfabetica() {
        val lista = listOf(
            Integrante("1", "Tobias", Naipe.TENOR),
            Integrante("2", "aaron", Naipe.BAIXO),
            Integrante("3", "Brígida", Naipe.CONTRALTO),
            Integrante("4", "Ana", Naipe.SOPRANO),
            Integrante("5", "Antônio", Naipe.BAIXO)
        ).sortedWith(Integrante.ORDEM_RELATORIO)
        assertEquals(listOf("aaron", "Antônio", "Brígida", "Ana", "Tobias"), lista.map { it.nome })
    }
}
