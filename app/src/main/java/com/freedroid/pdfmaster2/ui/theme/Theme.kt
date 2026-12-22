package com.freedroid.pdfmaster2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureBlack,
    primaryContainer = CharcoalCardElevated,
    onPrimaryContainer = EmeraldPrimary,
    secondary = MintAccent,
    onSecondary = PureBlack,
    tertiary = CyanAccent,
    background = PureBlack,
    onBackground = TextPrimary,
    surface = CharcoalCard,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = CharcoalBorder,
    error = ErrorRed,
    onError = PureBlack
)

@Composable
fun PDFMaster2Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
