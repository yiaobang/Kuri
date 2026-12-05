package com.yiaobang.kuri.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = IcePrimaryDark,
    onPrimary = IceOnPrimaryDark,
    primaryContainer = IceSecondaryContainerDark,
    onPrimaryContainer = IceOnSecondaryContainerDark,
    secondary = IcePrimaryDark,
    onSecondary = IceOnPrimaryDark,
    secondaryContainer = IceSecondaryContainerDark,
    onSecondaryContainer = IceOnSecondaryContainerDark,
    tertiary = IcePrimaryDark,
    onTertiary = IceOnPrimaryDark,
    tertiaryContainer = IceSecondaryContainerDark,
    onTertiaryContainer = IceOnSecondaryContainerDark,
    background = IceBackgroundDark,
    onBackground = IceOnSurfaceDark,
    surface = IceSurfaceDark,
    onSurface = IceOnSurfaceDark,
    surfaceVariant = IceSurfaceVariantDark,
    onSurfaceVariant = IceOnSurfaceVariantDark,
    surfaceContainerLowest = IceSurfaceDark,
    surfaceContainerLow = IceSurfaceDark,
    surfaceContainer = IceBackgroundDark,
    surfaceContainerHigh = IceSurfaceVariantDark,
    surfaceContainerHighest = IceSurfaceVariantDark,
    outline = IceOutlineDark,
    outlineVariant = IceOutlineDark,
    inverseSurface = IceSurfaceLight,
    inverseOnSurface = IceOnSurfaceLight,
    inversePrimary = IcePrimaryLight,
)

private val LightColorScheme = lightColorScheme(
    primary = IcePrimaryLight,
    onPrimary = IceOnPrimaryLight,
    primaryContainer = IceSecondaryContainerLight,
    onPrimaryContainer = IceOnSecondaryContainerLight,
    secondary = IcePrimaryLight,
    onSecondary = IceOnPrimaryLight,
    secondaryContainer = IceSecondaryContainerLight,
    onSecondaryContainer = IceOnSecondaryContainerLight,
    tertiary = IcePrimaryLight,
    onTertiary = IceOnPrimaryLight,
    tertiaryContainer = IceSecondaryContainerLight,
    onTertiaryContainer = IceOnSecondaryContainerLight,
    background = IceBackgroundLight,
    onBackground = IceOnSurfaceLight,
    surface = IceSurfaceLight,
    onSurface = IceOnSurfaceLight,
    surfaceVariant = IceSurfaceVariantLight,
    onSurfaceVariant = IceOnSurfaceVariantLight,
    surfaceContainerLowest = IceSurfaceLight,
    surfaceContainerLow = IceSurfaceLight,
    surfaceContainer = IceBackgroundLight,
    surfaceContainerHigh = IceSurfaceVariantLight,
    surfaceContainerHighest = IceSurfaceVariantLight,
    outline = IceOutlineLight,
    outlineVariant = IceOutlineLight,
    inverseSurface = IceSurfaceDark,
    inverseOnSurface = IceOnSurfaceDark,
    inversePrimary = IcePrimaryDark,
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
