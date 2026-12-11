package com.example.launcher.ui

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.launcher.domain.model.DesktopOverlay
import com.example.launcher.ui.camera.IosCameraScreen
import com.example.launcher.ui.components.AppLibraryOverlay
import com.example.launcher.ui.components.ControlCenterOverlay
import com.example.launcher.ui.components.DesktopGridPager
import com.example.launcher.ui.components.DesktopWidgetsPanel
import com.example.launcher.ui.components.FloatingDock
import com.example.launcher.ui.components.GitHubUpdateAlertDialog
import com.example.launcher.ui.components.HomeIndicatorBar
import com.example.launcher.ui.components.IosStatusBar
import com.example.launcher.ui.components.OutdatedLauncherWatermark
import com.example.launcher.ui.components.SiriBottomPanel
import com.example.launcher.ui.components.WallpaperCanvas
import com.example.launcher.ui.settings.IpadSettingsScreen
import com.example.launcher.ui.settings.SettingsSection
import com.example.launcher.ui.state.LauncherViewModel
import com.example.launcher.ui.weather.WeatherAppScreen
import com.example.ui.theme.PadLauncherTheme

@Composable
fun PadLauncherApp(viewModel: LauncherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDesktopPage by remember { mutableIntStateOf(0) }
    var desktopScrollProgress by remember { mutableFloatStateOf(0f) }
    var homeScrollTrigger by remember { mutableIntStateOf(0) }
    var requestedSettingsSection by remember { mutableStateOf(SettingsSection.WALLPAPER) }

    // Aplica el brillo configurado desde el Centro de Control a la ventana del Launcher
    LaunchedEffect(uiState.controlCenterState.brightnessFraction) {
        val activity = context as? Activity ?: return@LaunchedEffect
        val params = activity.window.attributes
        params.screenBrightness = uiState.controlCenterState.brightnessFraction
        activity.window.attributes = params
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { failedLabel ->
            snackbarHostState.showSnackbar(
                message = context.getString(R.string.error_launch_app, failedLabel)
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.infoMessages.collect { message ->
            snackbarHostState.showSnackbar(message = message)
        }
    }

    BackHandler(enabled = true) {
        when {
            uiState.showUpdateAlert -> viewModel.dismissUpdateAlert()
            uiState.activeOverlay != DesktopOverlay.None -> viewModel.closeOverlay()
            currentDesktopPage > 0 -> homeScrollTrigger++
        }
    }

    val shouldBlurBackdrop = uiState.preferences.parallaxAndBlurEnabled && (
        uiState.activeOverlay is DesktopOverlay.AppLibrary ||
            uiState.activeOverlay is DesktopOverlay.ControlCenter
        )
    val backdropBlurRadius by animateDpAsState(
        targetValue = if (shouldBlurBackdrop) 18.dp else 0.dp,
        animationSpec = tween(durationMillis = 240),
        label = "desktopFrostedBlur",
    )

    PadLauncherTheme(darkTheme = uiState.preferences.isDarkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Capa de fondo y escritorio con desenfoque dinámico al abrir Biblioteca o Centro de Control
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropBlurRadius > 0.dp) {
                            Modifier.blur(backdropBlurRadius)
                        } else {
                            Modifier
                        }
                    )
            ) {
                // 1. Fondo importado, vectorial SVG iOS 18 o degradado dinámico con Parallax
                WallpaperCanvas(
                    preset = uiState.currentWallpaper,
                    svgWallpaperAsset = uiState.preferences.svgWallpaperAsset,
                    customWallpaperPath = uiState.preferences.customWallpaperPath,
                    svgWallpaperLoader = viewModel.svgWallpaperLoader,
                    isDarkMode = uiState.preferences.isDarkMode,
                    parallaxProgress = desktopScrollProgress,
                    parallaxEnabled = uiState.preferences.parallaxAndBlurEnabled,
                )

                // 2. Escritorio principal: Barra de estado + Isla Dinámica + Widgets + Cuadrícula + Dock + Home Bar
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.displayCutout),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IosStatusBar(
                    status = uiState.systemStatus,
                    dynamicIslandEvent = uiState.dynamicIslandEvent,
                    onDynamicIslandClick = { viewModel.openOverlay(DesktopOverlay.SiriPanel) },
                    onOpenControlCenter = { viewModel.openOverlay(DesktopOverlay.ControlCenter) },
                )

                Spacer(modifier = Modifier.height(4.dp))

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    val useWideWidgetRail = uiState.preferences.showDesktopWidgets && maxWidth >= 820.dp

                    if (useWideWidgetRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 22.dp, end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DesktopWidgetsPanel(
                                weatherState = uiState.weatherState,
                                systemStatus = uiState.systemStatus,
                                systemResources = uiState.systemResources,
                                isDarkMode = uiState.preferences.isDarkMode,
                                isVerticalRail = true,
                                onOpenWeatherApp = { viewModel.openOverlay(DesktopOverlay.Weather) },
                                onOpenPadSettings = {
                                    requestedSettingsSection = SettingsSection.HOME_WIDGETS
                                    viewModel.openOverlay(DesktopOverlay.Settings)
                                },
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(vertical = 8.dp),
                            )

                            DesktopGridPager(
                                apps = uiState.visibleDesktopApps,
                                categorizedLibraryApps = uiState.categorizedLibraryApps,
                                isLoading = uiState.isLoadingApps,
                                homeScrollTrigger = homeScrollTrigger,
                                onCurrentPageChange = { currentDesktopPage = it },
                                onScrollProgressChange = { desktopScrollProgress = it },
                                onOpenPadSettings = {
                                    requestedSettingsSection = SettingsSection.WALLPAPER
                                    viewModel.openOverlay(DesktopOverlay.Settings)
                                },
                                onOpenCamera = { viewModel.openOverlay(DesktopOverlay.Camera) },
                                onOpenWeather = { viewModel.openOverlay(DesktopOverlay.Weather) },
                                onLaunchApp = viewModel::launchPresentation,
                                onLaunchInstalledApp = viewModel::launchApp,
                                onHideApp = { item -> viewModel.hidePackageFromDesktop(item.sourceApp.packageName) },
                                onOpenAppInfo = { item -> viewModel.openAppInfo(item.sourceApp.packageName) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (uiState.preferences.showDesktopWidgets) {
                                DesktopWidgetsPanel(
                                    weatherState = uiState.weatherState,
                                    systemStatus = uiState.systemStatus,
                                    systemResources = uiState.systemResources,
                                    isDarkMode = uiState.preferences.isDarkMode,
                                    isVerticalRail = false,
                                    onOpenWeatherApp = { viewModel.openOverlay(DesktopOverlay.Weather) },
                                    onOpenPadSettings = {
                                        requestedSettingsSection = SettingsSection.HOME_WIDGETS
                                        viewModel.openOverlay(DesktopOverlay.Settings)
                                    },
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            DesktopGridPager(
                                apps = uiState.visibleDesktopApps,
                                categorizedLibraryApps = uiState.categorizedLibraryApps,
                                isLoading = uiState.isLoadingApps,
                                homeScrollTrigger = homeScrollTrigger,
                                onCurrentPageChange = { currentDesktopPage = it },
                                onScrollProgressChange = { desktopScrollProgress = it },
                                onOpenPadSettings = {
                                    requestedSettingsSection = SettingsSection.WALLPAPER
                                    viewModel.openOverlay(DesktopOverlay.Settings)
                                },
                                onOpenCamera = { viewModel.openOverlay(DesktopOverlay.Camera) },
                                onOpenWeather = { viewModel.openOverlay(DesktopOverlay.Weather) },
                                onLaunchApp = viewModel::launchPresentation,
                                onLaunchInstalledApp = viewModel::launchApp,
                                onHideApp = { item -> viewModel.hidePackageFromDesktop(item.sourceApp.packageName) },
                                onOpenAppInfo = { item -> viewModel.openAppInfo(item.sourceApp.packageName) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                FloatingDock(
                    pinnedApps = uiState.dockApps,
                    isDarkMode = uiState.preferences.isDarkMode,
                    onLaunchApp = viewModel::launchPresentation,
                    onOpenCamera = { viewModel.openOverlay(DesktopOverlay.Camera) },
                    onOpenWeather = { viewModel.openOverlay(DesktopOverlay.Weather) },
                    onOpenSettings = {
                        requestedSettingsSection = SettingsSection.WALLPAPER
                        viewModel.openOverlay(DesktopOverlay.Settings)
                    },
                    onOpenSiri = { viewModel.openOverlay(DesktopOverlay.SiriPanel) },
                    onOpenAppLibrary = { viewModel.openOverlay(DesktopOverlay.AppLibrary) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )

                Spacer(modifier = Modifier.height(6.dp))

                HomeIndicatorBar(
                    onHomeClick = {
                        if (uiState.activeOverlay != DesktopOverlay.None) {
                            viewModel.closeOverlay()
                        } else if (currentDesktopPage > 0) {
                            homeScrollTrigger++
                        }
                    }
                )
            }

                // Marca de agua discreta persistente si el launcher está desactualizado respecto a GitHub
                if (uiState.updateStatus.isUpdateAvailable && uiState.activeOverlay == DesktopOverlay.None) {
                    OutdatedLauncherWatermark(
                        onClick = {
                            requestedSettingsSection = SettingsSection.SOFTWARE_UPDATE
                            viewModel.openOverlay(DesktopOverlay.Settings)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 22.dp, bottom = 18.dp),
                    )
                }
            }

            // 3. Centro de Control desplegable desde la esquina superior derecha
            AnimatedVisibility(
                visible = uiState.activeOverlay is DesktopOverlay.ControlCenter,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 4 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 4 }),
            ) {
                ControlCenterOverlay(
                    status = uiState.systemStatus,
                    controlState = uiState.controlCenterState,
                    isDarkMode = uiState.preferences.isDarkMode,
                    onWifiClick = viewModel::openWifiQuickPanel,
                    onVolumeChange = viewModel::setVolumeFraction,
                    onToggleMute = viewModel::toggleMuteVolume,
                    onBrightnessChange = viewModel::setBrightnessFraction,
                    onOpenPadSettings = {
                        requestedSettingsSection = SettingsSection.WALLPAPER
                        viewModel.openOverlay(DesktopOverlay.Settings)
                    },
                    onOpenAndroidSettings = viewModel::openAndroidSystemSettings,
                    onDismiss = viewModel::closeOverlay,
                )
            }

            // 4. Cámara estilo iPhone (CameraX)
            AnimatedVisibility(
                visible = uiState.activeOverlay is DesktopOverlay.Camera,
                enter = fadeIn() + scaleIn(initialScale = 0.96f),
                exit = fadeOut() + scaleOut(targetScale = 0.96f),
            ) {
                IosCameraScreen(
                    onDismiss = viewModel::closeOverlay,
                )
            }

            // 5. Clima estilo iOS 18 (Open-Meteo)
            AnimatedVisibility(
                visible = uiState.activeOverlay is DesktopOverlay.Weather,
                enter = fadeIn() + scaleIn(initialScale = 0.96f),
                exit = fadeOut() + scaleOut(targetScale = 0.96f),
            ) {
                WeatherAppScreen(
                    weatherState = uiState.weatherState,
                    citySearchResults = uiState.citySearchResults,
                    isSearchingCity = uiState.isSearchingCity,
                    onSearchCityQuery = viewModel::searchWeatherCities,
                    onSelectCity = viewModel::selectWeatherCity,
                    onRefreshWeather = viewModel::refreshWeather,
                    onDismiss = viewModel::closeOverlay,
                )
            }

            // 6. Pad Settings integrado estilo Apple (split-view)
            AnimatedVisibility(
                visible = uiState.activeOverlay is DesktopOverlay.Settings,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
            ) {
                IpadSettingsScreen(
                    preferences = uiState.preferences,
                    allApps = uiState.allApps,
                    detectedBrowsers = uiState.detectedBrowsers,
                    detectedStores = uiState.detectedStores,
                    updateStatus = uiState.updateStatus,
                    svgWallpaperLoader = viewModel.svgWallpaperLoader,
                    initialSection = requestedSettingsSection,
                    onSelectWallpaper = viewModel::selectWallpaper,
                    onSelectSvgWallpaper = viewModel::selectSvgWallpaper,
                    onImportGalleryWallpaper = viewModel::importCustomWallpaper,
                    onSetDarkMode = viewModel::setDarkMode,
                    onSetShowDesktopWidgets = viewModel::setShowDesktopWidgets,
                    onSetParallaxAndBlurEnabled = viewModel::setParallaxAndBlurEnabled,
                    onOpenWeatherApp = { viewModel.openOverlay(DesktopOverlay.Weather) },
                    onTogglePackageHidden = viewModel::setPackageHidden,
                    onSetIosCamouflageEnabled = viewModel::setIosCamouflageEnabled,
                    onSelectPreferredBrowser = viewModel::setPreferredBrowser,
                    onSelectPreferredStore = viewModel::setPreferredStore,
                    onCheckUpdates = { viewModel.checkForUpdates(showAlertIfFound = false) },
                    onOpenOfficialReleaseInBrowser = viewModel::openOfficialReleaseInBrowser,
                    onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
                    onOpenAndroidSystemSettings = viewModel::openAndroidSystemSettings,
                    onDismiss = viewModel::closeOverlay,
                )
            }

            // 7. Biblioteca de Aplicaciones (cajón completo con buscador)
            AnimatedVisibility(
                visible = uiState.activeOverlay is DesktopOverlay.AppLibrary,
                enter = fadeIn() + scaleIn(initialScale = 0.95f),
                exit = fadeOut() + scaleOut(targetScale = 0.95f),
            ) {
                AppLibraryOverlay(
                    allApps = uiState.allApps,
                    searchQuery = uiState.librarySearchQuery,
                    isDarkMode = uiState.preferences.isDarkMode,
                    onSearchQueryChange = viewModel::updateLibrarySearch,
                    onLaunchApp = viewModel::launchApp,
                    onDismiss = viewModel::closeOverlay,
                )
            }

            // 8. Panel inferior funcional de Siri (PadAI Core <5 MB) con pestaña Entrenar IA
            AnimatedVisibility(
                visible = uiState.activeOverlay is DesktopOverlay.SiriPanel,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
            ) {
                SiriBottomPanel(
                    isDarkMode = uiState.preferences.isDarkMode,
                    messages = uiState.siriMessages,
                    trainedRules = uiState.preferences.siriRules,
                    systemResources = uiState.systemResources,
                    onSubmitQuery = viewModel::submitSiriQuery,
                    onTrainRule = viewModel::trainSiriRule,
                    onDeleteRule = viewModel::deleteSiriRule,
                    onExportRulesJson = viewModel::exportSiriRulesJson,
                    onImportRulesJson = viewModel::importSiriRulesJson,
                    onDismiss = viewModel::closeOverlay,
                )
            }

            // 9. Alerta oficial de actualización estilo iOS
            AnimatedVisibility(
                visible = uiState.showUpdateAlert && uiState.updateStatus.isUpdateAvailable,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f),
            ) {
                GitHubUpdateAlertDialog(
                    latestVersion = uiState.updateStatus.latestVersion.orEmpty(),
                    isDarkMode = uiState.preferences.isDarkMode,
                    onDownloadOfficial = {
                        viewModel.dismissUpdateAlert()
                        viewModel.openOfficialReleaseInBrowser()
                    },
                    onDismiss = viewModel::dismissUpdateAlert,
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 52.dp),
            )
        }
    }
}
