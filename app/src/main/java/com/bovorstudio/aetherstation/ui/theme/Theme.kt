package com.bovorstudio.aetherstation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OrbitalDarkColorScheme = darkColorScheme(
    primary = AetherColors.CyanAccent,
    onPrimary = AetherColors.SpaceDeep,
    primaryContainer = AetherColors.SpaceSurfaceElevated,
    onPrimaryContainer = AetherColors.TextPrimary,
    secondary = AetherColors.SkyAccent,
    onSecondary = AetherColors.SpaceDeep,
    tertiary = AetherColors.VioletTech,
    onTertiary = AetherColors.SpaceDeep,
    background = AetherColors.SpaceDeep,
    onBackground = AetherColors.TextPrimary,
    surface = AetherColors.SpaceSurface,
    onSurface = AetherColors.TextPrimary,
    surfaceVariant = AetherColors.SpaceSurfaceElevated,
    onSurfaceVariant = AetherColors.TextSecondary,
    outline = AetherColors.SpaceBorder,
    error = AetherColors.CrimsonAlert,
    onError = AetherColors.TextPrimary
)

@Composable
fun AetherStationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OrbitalDarkColorScheme,
        typography = AetherTypography,
        content = content
    )
}
