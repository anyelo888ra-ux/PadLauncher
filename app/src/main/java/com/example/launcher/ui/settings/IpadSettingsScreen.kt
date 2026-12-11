package com.example.launcher.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.launcher.data.wallpaper.SvgWallpaperLoader
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences
import com.example.launcher.domain.model.SvgWallpaperCatalog
import com.example.launcher.domain.model.SvgWallpaperItem
import com.example.launcher.domain.model.UpdateStatus
import com.example.launcher.domain.model.WallpaperCatalog
import com.example.launcher.domain.model.WallpaperPreset
import com.example.ui.theme.AppleBlueDark
import com.example.ui.theme.AppleBlueLight
import com.example.ui.theme.AppleGreenDark
import com.example.ui.theme.AppleGreenLight
import com.example.ui.theme.AppleIndigoLight
import com.example.ui.theme.AppleOrangeLight
import com.example.ui.theme.ApplePinkLight

enum class SettingsSection {
    WALLPAPER,
    APPEARANCE,
    HOME_WIDGETS,
    HIDDEN_APPS,
    IOS_DEFAULTS,
    SOFTWARE_UPDATE,
    LAUNCHER_INFO,
}

/**
 * Pantalla integrada "Pad Settings" con diseño split-view estilo iPadOS 18.
 * Incluye acceso destacado arriba para fijar el Launcher predeterminado, galería SVG (9 fondos),
 * Pantalla de Inicio y Widgets, camuflaje único Safari / App Store y actualización oficial en GitHub.
 */
@Composable
fun IpadSettingsScreen(
    preferences: LauncherPreferences,
    allApps: List<InstalledApp>,
    detectedBrowsers: List<InstalledApp>,
    detectedStores: List<InstalledApp>,
    updateStatus: UpdateStatus,
    svgWallpaperLoader: SvgWallpaperLoader,
    initialSection: SettingsSection = SettingsSection.WALLPAPER,
    onSelectWallpaper: (String) -> Unit,
    onSelectSvgWallpaper: (String) -> Unit,
    onImportGalleryWallpaper: (Uri) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetShowDesktopWidgets: (Boolean) -> Unit,
    onSetParallaxAndBlurEnabled: (Boolean) -> Unit,
    onOpenWeatherApp: () -> Unit,
    onTogglePackageHidden: (String, Boolean) -> Unit,
    onSetIosCamouflageEnabled: (Boolean) -> Unit,
    onSelectPreferredBrowser: (String?) -> Unit,
    onSelectPreferredStore: (String?) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenOfficialReleaseInBrowser: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onOpenAndroidSystemSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember { mutableStateOf(initialSection) }
    var hiddenAppsSearch by remember { mutableStateOf("") }

    LaunchedEffect(initialSection) {
        selectedSection = initialSection
    }

    val isDark = preferences.isDarkMode
    val accentBlue = if (isDark) AppleBlueDark else AppleBlueLight
    val outerBackdrop = Color.Black.copy(alpha = 0.45f)
    val windowShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(outerBackdrop)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(horizontal = 24.dp, vertical = 22.dp)
            .testTag("ipad_settings_screen"),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 1060.dp)
                .fillMaxSize()
                .shadow(24.dp, windowShape)
                .clip(windowShape)
                .background(MaterialTheme.colorScheme.background)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    shape = windowShape,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            val isWideLayout = maxWidth >= 680.dp

            if (isWideLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    SettingsSidebar(
                        selectedSection = selectedSection,
                        hiddenCount = preferences.hiddenPackages.size,
                        updateAvailable = updateStatus.isUpdateAvailable,
                        accentColor = accentBlue,
                        onSelectSection = { selectedSection = it },
                        onDismiss = onDismiss,
                        modifier = Modifier
                            .width(292.dp)
                            .fillMaxHeight(),
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(22.dp),
                    ) {
                        DefaultLauncherTopBanner(
                            accentColor = accentBlue,
                            onClick = onOpenDefaultHomeSettings,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        SettingsDetailPane(
                            selectedSection = selectedSection,
                            preferences = preferences,
                            allApps = allApps,
                            detectedBrowsers = detectedBrowsers,
                            detectedStores = detectedStores,
                            updateStatus = updateStatus,
                            svgWallpaperLoader = svgWallpaperLoader,
                            hiddenAppsSearch = hiddenAppsSearch,
                            onHiddenAppsSearchChange = { hiddenAppsSearch = it },
                            onSelectWallpaper = onSelectWallpaper,
                            onSelectSvgWallpaper = onSelectSvgWallpaper,
                            onImportGalleryWallpaper = onImportGalleryWallpaper,
                            onSetDarkMode = onSetDarkMode,
                            onSetShowDesktopWidgets = onSetShowDesktopWidgets,
                            onSetParallaxAndBlurEnabled = onSetParallaxAndBlurEnabled,
                            onOpenWeatherApp = onOpenWeatherApp,
                            onTogglePackageHidden = onTogglePackageHidden,
                            onSetIosCamouflageEnabled = onSetIosCamouflageEnabled,
                            onSelectPreferredBrowser = onSelectPreferredBrowser,
                            onSelectPreferredStore = onSelectPreferredStore,
                            onCheckUpdates = onCheckUpdates,
                            onOpenOfficialReleaseInBrowser = onOpenOfficialReleaseInBrowser,
                            onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                            onOpenAndroidSystemSettings = onOpenAndroidSystemSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    CompactSettingsHeader(
                        selectedSection = selectedSection,
                        accentColor = accentBlue,
                        onSelectSection = { selectedSection = it },
                        onDismiss = onDismiss,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        DefaultLauncherTopBanner(
                            accentColor = accentBlue,
                            onClick = onOpenDefaultHomeSettings,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SettingsDetailPane(
                            selectedSection = selectedSection,
                            preferences = preferences,
                            allApps = allApps,
                            detectedBrowsers = detectedBrowsers,
                            detectedStores = detectedStores,
                            updateStatus = updateStatus,
                            svgWallpaperLoader = svgWallpaperLoader,
                            hiddenAppsSearch = hiddenAppsSearch,
                            onHiddenAppsSearchChange = { hiddenAppsSearch = it },
                            onSelectWallpaper = onSelectWallpaper,
                            onSelectSvgWallpaper = onSelectSvgWallpaper,
                            onImportGalleryWallpaper = onImportGalleryWallpaper,
                            onSetDarkMode = onSetDarkMode,
                            onSetShowDesktopWidgets = onSetShowDesktopWidgets,
                            onSetParallaxAndBlurEnabled = onSetParallaxAndBlurEnabled,
                            onOpenWeatherApp = onOpenWeatherApp,
                            onTogglePackageHidden = onTogglePackageHidden,
                            onSetIosCamouflageEnabled = onSetIosCamouflageEnabled,
                            onSelectPreferredBrowser = onSelectPreferredBrowser,
                            onSelectPreferredStore = onSelectPreferredStore,
                            onCheckUpdates = onCheckUpdates,
                            onOpenOfficialReleaseInBrowser = onOpenOfficialReleaseInBrowser,
                            onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                            onOpenAndroidSystemSettings = onOpenAndroidSystemSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DefaultLauncherTopBanner(
    accentColor: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(accentColor, accentColor.copy(alpha = 0.82f)),
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("top_default_launcher_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_set_default_home),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.settings_default_home_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsSidebar(
    selectedSection: SettingsSection,
    hiddenCount: Int,
    updateAvailable: Boolean,
    accentColor: Color,
    onSelectSection: (SettingsSection) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 6.dp),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    .testTag("settings_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.siri_close),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_home_widgets),
            icon = Icons.Rounded.Widgets,
            iconTintBg = Color(0xFF0EA5E9),
            selected = selectedSection == SettingsSection.HOME_WIDGETS,
            accentColor = accentColor,
            testTag = "settings_nav_home_widgets",
            onClick = { onSelectSection(SettingsSection.HOME_WIDGETS) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_wallpaper),
            icon = Icons.Rounded.Wallpaper,
            iconTintBg = ApplePinkLight,
            selected = selectedSection == SettingsSection.WALLPAPER,
            accentColor = accentColor,
            testTag = "settings_nav_wallpaper",
            onClick = { onSelectSection(SettingsSection.WALLPAPER) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_appearance),
            icon = Icons.Rounded.Brightness6,
            iconTintBg = AppleIndigoLight,
            selected = selectedSection == SettingsSection.APPEARANCE,
            accentColor = accentColor,
            testTag = "settings_nav_appearance",
            onClick = { onSelectSection(SettingsSection.APPEARANCE) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_ios_defaults),
            icon = Icons.Rounded.Explore,
            iconTintBg = AppleBlueLight,
            selected = selectedSection == SettingsSection.IOS_DEFAULTS,
            accentColor = accentColor,
            testTag = "settings_nav_ios_defaults",
            onClick = { onSelectSection(SettingsSection.IOS_DEFAULTS) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_hidden_apps),
            badge = if (hiddenCount > 0) hiddenCount.toString() else null,
            icon = Icons.Rounded.VisibilityOff,
            iconTintBg = AppleOrangeLight,
            selected = selectedSection == SettingsSection.HIDDEN_APPS,
            accentColor = accentColor,
            testTag = "settings_nav_hidden_apps",
            onClick = { onSelectSection(SettingsSection.HIDDEN_APPS) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_software_update),
            badge = if (updateAvailable) "1" else null,
            badgeHighlight = updateAvailable,
            icon = Icons.Rounded.SystemUpdate,
            iconTintBg = AppleGreenLight,
            selected = selectedSection == SettingsSection.SOFTWARE_UPDATE,
            accentColor = accentColor,
            testTag = "settings_nav_software_update",
            onClick = { onSelectSection(SettingsSection.SOFTWARE_UPDATE) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        SidebarItem(
            title = stringResource(R.string.settings_cat_launcher),
            icon = Icons.Rounded.Info,
            iconTintBg = Color(0xFF64748B),
            selected = selectedSection == SettingsSection.LAUNCHER_INFO,
            accentColor = accentColor,
            testTag = "settings_nav_launcher",
            onClick = { onSelectSection(SettingsSection.LAUNCHER_INFO) },
        )
    }
}

@Composable
private fun SidebarItem(
    title: String,
    icon: ImageVector,
    iconTintBg: Color,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    badge: String? = null,
    badgeHighlight: Boolean = false,
    onClick: () -> Unit,
) {
    val containerColor = if (selected) accentColor else Color.Transparent
    val textColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) Color.White.copy(alpha = 0.22f) else iconTintBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (badge != null) {
            val badgeBg = when {
                badgeHighlight && !selected -> AppleOrangeLight
                selected -> Color.White.copy(alpha = 0.25f)
                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            }
            val badgeText = if (badgeHighlight && !selected) Color.White else textColor
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeText,
                )
            }
        }
    }
}

@Composable
private fun CompactSettingsHeader(
    selectedSection: SettingsSection,
    accentColor: Color,
    onSelectSection: (SettingsSection) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.siri_close))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                SettingsSection.HOME_WIDGETS to R.string.settings_cat_home_widgets,
                SettingsSection.WALLPAPER to R.string.settings_cat_wallpaper,
                SettingsSection.IOS_DEFAULTS to R.string.settings_cat_ios_defaults,
                SettingsSection.SOFTWARE_UPDATE to R.string.settings_cat_software_update,
            ).forEach { (section, labelRes) ->
                val active = section == selectedSection
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (active) accentColor
                            else MaterialTheme.colorScheme.surface
                        )
                        .clickable { onSelectSection(section) }
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDetailPane(
    selectedSection: SettingsSection,
    preferences: LauncherPreferences,
    allApps: List<InstalledApp>,
    detectedBrowsers: List<InstalledApp>,
    detectedStores: List<InstalledApp>,
    updateStatus: UpdateStatus,
    svgWallpaperLoader: SvgWallpaperLoader,
    hiddenAppsSearch: String,
    onHiddenAppsSearchChange: (String) -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onSelectSvgWallpaper: (String) -> Unit,
    onImportGalleryWallpaper: (Uri) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetShowDesktopWidgets: (Boolean) -> Unit,
    onSetParallaxAndBlurEnabled: (Boolean) -> Unit,
    onOpenWeatherApp: () -> Unit,
    onTogglePackageHidden: (String, Boolean) -> Unit,
    onSetIosCamouflageEnabled: (Boolean) -> Unit,
    onSelectPreferredBrowser: (String?) -> Unit,
    onSelectPreferredStore: (String?) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenOfficialReleaseInBrowser: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onOpenAndroidSystemSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        when (selectedSection) {
            SettingsSection.HOME_WIDGETS -> HomeWidgetsSettingsPane(
                preferences = preferences,
                onSetShowDesktopWidgets = onSetShowDesktopWidgets,
                onSetParallaxAndBlurEnabled = onSetParallaxAndBlurEnabled,
                onOpenWeatherApp = onOpenWeatherApp,
            )

            SettingsSection.WALLPAPER -> WallpaperSettingsPane(
                selectedWallpaperId = preferences.wallpaperId,
                selectedSvgAsset = preferences.svgWallpaperAsset,
                customWallpaperPath = preferences.customWallpaperPath,
                svgWallpaperLoader = svgWallpaperLoader,
                isDarkMode = preferences.isDarkMode,
                onSelectWallpaper = onSelectWallpaper,
                onSelectSvgWallpaper = onSelectSvgWallpaper,
                onImportGalleryWallpaper = onImportGalleryWallpaper,
            )

            SettingsSection.APPEARANCE -> AppearanceSettingsPane(
                isDarkMode = preferences.isDarkMode,
                onSetDarkMode = onSetDarkMode,
            )

            SettingsSection.HIDDEN_APPS -> HiddenAppsSettingsPane(
                allApps = allApps,
                hiddenPackages = preferences.hiddenPackages,
                searchQuery = hiddenAppsSearch,
                isDarkMode = preferences.isDarkMode,
                onSearchChange = onHiddenAppsSearchChange,
                onToggleHidden = onTogglePackageHidden,
            )

            SettingsSection.IOS_DEFAULTS -> IosDefaultsSettingsPane(
                preferences = preferences,
                detectedBrowsers = detectedBrowsers,
                detectedStores = detectedStores,
                onSetIosCamouflageEnabled = onSetIosCamouflageEnabled,
                onSelectPreferredBrowser = onSelectPreferredBrowser,
                onSelectPreferredStore = onSelectPreferredStore,
            )

            SettingsSection.SOFTWARE_UPDATE -> SoftwareUpdateSettingsPane(
                updateStatus = updateStatus,
                isDarkMode = preferences.isDarkMode,
                onCheckUpdates = onCheckUpdates,
                onOpenOfficialReleaseInBrowser = onOpenOfficialReleaseInBrowser,
            )

            SettingsSection.LAUNCHER_INFO -> LauncherInfoPane(
                isDarkMode = preferences.isDarkMode,
                onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                onOpenAndroidSystemSettings = onOpenAndroidSystemSettings,
            )
        }
    }
}

@Composable
private fun HomeWidgetsSettingsPane(
    preferences: LauncherPreferences,
    onSetShowDesktopWidgets: (Boolean) -> Unit,
    onSetParallaxAndBlurEnabled: (Boolean) -> Unit,
    onOpenWeatherApp: () -> Unit,
) {
    val greenAccent = if (preferences.isDarkMode) AppleGreenDark else AppleGreenLight
    val accentBlue = if (preferences.isDarkMode) AppleBlueDark else AppleBlueLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_home_widgets_header),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.settings_home_widgets_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.settings_widgets_toggle),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = preferences.showDesktopWidgets,
                onCheckedChange = onSetShowDesktopWidgets,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = greenAccent,
                ),
                modifier = Modifier.testTag("settings_widgets_switch"),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_parallax_blur_toggle),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.settings_parallax_blur_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = preferences.parallaxAndBlurEnabled,
                onCheckedChange = onSetParallaxAndBlurEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = greenAccent,
                ),
                modifier = Modifier.testTag("settings_parallax_blur_switch"),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_widgets_city_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = accentBlue,
                    )
                    Text(
                        text = preferences.weatherCityName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = onOpenWeatherApp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("settings_open_weather_button"),
                ) {
                    Text(stringResource(R.string.weather_app_name))
                }
            }
        }
    }
}

@Composable
private fun WallpaperSettingsPane(
    selectedWallpaperId: String,
    selectedSvgAsset: String?,
    customWallpaperPath: String?,
    svgWallpaperLoader: SvgWallpaperLoader,
    isDarkMode: Boolean,
    onSelectWallpaper: (String) -> Unit,
    onSelectSvgWallpaper: (String) -> Unit,
    onImportGalleryWallpaper: (Uri) -> Unit,
) {
    val accentBlue = if (isDarkMode) AppleBlueDark else AppleBlueLight
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            onImportGalleryWallpaper(uri)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = stringResource(R.string.settings_wallpaper_header),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_wallpaper_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = { galleryLauncher.launch("image/*") },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("wallpaper_import_gallery_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.settings_wallpaper_import_gallery))
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 165.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (!customWallpaperPath.isNullOrBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CustomWallpaperPreviewCard(
                        filePath = customWallpaperPath,
                        svgWallpaperLoader = svgWallpaperLoader,
                        accentColor = accentBlue,
                        onPickNew = { galleryLauncher.launch("image/*") },
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.settings_wallpaper_svg_section),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            items(
                items = SvgWallpaperCatalog.items,
                key = { "svg_${it.fileName}" },
            ) { item ->
                SvgWallpaperPreviewCard(
                    item = item,
                    svgWallpaperLoader = svgWallpaperLoader,
                    isSelected = customWallpaperPath.isNullOrBlank() && selectedSvgAsset == item.fileName,
                    accentColor = accentBlue,
                    onClick = { onSelectSvgWallpaper(item.fileName) },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.settings_wallpaper_gradients_section),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            items(
                items = WallpaperCatalog.presets,
                key = { it.id },
            ) { preset ->
                WallpaperPreviewCard(
                    preset = preset,
                    isDarkMode = isDarkMode,
                    isSelected = customWallpaperPath.isNullOrBlank() &&
                        selectedSvgAsset == null &&
                        preset.id == selectedWallpaperId,
                    accentColor = accentBlue,
                    onClick = { onSelectWallpaper(preset.id) },
                )
            }
        }
    }
}

@Composable
private fun CustomWallpaperPreviewCard(
    filePath: String,
    svgWallpaperLoader: SvgWallpaperLoader,
    accentColor: Color,
    onPickNew: () -> Unit,
) {
    val cardShape = RoundedCornerShape(18.dp)
    var previewBitmap by remember(filePath) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(filePath) {
        previewBitmap = svgWallpaperLoader.loadCustomWallpaperBitmap(filePath, 600)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(2.5.dp, accentColor, cardShape)
            .clickable(onClick = onPickNew)
            .padding(12.dp)
            .testTag("custom_wallpaper_preview_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .width(124.dp)
                .height(74.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap!!,
                    contentDescription = stringResource(R.string.settings_wallpaper_custom_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_wallpaper_custom_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.settings_wallpaper_custom_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun SvgWallpaperPreviewCard(
    item: SvgWallpaperItem,
    svgWallpaperLoader: SvgWallpaperLoader,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(18.dp)
    var previewBitmap by remember(item.fileName) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(item.fileName) {
        previewBitmap = svgWallpaperLoader.loadSvgBitmap(item.fileName, 400, 250)
    }

    Column(
        modifier = Modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape,
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("svg_wallpaper_card_${item.fileName}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap!!,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WallpaperPreviewCard(
    preset: WallpaperPreset,
    isDarkMode: Boolean,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val colors = if (isDarkMode) preset.darkColors else preset.lightColors
    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape,
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("wallpaper_card_${preset.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = colors,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(preset.orbPrimary.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.25f),
                        radius = size.maxDimension * 0.5f,
                    ),
                    radius = size.maxDimension * 0.5f,
                    center = Offset(size.width * 0.78f, size.height * 0.25f),
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = preset.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = preset.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun IosDefaultsSettingsPane(
    preferences: LauncherPreferences,
    detectedBrowsers: List<InstalledApp>,
    detectedStores: List<InstalledApp>,
    onSetIosCamouflageEnabled: (Boolean) -> Unit,
    onSelectPreferredBrowser: (String?) -> Unit,
    onSelectPreferredStore: (String?) -> Unit,
) {
    val greenAccent = if (preferences.isDarkMode) AppleGreenDark else AppleGreenLight
    val accentBlue = if (preferences.isDarkMode) AppleBlueDark else AppleBlueLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_ios_defaults_header),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.settings_ios_defaults_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.settings_ios_camouflage_toggle),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = preferences.iosCamouflageEnabled,
                onCheckedChange = onSetIosCamouflageEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = greenAccent,
                ),
                modifier = Modifier.testTag("ios_camouflage_switch"),
            )
        }

        DefaultTargetSelectorCard(
            title = stringResource(R.string.settings_ios_pick_browser),
            drawableIconRes = R.drawable.ic_ios_safari,
            apps = detectedBrowsers,
            selectedPackage = preferences.preferredBrowserPackage ?: detectedBrowsers.firstOrNull()?.packageName,
            accentColor = accentBlue,
            onSelectPackage = onSelectPreferredBrowser,
        )

        DefaultTargetSelectorCard(
            title = stringResource(R.string.settings_ios_pick_store),
            drawableIconRes = R.drawable.ic_ios_app_store,
            apps = detectedStores,
            selectedPackage = preferences.preferredStorePackage ?: detectedStores.firstOrNull()?.packageName,
            accentColor = accentBlue,
            onSelectPackage = onSelectPreferredStore,
        )
    }
}

@Composable
private fun DefaultTargetSelectorCard(
    title: String,
    drawableIconRes: Int,
    apps: List<InstalledApp>,
    selectedPackage: String?,
    accentColor: Color,
    onSelectPackage: (String?) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(18.dp),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(id = drawableIconRes),
                contentDescription = title,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        if (apps.isEmpty()) {
            Text(
                text = stringResource(R.string.settings_ios_none_detected),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            apps.forEach { app ->
                val isSelected = app.packageName == selectedPackage
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) accentColor.copy(alpha = 0.10f) else Color.Transparent
                        )
                        .clickable { onSelectPackage(app.packageName) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (app.iconBitmap != null) {
                        Image(
                            bitmap = app.iconBitmap,
                            contentDescription = app.label,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelectPackage(app.packageName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SoftwareUpdateSettingsPane(
    updateStatus: UpdateStatus,
    isDarkMode: Boolean,
    onCheckUpdates: () -> Unit,
    onOpenOfficialReleaseInBrowser: () -> Unit,
) {
    val accentBlue = if (isDarkMode) AppleBlueDark else AppleBlueLight
    val greenAccent = if (isDarkMode) AppleGreenDark else AppleGreenLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_update_header),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (updateStatus.isUpdateAvailable) AppleOrangeLight.copy(alpha = 0.16f)
                            else greenAccent.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = if (updateStatus.isUpdateAvailable) AppleOrangeLight else greenAccent,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (updateStatus.isUpdateAvailable) {
                            "${stringResource(R.string.settings_update_available_title)} (${updateStatus.latestVersion.orEmpty()})"
                        } else {
                            stringResource(R.string.settings_update_up_to_date)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "PadLauncher v${updateStatus.currentVersion}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = stringResource(R.string.settings_update_security_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onCheckUpdates,
                    enabled = !updateStatus.isChecking,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("settings_check_updates_button"),
                ) {
                    if (updateStatus.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.settings_update_check_now))
                }

                Button(
                    onClick = onOpenOfficialReleaseInBrowser,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("settings_download_github_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.settings_update_download_github))
                }
            }
        }
    }
}

@Composable
private fun AppearanceSettingsPane(
    isDarkMode: Boolean,
    onSetDarkMode: (Boolean) -> Unit,
) {
    val accentBlue = if (isDarkMode) AppleBlueDark else AppleBlueLight
    val greenAccent = if (isDarkMode) AppleGreenDark else AppleGreenLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = stringResource(R.string.settings_appearance_header),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.settings_appearance_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                ThemeModeOptionCard(
                    title = stringResource(R.string.settings_appearance_light),
                    isDarkPreview = false,
                    selected = !isDarkMode,
                    accentColor = accentBlue,
                    testTag = "appearance_light_card",
                    onClick = { onSetDarkMode(false) },
                    modifier = Modifier.weight(1f),
                )
                ThemeModeOptionCard(
                    title = stringResource(R.string.settings_appearance_dark),
                    isDarkPreview = true,
                    selected = isDarkMode,
                    accentColor = accentBlue,
                    testTag = "appearance_dark_card",
                    onClick = { onSetDarkMode(true) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.settings_appearance_dark),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onSetDarkMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = greenAccent,
                    ),
                    modifier = Modifier.testTag("appearance_dark_switch"),
                )
            }
        }
    }
}

@Composable
private fun ThemeModeOptionCard(
    title: String,
    isDarkPreview: Boolean,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (isDarkPreview) Color(0xFF0F172A) else Color(0xFFE0F2FE)
    val dockColor = if (isDarkPreview) Color(0xCC1E293B) else Color(0xCCFFFFFF)
    val tileColor = if (isDarkPreview) Color(0xFF334155) else Color(0xFFFFFFFF)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(14.dp),
                )
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(tileColor.copy(alpha = 0.9f))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.7f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(dockColor)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun HiddenAppsSettingsPane(
    allApps: List<InstalledApp>,
    hiddenPackages: Set<String>,
    searchQuery: String,
    isDarkMode: Boolean,
    onSearchChange: (String) -> Unit,
    onToggleHidden: (String, Boolean) -> Unit,
) {
    val greenAccent = if (isDarkMode) AppleGreenDark else AppleGreenLight
    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) allApps
        else allApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.settings_hidden_header),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.settings_hidden_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            placeholder = { Text(stringResource(R.string.settings_hidden_search)) },
            leadingIcon = {
                Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.siri_close),
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hidden_apps_search_input"),
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                ),
        ) {
            itemsIndexed(
                items = filteredApps,
                key = { _, app -> app.packageName },
            ) { index, app ->
                val isHidden = app.packageName in hiddenPackages

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleHidden(app.packageName, !isHidden) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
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
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Switch(
                        checked = isHidden,
                        onCheckedChange = { checked -> onToggleHidden(app.packageName, checked) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = greenAccent,
                        ),
                        modifier = Modifier.testTag("hide_switch_${app.packageName}"),
                    )
                }

                if (index < filteredApps.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LauncherInfoPane(
    isDarkMode: Boolean,
    onOpenDefaultHomeSettings: () -> Unit,
    onOpenAndroidSystemSettings: () -> Unit,
) {
    val accentBlue = if (isDarkMode) AppleBlueDark else AppleBlueLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_launcher_header),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentBlue.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = accentBlue,
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = stringResource(R.string.settings_launcher_desc),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onOpenDefaultHomeSettings,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("set_default_home_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.settings_set_default_home))
                }

                OutlinedButton(
                    onClick = onOpenAndroidSystemSettings,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("open_android_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.control_center_android_settings))
                }
            }
        }
    }
}
