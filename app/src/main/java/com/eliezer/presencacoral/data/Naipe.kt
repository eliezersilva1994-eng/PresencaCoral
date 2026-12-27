package com.eliezer.presencacoral.data

/**
 * Os quatro naipes do coral, na mesma ordem da planilha de frequência:
 * Baixos, Contraltos, Sopranos e Tenores.
 * Vozes agudas: sopranos e tenores. Vozes graves: contraltos e baixos.
 */
enum class Naipe(val rotulo: String, val sigla: String, val aguda: Boolean, val feminino: Boolean) {
    BAIXO("Baixos", "B", aguda = false, feminino = false),
    CONTRALTO("Contraltos", "C", aguda = false, feminino = true),
    SOPRANO("Sopranos", "S", aguda = true, feminino = true),
    TENOR("Tenores", "T", aguda = true, feminino = false);

    companion object {
        val AGUDAS: Set<Naipe> = entries.filter { it.aguda }.toSet()
        val GRAVES: Set<Naipe> = entries.filterNot { it.aguda }.toSet()
        val MULHERES: Set<Naipe> = entries.filter { it.feminino }.toSet()
        val HOMENS: Set<Naipe> = entries.filterNot { it.feminino }.toSet()
        val TODOS: Set<Naipe> = entries.toSet()

        /** Lê o nome gravado no banco; ignora valores desconhecidos. */
        fun deTexto(valor: String?): Naipe? = entries.firstOrNull { it.name == valor }
    }
}
