package com.eliezer.presencacoral.ui.configuracoes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.agenda.ConfigAgenda
import com.eliezer.presencacoral.agenda.Datas
import com.eliezer.presencacoral.agenda.Horas
import com.eliezer.presencacoral.agenda.Recesso
import com.eliezer.presencacoral.ui.comum.BarraSuperior
import com.eliezer.presencacoral.ui.comum.BotaoIcone

@Composable
fun ConfiguracoesScreen(
    atual: ConfigAgenda,
    email: String,
    aoSalvar: (ConfigAgenda) -> Unit,
    aoSair: () -> Unit,
    aoVoltar: () -> Unit
) {
    BackHandler(onBack = aoVoltar)

    var inicioEnsaios by remember(atual) { mutableStateOf(Datas.escrever(atual.inicioEnsaios)) }
    var fimEnsaios by remember(atual) { mutableStateOf(Datas.escrever(atual.fimEnsaios)) }
    var horaInicio by remember(atual) { mutableStateOf(Horas.escrever(atual.inicio)) }
    var horaFim by remember(atual) { mutableStateOf(Horas.escrever(atual.fim)) }
    var local by remember(atual) { mutableStateOf(atual.local) }
    var recessos by remember(atual) { mutableStateOf(atual.recessos) }

    var novoNome by remember { mutableStateOf("") }
    var novoInicio by remember { mutableStateOf("") }
    var novoFim by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }

    fun adicionarRecesso() {
        val ini = Datas.ler(novoInicio)
        val fim = Datas.ler(novoFim.ifBlank { novoInicio })
        erro = when {
            ini == null -> "Data de início do recesso inválida. Use dd/mm/aaaa."
            fim == null -> "Data de fim do recesso inválida."
            ini != null && fim != null && fim.isBefore(ini) -> "O fim do recesso vem antes do início."
            else -> null
        }
        if (erro != null || ini == null || fim == null) return
        recessos = (recessos + Recesso(ini, fim, novoNome.trim())).sortedBy { it.inicio }
        novoNome = ""; novoInicio = ""; novoFim = ""
    }

    fun salvar() {
        val ini = Datas.ler(inicioEnsaios)
        val fim = if (fimEnsaios.isBlank()) null else Datas.ler(fimEnsaios)
        val hIni = Horas.ler(horaInicio)
        val hFim = Horas.ler(horaFim)
        erro = when {
            ini == null -> "Data de início dos ensaios inválida. Use dd/mm/aaaa."
            fimEnsaios.isNotBlank() && fim == null -> "Data de fim dos ensaios inválida."
            ini != null && fim != null && fim.isBefore(ini) -> "O fim dos ensaios vem antes do início."
            hIni == null || hFim == null -> "Horário padrão inválido. Use, por exemplo, 19:00."
            else -> null
        }
        if (erro != null || ini == null || hIni == null || hFim == null) return
        aoSalvar(ConfigAgenda(ini, fim, hIni, hFim, local.trim().ifBlank { ConfigAgenda.PADRAO.local }, recessos))
    }

    Scaffold(containerColor = Color.Transparent, topBar = { BarraSuperior("Configurações", aoVoltar) }) { espaco ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(espaco)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Secao("Período de ensaios")
            Texto("A semana base (agudas, graves, agudas, graves, geral) só aparece dentro deste período.")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Campo(inicioEnsaios, { inicioEnsaios = it }, "Início (dd/mm/aaaa)", Modifier.weight(1f))
                Campo(fimEnsaios, { fimEnsaios = it }, "Fim (opcional)", Modifier.weight(1f))
            }

            Secao("Ensaio padrão")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Campo(horaInicio, { horaInicio = it }, "Começa", Modifier.weight(1f))
                Campo(horaFim, { horaFim = it }, "Termina", Modifier.weight(1f))
            }
            Campo(local, { local = it }, "Local")

            Secao("Recessos")
            Texto("Nos dias de recesso a semana base fica sem ensaio. Feriados nacionais já são marcados sozinhos.")
            if (recessos.isEmpty()) Texto("Nenhum recesso cadastrado.")
            recessos.forEach { r ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                            Text(r.nome.ifBlank { "Recesso" }, fontWeight = FontWeight.SemiBold)
                            Text("${Datas.escrever(r.inicio)} a ${Datas.escrever(r.fim)}", style = MaterialTheme.typography.bodySmall)
                        }
                        BotaoIcone(R.drawable.ic_excluir, "Remover recesso") { recessos = recessos - r }
                    }
                }
            }
            Campo(novoNome, { novoNome = it }, "Nome do recesso (ex.: Férias de julho)")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Campo(novoInicio, { novoInicio = it }, "De (dd/mm/aaaa)", Modifier.weight(1f))
                Campo(novoFim, { novoFim = it }, "Até", Modifier.weight(1f))
            }
            OutlinedButton(onClick = ::adicionarRecesso, modifier = Modifier.fillMaxWidth()) { Text("Adicionar recesso") }

            erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = ::salvar, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Salvar configurações") }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Texto("Conectado como $email")
            TextButton(onClick = aoSair) { Text("Sair da conta", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun Secao(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Texto(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Campo(valor: String, aoMudar: (String) -> Unit, rotulo: String, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(value = valor, onValueChange = aoMudar, label = { Text(rotulo) }, singleLine = true, modifier = modifier)
}
