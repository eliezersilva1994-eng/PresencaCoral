package com.eliezer.presencacoral.data

import com.google.firebase.firestore.DocumentSnapshot

/**
 * Coralista. Guardamos só o nome e o naipe.
 * Quem sai do coral fica inativo, para não sumir dos relatórios antigos.
 */
data class Integrante(
    val id: String = "",
    val nome: String,
    val naipe: Naipe,
    val ativo: Boolean = true
) {
    fun paraMapa(): Map<String, Any> = mapOf(
        "nome" to nome,
        "naipe" to naipe.name,
        "ativo" to ativo
    )

    companion object {
        const val COLECAO = "integrantes"

        fun deDocumento(doc: DocumentSnapshot): Integrante? {
            val nome = doc.getString("nome") ?: return null
            val naipe = Naipe.deTexto(doc.getString("naipe")) ?: return null
            return Integrante(doc.id, nome, naipe, doc.getBoolean("ativo") ?: true)
        }

        /** Ordem da planilha: por naipe (B, C, S, T) e, dentro dele, alfabética. */
        val ORDEM_RELATORIO: Comparator<Integrante> =
            compareBy<Integrante> { it.naipe.ordinal }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.nome }
    }
}
