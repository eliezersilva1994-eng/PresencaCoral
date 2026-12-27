package com.eliezer.presencacoral.ui.integrantes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.IntegranteRepository
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.importacao.ImportadorIntegrantes
import com.eliezer.presencacoral.importacao.LeitorXlsx
import com.eliezer.presencacoral.importacao.ResultadoImportacao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream

class IntegrantesViewModel(
    private val repo: IntegranteRepository = IntegranteRepository()
) : ViewModel() {

    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem: StateFlow<String?> = _mensagem.asStateFlow()

    val integrantes: StateFlow<List<Integrante>> = repo.observarTodos()
        .catch { _mensagem.value = "Não foi possível carregar os integrantes." }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _previaImportacao = MutableStateFlow<ResultadoImportacao?>(null)
    val previaImportacao: StateFlow<ResultadoImportacao?> = _previaImportacao.asStateFlow()

    fun limparMensagem() { _mensagem.value = null }

    fun salvar(original: Integrante?, nome: String, naipe: Naipe, ativo: Boolean) {
        val nomeLimpo = ImportadorIntegrantes.limparNome(nome)
        if (nomeLimpo.isEmpty()) { _mensagem.value = "Digite o nome."; return }
        viewModelScope.launch {
            runCatching {
                if (original == null) repo.adicionar(nomeLimpo, naipe)
                else repo.atualizar(original.copy(nome = nomeLimpo, naipe = naipe, ativo = ativo))
            }.onFailure { _mensagem.value = "Não foi possível salvar. Tente de novo." }
        }
    }

    /** Lê a planilha escolhida e mostra a prévia antes de gravar. */
    fun lerPlanilha(abrir: () -> InputStream?) {
        viewModelScope.launch {
            val resultado = withContext(Dispatchers.IO) {
                runCatching {
                    val linhas = abrir()?.use(LeitorXlsx::lerPrimeiraAba) ?: error("Não foi possível abrir o arquivo.")
                    ImportadorIntegrantes.extrair(linhas, integrantes.value)
                }
            }
            resultado
                .onSuccess {
                    if (it.novos.isEmpty()) _mensagem.value = "Nenhum integrante novo encontrado na planilha."
                    else _previaImportacao.value = it
                }
                .onFailure { _mensagem.value = it.message ?: "Não foi possível ler a planilha." }
        }
    }

    fun cancelarImportacao() { _previaImportacao.value = null }

    fun confirmarImportacao() {
        val previa = _previaImportacao.value ?: return
        _previaImportacao.value = null
        viewModelScope.launch {
            runCatching { repo.importar(previa.novos) }
                .onSuccess { _mensagem.value = "${previa.novos.size} integrantes importados." }
                .onFailure { _mensagem.value = "Não foi possível importar. Tente de novo." }
        }
    }
}
