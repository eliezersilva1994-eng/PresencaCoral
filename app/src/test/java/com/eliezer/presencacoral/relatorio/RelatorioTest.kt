package com.eliezer.presencacoral.relatorio

import com.eliezer.presencacoral.data.DadosRelatorio
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.Marcacao
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import com.eliezer.presencacoral.importacao.LeitorXlsx
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class RelatorioTest {

    private val fevereiro = YearMonth.of(2027, 2)
    private fun fev(dia: Int) = LocalDate.of(2027, 2, dia)

    private val integrantes = listOf(
        Integrante("s1", "Ana", Naipe.SOPRANO),
        Integrante("b1", "Aaron", Naipe.BAIXO),
        Integrante("t1", "Tobias", Naipe.TENOR, ativo = false) // inativo e sem presença: não entra
    )

    // Até 05/02: seg agudas, ter graves, qua agudas, qui graves, sex geral
    private val gravados = listOf(
        Evento(Evento.idBase(fev(1)), fev(1), TipoEvento.ENSAIO, Naipe.AGUDAS, inicio = LocalTime.of(19, 0),
            presencas = mapOf("s1" to Marcacao())),
        Evento(Evento.idBase(fev(5)), fev(5), TipoEvento.ENSAIO, Naipe.TODOS, inicio = LocalTime.of(19, 0),
            presencas = mapOf("s1" to Marcacao(), "b1" to Marcacao())),
        Evento("ap", fev(5), TipoEvento.APRESENTACAO, Naipe.TODOS, "Teatro da UFU", inicio = LocalTime.of(21, 0),
            presencas = mapOf("b1" to Marcacao()))
    )

    private fun relatorio() = RelatorioMensal.montar(fevereiro, DadosRelatorio("Coral da UFU", "Fulano"), gravados, integrantes, ate = fev(5))

    @Test
    fun colunasSaoOsEventosDoMesAteAData() {
        val r = relatorio()
        assertEquals(
            listOf("Vozes AGUDAS", "Vozes GRAVES", "Vozes AGUDAS", "Vozes GRAVES", "Ensaio GERAL", "Apresentação - Teatro da UFU"),
            r.colunas.map { it.rotulo }
        )
    }

    @Test
    fun linhasNaOrdemDaPlanilhaComTotais() {
        val r = relatorio()
        assertEquals(listOf("B" to "Aaron", "S" to "Ana"), r.linhas.map { it.sigla to it.nome })
        assertEquals(listOf(false, false, false, false, true, true), r.linhas[0].presencas)
        assertEquals(2, r.linhas[0].total)
        assertEquals(2, r.linhas[1].total)
    }

    @Test
    fun excelGeradoTemOMesmoLayoutDaPlanilha() {
        val saida = ByteArrayOutputStream()
        EscritorXlsx.escrever(relatorio(), saida)
        val celulas = LeitorXlsx.lerPrimeiraAba(saida.toByteArray().inputStream())

        assertEquals("CORAL DA UFU", celulas[2]?.get("B"))
        assertEquals("Regente: Fulano", celulas[3]?.get("B"))
        assertEquals("Evento", celulas[4]?.get("A"))
        assertEquals("Vozes AGUDAS", celulas[4]?.get("C"))
        assertEquals("Apresentação - Teatro da UFU", celulas[4]?.get("H"))
        assertEquals(EscritorXlsx.serial(fev(1)).toString(), celulas[2]?.get("C"))
        assertEquals("Presença", celulas[2]?.get("I"))
        assertEquals("B", celulas[5]?.get("A"))
        assertEquals("Aaron", celulas[5]?.get("B"))
        assertEquals("P", celulas[5]?.get("G"))
        assertEquals("2", celulas[5]?.get("I"))
        assertEquals("Ana", celulas[6]?.get("B"))
    }

    @Test
    fun letrasDasColunas() {
        assertEquals("A", EscritorXlsx.coluna(1))
        assertEquals("Z", EscritorXlsx.coluna(26))
        assertEquals("AA", EscritorXlsx.coluna(27))
        assertEquals(46023L, EscritorXlsx.serial(LocalDate.of(2026, 1, 1)))
    }
}
