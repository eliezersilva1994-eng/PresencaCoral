package com.eliezer.presencacoral.data

/**
 * Os quatro naipes do coral, na ordem usada no relatório.
 * Vozes agudas: sopranos e tenores. Vozes graves: contraltos e baixos.
 */
enum class Naipe(val rotulo: String, val aguda: Boolean) {
    SOPRANO("Sopranos", aguda = true),
    CONTRALTO("Contraltos", aguda = false),
    TENOR("Tenores", aguda = true),
    BAIXO("Baixos", aguda = false);

    companion object {
        val AGUDAS: Set<Naipe> = entries.filter { it.aguda }.toSet()
        val GRAVES: Set<Naipe> = entries.filterNot { it.aguda }.toSet()
        val TODOS: Set<Naipe> = entries.toSet()
    }
}
