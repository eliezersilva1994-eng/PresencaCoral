package com.eliezer.presencacoral.agenda

import com.eliezer.presencacoral.data.MotivoSemEnsaio
import com.eliezer.presencacoral.data.TipoEvento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ConfigAgendaTest {

    private fun dia(m: Int, d: Int) = LocalDate.of(2027, m, d)

    private val config = ConfigAgenda(
        inicioEnsaios = dia(2, 1),
        fimEnsaios = dia(12, 10),
        inicio = LocalTime.of(18, 30),
        fim = LocalTime.of(20, 30),
        local = "Sede do Coral",
        recessos = listOf(Recesso(dia(7, 1), dia(7, 31), "Férias de julho"))
    )

    @Test
    fun recessoTiraOEnsaioDaSemanaBase() {
        val eventos = Agenda.eventosDoDia(dia(7, 5), emptyList(), config) // segunda em julho
        assertEquals(1, eventos.size)
        assertEquals(TipoEvento.SEM_ENSAIO, eventos[0].tipo)
        assertEquals(MotivoSemEnsaio.RECESSO, eventos[0].motivo)
        assertEquals("Recesso - Férias de julho", Agenda.rotulo(eventos[0]))
    }

    @Test
    fun recessoNoFimDeSemanaNaoApareceNoCalendario() {
        assertTrue(Agenda.eventosDoDia(dia(7, 4), emptyList(), config).isEmpty()) // domingo
    }

    @Test
    fun depoisDoFimDosEnsaiosNaoHaSemanaBase() {
        assertTrue(Agenda.eventosDoDia(dia(12, 13), emptyList(), config).isEmpty())
    }

    @Test
    fun ensaioUsaHorarioELocalDaConfiguracao() {
        val ensaio = Agenda.eventosDoDia(dia(2, 2), emptyList(), config).single()
        assertEquals(LocalTime.of(18, 30), ensaio.inicio)
        assertEquals(LocalTime.of(20, 30), ensaio.fim)
        assertEquals("Sede do Coral", ensaio.local)
    }

    @Test
    fun leDatasDigitadas() {
        assertEquals(dia(2, 1), Datas.ler("01/02/2027"))
        assertNull(Datas.ler("31/02/2027"))
        assertNull(Datas.ler("2027-02-01"))
        assertEquals("01/02/2027", Datas.escrever(dia(2, 1)))
    }
}
