package com.example.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.ui.theme.GlassDarkBorder
import com.example.ui.theme.GlassDarkSurface
import com.example.ui.theme.GlassLightBorder
import com.example.ui.theme.GlassLightSurface

/**
 * Dock inferior flotante y translúcido estilo iPadOS 18 con acceso rápido a:
 * - Aplicaciones principales (Safari / App Store únicos)
 * - Cámara estilo iPhone
 * - Clima estilo iOS 18
 * - Pad Settings
 * - Siri (PadAI Core)
 * - Biblioteca de aplicaciones
 */
@Composable
fun FloatingDock(
    pinnedApps: List<DesktopAppPresentation>,
    isDarkMode: Boolean,
    iconSize: Dp = 52.dp,
    onLaunchApp: (DesktopAppPresentation) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSiri: () -> Unit,
    onOpenAppLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockShape = RoundedCornerShape(28.dp)
    val surfaceColor = if (isDarkMode) GlassDarkSurface else GlassLightSurface
    val borderColor = if (isDarkMode) GlassDarkBorder else GlassLightBorder
    val dividerColor = if (isDarkMode) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.14f)

    Row(
        modifier = modifier
            .shadow(
                elevation = 18.dp,
                shape = dockShape,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.35f),
            )
            .clip(dockShape)
            .background(surfaceColor)
            .border(width = 1.dp, color = borderColor, shape = dockShape)
            .padding(horizontal = 14.dp, vertical = 9.dp)
            .testTag("floating_dock"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        pinnedApps.take(4).forEach { item ->
            DesktopPresentationTile(
                presentation = item,
                iconSize = iconSize,
                showLabel = false,
                onClick = { onLaunchApp(item) },
            )
        }

        if (pinnedApps.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .width(1.dp)
                    .height(iconSize * 0.72f)
                    .background(dividerColor)
            )
        }

        DockSystemButton(
            testTag = "dock_camera_button",
            onClick = onOpenCamera,
        ) {
            val shape = RoundedCornerShape((iconSize.value * 0.24f).dp)
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .shadow(8.dp, shape)
                    .clip(shape)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), shape),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ios_camera),
                    contentDescription = stringResource(R.string.camera_app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        DockSystemButton(
            testTag = "dock_weather_button",
            onClick = onOpenWeather,
        ) {
            val shape = RoundedCornerShape((iconSize.value * 0.24f).dp)
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .shadow(8.dp, shape)
                    .clip(shape)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), shape),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ios_weather),
                    contentDescription = stringResource(R.string.weather_app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        DockSystemButton(
            testTag = "dock_settings_button",
            onClick = onOpenSettings,
        ) {
            SettingsSystemIcon(size = iconSize)
        }

        DockSystemButton(
            testTag = "dock_siri_button",
            onClick = onOpenSiri,
        ) {
            SiriSystemIcon(size = iconSize)
        }

        DockSystemButton(
            testTag = "dock_library_button",
            onClick = onOpenAppLibrary,
        ) {
            AppLibrarySystemIcon(size = iconSize)
        }
    }
}

@Composable
private fun DockSystemButton(
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dockButtonScale",
    )

    Box(
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(2.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
