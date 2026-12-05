package com.yiaobang.kuri.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = KuriPrimaryDark,
    onPrimary = KuriOnPrimaryDark,
    secondary = KuriSecondaryDark,
    tertiary = KuriTertiaryDark,
)

private val LightColorScheme = lightColorScheme(
    primary = KuriPrimaryLight,
    onPrimary = KuriOnPrimaryLight,
    secondary = KuriSecondaryLight,
    tertiary = KuriTertiaryLight,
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
