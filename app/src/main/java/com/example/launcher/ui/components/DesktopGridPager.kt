package com.example.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.launcher.domain.model.DesktopAppPresentation
import kotlin.math.ceil

private sealed interface DesktopGridEntry {
    data object PadSettings : DesktopGridEntry
    data object IosCamera : DesktopGridEntry
    data class Installed(val presentation: DesktopAppPresentation) : DesktopGridEntry
}

/**
 * Escritorio horizontal paginado estilo iPadOS 18 con cuadrícula adaptativa.
 * Incluye los iconos integrados "Pad Settings" y "Cámara" junto con las apps instaladas
 * (con camuflaje Safari / App Store cuando está activo).
 */
@Composable
fun DesktopGridPager(
    apps: List<DesktopAppPresentation>,
    isLoading: Boolean,
    homeScrollTrigger: Int,
    onCurrentPageChange: (Int) -> Unit,
    onOpenPadSettings: () -> Unit,
    onOpenCamera: () -> Unit,
    onLaunchApp: (DesktopAppPresentation) -> Unit,
    onHideApp: (DesktopAppPresentation) -> Unit,
    onOpenAppInfo: (DesktopAppPresentation) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = Color.White.copy(alpha = 0.85f))
        }
        return
    }

    val entries = remember(apps) {
        buildList<DesktopGridEntry> {
            add(DesktopGridEntry.PadSettings)
            add(DesktopGridEntry.IosCamera)
            apps.forEach { add(DesktopGridEntry.Installed(it)) }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
    ) {
        val columns = when {
            maxWidth >= 900.dp -> 6
            maxWidth >= 600.dp -> 5
            else -> 4
        }
        val rows = when {
            maxHeight >= 560.dp -> 4
            maxHeight >= 380.dp -> 3
            else -> 2
        }
        val iconSize = if (maxWidth >= 600.dp && maxHeight >= 380.dp) 68.dp else 56.dp
        val pageCapacity = (columns * rows).coerceAtLeast(1)

        val pages = remember(entries, pageCapacity) {
            entries.chunked(pageCapacity)
        }

        val pageCount = pages.size.coerceAtLeast(1)
        val pagerState = rememberPagerState(pageCount = { pageCount })

        LaunchedEffect(pagerState.currentPage) {
            onCurrentPageChange(pagerState.currentPage)
        }

        LaunchedEffect(homeScrollTrigger) {
            if (homeScrollTrigger > 0 && pagerState.currentPage > 0) {
                pagerState.animateScrollToPage(0)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("desktop_horizontal_pager"),
            ) { pageIndex ->
                val pageEntries = pages.getOrElse(pageIndex) { emptyList() }
                val rowCount = ceil(pageEntries.size / columns.toFloat()).toInt().coerceAtLeast(1)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for (row in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (col in 0 until columns) {
                                val idx = row * columns + col
                                if (idx < pageEntries.size) {
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        when (val entry = pageEntries[idx]) {
                                            DesktopGridEntry.PadSettings -> {
                                                PadSettingsDesktopTile(
                                                    iconSize = iconSize,
                                                    onClick = onOpenPadSettings,
                                                )
                                            }
                                            DesktopGridEntry.IosCamera -> {
                                                IosCameraDesktopTile(
                                                    iconSize = iconSize,
                                                    onClick = onOpenCamera,
                                                )
                                            }
                                            is DesktopGridEntry.Installed -> {
                                                val item = entry.presentation
                                                DesktopPresentationTile(
                                                    presentation = item,
                                                    iconSize = iconSize,
                                                    showLabel = true,
                                                    onClick = { onLaunchApp(item) },
                                                    onHideFromDesktop = { onHideApp(item) },
                                                    onOpenAppInfo = { onOpenAppInfo(item) },
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            if (pageCount > 1) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(pageCount) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) Color.White
                                    else Color.White.copy(alpha = 0.40f)
                                )
                        )
                    }
                }
            }
        }
    }
}
