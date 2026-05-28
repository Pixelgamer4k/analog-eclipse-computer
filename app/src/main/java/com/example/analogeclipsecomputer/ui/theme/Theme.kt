package com.example.analogeclipsecomputer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AntiqueBrass,
    secondary = BrushedCopper,
    tertiary = LightSteel,
    background = CabinetDark,
    surface = CabinetSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = AntiqueBrass,
    onSurface = AntiqueBrass,
    outline = CabinetBorder
)

@Composable
fun AnalogEclipseComputerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
