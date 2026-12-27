package com.eliezer.presencacoral.data

import com.google.firebase.firestore.DocumentSnapshot
import java.time.LocalDate
import java.time.LocalTime

enum class TipoEvento { ENSAIO, APRESENTACAO, SEM_ENSAIO }

enum class MotivoSemEnsaio(val rotulo: String) {
    RECESSO("Recesso"), FERIADO("Feriado"), FOLGA("Folga")
}

/** Uma marcação de presença: o código da planilha, quem marcou e quando. */
data class Marcacao(
    val codigo: String = "P",
    val marcadoPor: String = "",
    val hora: String = ""
)

/**
 * Qualquer coisa que aparece no calendário: ensaio, apresentação ou dia sem ensaio.
 *
 * Os ensaios da semana base não ficam gravados: o app os calcula. Eles só viram
 * documento (com o id "{data}-base") quando alguém marca presença ou altera o dia.
 */
data class Evento(
    val id: String,
    val data: LocalDate,
    val tipo: TipoEvento,
    val naipes: Set<Naipe> = emptySet(),
    val titulo: String = "",
    val inicio: LocalTime? = null,
    val fim: LocalTime? = null,
    val local: String = "",
    val roupa: String = "",
    val repertorio: List<String> = emptyList(),
    val horarios: Map<String, String> = emptyMap(), // ex.: "Chegada" -> "18:00"
    val motivo: MotivoSemEnsaio? = null,
    val cancelado: Boolean = false,
    val presencas: Map<String, Marcacao> = emptyMap(), // id do integrante -> marcação
    val gravado: Boolean = false // true quando veio do banco (e não calculado pela semana base)
) {
    val ehBase: Boolean get() = id == idBase(data)

    fun paraMapa(): Map<String, Any?> = mapOf(
        "data" to data.toString(),
        "tipo" to tipo.name,
        "naipes" to naipes.sortedBy { it.ordinal }.map { it.name },
        "titulo" to titulo,
        "inicio" to inicio?.toString(),
        "fim" to fim?.toString(),
        "local" to local,
        "roupa" to roupa,
        "repertorio" to repertorio,
        "horarios" to horarios,
        "motivo" to motivo?.name,
        "cancelado" to cancelado
    )

    companion object {
        const val COLECAO = "eventos"

        // Nomes dos horários de uma apresentação
        const val HORA_CHEGADA = "Chegada"
        const val HORA_MONTAGEM = "Montagem do equipamento"
        const val HORA_ENSAIO = "Ensaio do coro"

        fun idBase(data: LocalDate) = "$data-base"

        @Suppress("UNCHECKED_CAST")
        fun deDocumento(doc: DocumentSnapshot): Evento? {
            val data = doc.getString("data")?.let(LocalDate::parse) ?: return null
            val tipo = runCatching { TipoEvento.valueOf(doc.getString("tipo") ?: "") }.getOrNull() ?: return null
            val naipes = (doc.get("naipes") as? List<String>).orEmpty().mapNotNull(Naipe::deTexto).toSet()
            val presencas = (doc.get("presencas") as? Map<String, Map<String, Any?>>).orEmpty()
                .mapValues { (_, m) ->
                    Marcacao(
                        codigo = m["codigo"] as? String ?: "P",
                        marcadoPor = m["marcadoPor"] as? String ?: "",
                        hora = m["hora"] as? String ?: ""
                    )
                }
            return Evento(
                id = doc.id,
                data = data,
                tipo = tipo,
                naipes = naipes,
                titulo = doc.getString("titulo").orEmpty(),
                inicio = doc.getString("inicio")?.let(LocalTime::parse),
                fim = doc.getString("fim")?.let(LocalTime::parse),
                local = doc.getString("local").orEmpty(),
                roupa = doc.getString("roupa").orEmpty(),
                repertorio = (doc.get("repertorio") as? List<String>).orEmpty(),
                horarios = (doc.get("horarios") as? Map<String, String>).orEmpty(),
                motivo = doc.getString("motivo")?.let { m -> MotivoSemEnsaio.entries.firstOrNull { it.name == m } },
                cancelado = doc.getBoolean("cancelado") ?: false,
                presencas = presencas,
                gravado = true
            )
        }
    }
}
