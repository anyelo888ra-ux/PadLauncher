package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.launcher.data.preferences.LauncherPreferencesRepository
import com.example.launcher.data.siri.LocalSiriProcessor
import com.example.launcher.data.siri.SiriAction
import com.example.launcher.data.system.AppCamouflageHelper
import com.example.launcher.data.update.GitHubUpdateChecker
import com.example.launcher.data.weather.OpenMeteoWeatherRepository
import com.example.launcher.domain.model.AppLibraryCategory
import com.example.launcher.domain.model.CamouflageRole
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences
import com.example.launcher.domain.model.SiriTrainingRule
import com.example.launcher.domain.model.SvgWallpaperCatalog
import com.example.launcher.domain.model.SystemStatus
import com.example.launcher.domain.model.WeatherCondition
import com.example.launcher.domain.model.WeatherState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PadLauncher", appName)
    }

    @Test
    fun `preferences repository persists widgets weather json training and svg defaults`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        repo.setSvgWallpaper("ios18_solar_glow.svg")
        repo.setDarkMode(true)
        repo.setShowDesktopWidgets(false)
        repo.setWeatherLocation("Tokio, Japón", 35.6762, 139.6503)
        repo.setBrightnessFraction(0.55f)
        repo.setPackageHidden("com.android.ldstore", true)
        repo.setIosCamouflageEnabled(true)
        repo.setPreferredBrowserPackage("org.mozilla.firefox")
        repo.setPreferredStorePackage("com.aurora.store")
        repo.addSiriRule("¿Quién creó este launcher?", "Fue creado en PadLauncher Open Source.")

        val freshRepo = LauncherPreferencesRepository(context)
        val loaded = freshRepo.preferences.value

        assertEquals("ios18_solar_glow.svg", loaded.svgWallpaperAsset)
        assertTrue(loaded.isDarkMode)
        assertFalse(loaded.showDesktopWidgets)
        assertEquals("Tokio, Japón", loaded.weatherCityName)
        assertEquals(0.55f, loaded.brightnessFraction, 0.01f)
        assertTrue("com.android.ldstore" in loaded.hiddenPackages)
        assertEquals("org.mozilla.firefox", loaded.preferredBrowserPackage)
        assertEquals("com.aurora.store", loaded.preferredStorePackage)
        assertEquals(1, loaded.siriRules.size)

        val exportedJson = freshRepo.exportSiriRulesJson()
        val importedCount = freshRepo.importSiriRulesJson(
            """[{"question":"hola | buenos dias","answer":"¡Hola desde JSON!"}]"""
        )
        assertEquals(1, importedCount)
        assertEquals(2, freshRepo.preferences.value.siriRules.size)
        assertTrue(exportedJson.contains("PadLauncher Open Source"))

        freshRepo.setWallpaper("aurora_boreal")
        assertEquals("aurora_boreal", freshRepo.preferences.value.wallpaperId)
        assertNull(freshRepo.preferences.value.svgWallpaperAsset)

        freshRepo.setCustomWallpaperPath("/data/user/0/custom/wallpaper.img")
        freshRepo.setParallaxAndBlurEnabled(false)
        val afterCustomRepo = LauncherPreferencesRepository(context)
        assertEquals("/data/user/0/custom/wallpaper.img", afterCustomRepo.preferences.value.customWallpaperPath)
        assertNull(afterCustomRepo.preferences.value.svgWallpaperAsset)
        assertFalse(afterCustomRepo.preferences.value.parallaxAndBlurEnabled)

        afterCustomRepo.setSvgWallpaper("ai_nebula_horizon.svg")
        assertNull(afterCustomRepo.preferences.value.customWallpaperPath)
        assertEquals("ai_nebula_horizon.svg", afterCustomRepo.preferences.value.svgWallpaperAsset)

        val svgFiles = SvgWallpaperCatalog.items.map { it.fileName }
        assertEquals(13, svgFiles.size)
        assertTrue("ai_nebula_horizon.svg" in svgFiles)
        assertTrue("ai_liquid_titanium.svg" in svgFiles)
        assertTrue("ai_aurora_mountains.svg" in svgFiles)
        assertTrue("ai_prism_waves.svg" in svgFiles)
    }

    @Test
    fun `desktop presentation deduplicates multiple browsers and stores into single Safari and App Store`() {
        val chrome = InstalledApp("com.android.chrome", "Main", "Chrome", null, false)
        val firefox = InstalledApp("org.mozilla.firefox", "Main", "Firefox", null, false)
        val brave = InstalledApp("com.brave.browser", "Main", "Brave", null, false)
        val playStore = InstalledApp("com.android.vending", "Main", "Google Play Store", null, true)
        val auroraStore = InstalledApp("com.aurora.store", "Main", "Aurora Store", null, false)
        val ldStore = InstalledApp("com.android.ldstore", "Main", "LDStore", null, true)
        val youtube = InstalledApp("com.google.android.youtube", "Main", "YouTube", null, false)

        val allApps = listOf(chrome, firefox, brave, playStore, auroraStore, ldStore, youtube)
        val browsers = setOf(chrome.packageName, firefox.packageName, brave.packageName)
        val stores = AppCamouflageHelper.detectStorePackages(allApps).map { it.packageName }.toSet()

        assertTrue(ldStore.packageName in stores)
        assertTrue(auroraStore.packageName in stores)
        assertTrue(playStore.packageName in stores)

        val prefs = LauncherPreferences(
            iosCamouflageEnabled = true,
            preferredBrowserPackage = firefox.packageName,
            preferredStorePackage = auroraStore.packageName,
        )

        val presentations = AppCamouflageHelper.buildDesktopPresentations(
            visibleApps = allApps,
            preferences = prefs,
            detectedBrowsers = browsers,
            detectedStores = stores,
        )

        val safariIcons = presentations.filter { it.camouflageRole == CamouflageRole.SAFARI }
        val storeIcons = presentations.filter { it.camouflageRole == CamouflageRole.APP_STORE }

        assertEquals(1, safariIcons.size)
        assertEquals("Safari", safariIcons.first().displayLabel)
        assertEquals(firefox.packageName, safariIcons.first().launchPackageName)

        assertEquals(1, storeIcons.size)
        assertEquals("App Store", storeIcons.first().displayLabel)
        assertEquals(auroraStore.packageName, storeIcons.first().launchPackageName)

        assertEquals(3, presentations.size)
        assertEquals("YouTube", presentations.last().displayLabel)
    }

    @Test
    fun `app library categorization assigns internet games tools and system cleanly`() {
        val youtube = InstalledApp("com.google.android.youtube", "Main", "YouTube", null, false)
        val roblox = InstalledApp("com.roblox.client", "Main", "Roblox", null, false)
        val calc = InstalledApp("com.android.calculator2", "Main", "Calculadora", null, true)
        val settings = InstalledApp("com.android.settings", "Main", "Settings", null, true)

        assertEquals(AppLibraryCategory.INTERNET, AppCamouflageHelper.categorizeApp(youtube, emptySet(), emptySet()))
        assertEquals(AppLibraryCategory.GAMES, AppCamouflageHelper.categorizeApp(roblox, emptySet(), emptySet()))
        assertEquals(AppLibraryCategory.TOOLS, AppCamouflageHelper.categorizeApp(calc, emptySet(), emptySet()))
        assertEquals(AppLibraryCategory.SYSTEM, AppCamouflageHelper.categorizeApp(settings, emptySet(), emptySet()))
    }

    @Test
    fun `open meteo parser extracts current conditions and hourly forecast`() {
        val sampleJson = """
            {
              "current": {
                "time": "2026-12-10T14:00",
                "temperature_2m": 22.6,
                "relative_humidity_2m": 48,
                "apparent_temperature": 21.9,
                "is_day": 1,
                "weather_code": 0,
                "wind_speed_10m": 12.4
              },
              "hourly": {
                "time": ["2026-12-10T14:00", "2026-12-10T15:00"],
                "temperature_2m": [22.6, 23.1],
                "weather_code": [0, 2],
                "is_day": [1, 1]
              }
            }
        """.trimIndent()

        val parsed = OpenMeteoWeatherRepository.parseForecastJson(
            jsonText = sampleJson,
            cityName = "Madrid, España",
            latitude = 40.4168,
            longitude = -3.7038,
        )

        assertEquals(23, parsed.temperatureC)
        assertEquals(22, parsed.apparentTempC)
        assertEquals(48, parsed.humidityPercent)
        assertEquals(12, parsed.windSpeedKmh)
        assertEquals(WeatherCondition.SUNNY, parsed.condition)
        assertEquals(2, parsed.hourlyForecast.size)
        assertEquals("Ahora", parsed.hourlyForecast.first().hourLabel)
    }

    @Test
    fun `pad ai core evaluates math semantic variations weather and fuzzy app launch`() {
        val status = SystemStatus(timeText = "09:41", dateText = "Jue, 10 dic")
        val weather = WeatherState(cityName = "Madrid", temperatureC = 21, apparentTempC = 20, conditionLabel = "Despejado")
        val youtube = InstalledApp("com.google.android.youtube", "Main", "YouTube", null, false)

        val mathReply = LocalSiriProcessor.processQuery(
            rawQuery = "¿Cuánto es 25 * 4?",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = listOf(youtube),
        )
        assertTrue(mathReply.replyText.contains("100"))

        val percentReply = LocalSiriProcessor.processQuery(
            rawQuery = "calcula 15% de 200",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = listOf(youtube),
        )
        assertTrue(percentReply.replyText.contains("30"))

        val weatherReply = LocalSiriProcessor.processQuery(
            rawQuery = "¿Qué tiempo hace?",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = listOf(youtube),
            weatherState = weather,
        )
        assertTrue(weatherReply.replyText.contains("21°C"))

        val fuzzyAppReply = LocalSiriProcessor.processQuery(
            rawQuery = "abre yutube",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = listOf(youtube),
        )
        assertEquals(SiriAction.LaunchApp(youtube), fuzzyAppReply.action)

        val trainedReply = LocalSiriProcessor.processQuery(
            rawQuery = "buenos dias padai",
            trainedRules = listOf(SiriTrainingRule("1", "hola | buenos dias", "¡Listo para ayudarte!")),
            systemStatus = status,
            installedApps = emptyList(),
        )
        assertEquals("¡Listo para ayudarte!", trainedReply.replyText)
    }

    @Test
    fun `github update checker compares semver versions accurately`() {
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("v1.3.1", "1.3.0"))
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("2.0.0", "1.3.0"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.3.0", "1.3.0"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.2.2", "1.3.0"))
    }
}
