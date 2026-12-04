package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private val CosmicDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = SpaceVoid,
    primaryContainer = SpaceSurfaceElevated,
    onPrimaryContainer = StarWhite,
    secondary = SolarOrange,
    onSecondary = SpaceVoid,
    secondaryContainer = SpaceSurface,
    onSecondaryContainer = StarWhite,
    tertiary = NebulaMagenta,
    onTertiary = StarWhite,
    background = SpaceVoid,
    onBackground = StarWhite,
    surface = SpaceMidnight,
    onSurface = StarWhite,
    surfaceVariant = SpaceSurface,
    onSurfaceVariant = StarMuted,
    outline = SpaceBorder,
    error = LaserCrimson,
    onError = StarWhite
)

@Composable
fun ShadowCrewTheme(
    isPersian: Boolean = false,
    content: @Composable () -> Unit
) {
    val typography = remember(isPersian) { buildAppTypography(isPersian) }
    MaterialTheme(
        colorScheme = CosmicDarkColorScheme,
        typography = typography,
        content = content
    )
}

@Composable
fun StarDashTheme(
    isPersian: Boolean = false,
    content: @Composable () -> Unit
) = ShadowCrewTheme(isPersian = isPersian, content = content)
