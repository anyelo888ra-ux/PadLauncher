package com.example.launcher.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.launcher.domain.model.CamouflageRole
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences

/**
 * Detecta navegadores reales y tiendas de aplicaciones instaladas para aplicar el
 * camuflaje dinámico estilo iOS ("Safari" y "App Store") y enrutar hacia la app
 * predeterminada elegida por el usuario en Pad Settings.
 */
object AppCamouflageHelper {

    private val knownBrowserPackages = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "org.mozilla.firefox",
        "org.mozilla.fenix",
        "com.brave.browser",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.gx",
        "com.microsoft.emmx",
        "com.sec.android.app.sbrowser",
        "com.duckduckgo.mobile.android",
        "com.kiwibrowser.browser",
        "com.vivaldi.browser",
        "com.android.browser",
        "org.chromium.webview_shell",
    )

    private val knownStorePackages = setOf(
        "com.android.vending",
        "com.aurora.store",
        "com.aurora.adroid",
        "org.fdroid.fdroid",
        "com.sec.android.app.samsungapps",
        "com.huawei.appmarket",
        "com.xiaomi.market",
    )

    fun detectBrowserPackages(context: Context, installedApps: List<InstalledApp>): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        val resolvedPackages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }.mapNotNull { it.activityInfo?.packageName }.toSet()

        return installedApps.filter { app ->
            app.packageName in resolvedPackages ||
                app.packageName in knownBrowserPackages ||
                isBrowserKeyword(app)
        }
    }

    fun detectStorePackages(installedApps: List<InstalledApp>): List<InstalledApp> {
        return installedApps.filter { app ->
            app.packageName in knownStorePackages ||
                app.packageName.contains("vending", ignoreCase = true) ||
                app.packageName.contains("aurora.store", ignoreCase = true) ||
                app.label.contains("Play Store", ignoreCase = true) ||
                app.label.contains("Aurora Store", ignoreCase = true)
        }
    }

    fun mapToPresentation(
        app: InstalledApp,
        preferences: LauncherPreferences,
        detectedBrowsers: Set<String>,
        detectedStores: Set<String>,
    ): DesktopAppPresentation {
        if (!preferences.iosCamouflageEnabled) {
            return DesktopAppPresentation(
                sourceApp = app,
                displayLabel = app.label,
                camouflageRole = CamouflageRole.NONE,
                launchPackageName = app.packageName,
            )
        }

        if (app.packageName in detectedBrowsers) {
            val targetBrowser = preferences.preferredBrowserPackage
                ?.takeIf { it in detectedBrowsers }
                ?: app.packageName
            return DesktopAppPresentation(
                sourceApp = app,
                displayLabel = "Safari",
                camouflageRole = CamouflageRole.SAFARI,
                launchPackageName = targetBrowser,
            )
        }

        if (app.packageName in detectedStores) {
            val targetStore = preferences.preferredStorePackage
                ?.takeIf { it in detectedStores }
                ?: app.packageName
            return DesktopAppPresentation(
                sourceApp = app,
                displayLabel = "App Store",
                camouflageRole = CamouflageRole.APP_STORE,
                launchPackageName = targetStore,
            )
        }

        return DesktopAppPresentation(
            sourceApp = app,
            displayLabel = app.label,
            camouflageRole = CamouflageRole.NONE,
            launchPackageName = app.packageName,
        )
    }

    private fun isBrowserKeyword(app: InstalledApp): Boolean {
        val pkg = app.packageName.lowercase()
        val lbl = app.label.lowercase()
        return listOf("chrome", "firefox", "brave", "opera", "edge", "browser", "navegador")
            .any { kw -> pkg.contains(kw) || lbl.contains(kw) }
    }
}
