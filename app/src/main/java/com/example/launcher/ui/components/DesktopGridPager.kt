package com.example.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.launcher.domain.model.AppLibraryCategory
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.InstalledApp
import kotlin.math.ceil

private sealed interface DesktopGridEntry {
    data object PadSettings : DesktopGridEntry
    data object IosCamera : DesktopGridEntry
    data object IosWeather : DesktopGridEntry
    data class Installed(val presentation: DesktopAppPresentation) : DesktopGridEntry
}

/**
 * Escritorio horizontal paginado estilo iPadOS 18 con cuadrícula adaptativa.
 * Incluye los iconos integrados "Pad Settings", "Cámara" y "Clima", las apps reales
 * deduplicadas (únicos Safari y App Store), y la última página dedicada a la
 * Biblioteca de Apps organizada automáticamente por categorías.
 */
@Composable
fun DesktopGridPager(
    apps: List<DesktopAppPresentation>,
    categorizedLibraryApps: Map<AppLibraryCategory, List<InstalledApp>>,
    isLoading: Boolean,
    homeScrollTrigger: Int,
    onCurrentPageChange: (Int) -> Unit,
    onScrollProgressChange: (Float) -> Unit = {},
    onOpenPadSettings: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenWeather: () -> Unit,
    onLaunchApp: (DesktopAppPresentation) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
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
            add(DesktopGridEntry.IosWeather)
            apps.forEach { add(DesktopGridEntry.Installed(it)) }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        val columns = when {
            maxWidth >= 820.dp -> 6
            maxWidth >= 560.dp -> 5
            else -> 4
        }
        val rows = when {
            maxHeight >= 540.dp -> 4
            maxHeight >= 350.dp -> 3
            else -> 2
        }
        val iconSize = if (maxWidth >= 560.dp && maxHeight >= 350.dp) 64.dp else 54.dp
        val pageCapacity = (columns * rows).coerceAtLeast(1)

        val appPages = remember(entries, pageCapacity) {
            entries.chunked(pageCapacity)
        }

        // Última página = Biblioteca de Apps organizada en categorías automáticas
        val totalPages = appPages.size.coerceAtLeast(1) + 1
        val pagerState = rememberPagerState(pageCount = { totalPages })

        LaunchedEffect(pagerState.currentPage) {
            onCurrentPageChange(pagerState.currentPage)
        }

        LaunchedEffect(pagerState, totalPages) {
            snapshotFlow {
                val denom = (totalPages - 1).coerceAtLeast(1)
                ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / denom.toFloat())
                    .coerceIn(0f, 1f)
            }.collect { progress ->
                onScrollProgressChange(progress)
            }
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
                if (pageIndex == totalPages - 1) {
                    DesktopAppLibraryPage(
                        categorizedApps = categorizedLibraryApps,
                        onLaunchApp = onLaunchInstalledApp,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    val pageEntries = appPages.getOrElse(pageIndex) { emptyList() }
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
                                                DesktopGridEntry.IosWeather -> {
                                                    IosWeatherDesktopTile(
                                                        iconSize = iconSize,
                                                        onClick = onOpenWeather,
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
            }

            if (totalPages > 1) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(totalPages) { index ->
                        val active = pagerState.currentPage == index
                        val isLibraryDot = index == totalPages - 1
                        Box(
                            modifier = Modifier
                                .size(if (active) 8.dp else 6.dp)
                                .clip(if (isLibraryDot) RoundedCornerShape(2.dp) else CircleShape)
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

@Composable
private fun DesktopAppLibraryPage(
    categorizedApps: Map<AppLibraryCategory, List<InstalledApp>>,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val nonEmptyCategories = remember(categorizedApps) {
        listOf(
            AppLibraryCategory.INTERNET,
            AppLibraryCategory.TOOLS,
            AppLibraryCategory.GAMES,
            AppLibraryCategory.SYSTEM,
            AppLibraryCategory.OTHER,
        ).mapNotNull { cat ->
            val list = categorizedApps[cat].orEmpty()
            if (list.isNotEmpty()) cat to list else null
        }
    }

    Column(
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag("desktop_app_library_page"),
    ) {
        Text(
            text = stringResource(R.string.app_library_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 230.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(
                items = nonEmptyCategories,
                key = { it.first.name },
            ) { (category, list) ->
                AppCategoryFolderCard(
                    category = category,
                    apps = list,
                    onLaunchApp = onLaunchApp,
                )
            }
        }
    }
}

@Composable
private fun AppCategoryFolderCard(
    category: AppLibraryCategory,
    apps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
) {
    val (titleRes, icon, tint) = when (category) {
        AppLibraryCategory.INTERNET -> Triple(R.string.library_cat_internet, Icons.Rounded.Public, Color(0xFF38BDF8))
        AppLibraryCategory.GAMES -> Triple(R.string.library_cat_games, Icons.Rounded.SportsEsports, Color(0xFFF472B6))
        AppLibraryCategory.TOOLS -> Triple(R.string.library_cat_tools, Icons.Rounded.Build, Color(0xFF4ADE80))
        AppLibraryCategory.SYSTEM -> Triple(R.string.library_cat_system, Icons.Rounded.SettingsApplications, Color(0xFFA78BFA))
        AppLibraryCategory.OTHER -> Triple(R.string.library_cat_other, Icons.Rounded.Apps, Color(0xFFFBBF24))
    }

    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.34f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), shape)
            .padding(14.dp)
            .testTag("library_category_card_${category.name}"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
            }
            Text(
                text = stringResource(R.string.library_apps_count, apps.size),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
            )
        }

        // Muestra hasta 8 apps en 2 filas de 4 dentro de cada categoría
        val previewApps = apps.take(8)
        val chunks = previewApps.chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chunks.forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowApps.forEach { app ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLaunchApp(app) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val iconShape = RoundedCornerShape(12.dp)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(iconShape)
                                    .background(Color.White.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (app.iconBitmap != null) {
                                    Image(
                                        bitmap = app.iconBitmap,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = app.label,
                                        tint = tint,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    repeat(4 - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
