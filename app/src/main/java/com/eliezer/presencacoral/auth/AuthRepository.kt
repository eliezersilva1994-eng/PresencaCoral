package com.eliezer.presencacoral.auth

import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Acesso ao login do Firebase. As contas são criadas pelo administrador no console. */
class AuthRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    val usuarioAtual: FirebaseUser? get() = auth.currentUser

    suspend fun entrar(email: String, senha: String) {
        auth.signInWithEmailAndPassword(email.trim(), senha).aguardar()
    }

    suspend fun enviarRedefinicaoDeSenha(email: String) {
        auth.sendPasswordResetEmail(email.trim()).aguardar()
    }

    fun sair() = auth.signOut()

    /** Observa entradas e saídas, para a tela trocar sozinha. */
    fun observar(aoMudar: (FirebaseUser?) -> Unit): () -> Unit {
        val listener = FirebaseAuth.AuthStateListener { aoMudar(it.currentUser) }
        auth.addAuthStateListener(listener)
        return { auth.removeAuthStateListener(listener) }
    }

    companion object {
        /** Traduz os erros do Firebase para mensagens em português. */
        fun mensagemDeErro(erro: Throwable): String = when (erro) {
            is FirebaseAuthInvalidUserException,
            is FirebaseAuthInvalidCredentialsException -> "E-mail ou senha incorretos."
            is FirebaseNetworkException -> "Sem conexão com a internet. Tente de novo."
            is FirebaseTooManyRequestsException -> "Muitas tentativas. Aguarde alguns minutos."
            else -> "Não foi possível entrar. Tente de novo."
        }
    }
}

/** Espera uma Task do Firebase terminar, sem travar a tela. */
suspend fun <T> Task<T>.aguardar(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        val erro = task.exception
        when {
            erro != null -> cont.resumeWithException(erro)
            task.isCanceled -> cont.cancel()
            else -> cont.resume(task.result)
        }
    }
}
