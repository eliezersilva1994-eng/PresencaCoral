package com.eliezer.presencacoral.importacao

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Leitor mínimo de planilhas .xlsx, sem bibliotecas externas.
 * Um .xlsx é um arquivo zip com XMLs dentro; aqui lemos só o texto das células
 * da primeira aba.
 */
object LeitorXlsx {

    private const val LIMITE_POR_ARQUIVO = 20L * 1024 * 1024 // proteção contra arquivos gigantes

    /** Lê a primeira aba e devolve: número da linha -> (coluna "A", "B"... -> texto). */
    fun lerPrimeiraAba(entrada: InputStream): Map<Int, Map<String, String>> {
        val arquivos = lerZip(entrada)
        val textos = arquivos["xl/sharedStrings.xml"]?.let { textosCompartilhados(xml(it)) }.orEmpty()
        val caminho = caminhoDaPrimeiraAba(arquivos) ?: error("A planilha não tem nenhuma aba.")
        val aba = arquivos[caminho] ?: error("Não foi possível ler a primeira aba.")
        return celulas(xml(aba), textos)
    }

    private fun lerZip(entrada: InputStream): Map<String, ByteArray> {
        val resultado = mutableMapOf<String, ByteArray>()
        ZipInputStream(entrada).use { zip ->
            while (true) {
                val item = zip.nextEntry ?: break
                val nome = item.name
                val interessa = nome == "xl/workbook.xml" || nome == "xl/_rels/workbook.xml.rels" ||
                    nome == "xl/sharedStrings.xml" || (nome.startsWith("xl/worksheets/") && nome.endsWith(".xml"))
                if (interessa && !item.isDirectory) {
                    val saida = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val lidos = zip.read(buffer)
                        if (lidos < 0) break
                        total += lidos
                        if (total > LIMITE_POR_ARQUIVO) error("Arquivo grande demais para importar.")
                        saida.write(buffer, 0, lidos)
                    }
                    resultado[nome] = saida.toByteArray()
                }
            }
        }
        if ("xl/workbook.xml" !in resultado) error("Esse arquivo não parece ser uma planilha do Excel (.xlsx).")
        return resultado
    }

    private fun xml(bytes: ByteArray): Document {
        val fabrica = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
        }
        return fabrica.newDocumentBuilder().parse(bytes.inputStream())
    }

    /** O Excel guarda cada texto uma vez só, numa lista; as células apontam para a posição. */
    private fun textosCompartilhados(doc: Document): List<String> {
        val itens = doc.getElementsByTagName("si")
        return (0 until itens.length).map { i ->
            val si = itens.item(i) as Element
            val partes = si.getElementsByTagName("t")
            buildString {
                for (j in 0 until partes.length) {
                    val t = partes.item(j)
                    if (t.parentNode?.nodeName != "rPh") append(t.textContent) // ignora guias fonéticas
                }
            }
        }
    }

    private fun caminhoDaPrimeiraAba(arquivos: Map<String, ByteArray>): String? {
        val pasta = xml(arquivos.getValue("xl/workbook.xml"))
        val primeira = pasta.getElementsByTagName("sheet").item(0) as? Element ?: return null
        val idRelacao = primeira.getAttribute("r:id")
        val relacoes = arquivos["xl/_rels/workbook.xml.rels"]?.let(::xml)
        if (relacoes != null) {
            val lista = relacoes.getElementsByTagName("Relationship")
            for (i in 0 until lista.length) {
                val r = lista.item(i) as Element
                if (r.getAttribute("Id") == idRelacao) {
                    val alvo = r.getAttribute("Target")
                    return if (alvo.startsWith("/")) alvo.removePrefix("/") else "xl/$alvo"
                }
            }
        }
        return "xl/worksheets/sheet1.xml"
    }

    private fun celulas(doc: Document, textos: List<String>): Map<Int, Map<String, String>> {
        val resultado = sortedMapOf<Int, MutableMap<String, String>>()
        val lista = doc.getElementsByTagName("c")
        for (i in 0 until lista.length) {
            val c = lista.item(i) as Element
            val ref = c.getAttribute("r")                 // ex.: "B12"
            val coluna = ref.takeWhile { it.isLetter() }
            val linha = ref.dropWhile { it.isLetter() }.toIntOrNull() ?: continue
            val valor = when (c.getAttribute("t")) {
                "s" -> primeiroTexto(c, "v")?.toIntOrNull()?.let { textos.getOrNull(it) }
                "inlineStr" -> primeiroTexto(c, "t")
                else -> primeiroTexto(c, "v")
            }
            if (!valor.isNullOrBlank()) resultado.getOrPut(linha) { mutableMapOf() }[coluna] = valor
        }
        return resultado
    }

    private fun primeiroTexto(e: Element, tag: String): String? =
        e.getElementsByTagName(tag).item(0)?.textContent
}
