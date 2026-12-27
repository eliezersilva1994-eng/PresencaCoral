package com.eliezer.presencacoral.data

import com.eliezer.presencacoral.agenda.ConfigAgenda
import com.eliezer.presencacoral.agenda.Recesso
import com.eliezer.presencacoral.auth.aguardar
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.LocalDate
import java.time.LocalTime

/** Dados que aparecem no cabeçalho do relatório. */
data class DadosRelatorio(
    val nomeCoral: String = "CANTORES DO CORAL",
    val regente: String = ""
)

/**
 * Versão mais nova do app, cadastrada à mão no console do Firebase
 * (coleção "configuracoes", documento "app": campos "versao" e "link").
 */
data class VersaoApp(val versao: Long, val link: String)

/** Configurações gerais, guardadas na coleção "configuracoes" do Firestore. */
class ConfigRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val colecao get() = db.collection("configuracoes")

    // ---------- Relatório ----------

    suspend fun carregar(): DadosRelatorio {
        val snap = colecao.document("relatorio").get().aguardar()
        return DadosRelatorio(
            nomeCoral = snap.getString("nomeCoral") ?: DadosRelatorio().nomeCoral,
            regente = snap.getString("regente").orEmpty()
        )
    }

    suspend fun salvar(dados: DadosRelatorio) {
        colecao.document("relatorio")
            .set(mapOf("nomeCoral" to dados.nomeCoral, "regente" to dados.regente), SetOptions.merge())
            .aguardar()
    }

    // ---------- Agenda ----------

    fun observarAgenda(): Flow<ConfigAgenda> = callbackFlow {
        val registro = colecao.document("agenda").addSnapshotListener { snap, erro ->
            if (erro != null) { close(erro); return@addSnapshotListener }
            trySend(snap?.takeIf { it.exists() }?.let(::agendaDe) ?: ConfigAgenda.PADRAO)
        }
        awaitClose { registro.remove() }
    }

    suspend fun salvarAgenda(c: ConfigAgenda) {
        val dados = mapOf(
            "inicioEnsaios" to c.inicioEnsaios.toString(),
            "fimEnsaios" to c.fimEnsaios?.toString(),
            "inicio" to c.inicio.toString(),
            "fim" to c.fim.toString(),
            "local" to c.local,
            "recessos" to c.recessos.map { mapOf("inicio" to it.inicio.toString(), "fim" to it.fim.toString(), "nome" to it.nome) }
        )
        colecao.document("agenda").set(dados).aguardar()
    }

    @Suppress("UNCHECKED_CAST")
    private fun agendaDe(doc: DocumentSnapshot): ConfigAgenda {
        val p = ConfigAgenda.PADRAO
        fun data(campo: String) = doc.getString(campo)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        fun hora(campo: String) = doc.getString(campo)?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        val recessos = (doc.get("recessos") as? List<Map<String, Any?>>).orEmpty().mapNotNull { m ->
            val ini = (m["inicio"] as? String)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val fim = (m["fim"] as? String)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            if (ini == null || fim == null) null else Recesso(ini, fim, m["nome"] as? String ?: "")
        }
        return ConfigAgenda(
            inicioEnsaios = data("inicioEnsaios") ?: p.inicioEnsaios,
            fimEnsaios = data("fimEnsaios"),
            inicio = hora("inicio") ?: p.inicio,
            fim = hora("fim") ?: p.fim,
            local = doc.getString("local")?.ifBlank { null } ?: p.local,
            recessos = recessos.sortedBy { it.inicio }
        )
    }

    // ---------- Versão do app ----------

    fun observarVersao(): Flow<VersaoApp?> = callbackFlow {
        val registro = colecao.document("app").addSnapshotListener { snap, erro ->
            if (erro != null) { trySend(null); return@addSnapshotListener }
            val versao = snap?.getLong("versao")
            val link = snap?.getString("link")
            trySend(if (versao != null && !link.isNullOrBlank()) VersaoApp(versao, link) else null)
        }
        awaitClose { registro.remove() }
    }
}
