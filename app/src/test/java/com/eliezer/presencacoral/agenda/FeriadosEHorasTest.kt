package com.eliezer.presencacoral.agenda

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class FeriadosEHorasTest {

    @Test
    fun pascoaDeAnosConhecidos() {
        assertEquals(LocalDate.of(2026, 4, 5), Feriados.pascoa(2026))
        assertEquals(LocalDate.of(2027, 3, 28), Feriados.pascoa(2027))
        assertEquals(LocalDate.of(2028, 4, 16), Feriados.pascoa(2028))
    }

    @Test
    fun feriadosMoveisDe2027() {
        assertEquals("Carnaval", Feriados.nome(LocalDate.of(2027, 2, 8)))
        assertEquals("Carnaval", Feriados.nome(LocalDate.of(2027, 2, 9)))
        assertEquals("Sexta-feira Santa", Feriados.nome(LocalDate.of(2027, 3, 26)))
        assertEquals("Corpus Christi", Feriados.nome(LocalDate.of(2027, 5, 27)))
        assertEquals("Tiradentes", Feriados.nome(LocalDate.of(2027, 4, 21)))
        assertNull(Feriados.nome(LocalDate.of(2027, 2, 10)))
    }

    @Test
    fun leHorariosDigitadosDeVariosJeitos() {
        assertEquals(LocalTime.of(19, 0), Horas.ler("19"))
        assertEquals(LocalTime.of(19, 0), Horas.ler("19h"))
        assertEquals(LocalTime.of(19, 30), Horas.ler("19:30"))
        assertEquals(LocalTime.of(7, 5), Horas.ler(" 7h05 "))
        assertNull(Horas.ler("25:00"))
        assertNull(Horas.ler("dezenove"))
        assertEquals("19:00", Horas.escrever(LocalTime.of(19, 0)))
    }
}
