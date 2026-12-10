package com.example.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.launcher.domain.model.CamouflageRole
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.InstalledApp

/**
 * Ícono de aplicación estilo iPadOS 18 ("squircle" redondeado) con soporte para
 * camuflaje dinámico Safari / App Store.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopPresentationTile(
    presentation: DesktopAppPresentation,
    iconSize: Dp = 66.dp,
    showLabel: Boolean = true,
    onClick: () -> Unit,
    onHideFromDesktop: (() -> Unit)? = null,
    onOpenAppInfo: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var showMenu by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "appIconScale",
    )

    val cornerRadius = (iconSize.value * 0.24f).dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = if (onHideFromDesktop != null || onOpenAppInfo != null) {
                        { showMenu = true }
                    } else null,
                )
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("app_tile_${presentation.sourceApp.packageName}"),
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .shadow(
                        elevation = 8.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.25f),
                        spotColor = Color.Black.copy(alpha = 0.35f),
                    )
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.94f))
                    .border(
                        width = 0.75.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = shape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when (presentation.camouflageRole) {
                    CamouflageRole.SAFARI -> {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ios_safari),
                            contentDescription = presentation.displayLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    CamouflageRole.APP_STORE -> {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ios_app_store),
                            contentDescription = presentation.displayLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    CamouflageRole.NONE -> {
                        val bmp = presentation.sourceApp.iconBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = presentation.displayLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = presentation.displayLabel,
                                tint = Color(0xFF0A84FF),
                                modifier = Modifier.size(iconSize * 0.55f),
                            )
                        }
                    }
                }
            }

            if (showLabel) {
                Spacer(modifier = Modifier.height(6.dp))
                DesktopIconLabel(
                    text = presentation.displayLabel,
                    maxWidth = iconSize + 18.dp,
                )
            }
        }

        if (onHideFromDesktop != null || onOpenAppInfo != null) {
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
            ) {
                if (onHideFromDesktop != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_hide_app)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            showMenu = false
                            onHideFromDesktop()
                        },
                    )
                }
                if (onOpenAppInfo != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_app_info)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            showMenu = false
                            onOpenAppInfo()
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun DesktopAppTile(
    app: InstalledApp,
    iconSize: Dp = 66.dp,
    showLabel: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DesktopPresentationTile(
        presentation = DesktopAppPresentation(
            sourceApp = app,
            displayLabel = app.label,
            camouflageRole = CamouflageRole.NONE,
            launchPackageName = app.packageName,
        ),
        iconSize = iconSize,
        showLabel = showLabel,
        onClick = onClick,
        modifier = modifier,
    )
}

/**
 * Ícono propio de "Pad Settings" para el escritorio con diseño vectorial estilo Apple.
 */
@Composable
fun PadSettingsDesktopTile(
    iconSize: Dp = 66.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "padSettingsTileScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("desktop_pad_settings_tile"),
    ) {
        SettingsSystemIcon(size = iconSize)
        Spacer(modifier = Modifier.height(6.dp))
        DesktopIconLabel(
            text = stringResource(R.string.dock_settings),
            maxWidth = iconSize + 24.dp,
        )
    }
}

/**
 * Ícono integrado de "Cámara" estilo iPhone para el escritorio.
 */
@Composable
fun IosCameraDesktopTile(
    iconSize: Dp = 66.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cameraTileScale",
    )
    val shape = RoundedCornerShape((iconSize.value * 0.24f).dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("desktop_ios_camera_tile"),
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(8.dp, shape)
                .clip(shape)
                .border(0.75.dp, Color.White.copy(alpha = 0.5f), shape),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ios_camera),
                contentDescription = stringResource(R.string.camera_app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        DesktopIconLabel(
            text = stringResource(R.string.camera_app_name),
            maxWidth = iconSize + 18.dp,
        )
    }
}

/**
 * Ícono integrado de "Clima" estilo iOS 18 para el escritorio.
 */
@Composable
fun IosWeatherDesktopTile(
    iconSize: Dp = 66.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "weatherTileScale",
    )
    val shape = RoundedCornerShape((iconSize.value * 0.24f).dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("desktop_ios_weather_tile"),
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .shadow(8.dp, shape)
                .clip(shape)
                .border(0.75.dp, Color.White.copy(alpha = 0.5f), shape),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ios_weather),
                contentDescription = stringResource(R.string.weather_app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        DesktopIconLabel(
            text = stringResource(R.string.weather_app_name),
            maxWidth = iconSize + 18.dp,
        )
    }
}

@Composable
private fun DesktopIconLabel(
    text: String,
    maxWidth: Dp,
) {
    Text(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.55f),
                offset = Offset(0f, 1.5f),
                blurRadius = 4f,
            ),
        ),
        modifier = Modifier.width(maxWidth),
    )
}

@Composable
fun SettingsSystemIcon(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFE5E7EB), Color(0xFF9CA3AF), Color(0xFF6B7280)),
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.55f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(
                color = Color(0xFF1F2937).copy(alpha = 0.16f),
                radius = this.size.minDimension * 0.36f,
                center = c,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.dock_settings),
            tint = Color(0xFF1E293B),
            modifier = Modifier.size(size * 0.64f),
        )
    }
}

@Composable
fun SiriSystemIcon(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B)),
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8),
                        Color(0xFFA855F7),
                        Color(0xFFEC4899),
                        Color.Transparent,
                    ),
                ),
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF67E8F9).copy(alpha = 0.9f),
                        Color(0xFFF472B6).copy(alpha = 0.85f),
                    ),
                ),
                radius = this.size.minDimension * 0.34f,
            )
        }
    }
}

@Composable
fun AppLibrarySystemIcon(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape((size.value * 0.24f).dp)
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.4f), shape)
            .padding(size * 0.19f),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniTile(Color(0xFF93C5FD), Modifier.weight(1f))
                MiniTile(Color(0xFF67E8F9), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniTile(Color(0xFFFDA4AF), Modifier.weight(1f))
                MiniTile(Color(0xFFFDE047), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniTile(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(12.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color),
    )
}
