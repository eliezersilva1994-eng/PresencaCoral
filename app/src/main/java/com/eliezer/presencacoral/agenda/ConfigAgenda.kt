package com.eliezer.presencacoral.agenda

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/** Um período sem ensaios (ex.: férias de julho). */
data class Recesso(val inicio: LocalDate, val fim: LocalDate, val nome: String = "") {
    fun contem(data: LocalDate) = !data.isBefore(inicio) && !data.isAfter(fim)
}

/** Configurações da agenda que o regente ajusta pelo app. */
data class ConfigAgenda(
    val inicioEnsaios: LocalDate = AgendaPadrao.inicioDosEnsaios,
    val fimEnsaios: LocalDate? = null,
    val inicio: LocalTime = AgendaPadrao.inicioPadrao,
    val fim: LocalTime = AgendaPadrao.fimPadrao,
    val local: String = AgendaPadrao.localPadrao,
    val recessos: List<Recesso> = emptyList()
) {
    /** A semana base vale nesta data? (dentro do período de ensaios) */
    fun semanaBaseVale(data: LocalDate): Boolean =
        !data.isBefore(inicioEnsaios) && (fimEnsaios == null || !data.isAfter(fimEnsaios))

    fun recessoEm(data: LocalDate): Recesso? = recessos.firstOrNull { it.contem(data) }

    companion object {
        val PADRAO = ConfigAgenda()
    }
}

/** Datas digitadas como "01/02/2027". */
object Datas {
    private val formato = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)

    fun ler(texto: String): LocalDate? = runCatching { LocalDate.parse(texto.trim(), formato) }.getOrNull()

    fun escrever(data: LocalDate?): String = data?.format(formato).orEmpty()
}
