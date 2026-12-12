package com.example.android_clock.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF1C1B19)
private val Paper = Color(0xFFF3F0E8)
private val Night = Color(0xFF121418)
private val NightInk = Color(0xFFE8E4DC)
private val Second = Color(0xFF8C3A3A)

private val LightColors = lightColorScheme(
    primary = Second,
    onPrimary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE7B4B4),
    onPrimary = Color(0xFF3F1A1A),
    background = Night,
    onBackground = NightInk,
    surface = Night,
    onSurface = NightInk,
)

@Composable
fun CustomClockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
