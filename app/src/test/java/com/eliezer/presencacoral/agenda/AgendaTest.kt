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

    private fun fev(dia: Int) = LocalDate.of(2027, 2, dia)

    @Test
    fun diaSemAlteracaoMostraOEnsaioDaSemanaBase() {
        val eventos = Agenda.eventosDoDia(fev(2), emptyList()) // terça
        assertEquals(1, eventos.size)
        assertTrue(eventos[0].ehBase)
        assertEquals(Naipe.GRAVES, eventos[0].naipes)
    }

    @Test
    fun antesDoInicioDosEnsaiosNaoHaSemanaBase() {
        assertTrue(Agenda.eventosDoDia(LocalDate.of(2027, 1, 12), emptyList()).isEmpty())
    }

    @Test
    fun fimDeSemanaSemNadaGravadoFicaVazio() {
        assertTrue(Agenda.eventosDoDia(fev(7), emptyList()).isEmpty()) // domingo
    }

    @Test
    fun feriadoSubstituiOEnsaioAutomaticamente() {
        val eventos = Agenda.eventosDoDia(fev(8), emptyList()) // segunda de Carnaval
        assertEquals(1, eventos.size)
        assertEquals(TipoEvento.SEM_ENSAIO, eventos[0].tipo)
        assertEquals("Feriado - Carnaval", Agenda.rotulo(eventos[0]))
    }

    @Test
    fun recessoGravadoSubstituiOEnsaio() {
        val recesso = Evento(Evento.idBase(fev(1)), fev(1), TipoEvento.SEM_ENSAIO, motivo = MotivoSemEnsaio.RECESSO)
        assertEquals(listOf(recesso), Agenda.eventosDoDia(fev(1), listOf(recesso)))
    }

    @Test
    fun apresentacaoSeSomaAoEnsaioDoDia() {
        val apresentacao = Evento("x", fev(3), TipoEvento.APRESENTACAO, Naipe.TODOS, "Teatro da UFU", inicio = LocalTime.of(20, 0))
        val eventos = Agenda.eventosDoDia(fev(3), listOf(apresentacao))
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
        val apresentacao = Evento("x", fev(20), TipoEvento.APRESENTACAO, titulo = "Teatro da UFU")
        assertEquals("Apresentação - Teatro da UFU", Agenda.rotulo(apresentacao))
    }

    @Test
    fun convocacaoRespeitaNaipesECancelamento() {
        val graves = Agenda.ensaioBase(fev(2))!!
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
