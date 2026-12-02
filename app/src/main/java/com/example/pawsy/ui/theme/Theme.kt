package com.example.pawsy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PawsyAzul,
    onPrimary = Color.White,
    secondary = PawsyVerde,
    tertiary = PawsyNaranja,
    background = PawsyFondo,
    surface = Color.White,
    error = PawsyRojo
)

@Composable
fun PawsyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
