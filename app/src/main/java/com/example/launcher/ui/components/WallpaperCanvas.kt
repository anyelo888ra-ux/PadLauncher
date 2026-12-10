package com.example.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.launcher.data.wallpaper.SvgWallpaperLoader
import com.example.launcher.domain.model.WallpaperPreset

/**
 * Fondo de pantalla dinámico estilo iOS 18 / iPadOS 18.
 * Soporta tanto los fondos vectoriales SVG de assets/wallpapers/ como los degradados dinámicos.
 */
@Composable
fun WallpaperCanvas(
    preset: WallpaperPreset,
    svgWallpaperAsset: String?,
    svgWallpaperLoader: SvgWallpaperLoader,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    var svgBitmap by remember(svgWallpaperAsset) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(svgWallpaperAsset) {
        svgBitmap = if (!svgWallpaperAsset.isNullOrBlank()) {
            svgWallpaperLoader.loadSvgBitmap(svgWallpaperAsset, 1600, 1000)
        } else {
            null
        }
    }

    if (svgBitmap != null) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                bitmap = svgBitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (isDarkMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                )
            }
        }
        return
    }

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
