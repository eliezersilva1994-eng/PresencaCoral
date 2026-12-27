package com.eliezer.presencacoral.ui.relatorio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.compartilhar.Compartilhar
import com.eliezer.presencacoral.data.DadosRelatorio
import com.eliezer.presencacoral.relatorio.EscritorPdf
import com.eliezer.presencacoral.relatorio.EscritorXlsx
import com.eliezer.presencacoral.relatorio.RelatorioMensal
import com.eliezer.presencacoral.ui.AppViewModel
import com.eliezer.presencacoral.ui.comum.BarraSuperior
import com.eliezer.presencacoral.ui.comum.BotaoIcone
import com.eliezer.presencacoral.ui.comum.Icone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.YearMonth

private enum class Formato(val extensao: String, val tipo: String) {
    EXCEL("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    PDF("pdf", "application/pdf")
}

@Composable
fun RelatorioScreen(vm: AppViewModel, mesInicial: YearMonth, aoVoltar: () -> Unit) {
    BackHandler(onBack = aoVoltar)
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()

    var mes by remember { mutableStateOf(mesInicial) }
    var nomeCoral by remember { mutableStateOf("") }
    var regente by remember { mutableStateOf("") }
    var soAteHoje by remember { mutableStateOf(true) }
    var gerando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val dados = vm.carregarDadosRelatorio()
        nomeCoral = dados.nomeCoral
        regente = dados.regente
    }

    fun gerar(formato: Formato) {
        gerando = true
        aviso = null
        escopo.launch {
            runCatching {
                val relatorio = vm.montarRelatorio(mes, DadosRelatorio(nomeCoral.trim(), regente.trim()), soAteHoje)
                val arquivo = withContext(Dispatchers.IO) {
                    val pasta = File(contexto.cacheDir, "relatorios").apply { mkdirs() }
                    val nome = "Frequencia Coral - ${RelatorioMensal.nomeDoMes(mes)} ${mes.year}.${formato.extensao}"
                    File(pasta, nome).also { f ->
                        f.outputStream().use { saida ->
                            if (formato == Formato.EXCEL) EscritorXlsx.escrever(relatorio, saida)
                            else EscritorPdf.escrever(relatorio, saida)
                        }
                    }
                }
                if (relatorio.colunas.isEmpty()) aviso = "Atenção: não há ensaios nem apresentações nesse período."
                Compartilhar.arquivo(contexto, arquivo, formato.tipo)
            }.onFailure { aviso = "Não foi possível gerar o relatório. Confira a internet e tente de novo." }
            gerando = false
        }
    }

    Scaffold(containerColor = Color.Transparent, topBar = { BarraSuperior("Relatório mensal", aoVoltar) }) { espaco ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(espaco)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BotaoIcone(R.drawable.ic_anterior, "Mês anterior") { mes = mes.minusMonths(1) }
                Text(
                    "${RelatorioMensal.nomeDoMes(mes)} ${mes.year}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                BotaoIcone(R.drawable.ic_proximo, "Próximo mês") { mes = mes.plusMonths(1) }
            }

            OutlinedTextField(
                value = nomeCoral, onValueChange = { nomeCoral = it },
                label = { Text("Nome do coral (cabeçalho)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = regente, onValueChange = { regente = it },
                label = { Text("Regente") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (mes == YearMonth.now()) Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Só eventos até hoje")
                    Text(
                        "Desligue para incluir também os ensaios que ainda vão acontecer no mês.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = soAteHoje, onCheckedChange = { soAteHoje = it })
            }

            Spacer(Modifier.height(4.dp))
            Button(onClick = { gerar(Formato.EXCEL) }, enabled = !gerando, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icone(R.drawable.ic_baixar, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Gerar Excel")
            }
            OutlinedButton(onClick = { gerar(Formato.PDF) }, enabled = !gerando, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icone(R.drawable.ic_baixar, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Gerar PDF")
            }
            if (gerando) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Text(
                "O arquivo segue o modelo da planilha de frequência do coral: naipes B, C, S e T, nomes em ordem alfabética, " +
                    "“P” para presença e o total no final. Depois de gerar, escolha onde enviar (WhatsApp, e-mail, Drive...).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
