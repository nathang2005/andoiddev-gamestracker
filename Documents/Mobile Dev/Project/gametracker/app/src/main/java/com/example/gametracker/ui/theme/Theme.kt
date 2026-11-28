package com.example.gametracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = OrangeDarkPrimary,
    onPrimary = OnOrangeDarkPrimary,
    primaryContainer = OrangeDarkPrimaryContainer,
    onPrimaryContainer = OnOrangeDarkPrimaryContainer,
    secondary = OrangeDarkSecondary,
    onSecondary = OnOrangeDarkSecondary,
    secondaryContainer = OrangeDarkSecondaryContainer,
    onSecondaryContainer = OnOrangeDarkSecondaryContainer,
    tertiary = OrangeDarkTertiary,
    onTertiary = OnOrangeDarkTertiary,
    tertiaryContainer = OrangeDarkTertiaryContainer,
    onTertiaryContainer = OnOrangeDarkTertiaryContainer,
    background = OrangeDarkBackground,
    onBackground = OnOrangeDarkBackground,
    surface = OrangeDarkSurface,
    onSurface = OnOrangeDarkSurface,
    surfaceVariant = OrangeDarkSurfaceVariant,
    onSurfaceVariant = OnOrangeDarkSurfaceVariant,
    outline = OrangeDarkOutline,
    outlineVariant = OrangeDarkOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = OnOrangePrimary,
    primaryContainer = OrangePrimaryContainer,
    onPrimaryContainer = OnOrangePrimaryContainer,
    secondary = OrangeSecondary,
    onSecondary = OnOrangeSecondary,
    secondaryContainer = OrangeSecondaryContainer,
    onSecondaryContainer = OnOrangeSecondaryContainer,
    tertiary = OrangeTertiary,
    onTertiary = OnOrangeTertiary,
    tertiaryContainer = OrangeTertiaryContainer,
    onTertiaryContainer = OnOrangeTertiaryContainer,
    background = OrangeBackground,
    onBackground = OnOrangeBackground,
    surface = OrangeSurface,
    onSurface = OnOrangeSurface,
    surfaceVariant = OrangeSurfaceVariant,
    onSurfaceVariant = OnOrangeSurfaceVariant,
    outline = OrangeOutline,
    outlineVariant = OrangeOutlineVariant,
)

@Composable
fun GametrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}