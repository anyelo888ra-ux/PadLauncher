package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.launcher.data.preferences.LauncherPreferencesRepository
import com.example.launcher.data.siri.LocalSiriProcessor
import com.example.launcher.data.siri.SiriAction
import com.example.launcher.data.system.AppCamouflageHelper
import com.example.launcher.data.update.GitHubUpdateChecker
import com.example.launcher.domain.model.CamouflageRole
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences
import com.example.launcher.domain.model.SystemStatus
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
    fun `preferences repository persists wallpaper svg defaults and siri rules`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        repo.setSvgWallpaper("ipados_sunset_mesh.svg")
        repo.setDarkMode(true)
        repo.setBrightnessFraction(0.55f)
        repo.setPackageHidden("com.android.ldstore", true)
        repo.setIosCamouflageEnabled(false)
        repo.setPreferredBrowserPackage("org.mozilla.firefox")
        repo.setPreferredStorePackage("com.aurora.store")
        repo.addSiriRule("¿Quién creó este launcher?", "Fue creado en PadLauncher Open Source.")

        val freshRepo = LauncherPreferencesRepository(context)
        val loaded = freshRepo.preferences.value

        assertEquals("ipados_sunset_mesh.svg", loaded.svgWallpaperAsset)
        assertTrue(loaded.isDarkMode)
        assertEquals(0.55f, loaded.brightnessFraction, 0.01f)
        assertTrue("com.android.ldstore" in loaded.hiddenPackages)
        assertFalse(loaded.iosCamouflageEnabled)
        assertEquals("org.mozilla.firefox", loaded.preferredBrowserPackage)
        assertEquals("com.aurora.store", loaded.preferredStorePackage)
        assertEquals(1, loaded.siriRules.size)
        assertEquals("Fue creado en PadLauncher Open Source.", loaded.siriRules.first().answer)

        freshRepo.setWallpaper("aurora_boreal")
        assertEquals("aurora_boreal", freshRepo.preferences.value.wallpaperId)
        assertNull(freshRepo.preferences.value.svgWallpaperAsset)

        val ruleId = loaded.siriRules.first().id
        freshRepo.removeSiriRule(ruleId)
        assertTrue(freshRepo.preferences.value.siriRules.isEmpty())

        freshRepo.setPackageHidden("com.android.ldstore", false)
        assertFalse("com.android.ldstore" in freshRepo.preferences.value.hiddenPackages)
    }

    @Test
    fun `github update checker compares semver versions accurately`() {
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("v1.2.3", "1.2.2"))
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("v1.3.0", "1.2.2"))
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("2.0.0", "1.2.2"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.2.2", "1.2.2"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.1.2", "1.2.2"))
    }

    @Test
    fun `app camouflage helper maps browsers to Safari and stores to App Store`() {
        val chrome = InstalledApp(
            packageName = "com.android.chrome",
            activityName = "Main",
            label = "Chrome",
            iconBitmap = null,
            isSystemApp = false,
        )
        val firefox = InstalledApp(
            packageName = "org.mozilla.firefox",
            activityName = "Main",
            label = "Firefox",
            iconBitmap = null,
            isSystemApp = false,
        )
        val playStore = InstalledApp(
            packageName = "com.android.vending",
            activityName = "Main",
            label = "Google Play Store",
            iconBitmap = null,
            isSystemApp = true,
        )

        val detectedStores = AppCamouflageHelper.detectStorePackages(listOf(chrome, playStore))
        assertEquals(listOf(playStore), detectedStores)

        val prefs = LauncherPreferences(
            iosCamouflageEnabled = true,
            preferredBrowserPackage = "org.mozilla.firefox",
            preferredStorePackage = "com.android.vending",
        )

        val safariPresentation = AppCamouflageHelper.mapToPresentation(
            app = chrome,
            preferences = prefs,
            detectedBrowsers = setOf("com.android.chrome", "org.mozilla.firefox"),
            detectedStores = setOf("com.android.vending"),
        )
        assertEquals("Safari", safariPresentation.displayLabel)
        assertEquals(CamouflageRole.SAFARI, safariPresentation.camouflageRole)
        assertEquals("org.mozilla.firefox", safariPresentation.launchPackageName)

        val storePresentation = AppCamouflageHelper.mapToPresentation(
            app = playStore,
            preferences = prefs,
            detectedBrowsers = setOf("com.android.chrome"),
            detectedStores = setOf("com.android.vending"),
        )
        assertEquals("App Store", storePresentation.displayLabel)
        assertEquals(CamouflageRole.APP_STORE, storePresentation.camouflageRole)

        val uncamouflaged = AppCamouflageHelper.mapToPresentation(
            app = firefox,
            preferences = prefs.copy(iosCamouflageEnabled = false),
            detectedBrowsers = setOf("org.mozilla.firefox"),
            detectedStores = emptySet(),
        )
        assertEquals("Firefox", uncamouflaged.displayLabel)
        assertEquals(CamouflageRole.NONE, uncamouflaged.camouflageRole)
    }

    @Test
    fun `local siri processor executes built-in and trained commands`() {
        val status = SystemStatus(timeText = "09:41", dateText = "Jue, 10 dic")
        val timeReply = LocalSiriProcessor.processQuery(
            rawQuery = "¿Qué hora es?",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = emptyList(),
        )
        assertTrue(timeReply.replyText.contains("09:41"))

        val settingsReply = LocalSiriProcessor.processQuery(
            rawQuery = "abrir ajustes",
            trainedRules = emptyList(),
            systemStatus = status,
            installedApps = emptyList(),
        )
        assertEquals(SiriAction.OpenPadSettings, settingsReply.action)
    }
}
