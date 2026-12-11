package com.example.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.launcher.data.wallpaper.SvgWallpaperLoader
import com.example.launcher.domain.model.WallpaperPreset

/**
 * Fondo de pantalla dinámico estilo iOS 18 / iPadOS 18.
 * Soporta imágenes importadas de Galería (PNG/JPG), fondos vectoriales SVG de assets/wallpapers/
 * y degradados dinámicos, con efecto Parallax horizontal al deslizar páginas del escritorio.
 */
@Composable
fun WallpaperCanvas(
    preset: WallpaperPreset,
    svgWallpaperAsset: String?,
    customWallpaperPath: String?,
    svgWallpaperLoader: SvgWallpaperLoader,
    isDarkMode: Boolean,
    parallaxProgress: Float = 0f,
    parallaxEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var customBitmap by remember(customWallpaperPath) { mutableStateOf<ImageBitmap?>(null) }
    var svgBitmap by remember(svgWallpaperAsset) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(customWallpaperPath) {
        customBitmap = if (!customWallpaperPath.isNullOrBlank()) {
            svgWallpaperLoader.loadCustomWallpaperBitmap(customWallpaperPath, 1920)
        } else {
            null
        }
    }

    LaunchedEffect(svgWallpaperAsset, customWallpaperPath) {
        svgBitmap = if (customWallpaperPath.isNullOrBlank() && !svgWallpaperAsset.isNullOrBlank()) {
            svgWallpaperLoader.loadSvgBitmap(svgWallpaperAsset, 1600, 1000)
        } else {
            null
        }
    }

    val targetParallax = if (parallaxEnabled) parallaxProgress.coerceIn(0f, 1f) else 0.5f
    val animatedParallax by animateFloatAsState(
        targetValue = targetParallax,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wallpaperParallax",
    )

    val parallaxModifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
            if (parallaxEnabled) {
                scaleX = 1.09f
                scaleY = 1.09f
                translationX = (0.5f - animatedParallax) * 72.dp.toPx()
            } else {
                scaleX = 1f
                scaleY = 1f
                translationX = 0f
            }
        }

    val activeBitmap = customBitmap ?: svgBitmap
    if (activeBitmap != null) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                bitmap = activeBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = parallaxModifier,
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
    val parallaxOffsetFactor = if (parallaxEnabled) (0.5f - animatedParallax) * 0.12f else 0f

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
                center = Offset(size.width * (0.82f + parallaxOffsetFactor), size.height * 0.22f),
                radius = size.maxDimension * 0.55f,
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * (0.82f + parallaxOffsetFactor), size.height * 0.22f),
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    preset.orbSecondary.copy(alpha = orbAlpha * 0.85f),
                    preset.orbSecondary.copy(alpha = 0f),
                ),
                center = Offset(size.width * (0.18f + parallaxOffsetFactor * 1.4f), size.height * 0.78f),
                radius = size.maxDimension * 0.50f,
            ),
            radius = size.maxDimension * 0.50f,
            center = Offset(size.width * (0.18f + parallaxOffsetFactor * 1.4f), size.height * 0.78f),
        )
    }
}
