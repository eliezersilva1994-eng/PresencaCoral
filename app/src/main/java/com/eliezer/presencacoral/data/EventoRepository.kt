package com.eliezer.presencacoral.data

import com.eliezer.presencacoral.auth.aguardar
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.LocalDate
import java.time.LocalTime

class EventoRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val colecao get() = db.collection(Evento.COLECAO)

    /**
     * Eventos gravados entre duas datas (inclusive). As datas são texto ISO
     * ("2026-11-03"), então a comparação de texto já respeita a ordem.
     */
    fun observarPeriodo(inicio: LocalDate, fim: LocalDate): Flow<List<Evento>> = callbackFlow {
        val registro = colecao
            .whereGreaterThanOrEqualTo("data", inicio.toString())
            .whereLessThanOrEqualTo("data", fim.toString())
            .addSnapshotListener { snap, erro ->
                if (erro != null) { close(erro); return@addSnapshotListener }
                trySend(snap?.documents.orEmpty().mapNotNull(Evento::deDocumento))
            }
        awaitClose { registro.remove() }
    }

    /** Busca uma vez (sem ficar observando) os eventos gravados entre duas datas. */
    suspend fun buscarPeriodo(inicio: LocalDate, fim: LocalDate): List<Evento> =
        colecao
            .whereGreaterThanOrEqualTo("data", inicio.toString())
            .whereLessThanOrEqualTo("data", fim.toString())
            .get().aguardar()
            .documents.mapNotNull(Evento::deDocumento)

    /** Cria ou altera um evento. As presenças já marcadas são mantidas. */
    suspend fun salvar(evento: Evento): String {
        val doc = if (evento.id.isBlank()) colecao.document() else colecao.document(evento.id)
        doc.set(evento.paraMapa(), SetOptions.merge()).aguardar()
        return doc.id
    }

    /** Apaga um evento gravado. Para tirar o ensaio da semana base, use [marcarSemEnsaio]. */
    suspend fun excluir(eventoId: String) {
        colecao.document(eventoId).delete().aguardar()
    }

    /** Troca o ensaio da semana base de uma data por recesso, feriado ou folga. */
    suspend fun marcarSemEnsaio(data: LocalDate, motivo: MotivoSemEnsaio) {
        salvar(Evento(id = Evento.idBase(data), data = data, tipo = TipoEvento.SEM_ENSAIO, motivo = motivo))
    }

    /**
     * Marca a presença. Se o evento ainda for só o ensaio calculado da semana base,
     * ele é gravado no banco nesse momento.
     */
    suspend fun marcarPresenca(evento: Evento, integranteId: String, marcadoPor: String, codigo: String = "P") {
        val marcacao = mapOf(
            "codigo" to codigo,
            "marcadoPor" to marcadoPor,
            "hora" to LocalTime.now().withNano(0).toString()
        )
        val presenca = mapOf("presencas" to mapOf(integranteId to marcacao))
        // Se o evento já está gravado, mexe só na presença, sem sobrescrever o resto.
        val dados = if (evento.gravado) presenca else evento.paraMapa() + presenca
        colecao.document(evento.id).set(dados, SetOptions.merge()).aguardar()
    }

    suspend fun desmarcarPresenca(eventoId: String, integranteId: String) {
        colecao.document(eventoId)
            .update(FieldPath.of("presencas", integranteId), FieldValue.delete())
            .aguardar()
    }
}
