package com.yiaobang.kuri.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/** Status colors that MaterialTheme's color scheme does not model by default. */
data class KuriColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val inputField: Color,
)

val LocalKuriColors = compositionLocalOf<KuriColors> {
    error("KuriTheme must wrap this content")
}

object KuriTheme {
    val colors: KuriColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKuriColors.current
}

private val DarkKuriColors = KuriColors(
    success = IceSuccessDark,
    onSuccess = IceOnSuccessDark,
    successContainer = IceSuccessContainerDark,
    onSuccessContainer = IceOnSuccessContainerDark,
    warning = IceWarningDark,
    onWarning = IceOnWarningDark,
    warningContainer = IceWarningContainerDark,
    onWarningContainer = IceOnWarningContainerDark,
    inputField = InputFieldDark,
)

private val LightKuriColors = KuriColors(
    success = IceSuccessLight,
    onSuccess = IceOnSuccessLight,
    successContainer = IceSuccessContainerLight,
    onSuccessContainer = IceOnSuccessContainerLight,
    warning = IceWarningLight,
    onWarning = IceOnWarningLight,
    warningContainer = IceWarningContainerLight,
    onWarningContainer = IceOnWarningContainerLight,
    inputField = InputFieldLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = IceAccent,
    onPrimary = IceOnPrimaryDark,
    primaryContainer = IceDeepContainer,
    onPrimaryContainer = IceAccentHighlight,
    secondary = IceSecondaryDark,
    onSecondary = IceOnSecondaryDark,
    secondaryContainer = IceSecondaryContainerDark,
    onSecondaryContainer = IceOnSecondaryContainerDark,
    tertiary = IceTertiaryDark,
    onTertiary = IceOnTertiaryDark,
    tertiaryContainer = IceTertiaryContainerDark,
    onTertiaryContainer = IceOnTertiaryContainerDark,
    background = NightSkyBackground,
    onBackground = IceOnSurfaceDark,
    surface = NightSkyCard,
    onSurface = IceOnSurfaceDark,
    surfaceVariant = IceSurfaceVariantDark,
    onSurfaceVariant = IceOnSurfaceVariantDark,
    surfaceContainerLowest = NightSkyCard,
    surfaceContainerLow = NightSkyCard,
    surfaceContainer = NightSkyBackground,
    surfaceContainerHigh = NightSkyCard,
    surfaceContainerHighest = NightSkyCard,
    outline = IceOutlineDark,
    outlineVariant = IceOutlineDark,
    inverseSurface = IceSurfaceLight,
    inverseOnSurface = IceOnSurfaceLight,
    inversePrimary = IcePrimaryLight,
)

private val LightColorScheme = lightColorScheme(
    primary = IcePrimaryLight,
    onPrimary = IceOnPrimaryLight,
    primaryContainer = IcePrimaryContainerLight,
    onPrimaryContainer = IceOnPrimaryContainerLight,
    secondary = IceSecondaryLight,
    onSecondary = IceOnSecondaryLight,
    secondaryContainer = IceSecondaryContainerLight,
    onSecondaryContainer = IceOnSecondaryContainerLight,
    tertiary = IceTertiaryLight,
    onTertiary = IceOnTertiaryLight,
    tertiaryContainer = IceTertiaryContainerLight,
    onTertiaryContainer = IceOnTertiaryContainerLight,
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
    androidx.compose.runtime.CompositionLocalProvider(
        LocalKuriColors provides if (darkTheme) DarkKuriColors else LightKuriColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
