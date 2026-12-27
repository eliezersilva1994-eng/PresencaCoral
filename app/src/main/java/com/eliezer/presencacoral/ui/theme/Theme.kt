package com.eliezer.presencacoral.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Marinho,
    onPrimary = Creme,
    primaryContainer = Color(0xFFD6E2F1),
    onPrimaryContainer = MarinhoEscuro,
    secondary = Dourado,
    onSecondary = Tinta,
    secondaryContainer = Color(0xFFF3E2BB),
    onSecondaryContainer = Color(0xFF3D2C06),
    tertiary = Vinho,
    onTertiary = Creme,
    background = Creme,
    onBackground = Tinta,
    surface = CremeClaro,
    onSurface = Tinta,
    surfaceVariant = CremeEscuro,
    onSurfaceVariant = TintaSuave,
    outline = Color(0xFFB9B4A8)
)

private val DarkColorScheme = darkColorScheme(
    primary = MarinhoClaro,
    onPrimary = MarinhoNoite,
    primaryContainer = Marinho,
    onPrimaryContainer = Creme,
    secondary = DouradoClaro,
    onSecondary = MarinhoNoite,
    secondaryContainer = Color(0xFF5A4413),
    onSecondaryContainer = Color(0xFFF3E2BB),
    tertiary = VinhoClaro,
    onTertiary = MarinhoNoite,
    background = MarinhoNoite,
    onBackground = Color(0xFFF2EBDD),
    surface = Color(0xFF16243A),
    onSurface = Color(0xFFF2EBDD),
    surfaceVariant = Color(0xFF24344D),
    onSurfaceVariant = Color(0xFFC9C2B4),
    outline = Color(0xFF6B7488)
)

/**
 * Tema do app. As cores dinâmicas do Android 12+ (Material You) ficam
 * desligadas, para o app manter sempre a paleta marinho e creme.
 */
@Composable
fun PresencaCoralTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
