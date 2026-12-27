package com.eliezer.presencacoral.agenda

import com.eliezer.presencacoral.data.Naipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AgendaPadraoTest {

    // Semana de referência: segunda 01/02/2027 a domingo 07/02/2027
    private fun fevereiro(dia: Int) = LocalDate.of(2027, 2, dia)

    @Test
    fun semanaBaseTemEnsaiosDeSegundaASexta() {
        val semana = AgendaPadrao.gerarSemana(fevereiro(3))
        assertEquals((1..5).map { fevereiro(it) }, semana.keys.toList())
    }

    @Test
    fun agudasEGravesSeAlternam() {
        assertEquals(setOf(Naipe.SOPRANO, Naipe.TENOR), AgendaPadrao.naipesPrevistos(fevereiro(1)))
        assertEquals(setOf(Naipe.CONTRALTO, Naipe.BAIXO), AgendaPadrao.naipesPrevistos(fevereiro(2)))
        assertEquals(Naipe.AGUDAS, AgendaPadrao.naipesPrevistos(fevereiro(3)))
        assertEquals(Naipe.GRAVES, AgendaPadrao.naipesPrevistos(fevereiro(4)))
    }

    @Test
    fun sextaEhEnsaioGeral() {
        assertTrue(AgendaPadrao.ehGeral(AgendaPadrao.naipesPrevistos(fevereiro(5))))
        assertFalse(AgendaPadrao.ehGeral(Naipe.AGUDAS))
    }

    @Test
    fun fimDeSemanaFicaLivre() {
        assertTrue(AgendaPadrao.naipesPrevistos(fevereiro(6)).isEmpty())
        assertTrue(AgendaPadrao.naipesPrevistos(fevereiro(7)).isEmpty())
    }

    @Test
    fun fimDeSemanaPertenceASemanaQueComecouNaSegunda() {
        assertEquals(fevereiro(1), AgendaPadrao.inicioDaSemana(fevereiro(7)))
    }
}
