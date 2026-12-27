package com.eliezer.presencacoral.importacao

import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.Naipe
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ImportacaoTest {

    /** Monta um .xlsx mínimo na memória, no mesmo formato da planilha de frequência. */
    private fun planilha(linhas: List<Pair<String, String>>): ByteArray {
        val textos = mutableListOf("Evento", "CANTORES DO CORAL")
        val corpo = StringBuilder()
        corpo.append("<row r=\"4\"><c r=\"A4\" t=\"s\"><v>0</v></c><c r=\"B4\" t=\"s\"><v>1</v></c></row>")
        linhas.forEachIndexed { i, (sigla, nome) ->
            val r = i + 5
            textos += sigla; val iSigla = textos.lastIndex
            textos += nome; val iNome = textos.lastIndex
            corpo.append("<row r=\"$r\"><c r=\"A$r\" t=\"s\"><v>$iSigla</v></c><c r=\"B$r\" t=\"s\"><v>$iNome</v></c>")
            corpo.append("<c r=\"C$r\" t=\"inlineStr\"><is><t>P</t></is></c><c r=\"S$r\"><v>1</v></c></row>")
        }
        val arquivos = mapOf(
            "xl/workbook.xml" to """<workbook xmlns:r="x"><sheets><sheet name="Nov" sheetId="1" r:id="rId1"/></sheets></workbook>""",
            "xl/_rels/workbook.xml.rels" to """<Relationships><Relationship Id="rId1" Target="worksheets/sheet1.xml"/></Relationships>""",
            "xl/sharedStrings.xml" to "<sst>" + textos.joinToString("") { "<si><t>$it</t></si>" } + "</sst>",
            "xl/worksheets/sheet1.xml" to "<worksheet><sheetData>$corpo</sheetData></worksheet>"
        )
        val saida = ByteArrayOutputStream()
        ZipOutputStream(saida).use { zip ->
            arquivos.forEach { (nome, conteudo) ->
                zip.putNextEntry(ZipEntry(nome)); zip.write(conteudo.toByteArray()); zip.closeEntry()
            }
        }
        return saida.toByteArray()
    }

    @Test
    fun leNomesENaipesIgnorandoCabecalho() {
        val bytes = planilha(listOf("B" to "Aaron Victor", "c" to "  Graziele   Raposo ", "S" to "Ana Júlia", "T" to "Adevaldo"))
        val linhas = LeitorXlsx.lerPrimeiraAba(bytes.inputStream())
        val resultado = ImportadorIntegrantes.extrair(linhas, emptyList())

        assertEquals(listOf("Aaron Victor", "Graziele Raposo", "Ana Júlia", "Adevaldo"), resultado.novos.map { it.nome })
        assertEquals(listOf(Naipe.BAIXO, Naipe.CONTRALTO, Naipe.SOPRANO, Naipe.TENOR), resultado.novos.map { it.naipe })
        assertEquals(0, resultado.repetidos)
    }

    @Test
    fun naoDuplicaQuemJaEstaCadastrado() {
        val bytes = planilha(listOf("S" to "Ana Júlia", "S" to "ana julia", "T" to "Adevaldo"))
        val jaCadastrados = listOf(Integrante("1", "Adevaldo", Naipe.TENOR))
        val resultado = ImportadorIntegrantes.extrair(LeitorXlsx.lerPrimeiraAba(bytes.inputStream()), jaCadastrados)

        assertEquals(listOf("Ana Júlia"), resultado.novos.map { it.nome })
        assertEquals(2, resultado.repetidos)
    }

    @Test
    fun contaPorNaipe() {
        val bytes = planilha(listOf("B" to "A", "B" to "B", "C" to "C", "T" to "D"))
        val resultado = ImportadorIntegrantes.extrair(LeitorXlsx.lerPrimeiraAba(bytes.inputStream()), emptyList())
        assertEquals(mapOf(Naipe.BAIXO to 2, Naipe.CONTRALTO to 1, Naipe.SOPRANO to 0, Naipe.TENOR to 1), resultado.porNaipe())
    }
}
