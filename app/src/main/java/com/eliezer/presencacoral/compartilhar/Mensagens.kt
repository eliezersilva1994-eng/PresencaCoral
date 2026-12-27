package com.eliezer.presencacoral.compartilhar

import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.TipoEvento
import java.net.URLEncoder
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Textos prontos para o grupo do WhatsApp (o *asterisco* vira negrito lá). */
object Mensagens {

    private val ptBR: Locale = Locale.forLanguageTag("pt-BR")
    private val diaCompleto = DateTimeFormatter.ofPattern("EEEE, dd/MM", ptBR)
    private val diaCurto = DateTimeFormatter.ofPattern("EEE dd/MM", ptBR)

    fun hora(h: LocalTime): String = if (h.minute == 0) "${h.hour}h" else "${h.hour}h${"%02d".format(h.minute)}"

    private fun dataPorExtenso(d: LocalDate) = diaCompleto.format(d).replaceFirstChar { it.uppercase() }

    private fun intervalo(e: Evento): String? = when {
        e.inicio != null && e.fim != null -> "${hora(e.inicio)} às ${hora(e.fim)}"
        e.inicio != null -> hora(e.inicio)
        else -> null
    }

    fun linkMapa(local: String): String =
        "https://www.google.com/maps/search/?api=1&query=" + URLEncoder.encode(local, "UTF-8")

    /** Mensagem de um evento (apresentação, ensaio ou dia sem ensaio). */
    fun doEvento(e: Evento): String = buildString {
        val data = dataPorExtenso(e.data)
        when {
            e.cancelado -> {
                appendLine("❌ *${Agenda.rotulo(e)} cancelado*")
                append("📅 $data")
            }
            e.tipo == TipoEvento.SEM_ENSAIO -> {
                appendLine("🔕 *Não teremos ensaio*")
                appendLine("📅 $data")
                append("Motivo: ${Agenda.rotulo(e)}")
            }
            e.tipo == TipoEvento.APRESENTACAO -> {
                appendLine("🎶 *${Agenda.rotulo(e)}*")
                appendLine("📅 $data")
                if (e.local.isNotBlank()) {
                    appendLine("📍 ${e.local}")
                    appendLine("🗺️ ${linkMapa(e.local)}")
                }
                if (e.roupa.isNotBlank()) appendLine("👔 Roupa: ${e.roupa}")
                val horarios = listOf(Evento.HORA_CHEGADA, Evento.HORA_MONTAGEM, Evento.HORA_ENSAIO)
                    .mapNotNull { nome -> e.horarios[nome]?.takeIf { it.isNotBlank() }?.let { "$nome: $it" } }
                if (horarios.isNotEmpty()) appendLine("⏰ " + horarios.joinToString(" | "))
                e.inicio?.let { appendLine("🎤 Início: ${hora(it)}") }
                if (e.repertorio.isNotEmpty()) {
                    appendLine("🎼 Repertório:")
                    e.repertorio.forEach { appendLine("• $it") }
                }
            }
            else -> {
                appendLine("🎵 *${Agenda.rotulo(e)}*")
                append("📅 $data")
                intervalo(e)?.let { append(", $it") }
                if (e.local.isNotBlank()) append("\n📍 ${e.local}")
            }
        }
    }.trimEnd()

    /** Agenda da semana inteira, de segunda a domingo. */
    fun daSemana(segunda: LocalDate, eventos: List<Evento>): String = buildString {
        val domingo = segunda.plusDays(6)
        appendLine("📅 *Agenda da semana (${segunda.format(DateTimeFormatter.ofPattern("dd/MM"))} a ${domingo.format(DateTimeFormatter.ofPattern("dd/MM"))})*")
        appendLine()
        val porDia = eventos.filter { !it.data.isBefore(segunda) && !it.data.isAfter(domingo) }.groupBy { it.data }
        if (porDia.isEmpty()) appendLine("Sem atividades nesta semana.")
        porDia.toSortedMap().forEach { (dia, doDia) ->
            doDia.forEach { e ->
                val dia3 = diaCurto.format(dia).replaceFirstChar { it.uppercase() }
                val extra = when {
                    e.cancelado -> " (cancelado)"
                    e.tipo == TipoEvento.SEM_ENSAIO -> ""
                    else -> intervalo(e)?.let { ", $it" }.orEmpty()
                }
                appendLine("• $dia3 — ${Agenda.rotulo(e)}$extra")
            }
        }
    }.trimEnd()
}
