package com.example.puffinai.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PuffinAILightColorScheme = lightColorScheme(
    primary = primaryDark,


    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,

    secondary = secondaryDark,


    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,

    tertiary = tertiaryDark,


    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,

    error = errorDark,
    onError = onErrorDark,

    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,

    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF181A1D),

    surface = Color(0xFFF5F5F5),
    onSurface = Color(0xFF181A1D),

    surfaceVariant = Color(0xFFE5E5E7),
    onSurfaceVariant = Color(0xFF6E6E73),

    outline = Color(0xFF909094),
    outlineVariant = Color(0xFFD0D0D2),

    scrim = scrimDark,

    inverseSurface = Color(0xFF181A1D),
    inverseOnSurface = Color(0xFFE2E2E6),
    inversePrimary = primaryLight,
)
private val PuffinAIDarkColorScheme = darkColorScheme(

    primary = primaryDark,
    onPrimary = onPrimaryDark,

    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,

    secondary = secondaryDark,
    onSecondary = onSecondaryDark,

    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,

    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,

    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,

    error = errorDark,
    onError = onErrorDark,

    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,

    background = backgroundDark,
    onBackground = onBackgroundDark,

    surface = surfaceDark,
    onSurface = onSurfaceDark,

    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,

    outline = borderBright,
    outlineVariant = border,

    scrim = scrimDark,

    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
)

@Composable
fun PuffinAITheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        PuffinAIDarkColorScheme
    } else {
        PuffinAILightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}