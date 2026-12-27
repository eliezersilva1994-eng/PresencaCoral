@file:OptIn(ExperimentalMaterial3Api::class)

package com.eliezer.presencacoral.ui.comum

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Naipe
import com.eliezer.presencacoral.data.TipoEvento
import com.eliezer.presencacoral.ui.theme.CoresEvento

@Composable
fun Icone(@DrawableRes id: Int, descricao: String?, modifier: Modifier = Modifier, cor: Color = LocalContentColor.current) {
    Icon(painterResource(id), contentDescription = descricao, modifier = modifier, tint = cor)
}

/** Botão só com ícone (a descrição é lida pelo leitor de tela). */
@Composable
fun BotaoIcone(@DrawableRes id: Int, descricao: String, aoTocar: () -> Unit) {
    IconButton(onClick = aoTocar) { Icone(id, descricao) }
}

/** Barra marinho do topo, com seta de voltar opcional e ações à direita. */
@Composable
fun BarraSuperior(
    titulo: String,
    aoVoltar: (() -> Unit)? = null,
    acoes: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { if (aoVoltar != null) BotaoIcone(R.drawable.ic_voltar, "Voltar", aoVoltar) },
        actions = acoes,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/** Cor do evento no calendário. */
fun corDoEvento(e: Evento): Color = when {
    e.cancelado -> CoresEvento.Cancelado
    e.tipo == TipoEvento.APRESENTACAO -> CoresEvento.Apresentacao
    e.tipo == TipoEvento.SEM_ENSAIO -> CoresEvento.SemEnsaio
    e.naipes == Naipe.TODOS -> CoresEvento.EnsaioGeral
    e.naipes == Naipe.AGUDAS -> CoresEvento.VozesAgudas
    e.naipes == Naipe.GRAVES -> CoresEvento.VozesGraves
    else -> CoresEvento.OutrosNaipes
}

fun descricaoNaipes(naipes: Set<Naipe>): String =
    if (naipes == Naipe.TODOS) "Todos os naipes"
    else naipes.sortedBy { it.ordinal }.joinToString(", ") { it.rotulo }

/** Rótulo curto para listas, com "(cancelado)" quando for o caso. */
fun rotuloComEstado(e: Evento): String = Agenda.rotulo(e) + if (e.cancelado) " (cancelado)" else ""
