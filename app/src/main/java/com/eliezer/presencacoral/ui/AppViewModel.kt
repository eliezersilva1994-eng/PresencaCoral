package com.eliezer.presencacoral.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.agenda.AgendaPadrao
import com.eliezer.presencacoral.agenda.ConfigAgenda
import com.eliezer.presencacoral.auth.AuthRepository
import com.eliezer.presencacoral.data.ConfigRepository
import com.eliezer.presencacoral.data.DadosRelatorio
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.EventoRepository
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.IntegranteRepository
import com.eliezer.presencacoral.data.MotivoSemEnsaio
import com.eliezer.presencacoral.data.VersaoApp
import com.eliezer.presencacoral.relatorio.RelatorioMensal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/** Estado compartilhado pelas telas depois do login: mês visível, agenda e integrantes. */
@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val eventos: EventoRepository = EventoRepository(),
    integrantesRepo: IntegranteRepository = IntegranteRepository(),
    private val config: ConfigRepository = ConfigRepository(),
    private val auth: AuthRepository = AuthRepository()
) : ViewModel() {

    private val hoje: LocalDate = LocalDate.now()

    private val _mes = MutableStateFlow(YearMonth.from(maxOf(hoje, AgendaPadrao.inicioDosEnsaios)))
    val mes: StateFlow<YearMonth> = _mes.asStateFlow()

    private val _dia = MutableStateFlow(maxOf(hoje, AgendaPadrao.inicioDosEnsaios))
    val diaSelecionado: StateFlow<LocalDate> = _dia.asStateFlow()

    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem: StateFlow<String?> = _mensagem.asStateFlow()

    /** Evento sendo criado ou editado (a tela de edição lê daqui). */
    var rascunho: Evento? = null

    // Busca uma semana antes e depois do mês, para a mensagem da semana que cruza meses.
    private fun inicioDaJanela(m: YearMonth) = m.atDay(1).minusDays(7)
    private fun fimDaJanela(m: YearMonth) = m.atEndOfMonth().plusDays(7)

    private val gravados: StateFlow<List<Evento>> = _mes
        .flatMapLatest { m ->
            eventos.observarPeriodo(inicioDaJanela(m), fimDaJanela(m))
                .catch { _mensagem.value = "Não foi possível carregar a agenda."; emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Todos os eventos da janela do mês (gravados + semana base), por dia. */
    /** Período de ensaios, recessos, horário e local padrão (tela Configurações). */
    val configAgenda: StateFlow<ConfigAgenda> = config.observarAgenda()
        .catch { emit(ConfigAgenda.PADRAO) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ConfigAgenda.PADRAO)

    /** Versão mais nova publicada (para avisar que há atualização). */
    val versaoPublicada: StateFlow<VersaoApp?> = config.observarVersao()
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val agenda: StateFlow<Map<LocalDate, List<Evento>>> = combine(_mes, gravados, configAgenda) { m, g, c ->
        Agenda.eventosDoPeriodo(inicioDaJanela(m), fimDaJanela(m), g, c).groupBy { it.data }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val integrantes: StateFlow<List<Integrante>> = integrantesRepo.observarTodos()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun eventoPorId(agenda: Map<LocalDate, List<Evento>>, id: String): Evento? =
        agenda.values.asSequence().flatten().firstOrNull { it.id == id }

    fun limparMensagem() { _mensagem.value = null }

    fun mudarMes(delta: Long) {
        val novo = _mes.value.plusMonths(delta)
        _mes.value = novo
        _dia.value = if (YearMonth.from(hoje) == novo) hoje else novo.atDay(1)
    }

    fun selecionarDia(dia: LocalDate) { _dia.value = dia }

    private fun executar(sucesso: String? = null, bloco: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { bloco() }
                .onSuccess { if (sucesso != null) _mensagem.value = sucesso }
                .onFailure { _mensagem.value = "Não foi possível salvar. Confira a internet e tente de novo." }
        }
    }

    fun salvarEvento(e: Evento) = executar("Salvo.") { eventos.salvar(e) }

    fun salvarConfigAgenda(c: ConfigAgenda) = executar("Configurações salvas.") { config.salvarAgenda(c) }

    /**
     * Repete nesta semana as alterações da semana anterior (ensaios mudados,
     * apresentações, dias sem ensaio). Dias desta semana que já foram alterados não são mexidos,
     * e as presenças não são copiadas.
     */
    fun copiarSemanaAnterior(segunda: LocalDate) {
        viewModelScope.launch {
            runCatching {
                val anterior = segunda.minusDays(7)
                val origem = eventos.buscarPeriodo(anterior, anterior.plusDays(6))
                val ocupados = eventos.buscarPeriodo(segunda, segunda.plusDays(6)).map { it.data }.toSet()
                val copias = origem
                    .filter { it.data.plusDays(7) !in ocupados }
                    .map { e ->
                        val nova = e.data.plusDays(7)
                        e.copy(
                            id = if (e.ehBase) Evento.idBase(nova) else "",
                            data = nova,
                            presencas = emptyMap(),
                            cancelado = false,
                            gravado = false
                        )
                    }
                copias.forEach { eventos.salvar(it) }
                copias.size
            }.onSuccess { n ->
                _mensagem.value = if (n == 0) "A semana anterior não tem alterações para copiar." else "Semana copiada ($n eventos)."
            }.onFailure { _mensagem.value = "Não foi possível copiar a semana. Confira a internet." }
        }
    }

    fun excluirEvento(e: Evento) = executar("Excluído.") { eventos.excluir(e.id) }

    /** Tira o ensaio da semana base de um dia (recesso, feriado ou folga). */
    fun semEnsaio(data: LocalDate, motivo: MotivoSemEnsaio) =
        executar("Dia marcado como ${motivo.rotulo.lowercase()}.") { eventos.marcarSemEnsaio(data, motivo) }

    /** Desfaz a alteração do dia e volta ao que a semana base prevê. */
    fun restaurarDia(e: Evento) = executar("O dia voltou para a semana base.") { eventos.excluir(e.id) }

    // Presenças tocadas que ainda estão sendo gravadas ("evento|integrante" -> presente?).
    // A tela mostra este valor na hora, sem esperar o banco, e as gravações vão uma de cada vez.
    private val _pendentes = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val pendentes: StateFlow<Map<String, Boolean>> = _pendentes.asStateFlow()
    private val filaDePresencas = Mutex()

    fun chavePendente(eventoId: String, integranteId: String) = "$eventoId|$integranteId"

    fun alternarPresenca(e: Evento, integrante: Integrante) {
        val chave = chavePendente(e.id, integrante.id)
        val atual = _pendentes.value[chave] ?: (integrante.id in e.presencas)
        val desejado = !atual
        _pendentes.update { it + (chave to desejado) }
        viewModelScope.launch {
            filaDePresencas.withLock {
                // Se a pessoa tocou de novo enquanto esperava, grava só o último estado.
                if (_pendentes.value[chave] != desejado) return@withLock
                runCatching {
                    if (desejado) eventos.marcarPresenca(e, integrante.id, auth.usuarioAtual?.email.orEmpty())
                    else eventos.desmarcarPresenca(e.id, integrante.id)
                }.onFailure { _mensagem.value = "Não foi possível salvar a presença. Confira a internet." }
                _pendentes.update { if (it[chave] == desejado) it - chave else it }
            }
        }
    }

    suspend fun carregarDadosRelatorio(): DadosRelatorio = runCatching { config.carregar() }.getOrDefault(DadosRelatorio())

    suspend fun montarRelatorio(mes: YearMonth, dados: DadosRelatorio, soAteHoje: Boolean): RelatorioMensal {
        runCatching { config.salvar(dados) }
        val gravadosDoMes = eventos.buscarPeriodo(mes.atDay(1), mes.atEndOfMonth())
        return RelatorioMensal.montar(
            mes, dados, gravadosDoMes, integrantes.value,
            // "Só até hoje" só faz sentido no mês atual; meses passados e futuros saem completos.
            ate = if (soAteHoje && mes == YearMonth.from(hoje)) hoje else mes.atEndOfMonth(),
            config = configAgenda.value
        )
    }

    fun emailAtual(): String = auth.usuarioAtual?.email.orEmpty()

    fun sair() = auth.sair()
}
