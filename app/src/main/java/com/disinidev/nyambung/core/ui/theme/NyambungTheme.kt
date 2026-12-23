package com.disinidev.nyambung.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.disinidev.nyambung.core.settings.ThemePreference

@Composable
fun NyambungTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDarkTheme = themePreference.isDarkTheme()
    val colorScheme = if (isDarkTheme) nyambungDarkColorScheme else nyambungLightColorScheme
    val nyambungColors = if (isDarkTheme) nyambungDarkColors else nyambungLightColors
    CompositionLocalProvider(LocalNyambungColors provides nyambungColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = nyambungTypography,
            shapes = nyambungShapes,
            content = content,
        )
    }
}

@Composable
@ReadOnlyComposable
fun ThemePreference.isDarkTheme(): Boolean =
    when (this) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

object NyambungTheme {
    val colors: NyambungColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNyambungColors.current
}
