package com.eliezer.presencacoral.importacao

import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.Naipe
import java.text.Normalizer

data class ResultadoImportacao(
    val novos: List<Integrante>,
    val repetidos: Int
) {
    fun porNaipe(): Map<Naipe, Int> = Naipe.entries.associateWith { n -> novos.count { it.naipe == n } }
}

/**
 * Lê a lista de coralistas no formato da planilha de frequência:
 * coluna A com a letra do naipe (B, C, S, T) e coluna B com o nome.
 * Linhas de cabeçalho e linhas vazias são ignoradas.
 */
object ImportadorIntegrantes {

    fun extrair(
        linhas: Map<Int, Map<String, String>>,
        jaCadastrados: List<Integrante>
    ): ResultadoImportacao {
        val vistos = jaCadastrados.map { chave(it.nome) }.toMutableSet()
        val novos = mutableListOf<Integrante>()
        var repetidos = 0

        for ((_, celulas) in linhas.toSortedMap()) {
            val sigla = celulas["A"]?.trim()?.uppercase() ?: continue
            val naipe = Naipe.entries.firstOrNull { it.sigla == sigla } ?: continue
            val nome = celulas["B"]?.let(::limparNome).orEmpty()
            if (nome.isEmpty()) continue

            if (!vistos.add(chave(nome))) {
                repetidos++
                continue
            }
            novos += Integrante(nome = nome, naipe = naipe)
        }
        return ResultadoImportacao(novos.sortedWith(Integrante.ORDEM_RELATORIO), repetidos)
    }

    fun limparNome(nome: String): String = nome.trim().replace(Regex("\\s+"), " ")

    /** Compara nomes sem diferenciar maiúsculas, acentos e espaços extras. */
    fun chave(nome: String): String =
        Normalizer.normalize(limparNome(nome).lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
}
