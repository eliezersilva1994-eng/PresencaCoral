package com.eliezer.presencacoral.ui.evento

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eliezer.presencacoral.agenda.AgendaPadrao
import com.eliezer.presencacoral.agenda.ConfigAgenda
import com.eliezer.presencacoral.agenda.Horas
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.MotivoSemEnsaio
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import com.eliezer.presencacoral.ui.comum.BarraSuperior
import java.time.format.DateTimeFormatter
import java.util.Locale

private val formatoData = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))

@Composable
fun EditarEventoScreen(inicial: Evento, config: ConfigAgenda, aoVoltar: () -> Unit, aoSalvar: (Evento) -> Unit) {
    BackHandler(onBack = aoVoltar)

    var tipo by rememberSaveable { mutableStateOf(inicial.tipo) }
    var naipes by remember { mutableStateOf(inicial.naipes) }
    var titulo by rememberSaveable { mutableStateOf(inicial.titulo) }
    var inicio by rememberSaveable { mutableStateOf(Horas.escrever(inicial.inicio ?: config.inicio)) }
    var fim by rememberSaveable { mutableStateOf(Horas.escrever(inicial.fim ?: if (inicial.tipo == TipoEvento.ENSAIO) config.fim else null)) }
    var local by rememberSaveable { mutableStateOf(inicial.local) }
    var roupa by rememberSaveable { mutableStateOf(inicial.roupa) }
    var chegada by rememberSaveable { mutableStateOf(inicial.horarios[Evento.HORA_CHEGADA].orEmpty()) }
    var montagem by rememberSaveable { mutableStateOf(inicial.horarios[Evento.HORA_MONTAGEM].orEmpty()) }
    var ensaioCoro by rememberSaveable { mutableStateOf(inicial.horarios[Evento.HORA_ENSAIO].orEmpty()) }
    var repertorio by rememberSaveable { mutableStateOf(inicial.repertorio.joinToString("\n")) }
    var motivo by rememberSaveable { mutableStateOf(inicial.motivo ?: MotivoSemEnsaio.RECESSO) }
    var cancelado by rememberSaveable { mutableStateOf(inicial.cancelado) }
    var erro by remember { mutableStateOf<String?>(null) }

    fun mudarTipo(novo: TipoEvento) {
        tipo = novo
        if (novo == TipoEvento.ENSAIO && local.isBlank()) local = config.local
        if (novo == TipoEvento.ENSAIO && fim.isBlank()) fim = Horas.escrever(config.fim)
        if (novo != TipoEvento.SEM_ENSAIO && naipes.isEmpty()) {
            naipes = if (novo == TipoEvento.APRESENTACAO) Naipe.TODOS
            else AgendaPadrao.naipesPrevistos(inicial.data).ifEmpty { Naipe.TODOS }
        }
    }

    fun salvar() {
        val hInicio = Horas.ler(inicio)
        val hFim = Horas.ler(fim)
        erro = when {
            tipo != TipoEvento.SEM_ENSAIO && naipes.isEmpty() -> "Escolha pelo menos um naipe."
            tipo == TipoEvento.APRESENTACAO && titulo.isBlank() -> "Dê um nome para a apresentação."
            tipo != TipoEvento.SEM_ENSAIO && inicio.isNotBlank() && hInicio == null -> "Horário de início inválido. Use, por exemplo, 19:00."
            fim.isNotBlank() && hFim == null -> "Horário de término inválido."
            else -> null
        }
        if (erro != null) return
        val semEnsaio = tipo == TipoEvento.SEM_ENSAIO
        aoSalvar(
            inicial.copy(
                tipo = tipo,
                naipes = if (semEnsaio) emptySet() else naipes,
                titulo = titulo.trim(),
                inicio = if (semEnsaio) null else hInicio,
                fim = if (semEnsaio) null else hFim,
                local = if (semEnsaio) "" else local.trim(),
                roupa = if (tipo == TipoEvento.APRESENTACAO) roupa.trim() else "",
                horarios = if (tipo == TipoEvento.APRESENTACAO) mapOf(
                    Evento.HORA_CHEGADA to chegada.trim(),
                    Evento.HORA_MONTAGEM to montagem.trim(),
                    Evento.HORA_ENSAIO to ensaioCoro.trim()
                ).filterValues { it.isNotEmpty() } else emptyMap(),
                repertorio = if (tipo == TipoEvento.APRESENTACAO) repertorio.lines().map { it.trim() }.filter { it.isNotEmpty() } else emptyList(),
                motivo = if (semEnsaio) motivo else null,
                cancelado = if (semEnsaio) false else cancelado
            )
        )
    }

    Scaffold(containerColor = Color.Transparent, topBar = { BarraSuperior(if (inicial.gravado || inicial.id.isNotBlank()) "Editar" else "Novo evento", aoVoltar) }) { espaco ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(espaco)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(formatoData.format(inicial.data).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)

            Titulo("Tipo")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(TipoEvento.ENSAIO to "Ensaio", TipoEvento.APRESENTACAO to "Apresentação", TipoEvento.SEM_ENSAIO to "Sem ensaio")
                    .forEach { (t, nome) -> FilterChip(selected = tipo == t, onClick = { mudarTipo(t) }, label = { Text(nome) }) }
            }

            if (tipo == TipoEvento.SEM_ENSAIO) {
                Titulo("Motivo")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MotivoSemEnsaio.entries.forEach { m ->
                        FilterChip(selected = motivo == m, onClick = { motivo = m }, label = { Text(m.rotulo) })
                    }
                }
                Campo(titulo, { titulo = it }, "Observação (ex.: Carnaval)")
            } else {
                if (tipo == TipoEvento.APRESENTACAO) Campo(titulo, { titulo = it }, "Nome da apresentação (ex.: Teatro da UFU)")

                Titulo("Naipes")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Geral" to Naipe.TODOS, "Agudas" to Naipe.AGUDAS, "Graves" to Naipe.GRAVES,
                        "Mulheres" to Naipe.MULHERES, "Homens" to Naipe.HOMENS)
                        .forEach { (nome, grupo) -> AssistChip(onClick = { naipes = grupo }, label = { Text(nome) }) }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Naipe.entries.forEach { n ->
                        FilterChip(
                            selected = n in naipes,
                            onClick = { naipes = if (n in naipes) naipes - n else naipes + n },
                            label = { Text(n.rotulo) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Campo(inicio, { inicio = it }, if (tipo == TipoEvento.APRESENTACAO) "Início" else "Começa", Modifier.weight(1f), numerico = true)
                    Campo(fim, { fim = it }, "Termina", Modifier.weight(1f), numerico = true)
                }
                Campo(local, { local = it }, "Local (endereço ou nome do lugar)")

                if (tipo == TipoEvento.APRESENTACAO) {
                    Campo(roupa, { roupa = it }, "Roupa")
                    Titulo("Horários antes da apresentação")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Campo(chegada, { chegada = it }, "Chegada", Modifier.weight(1f), numerico = true)
                        Campo(montagem, { montagem = it }, "Montagem", Modifier.weight(1f), numerico = true)
                        Campo(ensaioCoro, { ensaioCoro = it }, "Ensaio", Modifier.weight(1f), numerico = true)
                    }
                    OutlinedTextField(
                        value = repertorio, onValueChange = { repertorio = it },
                        label = { Text("Repertório (uma música por linha)") },
                        minLines = 4, modifier = Modifier.fillMaxWidth()
                    )
                }

                if (inicial.gravado || inicial.ehBase) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cancelado", modifier = Modifier.weight(1f))
                        Switch(checked = cancelado, onCheckedChange = { cancelado = it })
                    }
                }
            }

            erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = ::salvar, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Salvar") }
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(texto, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun Campo(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    numerico: Boolean = false
) {
    OutlinedTextField(
        value = valor, onValueChange = aoMudar,
        label = { Text(rotulo) }, singleLine = true,
        keyboardOptions = if (numerico) KeyboardOptions(keyboardType = KeyboardType.Text) else KeyboardOptions.Default,
        modifier = modifier
    )
}
