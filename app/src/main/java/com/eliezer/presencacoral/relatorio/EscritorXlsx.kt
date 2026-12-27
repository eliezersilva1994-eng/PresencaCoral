package com.eliezer.presencacoral.relatorio

import java.io.OutputStream
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Gera o .xlsx do relatório sem bibliotecas externas.
 * Layout igual ao da planilha do coral:
 *  linha 2: nome do coral, datas (dd/mm) e "Presença"
 *  linha 3: regente, dia da semana e a legenda "P = Presença"
 *  linha 4: "Evento" e o nome de cada evento
 *  linhas 5+: letra do naipe, nome, "P" e o total (fórmula CONT.SE)
 */
object EscritorXlsx {

    // Índices dos estilos definidos em styles.xml (ordem de <cellXfs>)
    private const val E_NORMAL = 0
    private const val E_NEGRITO = 1
    private const val E_DATA = 2
    private const val E_DIA = 3
    private const val E_EVENTO = 4
    private const val E_NOME = 5
    private const val E_P = 6
    private const val E_SIGLA = 7
    private const val E_TOTAL = 8
    private const val SOMBRA = 4 // cada estilo de linha tem uma versão sombreada logo depois (+4)

    fun escrever(relatorio: RelatorioMensal, saida: OutputStream) {
        ZipOutputStream(saida).use { zip ->
            fun arquivo(nome: String, conteudo: String) {
                zip.putNextEntry(ZipEntry(nome))
                zip.write(conteudo.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            arquivo("[Content_Types].xml", TIPOS)
            arquivo("_rels/.rels", RELS)
            arquivo("xl/workbook.xml", pasta(nomeDaAba(relatorio)))
            arquivo("xl/_rels/workbook.xml.rels", RELS_PASTA)
            arquivo("xl/styles.xml", ESTILOS)
            arquivo("xl/worksheets/sheet1.xml", aba(relatorio))
        }
    }

    fun nomeDaAba(r: RelatorioMensal): String = "${RelatorioMensal.nomeDoMes(r.mes)}${r.mes.year % 100}"

    private fun aba(r: RelatorioMensal): String {
        val n = r.colunas.size
        val colTotal = coluna(3 + n)          // C = primeira data
        val ultimaData = if (n > 0) coluna(2 + n) else "C"
        val linhas = StringBuilder()

        // Linha 2: título, datas e "Presença"
        linhas.append(linha(2, buildList {
            add(texto("B2", r.dados.nomeCoral.uppercase(), E_NEGRITO))
            r.colunas.forEachIndexed { i, c -> add(numero("${coluna(3 + i)}2", serial(c.data), E_DATA)) }
            add(texto("${colTotal}2", "Presença", E_NEGRITO))
        }))
        // Linha 3: regente, dia da semana (fórmula =C2 mostrada como "seg") e legenda
        linhas.append(linha(3, buildList {
            if (r.dados.regente.isNotBlank()) add(texto("B3", "Regente: ${r.dados.regente}", E_NORMAL))
            r.colunas.forEachIndexed { i, c ->
                val col = coluna(3 + i)
                add("""<c r="${col}3" s="$E_DIA"><f>${col}2</f><v>${serial(c.data)}</v></c>""")
            }
            add(texto("${colTotal}3", "P = Presença", E_NORMAL))
        }))
        // Linha 4: nomes dos eventos
        linhas.append(linha(4, buildList {
            add(texto("A4", "Evento", E_NEGRITO))
            r.colunas.forEachIndexed { i, c -> add(texto("${coluna(3 + i)}4", c.rotulo, E_EVENTO)) }
        }, altura = 48.0))
        // Coralistas
        r.linhas.forEachIndexed { idx, l ->
            val num = 5 + idx
            val s = if (idx % 2 == 1) SOMBRA else 0
            linhas.append(linha(num, buildList {
                add(texto("A$num", l.sigla, E_SIGLA + s))
                add(texto("B$num", l.nome, E_NOME + s))
                l.presencas.forEachIndexed { i, p ->
                    val ref = "${coluna(3 + i)}$num"
                    add(if (p) texto(ref, "P", E_P + s) else """<c r="$ref" s="${E_P + s}"/>""")
                }
                val formula = if (n > 0) "COUNTIF(C$num:$ultimaData$num,&quot;P&quot;)" else "0"
                add("""<c r="$colTotal$num" s="${E_TOTAL + s}"><f>$formula</f><v>${l.total}</v></c>""")
            }))
        }

        val larguras = buildString {
            append("""<col min="1" max="1" width="4" customWidth="1"/>""")
            append("""<col min="2" max="2" width="34" customWidth="1"/>""")
            if (n > 0) append("""<col min="3" max="${2 + n}" width="14" customWidth="1"/>""")
            append("""<col min="${3 + n}" max="${3 + n}" width="13" customWidth="1"/>""")
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheetViews><sheetView workbookViewId="0"><pane xSplit="2" ySplit="4" topLeftCell="C5" activePane="bottomRight" state="frozen"/></sheetView></sheetViews>
<cols>$larguras</cols>
<sheetData>$linhas</sheetData>
<pageMargins left="0.4" right="0.4" top="0.5" bottom="0.5" header="0.3" footer="0.3"/>
<pageSetup orientation="landscape" paperSize="9"/>
</worksheet>"""
    }

    private fun linha(num: Int, celulas: List<String>, altura: Double? = null): String {
        val ht = altura?.let { """ ht="$it" customHeight="1"""" }.orEmpty()
        return """<row r="$num"$ht>${celulas.joinToString("")}</row>"""
    }

    private fun texto(ref: String, valor: String, estilo: Int) =
        """<c r="$ref" s="$estilo" t="inlineStr"><is><t xml:space="preserve">${escapar(valor)}</t></is></c>"""

    private fun numero(ref: String, valor: Long, estilo: Int) = """<c r="$ref" s="$estilo"><v>$valor</v></c>"""

    /** Datas no Excel são o número de dias desde 30/12/1899. */
    fun serial(data: LocalDate): Long = ChronoUnit.DAYS.between(LocalDate.of(1899, 12, 30), data)

    /** 1 -> A, 2 -> B, ..., 27 -> AA */
    fun coluna(numero: Int): String {
        var n = numero
        val sb = StringBuilder()
        while (n > 0) {
            val resto = (n - 1) % 26
            sb.insert(0, ('A' + resto))
            n = (n - 1) / 26
        }
        return sb.toString()
    }

    private fun escapar(s: String) = s
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun pasta(nomeAba: String) = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="${escapar(nomeAba)}" sheetId="1" r:id="rId1"/></sheets>
<calcPr calcId="191029" fullCalcOnLoad="1"/>
</workbook>"""

    private const val TIPOS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

    private const val RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val RELS_PASTA = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    // Fontes: 0 normal, 1 negrito. Preenchimentos: 0 e 1 obrigatórios, 2 cinza das linhas pares.
    // Bordas: 0 nenhuma, 1 fina.
    private const val ESTILOS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<numFmts count="2"><numFmt numFmtId="164" formatCode="dd/mm"/><numFmt numFmtId="165" formatCode="[&#36;-416]ddd"/></numFmts>
<fonts count="2"><font><sz val="11"/><name val="Arial"/></font><font><b/><sz val="11"/><name val="Arial"/></font></fonts>
<fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FFF2F2F2"/><bgColor indexed="64"/></patternFill></fill></fills>
<borders count="2"><border><left/><right/><top/><bottom/><diagonal/></border><border><left style="thin"><color rgb="FFBFBFBF"/></left><right style="thin"><color rgb="FFBFBFBF"/></right><top style="thin"><color rgb="FFBFBFBF"/></top><bottom style="thin"><color rgb="FFBFBFBF"/></bottom><diagonal/></border></borders>
<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
<cellXfs count="13">
<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
<xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
<xf numFmtId="164" fontId="1" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="165" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="0" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
<xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1"/>
<xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="0" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="0" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="0" fontId="0" fillId="2" borderId="1" xfId="0" applyFill="1" applyBorder="1"/>
<xf numFmtId="0" fontId="0" fillId="2" borderId="1" xfId="0" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
<xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center"/></xf>
</cellXfs>
<cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>
</styleSheet>"""
}
