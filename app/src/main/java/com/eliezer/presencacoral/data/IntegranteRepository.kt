package com.eliezer.presencacoral.data

import com.eliezer.presencacoral.auth.aguardar
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class IntegranteRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val colecao get() = db.collection(Integrante.COLECAO)

    /** Todos os integrantes, já na ordem da planilha. Atualiza sozinho quando algo muda. */
    fun observarTodos(): Flow<List<Integrante>> = callbackFlow {
        val registro = colecao.addSnapshotListener { snap, erro ->
            if (erro != null) { close(erro); return@addSnapshotListener }
            val lista = snap?.documents.orEmpty().mapNotNull(Integrante::deDocumento)
            trySend(lista.sortedWith(Integrante.ORDEM_RELATORIO))
        }
        awaitClose { registro.remove() }
    }

    suspend fun adicionar(nome: String, naipe: Naipe) {
        colecao.add(Integrante(nome = nome.trim(), naipe = naipe).paraMapa()).aguardar()
    }

    suspend fun atualizar(integrante: Integrante) {
        colecao.document(integrante.id).set(integrante.paraMapa()).aguardar()
    }

    /** Cadastra vários de uma vez (ex.: a lista inicial do coral). */
    suspend fun importar(integrantes: List<Integrante>) {
        integrantes.chunked(400).forEach { parte ->
            val lote = db.batch()
            parte.forEach { lote.set(colecao.document(), it.paraMapa()) }
            lote.commit().aguardar()
        }
    }
}
