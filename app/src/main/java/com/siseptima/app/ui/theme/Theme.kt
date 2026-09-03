package com.siseptima.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SiseptimaColorScheme = darkColorScheme(
    primary = Copper,
    onPrimary = TextPrimary,
    secondary = ListeningGreen,
    background = Background,
    onBackground = TextPrimary,
    surface = BubbleTop,
    onSurface = TextPrimary,
    error = MuteRed
)

@Composable
fun SiseptimaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SiseptimaColorScheme,
        typography = SiseptimaTypography,
        content = content
    )
}
