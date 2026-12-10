package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PadDarkColorScheme = darkColorScheme(
    primary = AppleBlueDark,
    onPrimary = DarkTextPrimary,
    secondary = AppleIndigoDark,
    tertiary = AppleMintDark,
    background = DarkGroupedBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSidebarSurface,
    onSurfaceVariant = DarkTextSecondary,
    outlineVariant = DarkDivider,
)

private val PadLightColorScheme = lightColorScheme(
    primary = AppleBlueLight,
    onPrimary = LightCardSurface,
    secondary = AppleIndigoLight,
    tertiary = AppleMintLight,
    background = LightGroupedBackground,
    onBackground = LightTextPrimary,
    surface = LightCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSidebarSurface,
    onSurfaceVariant = LightTextSecondary,
    outlineVariant = LightDivider,
)

@Composable
fun PadLauncherTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PadDarkColorScheme else PadLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PadTypography,
        content = content,
    )
}
