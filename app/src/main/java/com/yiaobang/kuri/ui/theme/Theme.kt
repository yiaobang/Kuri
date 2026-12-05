package com.yiaobang.kuri.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueLight,
    onPrimary = SkyBackgroundDark,
    primaryContainer = SkyBlueContainerDark,
    onPrimaryContainer = SkyOnContainerDark,
    secondary = SkyBlueLight,
    onSecondary = SkyBackgroundDark,
    tertiary = SkyOnContainerDark,
    onTertiary = SkyBlueContainerDark,
    background = SkyBackgroundDark,
    onBackground = SkyOnSurfaceDark,
    surface = SkyBackgroundDark,
    onSurface = SkyOnSurfaceDark,
    surfaceContainerLowest = SkySurfaceLowestDark,
    surfaceContainer = SkyBackgroundDark,
    outlineVariant = SkyOutlineVariantDark,
)

private val LightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = SkySurfaceLowest,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = SkyOnContainer,
    secondary = SkyBlue,
    onSecondary = SkySurfaceLowest,
    tertiary = SkyOnContainer,
    onTertiary = SkySurfaceLowest,
    background = SkyBackgroundLight,
    onBackground = SkyOnSurfaceLight,
    surface = SkySurfaceLowest,
    onSurface = SkyOnSurfaceLight,
    surfaceContainerLowest = SkySurfaceLowest,
    surfaceContainer = SkyBackgroundLight,
    outlineVariant = SkyOutlineVariant,
)

@Composable
fun KuriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
