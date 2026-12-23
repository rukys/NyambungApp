package com.disinidev.nyambung.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val lightPrimary = Color(0xFF6B5100)
private val lightSecondary = Color(0xFF625D4E)
private val lightSecondaryContainer = Color(0xFFE8E2D0)
private val lightOnSecondaryContainer = Color(0xFF1F1C11)
private val lightSurface = Color(0xFFFAF8F2)
private val lightSurfaceContainerHighest = Color(0xFFE3E1DA)
private val lightOnSurface = Color(0xFF1C1B17)
private val lightOnSurfaceVariant = Color(0xFF4A4639)

private val darkPrimary = Color(0xFFF2B705)
private val darkSecondary = Color(0xFFCFC6B0)
private val darkOnSecondary = Color(0xFF353024)
private val darkSecondaryContainer = Color(0xFF4B4639)
private val darkOnSecondaryContainer = Color(0xFFECE2CB)
private val darkSurface = Color(0xFF17191C)
private val darkSurfaceContainerHighest = Color(0xFF35373A)
private val darkOnSurface = Color(0xFFE4E2DC)
private val darkOnSurfaceVariant = Color(0xFFCBC6B6)

internal val nyambungLightColorScheme =
    lightColorScheme(
        primary = lightPrimary,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF2B705),
        onPrimaryContainer = Color(0xFF241A00),
        inversePrimary = Color(0xFFF2B705),
        secondary = lightSecondary,
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = lightSecondaryContainer,
        onSecondaryContainer = lightOnSecondaryContainer,
        tertiary = lightSecondary,
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = lightSecondaryContainer,
        onTertiaryContainer = lightOnSecondaryContainer,
        background = lightSurface,
        onBackground = lightOnSurface,
        surface = lightSurface,
        onSurface = lightOnSurface,
        surfaceVariant = lightSurfaceContainerHighest,
        onSurfaceVariant = lightOnSurfaceVariant,
        surfaceTint = lightPrimary,
        inverseSurface = Color(0xFF31302B),
        inverseOnSurface = Color(0xFFF4F0E8),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF7B7667),
        outlineVariant = Color(0xFFCDC6B4),
        scrim = Color(0xFF000000),
        surfaceBright = lightSurface,
        surfaceDim = Color(0xFFDCD9D2),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF4F2EC),
        surfaceContainer = Color(0xFFEEECE6),
        surfaceContainerHigh = Color(0xFFE8E6E0),
        surfaceContainerHighest = lightSurfaceContainerHighest,
    )

internal val nyambungDarkColorScheme =
    darkColorScheme(
        primary = darkPrimary,
        onPrimary = Color(0xFF261A00),
        primaryContainer = Color(0xFF574200),
        onPrimaryContainer = Color(0xFFFFDF93),
        inversePrimary = Color(0xFF6B5100),
        secondary = darkSecondary,
        onSecondary = darkOnSecondary,
        secondaryContainer = darkSecondaryContainer,
        onSecondaryContainer = darkOnSecondaryContainer,
        tertiary = darkSecondary,
        onTertiary = darkOnSecondary,
        tertiaryContainer = darkSecondaryContainer,
        onTertiaryContainer = darkOnSecondaryContainer,
        background = darkSurface,
        onBackground = darkOnSurface,
        surface = darkSurface,
        onSurface = darkOnSurface,
        surfaceVariant = darkSurfaceContainerHighest,
        onSurfaceVariant = darkOnSurfaceVariant,
        surfaceTint = darkPrimary,
        inverseSurface = darkOnSurface,
        inverseOnSurface = Color(0xFF2A2C2F),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF959080),
        outlineVariant = Color(0xFF4A4639),
        scrim = Color(0xFF000000),
        surfaceBright = Color(0xFF3A3C3F),
        surfaceDim = darkSurface,
        surfaceContainerLowest = Color(0xFF111315),
        surfaceContainerLow = Color(0xFF1C1E21),
        surfaceContainer = Color(0xFF202225),
        surfaceContainerHigh = Color(0xFF2A2C2F),
        surfaceContainerHighest = darkSurfaceContainerHighest,
    )
