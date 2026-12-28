package com.medpuba6.gupmol.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SprintColorScheme = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = TextPrimary,
    primaryContainer = NeonMagentaSoft,
    onPrimaryContainer = VoidBlack,
    secondary = NeonCyan,
    onSecondary = VoidBlack,
    secondaryContainer = NeonCyanDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = FlagGold,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = SurfaceDeep,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = OutlineDim,
    outlineVariant = RailTint,
    error = DangerRed,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SprintColorScheme,
        typography = AppTypography,
        content = content
    )
}
