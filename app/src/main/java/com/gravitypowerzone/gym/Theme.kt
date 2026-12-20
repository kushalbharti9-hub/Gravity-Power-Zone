package com.gravitypowerzone.gym

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Red = Color(0xFFE53935)

private val DarkColors = darkColorScheme(
    primary = Red, onPrimary = Color.White,
    secondary = Color.White, onSecondary = Color.Black,
    secondaryContainer = Color(0xFF5A1A1A), onSecondaryContainer = Color.White,
    background = Color(0xFF0B0B0B), onBackground = Color.White,
    surface = Color(0xFF141414), onSurface = Color.White,
    surfaceVariant = Color(0xFF262626), onSurfaceVariant = Color(0xFFCCCCCC),
    surfaceContainer = Color(0xFF141414),
    surfaceContainerHigh = Color(0xFF1E1E1E),
    surfaceContainerHighest = Color(0xFF1E1E1E),
    outline = Color(0xFF666666)
)

private val LightColors = lightColorScheme(
    primary = Red, onPrimary = Color.White,
    secondaryContainer = Color(0xFFFFD9D6),
    background = Color.White, surface = Color.White
)

@Composable
fun GymTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
