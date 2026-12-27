@file:OptIn(ExperimentalMaterial3Api::class)

package com.eliezer.presencacoral.ui.integrantes

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.importacao.ResultadoImportacao

private const val TIPO_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

@Composable
fun IntegrantesScreen(aoVoltar: () -> Unit, viewModel: IntegrantesViewModel = viewModel()) {
    val integrantes by viewModel.integrantes.collectAsState()
    val mensagem by viewModel.mensagem.collectAsState()
    val previa by viewModel.previaImportacao.collectAsState()
    val contexto = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    var editando by remember { mutableStateOf<Integrante?>(null) }
    var adicionando by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = aoVoltar)

    // Na barra marinho, os botões precisam usar a cor creme para aparecer.
    val corDaBarra = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)

    val escolherArquivo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.lerPlanilha { contexto.contentResolver.openInputStream(uri) }
    }

    LaunchedEffect(mensagem) {
        mensagem?.let {
            snackbar.showSnackbar(it)
            viewModel.limparMensagem()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Integrantes (${integrantes.count { it.ativo }})") },
                navigationIcon = {
                    TextButton(onClick = aoVoltar, colors = corDaBarra) { Text("← Voltar", fontWeight = FontWeight.SemiBold) }
                },
                actions = {
                    OutlinedButton(
                        onClick = { escolherArquivo.launch(arrayOf(TIPO_XLSX)) },
                        colors = corDaBarra,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.padding(end = 8.dp)
                    ) { Text("Importar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adicionando = true },
                text = { Text("Adicionar") },
                icon = { Text("+", style = MaterialTheme.typography.titleLarge) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { espaco ->
        if (integrantes.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(espaco).padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nenhum integrante cadastrado.", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Toque em Importar para trazer a lista da planilha de frequência, ou em Adicionar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(espaco)) {
                Naipe.entries.forEach { naipe ->
                    val doNaipe = integrantes.filter { it.naipe == naipe }
                    if (doNaipe.isNotEmpty()) {
                        item(key = "titulo-${naipe.name}") { TituloNaipe(naipe, doNaipe.count { it.ativo }) }
                        items(doNaipe, key = { it.id }) { integrante ->
                            LinhaIntegrante(integrante) { editando = integrante }
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (adicionando) {
        DialogoIntegrante(null, aoFechar = { adicionando = false }) { nome, naipe, ativo ->
            viewModel.salvar(null, nome, naipe, ativo); adicionando = false
        }
    }
    editando?.let { atual ->
        DialogoIntegrante(atual, aoFechar = { editando = null }) { nome, naipe, ativo ->
            viewModel.salvar(atual, nome, naipe, ativo); editando = null
        }
    }
    previa?.let {
        DialogoImportacao(it, aoCancelar = viewModel::cancelarImportacao, aoConfirmar = viewModel::confirmarImportacao)
    }
}

@Composable
private fun TituloNaipe(naipe: Naipe, ativos: Int) {
    Text(
        "${naipe.sigla} · ${naipe.rotulo} ($ativos)",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 6.dp)
    )
}

@Composable
private fun LinhaIntegrante(integrante: Integrante, aoTocar: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = aoTocar)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            integrante.nome,
            style = MaterialTheme.typography.bodyLarge,
            color = if (integrante.ativo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        if (!integrante.ativo) {
            Text("Inativo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DialogoIntegrante(
    original: Integrante?,
    aoFechar: () -> Unit,
    aoSalvar: (String, Naipe, Boolean) -> Unit
) {
    var nome by rememberSaveable { mutableStateOf(original?.nome.orEmpty()) }
    var naipe by rememberSaveable { mutableStateOf(original?.naipe ?: Naipe.SOPRANO) }
    var ativo by rememberSaveable { mutableStateOf(original?.ativo ?: true) }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(if (original == null) "Novo integrante" else "Editar integrante") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nome, onValueChange = { nome = it },
                    label = { Text("Nome") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Naipe", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Naipe.entries.forEach { n ->
                        FilterChip(selected = naipe == n, onClick = { naipe = n }, label = { Text(n.sigla) })
                    }
                }
                Text(naipe.rotulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (original != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Ativo no coral", modifier = Modifier.weight(1f))
                        Switch(checked = ativo, onCheckedChange = { ativo = it })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { aoSalvar(nome, naipe, ativo) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoImportacao(resultado: ResultadoImportacao, aoCancelar: () -> Unit, aoConfirmar: () -> Unit) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text("Importar ${resultado.novos.size} integrantes?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                resultado.porNaipe().forEach { (naipe, total) ->
                    if (total > 0) Text("${naipe.rotulo}: $total")
                }
                if (resultado.repetidos > 0) {
                    Text(
                        "${resultado.repetidos} nomes já cadastrados ou repetidos serão ignorados.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = aoConfirmar) { Text("Importar") } },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
