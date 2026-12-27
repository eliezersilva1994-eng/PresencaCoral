package com.eliezer.presencacoral.data

import com.eliezer.presencacoral.auth.aguardar
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/** Dados que aparecem no cabeçalho do relatório. */
data class DadosRelatorio(
    val nomeCoral: String = "CANTORES DO CORAL",
    val regente: String = ""
)

class ConfigRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val doc get() = db.collection("configuracoes").document("relatorio")

    suspend fun carregar(): DadosRelatorio {
        val snap = doc.get().aguardar()
        return DadosRelatorio(
            nomeCoral = snap.getString("nomeCoral") ?: DadosRelatorio().nomeCoral,
            regente = snap.getString("regente").orEmpty()
        )
    }

    suspend fun salvar(dados: DadosRelatorio) {
        doc.set(mapOf("nomeCoral" to dados.nomeCoral, "regente" to dados.regente), SetOptions.merge()).aguardar()
    }
}
