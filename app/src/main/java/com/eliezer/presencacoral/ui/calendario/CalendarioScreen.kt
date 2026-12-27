package com.eliezer.presencacoral.ui.calendario

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.agenda.AgendaPadrao
import com.eliezer.presencacoral.compartilhar.Compartilhar
import com.eliezer.presencacoral.compartilhar.Mensagens
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.TipoEvento
import com.eliezer.presencacoral.relatorio.RelatorioMensal
import com.eliezer.presencacoral.ui.AppViewModel
import com.eliezer.presencacoral.ui.comum.BarraSuperior
import com.eliezer.presencacoral.ui.comum.BotaoIcone
import com.eliezer.presencacoral.ui.comum.Icone
import com.eliezer.presencacoral.ui.comum.corDoEvento
import com.eliezer.presencacoral.ui.comum.rotuloComEstado
import com.eliezer.presencacoral.ui.theme.CoresEvento
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBR = Locale.forLanguageTag("pt-BR")
private val formatoDia = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", ptBR)

@Composable
fun CalendarioScreen(
    vm: AppViewModel,
    aoAbrirEvento: (Evento) -> Unit,
    aoNovoEvento: (LocalDate) -> Unit,
    aoAbrirIntegrantes: () -> Unit,
    aoAbrirRelatorio: () -> Unit,
    aoAbrirConfiguracoes: () -> Unit
) {
    val mes by vm.mes.collectAsState()
    val dia by vm.diaSelecionado.collectAsState()
    val agenda by vm.agenda.collectAsState()
    val mensagem by vm.mensagem.collectAsState()
    val contexto = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val publicada by vm.versaoPublicada.collectAsState()
    val versaoInstalada = remember {
        runCatching {
            PackageInfoCompat.getLongVersionCode(contexto.packageManager.getPackageInfo(contexto.packageName, 0))
        }.getOrDefault(Long.MAX_VALUE)
    }
    var confirmarCopia by remember { mutableStateOf(false) }

    LaunchedEffect(mensagem) {
        mensagem?.let { snackbar.showSnackbar(it); vm.limparMensagem() }
    }

    Scaffold(
        containerColor = Color.Transparent, // deixa aparecer a marca d'água do fundo
        topBar = {
            BarraSuperior("Coral") {
                BotaoIcone(R.drawable.ic_pessoas, "Integrantes", aoAbrirIntegrantes)
                BotaoIcone(R.drawable.ic_relatorio, "Relatório mensal", aoAbrirRelatorio)
                BotaoIcone(R.drawable.ic_configuracoes, "Configurações", aoAbrirConfiguracoes)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { aoNovoEvento(dia) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) { Icone(R.drawable.ic_adicionar, "Novo evento no dia selecionado") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { espaco ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(espaco)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            publicada?.takeIf { it.versao > versaoInstalada }?.let { nova ->
                AvisoNovaVersao { contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(nova.link))) }
                Spacer(Modifier.height(8.dp))
            }
            CabecalhoMes(mes, aoAnterior = { vm.mudarMes(-1) }, aoProximo = { vm.mudarMes(1) })
            GradeDoMes(mes, dia, agenda, aoSelecionar = vm::selecionarDia)
            Spacer(Modifier.height(8.dp))
            Legenda()
            Spacer(Modifier.height(16.dp))

            val doDia = agenda[dia].orEmpty()
            Text(
                formatoDia.format(dia).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = {
                    val segunda = AgendaPadrao.inicioDaSemana(dia)
                    val semana = (0L..6L).flatMap { agenda[segunda.plusDays(it)].orEmpty() }
                    Compartilhar.texto(contexto, Mensagens.daSemana(segunda, semana))
                }) {
                    Icone(R.drawable.ic_compartilhar, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enviar semana")
                }
                TextButton(onClick = { confirmarCopia = true }) { Text("Copiar semana anterior") }
            }
            Spacer(Modifier.height(8.dp))
            if (doDia.isEmpty()) {
                Text(
                    "Nenhuma atividade neste dia. Toque em + para adicionar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            doDia.forEach { e ->
                CartaoEvento(e) { aoAbrirEvento(e) }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(80.dp)) // espaço para o botão +
        }
    }

    if (confirmarCopia) {
        val segunda = AgendaPadrao.inicioDaSemana(dia)
        AlertDialog(
            onDismissRequest = { confirmarCopia = false },
            title = { Text("Copiar a semana anterior?") },
            text = {
                Text(
                    "As mudanças da semana de ${segunda.minusDays(7).format(DateTimeFormatter.ofPattern("dd/MM"))} " +
                        "(ensaios alterados, apresentações e dias sem ensaio) serão repetidas nesta semana. " +
                        "Dias desta semana que já foram alterados não serão mexidos, e as presenças não são copiadas."
                )
            },
            confirmButton = { TextButton(onClick = { confirmarCopia = false; vm.copiarSemanaAnterior(segunda) }) { Text("Copiar") } },
            dismissButton = { TextButton(onClick = { confirmarCopia = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun AvisoNovaVersao(aoBaixar: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Há uma nova versão do app.",
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = aoBaixar) {
                Icone(R.drawable.ic_baixar, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Baixar")
            }
        }
    }
}

@Composable
private fun CabecalhoMes(mes: YearMonth, aoAnterior: () -> Unit, aoProximo: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(R.drawable.ic_anterior, "Mês anterior", aoAnterior)
        Text(
            "${RelatorioMensal.nomeDoMes(mes)} ${mes.year}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        BotaoIcone(R.drawable.ic_proximo, "Próximo mês", aoProximo)
    }
}

@Composable
private fun GradeDoMes(
    mes: YearMonth,
    selecionado: LocalDate,
    agenda: Map<LocalDate, List<Evento>>,
    aoSelecionar: (LocalDate) -> Unit
) {
    val hoje = LocalDate.now()
    val deslocamento = mes.atDay(1).dayOfWeek.value % 7 // domingo = 0
    val totalCelulas = deslocamento + mes.lengthOfMonth()
    val semanas = (totalCelulas + 6) / 7

    Row(Modifier.fillMaxWidth()) {
        listOf("D", "S", "T", "Q", "Q", "S", "S").forEach {
            Text(
                it, Modifier.weight(1f), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(4.dp))
    for (semana in 0 until semanas) {
        Row(Modifier.fillMaxWidth()) {
            for (coluna in 0 until 7) {
                val numero = semana * 7 + coluna - deslocamento + 1
                Box(Modifier.weight(1f).height(54.dp).padding(2.dp)) {
                    if (numero in 1..mes.lengthOfMonth()) {
                        val data = mes.atDay(numero)
                        CelulaDia(data, data == selecionado, data == hoje, agenda[data].orEmpty()) { aoSelecionar(data) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CelulaDia(data: LocalDate, selecionado: Boolean, hoje: Boolean, eventos: List<Evento>, aoTocar: () -> Unit) {
    val cores = MaterialTheme.colorScheme
    val semEnsaio = eventos.isNotEmpty() && eventos.all { it.tipo == TipoEvento.SEM_ENSAIO }
    Column(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (semEnsaio) cores.surfaceVariant else Color.Transparent)
            .then(if (selecionado) Modifier.border(2.dp, cores.primary, RoundedCornerShape(10.dp)) else Modifier)
            .clickable(onClick = aoTocar),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (hoje) cores.primary else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                data.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (hoje || selecionado) FontWeight.Bold else FontWeight.Normal,
                color = if (hoje) cores.onPrimary else cores.onSurface
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(8.dp)) {
            eventos.take(3).forEach { e ->
                if (e.tipo == TipoEvento.APRESENTACAO) {
                    Text("✱", color = corDoEvento(e), style = MaterialTheme.typography.labelSmall)
                } else {
                    Box(Modifier.padding(top = 2.dp).size(6.dp).clip(CircleShape).background(corDoEvento(e)))
                }
            }
        }
    }
}

@Composable
private fun Legenda() {
    val itens = listOf(
        "Agudas" to CoresEvento.VozesAgudas,
        "Graves" to CoresEvento.VozesGraves,
        "Geral" to CoresEvento.EnsaioGeral,
        "Apresentação" to CoresEvento.Apresentacao,
        "Sem ensaio" to CoresEvento.SemEnsaio
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        itens.forEach { (nome, cor) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(cor))
                Spacer(Modifier.width(4.dp))
                Text(nome, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CartaoEvento(e: Evento, aoTocar: () -> Unit) {
    Card(
        onClick = aoTocar,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(corDoEvento(e)))
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(
                    rotuloComEstado(e),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (e.cancelado) TextDecoration.LineThrough else null
                )
                val detalhes = listOfNotNull(
                    e.inicio?.let { i -> e.fim?.let { f -> "${Mensagens.hora(i)} às ${Mensagens.hora(f)}" } ?: Mensagens.hora(i) },
                    e.local.ifBlank { null }
                ).joinToString(" · ")
                if (detalhes.isNotEmpty()) {
                    Text(detalhes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (e.presencas.isNotEmpty()) {
                    Text(
                        "${e.presencas.size} presenças marcadas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

