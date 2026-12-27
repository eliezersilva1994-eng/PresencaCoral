package com.eliezer.presencacoral.relatorio

import com.eliezer.presencacoral.agenda.Agenda
import com.eliezer.presencacoral.agenda.ConfigAgenda
import com.eliezer.presencacoral.data.DadosRelatorio
import com.eliezer.presencacoral.data.Evento
import com.eliezer.presencacoral.data.Integrante
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** Uma coluna da planilha: data e nome do evento. */
data class ColunaRelatorio(val data: LocalDate, val rotulo: String)

/** Uma linha: letra do naipe, nome e quais colunas têm "P". */
data class LinhaRelatorio(val sigla: String, val nome: String, val presencas: List<Boolean>) {
    val total: Int get() = presencas.count { it }
}

/**
 * Relatório mensal no formato da planilha de frequência do coral:
 * uma coluna por ensaio ou apresentação, uma linha por coralista
 * (B, C, S, T e ordem alfabética), "P" para presença e o total.
 */
data class RelatorioMensal(
    val mes: YearMonth,
    val dados: DadosRelatorio,
    val colunas: List<ColunaRelatorio>,
    val linhas: List<LinhaRelatorio>
) {
    val titulo: String get() = "${nomeDoMes(mes)} ${mes.year}"

    companion object {
        private val ptBR: Locale = Locale.forLanguageTag("pt-BR")

        fun nomeDoMes(mes: YearMonth): String =
            mes.month.getDisplayName(TextStyle.FULL, ptBR).replaceFirstChar { it.uppercase() }

        /**
         * @param gravados eventos do mês vindos do banco
         * @param ate só entram eventos até esta data (padrão: hoje), para não sobrar coluna vazia
         */
        fun montar(
            mes: YearMonth,
            dados: DadosRelatorio,
            gravados: List<Evento>,
            integrantes: List<Integrante>,
            ate: LocalDate = LocalDate.now(),
            config: ConfigAgenda = ConfigAgenda.PADRAO
        ): RelatorioMensal {
            val fim = minOf(mes.atEndOfMonth(), ate)
            val eventos = Agenda.eventosDoPeriodo(mes.atDay(1), fim, gravados, config).filter(Agenda::contaPresenca)
            val colunas = eventos.map { ColunaRelatorio(it.data, Agenda.rotulo(it)) }

            val linhas = integrantes
                .filter { i -> i.ativo || eventos.any { i.id in it.presencas } } // inativo só aparece se veio no mês
                .sortedWith(Integrante.ORDEM_RELATORIO)
                .map { i ->
                    LinhaRelatorio(
                        sigla = i.naipe.sigla,
                        nome = i.nome,
                        presencas = eventos.map { e -> e.presencas[i.id]?.codigo == "P" }
                    )
                }
            return RelatorioMensal(mes, dados, colunas, linhas)
        }
    }
}
