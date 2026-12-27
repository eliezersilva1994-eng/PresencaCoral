package com.eliezer.presencacoral.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val senha: String = "",
    val carregando: Boolean = false,
    val erro: String? = null,
    val aviso: String? = null
)

class LoginViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun aoMudarEmail(valor: String) = _estado.update { it.copy(email = valor, erro = null, aviso = null) }
    fun aoMudarSenha(valor: String) = _estado.update { it.copy(senha = valor, erro = null, aviso = null) }

    fun entrar() {
        val s = _estado.value
        val problema = validar(s.email, s.senha)
        if (problema != null) {
            _estado.update { it.copy(erro = problema) }
            return
        }
        _estado.update { it.copy(carregando = true, erro = null) }
        viewModelScope.launch {
            try {
                repo.entrar(s.email, s.senha)
                // A troca de tela acontece pelo observador de login na MainActivity.
                _estado.update { it.copy(carregando = false) }
            } catch (e: Exception) {
                _estado.update { it.copy(carregando = false, erro = AuthRepository.mensagemDeErro(e)) }
            }
        }
    }

    fun esqueciSenha() {
        val email = _estado.value.email
        if (!emailValido(email)) {
            _estado.update { it.copy(erro = "Digite seu e-mail para receber o link de redefinição.") }
            return
        }
        viewModelScope.launch {
            try {
                repo.enviarRedefinicaoDeSenha(email)
            } catch (e: Exception) {
                // Por segurança, a mensagem é a mesma mesmo se o e-mail não existir.
            }
            _estado.update { it.copy(aviso = "Se esse e-mail tiver acesso, você vai receber um link para criar uma nova senha.") }
        }
    }

    companion object {
        fun emailValido(email: String): Boolean =
            Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim())

        fun validar(email: String, senha: String): String? = when {
            email.isBlank() -> "Digite seu e-mail."
            !emailValido(email) -> "E-mail inválido."
            senha.isEmpty() -> "Digite sua senha."
            else -> null
        }
    }
}
