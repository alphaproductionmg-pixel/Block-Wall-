package com.quoridor.futuriste.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FuturisticColorScheme = darkColorScheme(
    primary = NeonBlue,
    onPrimary = SpaceDeep,
    secondary = NeonRed,
    onSecondary = SpaceDeep,
    background = SpaceDeep,
    onBackground = TextPrimary,
    surface = PanelDark,
    onSurface = TextPrimary,
    surfaceVariant = CellTop,
    onSurfaceVariant = TextMuted
)

@Composable
fun QuoridorFuturisteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FuturisticColorScheme,
        typography = Typography,
        content = content
    )
}
