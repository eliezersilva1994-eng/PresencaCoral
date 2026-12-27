package com.eliezer.presencacoral.ui.evento

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.compartilhar.Compartilhar
import com.eliezer.presencacoral.compartilhar.Mensagens
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.MotivoSemEnsaio
import com.eliezer.presencacoral.data.TipoEvento
import com.eliezer.presencacoral.ui.comum.BarraSuperior
import com.eliezer.presencacoral.ui.comum.BotaoIcone
import com.eliezer.presencacoral.ui.comum.corDoEvento
import com.eliezer.presencacoral.ui.comum.descricaoNaipes
import com.eliezer.presencacoral.ui.comum.rotuloComEstado
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formatoData = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))

@Composable
fun EventoScreen(
    evento: Evento,
    integrantes: List<Integrante>,
    aoVoltar: () -> Unit,
    aoEditar: (Evento) -> Unit,
    aoMarcarPresenca: () -> Unit,
    aoExcluir: (Evento) -> Unit,
    aoSemEnsaio: (MotivoSemEnsaio) -> Unit,
    aoRestaurar: (Evento) -> Unit
) {
    val contexto = LocalContext.current
    var escolherMotivo by remember { mutableStateOf(false) }
    var confirmarExclusao by remember { mutableStateOf(false) }
    BackHandler(onBack = aoVoltar)

    Scaffold(containerColor = Color.Transparent, topBar = {
        BarraSuperior(Agenda.rotulo(evento), aoVoltar) {
            BotaoIcone(R.drawable.ic_compartilhar, "Compartilhar no WhatsApp") {
                Compartilhar.texto(contexto, Mensagens.doEvento(evento))
            }
            BotaoIcone(R.drawable.ic_editar, "Editar") { aoEditar(evento) }
        }
    }) { espaco ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(espaco)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                rotuloComEstado(evento),
                style = MaterialTheme.typography.headlineSmall,
                color = corDoEvento(evento),
                fontWeight = FontWeight.SemiBold
            )
            Info("Data", formatoData.format(evento.data).replaceFirstChar { it.uppercase() })
            evento.inicio?.let { i ->
                Info("Horário", evento.fim?.let { f -> "${Mensagens.hora(i)} às ${Mensagens.hora(f)}" } ?: Mensagens.hora(i))
            }
            if (evento.local.isNotBlank()) {
                Info("Local", evento.local)
                TextButton(onClick = {
                    contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Mensagens.linkMapa(evento.local))))
                }) { Text("Abrir no mapa") }
            }
            if (evento.tipo != TipoEvento.SEM_ENSAIO) Info("Naipes", descricaoNaipes(evento.naipes))
            if (evento.roupa.isNotBlank()) Info("Roupa", evento.roupa)
            listOf(Evento.HORA_CHEGADA, Evento.HORA_MONTAGEM, Evento.HORA_ENSAIO).forEach { nome ->
                evento.horarios[nome]?.takeIf { it.isNotBlank() }?.let { Info(nome, it) }
            }
            if (evento.repertorio.isNotEmpty()) Info("Repertório", evento.repertorio.joinToString("\n") { "• $it" })

            if (Agenda.contaPresenca(evento)) {
                val convocados = integrantes.count { it.ativo && it.naipe in evento.naipes }
                Spacer(Modifier.height(4.dp))
                Button(onClick = aoMarcarPresenca, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Marcar presença (${evento.presencas.size} de $convocados)")
                }
            }

            Spacer(Modifier.height(8.dp))
            when {
                evento.ehBase && evento.tipo == TipoEvento.ENSAIO ->
                    OutlinedButton(onClick = { escolherMotivo = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Não haverá ensaio neste dia")
                    }
                evento.ehBase && evento.gravado ->
                    OutlinedButton(onClick = { aoRestaurar(evento) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Voltar ao ensaio normal da semana")
                    }
                evento.ehBase -> { /* feriado calculado: para ter ensaio, use Editar */ }
                else ->
                    OutlinedButton(onClick = { confirmarExclusao = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Excluir", color = MaterialTheme.colorScheme.error)
                    }
            }
        }
    }

    if (escolherMotivo) {
        AlertDialog(
            onDismissRequest = { escolherMotivo = false },
            title = { Text("Por que não haverá ensaio?") },
            text = {
                Column {
                    MotivoSemEnsaio.entries.forEach { m ->
                        TextButton(onClick = { escolherMotivo = false; aoSemEnsaio(m) }) { Text(m.rotulo) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { escolherMotivo = false }) { Text("Cancelar") } }
        )
    }
    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir este evento?") },
            text = { Text("As presenças marcadas nele também serão apagadas.") },
            confirmButton = { TextButton(onClick = { confirmarExclusao = false; aoExcluir(evento) }) { Text("Excluir") } },
            dismissButton = { TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun Info(rotulo: String, valor: String) {
    Column {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row { Spacer(Modifier.width(0.dp)); Text(valor, style = MaterialTheme.typography.bodyLarge) }
    }
}
