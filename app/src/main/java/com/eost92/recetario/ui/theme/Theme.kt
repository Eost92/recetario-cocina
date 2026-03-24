package com.eost92.recetario.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorScheme = lightColorScheme(
    primary          = Naranja500,
    onPrimary        = Color.White,
    primaryContainer = Naranja100,
    onPrimaryContainer = MarronOscuro,
    secondary        = MarronClaro,
    onSecondary      = Color.White,
    secondaryContainer = Color(0xFFFFDCC2),
    onSecondaryContainer = MarronOscuro,
    background       = Crema,
    onBackground     = MarronOscuro,
    surface          = Color.White,
    onSurface        = MarronOscuro,
    surfaceVariant   = Gris100,
    onSurfaceVariant = Gris600,
    error            = Color(0xFFB00020),
    onError          = Color.White,
)

@Composable
fun RecetarioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography  = Typography,
        content     = content
    )
}