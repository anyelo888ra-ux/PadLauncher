package com.example.launcher.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.launcher.data.preferences.LauncherPreferencesRepository
import com.example.launcher.data.siri.LocalSiriProcessor
import com.example.launcher.data.siri.SiriAction
import com.example.launcher.data.system.AppCamouflageHelper
import com.example.launcher.data.system.InstalledAppsRepository
import com.example.launcher.data.system.SystemAudioController
import com.example.launcher.data.system.SystemStatusMonitor
import com.example.launcher.data.update.GitHubUpdateChecker
import com.example.launcher.data.wallpaper.SvgWallpaperLoader
import com.example.launcher.domain.model.ControlCenterState
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.DesktopOverlay
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences
import com.example.launcher.domain.model.SiriMessage
import com.example.launcher.domain.model.SystemStatus
import com.example.launcher.domain.model.UpdateStatus
import com.example.launcher.domain.model.WallpaperCatalog
import com.example.launcher.domain.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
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

data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val allApps: List<InstalledApp> = emptyList(),
    val visibleDesktopApps: List<DesktopAppPresentation> = emptyList(),
    val dockApps: List<DesktopAppPresentation> = emptyList(),
    val detectedBrowsers: List<InstalledApp> = emptyList(),
    val detectedStores: List<InstalledApp> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val currentWallpaper: WallpaperPreset = WallpaperCatalog.presets.first(),
    val systemStatus: SystemStatus = SystemStatus(),
    val controlCenterState: ControlCenterState = ControlCenterState(),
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

    private val _uiEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val uiEvents: SharedFlow<String> = _uiEvents.asSharedFlow()

    private val systemStatusFlow = statusMonitor.observeStatus()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SystemStatus(),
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

    val uiState: StateFlow<LauncherUiState> = combine(
        baseStateFlow,
        extrasStateFlow,
    ) { base, extras ->
        val browsers = AppCamouflageHelper.detectBrowserPackages(appContext, base.allApps)
        val stores = AppCamouflageHelper.detectStorePackages(base.allApps)
        val browserPkgSet = browsers.map { it.packageName }.toSet()
        val storePkgSet = stores.map { it.packageName }.toSet()

        val visibleRealApps = base.allApps.filter { it.packageName !in base.prefs.hiddenPackages }
        val desktopPresentations = visibleRealApps.map { app ->
            AppCamouflageHelper.mapToPresentation(
                app = app,
                preferences = base.prefs,
                detectedBrowsers = browserPkgSet,
                detectedStores = storePkgSet,
            )
        }
        val dockApps = selectPrimaryDockApps(desktopPresentations)
        val wallpaper = WallpaperCatalog.findById(base.prefs.wallpaperId)

        LauncherUiState(
            isLoadingApps = base.isLoading,
            allApps = base.allApps,
            visibleDesktopApps = desktopPresentations,
            dockApps = dockApps,
            detectedBrowsers = browsers,
            detectedStores = stores,
            preferences = base.prefs,
            currentWallpaper = wallpaper,
            systemStatus = base.status,
            controlCenterState = ControlCenterState(
                volumeFraction = extras.volPair.first,
                isMuted = extras.volPair.second,
                brightnessFraction = base.prefs.brightnessFraction,
            ),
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

        viewModelScope.launch(Dispatchers.IO) {
            appsRepository.observePackageChanges().collect {
                refreshInstalledApps(forceRefresh = true)
            }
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
        if (overlay == DesktopOverlay.ControlCenter) {
            _volumeState.value = audioController.readVolumeState()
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

    fun setDarkMode(enabled: Boolean) {
        preferencesRepository.setDarkMode(enabled)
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
        _volumeState.value = audioController.setVolumeFraction(fraction)
    }

    fun toggleMuteVolume() {
        val (fraction, isMuted) = _volumeState.value
        val target = if (isMuted || fraction <= 0.02f) 0.6f else 0f
        _volumeState.value = audioController.setVolumeFraction(target)
    }

    fun setBrightnessFraction(fraction: Float) {
        preferencesRepository.setBrightnessFraction(fraction)
    }

    fun submitSiriQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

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
        )

        val siriMsg = SiriMessage(
            id = UUID.randomUUID().toString(),
            text = response.replyText,
            isFromUser = false,
        )

        _siriMessages.update { (it + userMsg + siriMsg).takeLast(20) }

        when (val action = response.action) {
            SiriAction.None -> Unit
            SiriAction.OpenPadSettings -> _activeOverlay.value = DesktopOverlay.Settings
            SiriAction.OpenControlCenter -> {
                _volumeState.value = audioController.readVolumeState()
                _activeOverlay.value = DesktopOverlay.ControlCenter
            }
            SiriAction.CycleWallpaper -> {
                val presets = WallpaperCatalog.presets
                val currentIdx = presets.indexOfFirst { it.id == snapshot.preferences.wallpaperId }
                val nextPreset = presets[(currentIdx + 1) % presets.size]
                preferencesRepository.setWallpaper(nextPreset.id)
            }
            is SiriAction.SetDarkMode -> preferencesRepository.setDarkMode(action.enabled)
            is SiriAction.LaunchApp -> launchApp(action.app)
        }
    }

    fun trainSiriRule(question: String, answer: String) {
        preferencesRepository.addSiriRule(question, answer)
    }

    fun deleteSiriRule(ruleId: String) {
        preferencesRepository.removeSiriRule(ruleId)
    }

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
}
