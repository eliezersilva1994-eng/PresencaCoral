package com.eliezer.presencacoral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.auth.AuthRepository
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.TipoEvento
import com.eliezer.presencacoral.ui.AppViewModel
import com.eliezer.presencacoral.ui.calendario.CalendarioScreen
import com.eliezer.presencacoral.ui.configuracoes.ConfiguracoesScreen
import com.eliezer.presencacoral.ui.evento.EditarEventoScreen
import com.eliezer.presencacoral.ui.evento.EventoScreen
import com.eliezer.presencacoral.ui.integrantes.IntegrantesScreen
import com.eliezer.presencacoral.ui.login.LoginScreen
import com.eliezer.presencacoral.ui.presenca.PresencaScreen
import com.eliezer.presencacoral.ui.relatorio.RelatorioScreen
import com.eliezer.presencacoral.ui.theme.CoresEvento
import com.eliezer.presencacoral.ui.theme.PresencaCoralTheme

/** Símbolo do coral bem clarinho no canto inferior direito, atrás de todas as telas. */
@Composable
private fun MarcaDagua() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        Image(
            painter = painterResource(R.drawable.logo_coral),
            contentDescription = null,
            colorFilter = ColorFilter.tint(CoresEvento.VozesAgudas),
            alpha = 0.14f, // bem clarinho, como marca d'água
            modifier = Modifier
                .size(260.dp)
                .offset(x = 40.dp, y = 30.dp)
        )
    }
}

private enum class Tela { CALENDARIO, EVENTO, EDITAR, PRESENCA, INTEGRANTES, RELATORIO, CONFIGURACOES }

class MainActivity : ComponentActivity() {

    private val auth = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PresencaCoralTheme {
                var usuario by remember { mutableStateOf(auth.usuarioAtual) }

                // Troca de tela sozinha quando alguém entra ou sai.
                DisposableEffect(Unit) {
                    val parar = auth.observar { usuario = it }
                    onDispose { parar() }
                }

                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MarcaDagua()
                    val atual = usuario
                    if (atual == null) {
                        Box(Modifier.safeDrawingPadding()) { LoginScreen() }
                    } else {
                        // Um ViewModel por usuário: ao trocar de conta, os dados recomeçam do zero.
                        AppLogado(viewModel(key = "app-${atual.uid}"))
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLogado(vm: AppViewModel) {
    var tela by rememberSaveable { mutableStateOf(Tela.CALENDARIO) }
    var eventoId by rememberSaveable { mutableStateOf<String?>(null) }
    val agenda by vm.agenda.collectAsState()
    val integrantes by vm.integrantes.collectAsState()
    val mes by vm.mes.collectAsState()
    val pendentes by vm.pendentes.collectAsState()
    val configAgenda by vm.configAgenda.collectAsState()

    val evento: Evento? = eventoId?.let { vm.eventoPorId(agenda, it) }

    fun editar(e: Evento) { vm.rascunho = e; tela = Tela.EDITAR }

    // Se o evento aberto deixou de existir (ex.: foi excluído), volta para o calendário.
    LaunchedEffect(tela, evento == null) {
        if ((tela == Tela.EVENTO || tela == Tela.PRESENCA) && evento == null && agenda.isNotEmpty()) tela = Tela.CALENDARIO
    }

    when (tela) {
        Tela.CALENDARIO -> CalendarioScreen(
            vm = vm,
            aoAbrirEvento = { eventoId = it.id; tela = Tela.EVENTO },
            aoNovoEvento = { dia ->
                editar(Evento(id = "", data = dia, tipo = TipoEvento.APRESENTACAO))
            },
            aoAbrirIntegrantes = { tela = Tela.INTEGRANTES },
            aoAbrirRelatorio = { tela = Tela.RELATORIO },
            aoAbrirConfiguracoes = { tela = Tela.CONFIGURACOES }
        )

        Tela.EVENTO -> if (evento != null) EventoScreen(
            evento = evento,
            integrantes = integrantes,
            aoVoltar = { tela = Tela.CALENDARIO },
            aoEditar = ::editar,
            aoMarcarPresenca = { tela = Tela.PRESENCA },
            aoExcluir = { vm.excluirEvento(it); tela = Tela.CALENDARIO },
            aoSemEnsaio = { motivo -> vm.semEnsaio(evento.data, motivo) },
            aoRestaurar = { vm.restaurarDia(it) }
        )

        Tela.EDITAR -> {
            val rascunho = vm.rascunho
            if (rascunho == null) {
                LaunchedEffect(Unit) { tela = Tela.CALENDARIO }
            } else {
                EditarEventoScreen(
                    inicial = rascunho,
                    config = configAgenda,
                    aoVoltar = { tela = if (rascunho.id.isBlank()) Tela.CALENDARIO else Tela.EVENTO },
                    aoSalvar = { salvo ->
                        vm.salvarEvento(salvo)
                        if (salvo.id.isBlank()) {
                            tela = Tela.CALENDARIO
                        } else {
                            eventoId = salvo.id
                            tela = Tela.EVENTO
                        }
                    }
                )
            }
        }

        Tela.PRESENCA -> if (evento != null && Agenda.contaPresenca(evento)) PresencaScreen(
            evento = evento,
            integrantes = integrantes,
            presente = { i -> pendentes[vm.chavePendente(evento.id, i.id)] ?: (i.id in evento.presencas) },
            aoAlternar = { vm.alternarPresenca(evento, it) },
            aoVoltar = { tela = Tela.EVENTO }
        )

        Tela.INTEGRANTES -> IntegrantesScreen(aoVoltar = { tela = Tela.CALENDARIO })

        Tela.RELATORIO -> RelatorioScreen(vm, mes, aoVoltar = { tela = Tela.CALENDARIO })

        Tela.CONFIGURACOES -> ConfiguracoesScreen(
            atual = configAgenda,
            email = vm.emailAtual(),
            aoSalvar = { vm.salvarConfigAgenda(it); tela = Tela.CALENDARIO },
            aoSair = vm::sair,
            aoVoltar = { tela = Tela.CALENDARIO }
        )
    }
}
