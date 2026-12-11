package com.example.launcher.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.launcher.data.preferences.LauncherPreferencesRepository
import com.example.launcher.data.siri.LocalSiriProcessor
import com.example.launcher.data.siri.SiriAction
import com.example.launcher.data.system.AppCamouflageHelper
import com.example.launcher.data.system.InstalledAppsRepository
import com.example.launcher.data.system.SystemAudioController
import com.example.launcher.data.system.SystemResourcesMonitor
import com.example.launcher.data.system.SystemStatusMonitor
import com.example.launcher.data.update.GitHubUpdateChecker
import com.example.launcher.data.wallpaper.SvgWallpaperLoader
import com.example.launcher.data.weather.OpenMeteoWeatherRepository
import com.example.launcher.domain.model.AppLibraryCategory
import com.example.launcher.domain.model.CitySearchResult
import com.example.launcher.domain.model.ControlCenterState
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.DesktopOverlay
import com.example.launcher.domain.model.DynamicIslandEvent
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences
import com.example.launcher.domain.model.SiriMessage
import com.example.launcher.domain.model.SystemResourcesInfo
import com.example.launcher.domain.model.SystemStatus
import com.example.launcher.domain.model.UpdateStatus
import com.example.launcher.domain.model.WallpaperCatalog
import com.example.launcher.domain.model.WallpaperPreset
import com.example.launcher.domain.model.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val allApps: List<InstalledApp> = emptyList(),
    val visibleDesktopApps: List<DesktopAppPresentation> = emptyList(),
    val dockApps: List<DesktopAppPresentation> = emptyList(),
    val categorizedLibraryApps: Map<AppLibraryCategory, List<InstalledApp>> = emptyMap(),
    val detectedBrowsers: List<InstalledApp> = emptyList(),
    val detectedStores: List<InstalledApp> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val currentWallpaper: WallpaperPreset = WallpaperCatalog.presets.first(),
    val systemStatus: SystemStatus = SystemStatus(),
    val systemResources: SystemResourcesInfo = SystemResourcesInfo(),
    val weatherState: WeatherState = WeatherState(),
    val citySearchResults: List<CitySearchResult> = emptyList(),
    val isSearchingCity: Boolean = false,
    val controlCenterState: ControlCenterState = ControlCenterState(),
    val dynamicIslandEvent: DynamicIslandEvent = DynamicIslandEvent.Idle,
    val siriMessages: List<SiriMessage> = emptyList(),
    val updateStatus: UpdateStatus = UpdateStatus(),
    val showUpdateAlert: Boolean = false,
    val activeOverlay: DesktopOverlay = DesktopOverlay.None,
    val librarySearchQuery: String = "",
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferencesRepository = LauncherPreferencesRepository(application)
    private val appsRepository = InstalledAppsRepository(application)
    private val statusMonitor = SystemStatusMonitor(application)
    private val resourcesMonitor = SystemResourcesMonitor(application)
    private val audioController = SystemAudioController(application)
    val svgWallpaperLoader = SvgWallpaperLoader(application)

    private val _allApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _activeOverlay = MutableStateFlow<DesktopOverlay>(DesktopOverlay.None)
    private val _librarySearchQuery = MutableStateFlow("")
    private val _siriMessages = MutableStateFlow<List<SiriMessage>>(emptyList())
    private val _volumeState = MutableStateFlow(audioController.readVolumeState())
    private val _updateStatus = MutableStateFlow(UpdateStatus())
    private val _showUpdateAlert = MutableStateFlow(false)
    private val _weatherState = MutableStateFlow(
        WeatherState(
            cityName = preferencesRepository.preferences.value.weatherCityName,
            latitude = preferencesRepository.preferences.value.weatherLatitude,
            longitude = preferencesRepository.preferences.value.weatherLongitude,
            isLoading = true,
        )
    )
    private val _citySearchResults = MutableStateFlow<List<CitySearchResult>>(emptyList())
    private val _isSearchingCity = MutableStateFlow(false)
    private val _dynamicIslandEvent = MutableStateFlow<DynamicIslandEvent>(DynamicIslandEvent.Idle)

    private var islandDismissJob: Job? = null
    private var citySearchJob: Job? = null
    private var lastObservedChargingState: Boolean? = null

    private val _uiEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val uiEvents: SharedFlow<String> = _uiEvents.asSharedFlow()

    private val _infoMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val infoMessages: SharedFlow<String> = _infoMessages.asSharedFlow()

    private val systemStatusFlow = statusMonitor.observeStatus()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SystemStatus(),
        )

    private val systemResourcesFlow = resourcesMonitor.observeResources(5_000L)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = resourcesMonitor.readSnapshot(),
        )

    private val baseStateFlow = combine(
        _isLoadingApps,
        _allApps,
        preferencesRepository.preferences,
        systemStatusFlow,
        _activeOverlay,
    ) { isLoading, allApps, prefs, status, overlay ->
        BaseTuple(isLoading, allApps, prefs, status, overlay)
    }

    private val extrasStateFlow = combine(
        _librarySearchQuery,
        _siriMessages,
        _volumeState,
        _updateStatus,
        _showUpdateAlert,
    ) { query, siriMsgs, volPair, updateStatus, showAlert ->
        ExtrasTuple(query, siriMsgs, volPair, updateStatus, showAlert)
    }

    private val liveHubFlow = combine(
        systemResourcesFlow,
        _weatherState,
        _citySearchResults,
        _isSearchingCity,
        _dynamicIslandEvent,
    ) { resources, weather, cityResults, searchingCity, islandEvent ->
        LiveHubTuple(resources, weather, cityResults, searchingCity, islandEvent)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        baseStateFlow,
        extrasStateFlow,
        liveHubFlow,
    ) { base, extras, hub ->
        val browsers = AppCamouflageHelper.detectBrowserPackages(appContext, base.allApps)
        val stores = AppCamouflageHelper.detectStorePackages(base.allApps)
        val browserPkgSet = browsers.map { it.packageName }.toSet()
        val storePkgSet = stores.map { it.packageName }.toSet()

        val visibleRealApps = base.allApps.filter { it.packageName !in base.prefs.hiddenPackages }
        val desktopPresentations = AppCamouflageHelper.buildDesktopPresentations(
            visibleApps = visibleRealApps,
            preferences = base.prefs,
            detectedBrowsers = browserPkgSet,
            detectedStores = storePkgSet,
        )
        val dockApps = selectPrimaryDockApps(desktopPresentations)
        val categorizedLibrary = base.allApps.groupBy { app ->
            AppCamouflageHelper.categorizeApp(
                app = app,
                detectedBrowsers = browserPkgSet,
                detectedStores = storePkgSet,
            )
        }
        val wallpaper = WallpaperCatalog.findById(base.prefs.wallpaperId)

        LauncherUiState(
            isLoadingApps = base.isLoading,
            allApps = base.allApps,
            visibleDesktopApps = desktopPresentations,
            dockApps = dockApps,
            categorizedLibraryApps = categorizedLibrary,
            detectedBrowsers = browsers,
            detectedStores = stores,
            preferences = base.prefs,
            currentWallpaper = wallpaper,
            systemStatus = base.status,
            systemResources = hub.resources,
            weatherState = hub.weather,
            citySearchResults = hub.cityResults,
            isSearchingCity = hub.searchingCity,
            controlCenterState = ControlCenterState(
                volumeFraction = extras.volPair.first,
                isMuted = extras.volPair.second,
                brightnessFraction = base.prefs.brightnessFraction,
            ),
            dynamicIslandEvent = hub.islandEvent,
            siriMessages = extras.siriMsgs,
            updateStatus = extras.updateStatus,
            showUpdateAlert = extras.showAlert,
            activeOverlay = base.overlay,
            librarySearchQuery = extras.query,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    init {
        refreshInstalledApps(forceRefresh = false)
        checkForUpdates(showAlertIfFound = true)
        refreshWeather()

        viewModelScope.launch(Dispatchers.IO) {
            appsRepository.observePackageChanges().collect {
                refreshInstalledApps(forceRefresh = true)
            }
        }

        // Detecta cambios de carga para animar la Isla Dinámica
        viewModelScope.launch {
            systemStatusFlow.collect { status ->
                val prev = lastObservedChargingState
                lastObservedChargingState = status.isCharging
                if (prev != null && prev != status.isCharging) {
                    triggerDynamicIsland(
                        DynamicIslandEvent.ChargingChanged(
                            batteryPercent = status.batteryPercent,
                            isCharging = status.isCharging,
                        )
                    )
                }
            }
        }
    }

    private fun triggerDynamicIsland(event: DynamicIslandEvent) {
        islandDismissJob?.cancel()
        _dynamicIslandEvent.value = event
        islandDismissJob = viewModelScope.launch {
            delay(2_800)
            _dynamicIslandEvent.value = DynamicIslandEvent.Idle
        }
    }

    fun refreshInstalledApps(forceRefresh: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_allApps.value.isEmpty()) {
                _isLoadingApps.value = true
            }
            _allApps.value = appsRepository.loadInstalledApps(forceRefresh = forceRefresh)
            _isLoadingApps.value = false
        }
    }

    fun refreshWeather() {
        val prefs = preferencesRepository.preferences.value
        viewModelScope.launch {
            _weatherState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = OpenMeteoWeatherRepository.fetchForecast(
                cityName = prefs.weatherCityName,
                latitude = prefs.weatherLatitude,
                longitude = prefs.weatherLongitude,
            )
            _weatherState.value = result
        }
    }

    fun searchWeatherCities(query: String) {
        citySearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _citySearchResults.value = emptyList()
            _isSearchingCity.value = false
            return
        }
        citySearchJob = viewModelScope.launch {
            _isSearchingCity.value = true
            delay(280)
            val results = OpenMeteoWeatherRepository.searchCities(trimmed)
            _citySearchResults.value = results
            _isSearchingCity.value = false
        }
    }

    fun selectWeatherCity(city: CitySearchResult) {
        val title = city.displayTitle
        preferencesRepository.setWeatherLocation(
            cityName = title,
            latitude = city.latitude,
            longitude = city.longitude,
        )
        _citySearchResults.value = emptyList()
        _isSearchingCity.value = false
        _weatherState.update {
            it.copy(
                cityName = title,
                latitude = city.latitude,
                longitude = city.longitude,
                isLoading = true,
            )
        }
        refreshWeather()
    }

    fun checkForUpdates(showAlertIfFound: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            _updateStatus.update { it.copy(isChecking = true) }
            val result = GitHubUpdateChecker.checkForUpdates()
            _updateStatus.value = result
            if (showAlertIfFound && result.isUpdateAvailable) {
                _showUpdateAlert.value = true
            }
        }
    }

    fun dismissUpdateAlert() {
        _showUpdateAlert.value = false
    }

    fun openOfficialReleaseInBrowser() {
        val preferred = uiState.value.preferences.preferredBrowserPackage
        val url = uiState.value.updateStatus.releaseUrl
        appsRepository.openUrlInBrowser(url, preferred)
    }

    fun launchPresentation(item: DesktopAppPresentation) {
        val launched = appsRepository.launchApp(item.launchPackageName)
        if (!launched) {
            _uiEvents.tryEmit(item.displayLabel)
        } else if (_activeOverlay.value != DesktopOverlay.None) {
            _activeOverlay.value = DesktopOverlay.None
        }
    }

    fun launchApp(app: InstalledApp) {
        val launched = appsRepository.launchApp(app.packageName)
        if (!launched) {
            _uiEvents.tryEmit(app.label)
        } else if (_activeOverlay.value != DesktopOverlay.None) {
            _activeOverlay.value = DesktopOverlay.None
        }
    }

    fun openAppInfo(packageName: String) {
        appsRepository.openAppInfo(packageName)
    }

    fun openDefaultHomeSettings() {
        appsRepository.openDefaultHomeSettings()
    }

    fun openAndroidSystemSettings() {
        appsRepository.openSystemSettings()
    }

    fun openWifiQuickPanel() {
        appsRepository.openWifiQuickPanel()
    }

    fun openOverlay(overlay: DesktopOverlay) {
        when (overlay) {
            DesktopOverlay.ControlCenter -> {
                _volumeState.value = audioController.readVolumeState()
            }
            DesktopOverlay.SiriPanel -> {
                triggerDynamicIsland(DynamicIslandEvent.SiriActivated)
            }
            DesktopOverlay.Weather -> {
                if (_weatherState.value.temperatureC == null) {
                    refreshWeather()
                }
            }
            else -> Unit
        }
        _activeOverlay.value = overlay
    }

    fun closeOverlay() {
        _activeOverlay.value = DesktopOverlay.None
        _librarySearchQuery.value = ""
    }

    fun updateLibrarySearch(query: String) {
        _librarySearchQuery.value = query
    }

    fun selectWallpaper(wallpaperId: String) {
        preferencesRepository.setWallpaper(wallpaperId)
    }

    fun selectSvgWallpaper(fileName: String) {
        preferencesRepository.setSvgWallpaper(fileName)
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val savedPath = svgWallpaperLoader.importCustomWallpaper(uri)
            if (savedPath != null) {
                preferencesRepository.setCustomWallpaperPath(savedPath)
            } else {
                _infoMessages.tryEmit(appContext.getString(R.string.settings_wallpaper_import_error))
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        preferencesRepository.setDarkMode(enabled)
    }

    fun setShowDesktopWidgets(enabled: Boolean) {
        preferencesRepository.setShowDesktopWidgets(enabled)
    }

    fun setParallaxAndBlurEnabled(enabled: Boolean) {
        preferencesRepository.setParallaxAndBlurEnabled(enabled)
    }

    fun setPackageHidden(packageName: String, hidden: Boolean) {
        preferencesRepository.setPackageHidden(packageName, hidden)
    }

    fun hidePackageFromDesktop(packageName: String) {
        preferencesRepository.setPackageHidden(packageName, true)
    }

    fun setIosCamouflageEnabled(enabled: Boolean) {
        preferencesRepository.setIosCamouflageEnabled(enabled)
    }

    fun setPreferredBrowser(packageName: String?) {
        preferencesRepository.setPreferredBrowserPackage(packageName)
    }

    fun setPreferredStore(packageName: String?) {
        preferencesRepository.setPreferredStorePackage(packageName)
    }

    fun setVolumeFraction(fraction: Float) {
        val updated = audioController.setVolumeFraction(fraction)
        _volumeState.value = updated
        triggerDynamicIsland(
            DynamicIslandEvent.VolumeChanged(
                volumePercent = (updated.first * 100f).roundToInt().coerceIn(0, 100),
                isMuted = updated.second,
            )
        )
    }

    fun toggleMuteVolume() {
        val (fraction, isMuted) = _volumeState.value
        val target = if (isMuted || fraction <= 0.02f) 0.6f else 0f
        setVolumeFraction(target)
    }

    fun setBrightnessFraction(fraction: Float) {
        preferencesRepository.setBrightnessFraction(fraction)
    }

    fun submitSiriQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        triggerDynamicIsland(DynamicIslandEvent.SiriActivated)

        val snapshot = uiState.value
        val userMsg = SiriMessage(
            id = UUID.randomUUID().toString(),
            text = trimmed,
            isFromUser = true,
        )

        val response = LocalSiriProcessor.processQuery(
            rawQuery = trimmed,
            trainedRules = snapshot.preferences.siriRules,
            systemStatus = snapshot.systemStatus,
            installedApps = snapshot.allApps,
            desktopPresentations = snapshot.visibleDesktopApps,
            weatherState = snapshot.weatherState,
            systemResources = snapshot.systemResources,
        )

        val siriMsg = SiriMessage(
            id = UUID.randomUUID().toString(),
            text = response.replyText,
            isFromUser = false,
        )

        _siriMessages.update { (it + userMsg + siriMsg).takeLast(24) }

        when (val action = response.action) {
            SiriAction.None -> Unit
            SiriAction.OpenPadSettings -> _activeOverlay.value = DesktopOverlay.Settings
            SiriAction.OpenControlCenter -> {
                _volumeState.value = audioController.readVolumeState()
                _activeOverlay.value = DesktopOverlay.ControlCenter
            }
            SiriAction.OpenCamera -> _activeOverlay.value = DesktopOverlay.Camera
            SiriAction.OpenWeather -> openOverlay(DesktopOverlay.Weather)
            SiriAction.CycleWallpaper -> {
                val presets = WallpaperCatalog.presets
                val currentIdx = presets.indexOfFirst { it.id == snapshot.preferences.wallpaperId }
                val nextPreset = presets[(currentIdx + 1) % presets.size]
                preferencesRepository.setWallpaper(nextPreset.id)
            }
            is SiriAction.SetDarkMode -> preferencesRepository.setDarkMode(action.enabled)
            is SiriAction.LaunchApp -> launchApp(action.app)
            is SiriAction.LaunchPackage -> {
                val launched = appsRepository.launchApp(action.packageName)
                if (!launched) {
                    _uiEvents.tryEmit(action.displayLabel)
                } else {
                    _activeOverlay.value = DesktopOverlay.None
                }
            }
        }
    }

    fun trainSiriRule(question: String, answer: String) {
        preferencesRepository.addSiriRule(question, answer)
    }

    fun deleteSiriRule(ruleId: String) {
        preferencesRepository.removeSiriRule(ruleId)
    }

    fun exportSiriRulesJson(): String = preferencesRepository.exportSiriRulesJson()

    fun importSiriRulesJson(rawJson: String): Int? = preferencesRepository.importSiriRulesJson(rawJson)

    private fun selectPrimaryDockApps(visibleApps: List<DesktopAppPresentation>): List<DesktopAppPresentation> {
        if (visibleApps.isEmpty()) return emptyList()

        val priorityKeywords = listOf(
            "safari", "chrome", "browser", "firefox",
            "app store", "vending", "aurora",
            "photos", "gallery", "galeria", "files", "archivos",
            "messaging", "messages", "contacts", "dialer", "phone"
        )

        val prioritized = mutableListOf<DesktopAppPresentation>()
        for (keyword in priorityKeywords) {
            if (prioritized.size >= 4) break
            val match = visibleApps.firstOrNull { item ->
                item !in prioritized && (
                    item.displayLabel.contains(keyword, ignoreCase = true) ||
                        item.sourceApp.packageName.contains(keyword, ignoreCase = true)
                    )
            }
            if (match != null) {
                prioritized.add(match)
            }
        }

        if (prioritized.size < 4) {
            for (item in visibleApps) {
                if (prioritized.size >= 4) break
                if (item !in prioritized) {
                    prioritized.add(item)
                }
            }
        }

        return prioritized
    }

    private data class BaseTuple(
        val isLoading: Boolean,
        val allApps: List<InstalledApp>,
        val prefs: LauncherPreferences,
        val status: SystemStatus,
        val overlay: DesktopOverlay,
    )

    private data class ExtrasTuple(
        val query: String,
        val siriMsgs: List<SiriMessage>,
        val volPair: Pair<Float, Boolean>,
        val updateStatus: UpdateStatus,
        val showAlert: Boolean,
    )

    private data class LiveHubTuple(
        val resources: SystemResourcesInfo,
        val weather: WeatherState,
        val cityResults: List<CitySearchResult>,
        val searchingCity: Boolean,
        val islandEvent: DynamicIslandEvent,
    )
}
