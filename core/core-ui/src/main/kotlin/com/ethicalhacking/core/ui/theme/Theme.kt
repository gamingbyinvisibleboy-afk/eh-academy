package com.ethicalhacking.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EHColorScheme = darkColorScheme(
    primary = EHPrimary,
    onPrimary = EHOnPrimary,
    primaryContainer = EHPrimaryContainer,
    secondary = EHSecondary,
    onSecondary = EHOnSecondary,
    secondaryContainer = EHSecondaryContainer,
    error = EHError,
    onError = EHOnError,
    background = EHBackground,
    onBackground = EHOnBackground,
    surface = EHSurface,
    onSurface = EHOnSurface,
    surfaceVariant = EHSurfaceVariant,
    onSurfaceVariant = EHOnSurfaceVariant,
    outline = EHOutline,
)

@Composable
fun EthicalHackingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EHColorScheme,
        typography = EHTypography,
        content = content,
    )
}
