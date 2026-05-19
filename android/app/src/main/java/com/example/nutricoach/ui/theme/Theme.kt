package com.example.nutricoach.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4AE176),
    secondary = Color(0xFF4FDBC8),
    tertiary = Color(0xFFFFB95F),
    background = Color(0xFF0B1C30),
    surface = Color(0xFF213145),
    surfaceContainerLowest = Color(0xFF132337),
    surfaceContainerLow = Color(0xFF1A2A3F),
    surfaceContainer = Color(0xFF213145),
    surfaceContainerHigh = Color(0xFF2A3A50),
    surfaceContainerHighest = Color(0xFF34445C),
    surfaceVariant = Color(0xFF34445C),
    onPrimary = Color.White,
    onSecondary = Color(0xFF00201C),
    onTertiary = Color(0xFF2A1700),
    onBackground = Color(0xFFEAF1FF),
    onSurface = Color(0xFFEAF1FF),
    onSurfaceVariant = Color(0xFFD3E4FE),
    outline = Color(0xFFBCCBB9),
    outlineVariant = Color(0xFF6D7B6C),
    primaryContainer = Color(0xFF006E2F),
    onPrimaryContainer = Color(0xFFEAF1FF),
    secondaryContainer = Color(0xFF006B5F),
    onSecondaryContainer = Color(0xFF71F8E4),
    tertiaryContainer = Color(0xFF855300),
    error = Color(0xFFBA1A1A)
)

private val LightColorScheme = lightColorScheme(
    primary = VitalityPrimary,
    secondary = VitalitySecondary,
    tertiary = VitalityTertiary,
    background = VitalitySurface,
    surface = VitalitySurface,
    surfaceContainerLowest = VitalitySurfaceLowest,
    surfaceContainerLow = VitalitySurfaceLow,
    surfaceContainer = VitalitySurfaceContainer,
    surfaceContainerHigh = VitalitySurfaceHigh,
    surfaceContainerHighest = VitalitySurfaceHighest,
    surfaceVariant = VitalitySurfaceHighest,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = VitalityOnSurface,
    onSurface = VitalityOnSurface,
    onSurfaceVariant = VitalityOnSurfaceVariant,
    outline = VitalityOutline,
    outlineVariant = VitalityOutlineVariant,
    primaryContainer = VitalityPrimaryContainer,
    onPrimaryContainer = VitalityOnPrimaryContainer,
    secondaryContainer = VitalitySecondaryContainer,
    onSecondaryContainer = VitalityOnSecondaryContainer,
    tertiaryContainer = VitalityTertiaryContainer,
    onTertiaryContainer = Color(0xFF5C3800),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A)
)

@Composable
fun NutriCoachTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
