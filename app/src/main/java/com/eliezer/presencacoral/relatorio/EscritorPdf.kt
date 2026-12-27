package com.eliezer.presencacoral.relatorio

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.OutputStream
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Gera o PDF do relatório (mesma tabela do Excel), em A4 deitado, usando o gerador nativo do Android. */
object EscritorPdf {

    private const val LARGURA = 842 // A4 deitado, em pontos
    private const val ALTURA = 595
    private const val MARGEM = 24f
    private const val ALTURA_LINHA = 14f
    private const val ALTURA_CABECALHO_EVENTO = 40f
    private const val LARGURA_SIGLA = 16f
    private const val LARGURA_NOME = 150f
    private const val LARGURA_TOTAL = 44f

    private val ptBR = Locale.forLanguageTag("pt-BR")
    private val fmtData = DateTimeFormatter.ofPattern("dd/MM")
    private val fmtDia = DateTimeFormatter.ofPattern("EEE", ptBR)

    fun escrever(r: RelatorioMensal, saida: OutputStream) {
        val pdf = PdfDocument()
        val texto = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 7.5f; color = Color.BLACK }
        val negrito = Paint(texto).apply { typeface = Typeface.DEFAULT_BOLD }
        val linha = Paint().apply { color = Color.rgb(191, 191, 191); strokeWidth = 0.5f }
        val sombra = Paint().apply { color = Color.rgb(242, 242, 242) }
        val marinho = Paint().apply { color = Color.rgb(0x1F, 0x3A, 0x5F) }

        val n = r.colunas.size.coerceAtLeast(1)
        val larguraEvento = (LARGURA - 2 * MARGEM - LARGURA_SIGLA - LARGURA_NOME - LARGURA_TOTAL) / n
        val xEventos = MARGEM + LARGURA_SIGLA + LARGURA_NOME
        val xTotal = xEventos + larguraEvento * r.colunas.size

        val topoTabela = MARGEM + 44f
        val linhasPorPagina = ((ALTURA - topoTabela - ALTURA_CABECALHO_EVENTO - 2 * ALTURA_LINHA - MARGEM) / ALTURA_LINHA).toInt()
        val paginas = r.linhas.chunked(linhasPorPagina.coerceAtLeast(1)).ifEmpty { listOf(emptyList()) }

        paginas.forEachIndexed { numPagina, linhasDaPagina ->
            val pagina = pdf.startPage(PdfDocument.PageInfo.Builder(LARGURA, ALTURA, numPagina + 1).create())
            val c = pagina.canvas

            // Cabeçalho
            c.drawRect(MARGEM, MARGEM, LARGURA - MARGEM, MARGEM + 26f, marinho)
            val titulo = Paint(negrito).apply { textSize = 12f; color = Color.rgb(0xFB, 0xF6, 0xEA) }
            c.drawText("${r.dados.nomeCoral.uppercase()} — Frequência de ${r.titulo}", MARGEM + 8f, MARGEM + 17f, titulo)
            if (r.dados.regente.isNotBlank()) c.drawText("Regente: ${r.dados.regente}", MARGEM, MARGEM + 38f, texto)
            c.drawText("P = Presença", LARGURA - MARGEM - 60f, MARGEM + 38f, texto)

            // Cabeçalho da tabela: data, dia da semana e evento
            var y = topoTabela
            r.colunas.forEachIndexed { i, col ->
                val x = xEventos + i * larguraEvento
                centralizar(c, col.data.format(fmtData), x, larguraEvento, y + 9f, negrito)
                centralizar(c, col.data.format(fmtDia), x, larguraEvento, y + 19f, texto)
                quebrarLinhas(col.rotulo, larguraEvento - 4f, negrito).take(3).forEachIndexed { k, parte ->
                    centralizar(c, parte, x, larguraEvento, y + 30f + k * 8.5f, negrito)
                }
            }
            c.drawText("Evento", MARGEM, y + ALTURA_CABECALHO_EVENTO, negrito)
            centralizar(c, "Presença", xTotal, LARGURA_TOTAL, y + 9f, negrito)
            y += ALTURA_CABECALHO_EVENTO + 6f

            // Linhas dos coralistas
            linhasDaPagina.forEachIndexed { idx, l ->
                if (idx % 2 == 1) c.drawRect(MARGEM, y, xTotal + LARGURA_TOTAL, y + ALTURA_LINHA, sombra)
                val base = y + ALTURA_LINHA - 4f
                c.drawText(l.sigla, MARGEM + 3f, base, negrito)
                c.drawText(cortar(l.nome, LARGURA_NOME - 4f, texto), MARGEM + LARGURA_SIGLA, base, texto)
                l.presencas.forEachIndexed { i, p ->
                    if (p) centralizar(c, "P", xEventos + i * larguraEvento, larguraEvento, base, negrito)
                }
                centralizar(c, l.total.toString(), xTotal, LARGURA_TOTAL, base, negrito)
                c.drawLine(MARGEM, y + ALTURA_LINHA, xTotal + LARGURA_TOTAL, y + ALTURA_LINHA, linha)
                y += ALTURA_LINHA
            }
            // Linhas verticais da grade
            val topoGrade = topoTabela
            for (i in 0..r.colunas.size) {
                val x = xEventos + i * larguraEvento
                c.drawLine(x, topoGrade, x, y, linha)
            }
            c.drawLine(xTotal + LARGURA_TOTAL, topoGrade, xTotal + LARGURA_TOTAL, y, linha)
            c.drawText("Página ${numPagina + 1} de ${paginas.size}", LARGURA - MARGEM - 60f, ALTURA - 12f, texto)

            pdf.finishPage(pagina)
        }
        pdf.writeTo(saida)
        pdf.close()
    }

    private fun centralizar(c: android.graphics.Canvas, s: String, x: Float, largura: Float, y: Float, p: Paint) {
        c.drawText(s, x + (largura - p.measureText(s)) / 2f, y, p)
    }

    private fun cortar(s: String, largura: Float, p: Paint): String {
        if (p.measureText(s) <= largura) return s
        var t = s
        while (t.isNotEmpty() && p.measureText("$t…") > largura) t = t.dropLast(1)
        return "$t…"
    }

    private fun quebrarLinhas(s: String, largura: Float, p: Paint): List<String> {
        val linhas = mutableListOf<String>()
        var atual = ""
        for (palavra in s.split(" ")) {
            val tentativa = if (atual.isEmpty()) palavra else "$atual $palavra"
            if (p.measureText(tentativa) <= largura || atual.isEmpty()) atual = tentativa
            else { linhas += atual; atual = palavra }
        }
        if (atual.isNotEmpty()) linhas += atual
        return linhas.map { cortar(it, largura, p) }
    }
}
