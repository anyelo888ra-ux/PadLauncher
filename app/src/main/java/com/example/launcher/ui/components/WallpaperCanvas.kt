package com.example.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.example.launcher.domain.model.WallpaperPreset

/**
 * Fondo de pantalla dinámico estilo iOS 18 / iPadOS 18 con degradados suaves
 * y halos luminosos adaptados automáticamente a Modo Claro y Modo Oscuro.
 */
@Composable
fun WallpaperCanvas(
    preset: WallpaperPreset,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val targetColors = if (isDarkMode) preset.darkColors else preset.lightColors

    val topColor by animateColorAsState(
        targetValue = targetColors.getOrElse(0) { preset.lightColors.first() },
        animationSpec = tween(durationMillis = 450),
        label = "wallpaperTop",
    )
    val midColor by animateColorAsState(
        targetValue = targetColors.getOrElse(1) { topColor },
        animationSpec = tween(durationMillis = 450),
        label = "wallpaperMid",
    )
    val bottomColor by animateColorAsState(
        targetValue = targetColors.getOrElse(2) { midColor },
        animationSpec = tween(durationMillis = 450),
        label = "wallpaperBottom",
    )

    val orbAlpha = if (isDarkMode) 0.28f else 0.40f

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(topColor, midColor, bottomColor),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
        )

        // Halo orgánico superior derecho estilo iPadOS 18
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    preset.orbPrimary.copy(alpha = orbAlpha),
                    preset.orbPrimary.copy(alpha = 0f),
                ),
                center = Offset(size.width * 0.82f, size.height * 0.22f),
                radius = size.maxDimension * 0.55f,
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.82f, size.height * 0.22f),
        )

        // Halo secundario inferior izquierdo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    preset.orbSecondary.copy(alpha = orbAlpha * 0.85f),
                    preset.orbSecondary.copy(alpha = 0f),
                ),
                center = Offset(size.width * 0.18f, size.height * 0.78f),
                radius = size.maxDimension * 0.50f,
            ),
            radius = size.maxDimension * 0.50f,
            center = Offset(size.width * 0.18f, size.height * 0.78f),
        )
    }
}
