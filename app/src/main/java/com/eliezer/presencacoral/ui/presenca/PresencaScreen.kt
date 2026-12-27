package com.eliezer.presencacoral.ui.presenca

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Integrante
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.importacao.ImportadorIntegrantes
import com.eliezer.presencacoral.ui.comum.BarraSuperior
import com.eliezer.presencacoral.ui.comum.Icone
import com.eliezer.presencacoral.ui.theme.CoresPresenca
import java.time.format.DateTimeFormatter

@Composable
fun PresencaScreen(
    evento: Evento,
    integrantes: List<Integrante>,
    presente: (Integrante) -> Boolean,
    aoAlternar: (Integrante) -> Unit,
    aoVoltar: () -> Unit
) {
    BackHandler(onBack = aoVoltar)
    var busca by rememberSaveable { mutableStateOf("") }
    var todosOsNaipes by rememberSaveable { mutableStateOf(false) }

    val ativos = integrantes.filter { it.ativo }
    val convocados = ativos.filter { it.naipe in evento.naipes }
    val visiveis = (if (todosOsNaipes) ativos else convocados)
        .filter { busca.isBlank() || ImportadorIntegrantes.chave(it.nome).contains(ImportadorIntegrantes.chave(busca)) }
    val presentes = ativos.count(presente)

    Scaffold(containerColor = Color.Transparent, topBar = {
        BarraSuperior("Presença · ${evento.data.format(DateTimeFormatter.ofPattern("dd/MM"))}", aoVoltar)
    }) { espaco ->
        Column(Modifier.fillMaxSize().padding(espaco)) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(Agenda.rotulo(evento), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "$presentes presentes de ${convocados.size} convocados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = busca, onValueChange = { busca = it },
                    label = { Text("Buscar nome") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        "Mostrar todos os naipes",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = todosOsNaipes, onCheckedChange = { todosOsNaipes = it })
                }
            }
            LazyColumn(Modifier.fillMaxSize()) {
                Naipe.entries.forEach { naipe ->
                    val doNaipe = visiveis.filter { it.naipe == naipe }
                    if (doNaipe.isNotEmpty()) {
                        item(key = "t-${naipe.name}") {
                            Text(
                                "${naipe.rotulo} (${doNaipe.count(presente)}/${doNaipe.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
                            )
                        }
                        items(doNaipe, key = { it.id }) { i ->
                            LinhaPresenca(i, presente(i)) { aoAlternar(i) }
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinhaPresenca(integrante: Integrante, presente: Boolean, aoTocar: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = aoTocar)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(integrante.nome, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (presente) CoresPresenca.Presente else MaterialTheme.colorScheme.surface)
                .border(1.5.dp, if (presente) CoresPresenca.Presente else MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (presente) Icone(R.drawable.ic_check, "Presente", Modifier.size(20.dp), MaterialTheme.colorScheme.onPrimary)
        }
    }
}
