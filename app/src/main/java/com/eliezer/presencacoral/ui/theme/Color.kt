package com.eliezer.presencacoral.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta do Presença Coral: azul-marinho e creme, com dourado e vinho de apoio.

// Base
val Marinho = Color(0xFF1F3A5F)
val MarinhoEscuro = Color(0xFF14283F)
val MarinhoNoite = Color(0xFF0F1A2A)
val MarinhoClaro = Color(0xFFA9C2E3)
val Creme = Color(0xFFFBF6EA)
val CremeClaro = Color(0xFFFFFDF7)
val CremeEscuro = Color(0xFFF1EAD9)
val Tinta = Color(0xFF1B2330)       // texto principal sobre creme
val TintaSuave = Color(0xFF4A5363)  // texto secundário

// Apoio
val Dourado = Color(0xFFC8962E)
val DouradoClaro = Color(0xFFE2B85C)
val Vinho = Color(0xFF9E3B3B)
val VinhoClaro = Color(0xFFE08A7E)

// Cores dos eventos no calendário
object CoresEvento {
    val VozesAgudas = Color(0xFF6F93C2)
    val VozesGraves = Color(0xFF3E5F8A)
    val EnsaioGeral = Marinho
    val OutrosNaipes = Color(0xFF5677A6) // mulheres, homens ou outra combinação
    val Apresentacao = Dourado
    val SemEnsaio = Color(0xFFB9B4A8)  // recesso, feriado, folga
    val Cancelado = Vinho
}

// Cores da presença
object CoresPresenca {
    val Presente = Color(0xFF3F7D58)
    val Falta = Vinho
    val Justificada = Dourado
    val NaoConvocado = Color(0xFFB9B4A8)
}
