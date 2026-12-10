package com.example.launcher.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.launcher.domain.model.AppLibraryCategory
import com.example.launcher.domain.model.CamouflageRole
import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.LauncherPreferences

/**
 * Detecta navegadores reales y tiendas de aplicaciones instaladas para mostrar:
 * - Un ÚNICO icono "Safari" apuntando al navegador elegido (ocultando navegadores secundarios).
 * - Un ÚNICO icono "App Store" apuntando a la tienda elegida (ocultando tiendas secundarias).
 * También clasifica automáticamente todas las apps instaladas para la Biblioteca de Apps.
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
        "com.android.ldstore",
        "com.ldmnq.ldstore",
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
                app.packageName.contains("ldstore", ignoreCase = true) ||
                app.label.contains("Play Store", ignoreCase = true) ||
                app.label.contains("Aurora Store", ignoreCase = true) ||
                app.label.contains("LDStore", ignoreCase = true) ||
                app.label.contains("App Market", ignoreCase = true)
        }
    }

    /**
     * Construye la lista del escritorio principal garantizando CERO duplicados:
     * - Si el camuflaje iOS está activo, muestra solo un único "Safari" y un único "App Store",
     *   enlazados a la app preferida por el usuario y omitiendo los secundarios de la cuadrícula.
     */
    fun buildDesktopPresentations(
        visibleApps: List<InstalledApp>,
        preferences: LauncherPreferences,
        detectedBrowsers: Set<String>,
        detectedStores: Set<String>,
    ): List<DesktopAppPresentation> {
        if (!preferences.iosCamouflageEnabled) {
            return visibleApps.map { app ->
                DesktopAppPresentation(
                    sourceApp = app,
                    displayLabel = app.label,
                    camouflageRole = CamouflageRole.NONE,
                    launchPackageName = app.packageName,
                )
            }
        }

        val visibleBrowserPackages = visibleApps
            .map { it.packageName }
            .filter { it in detectedBrowsers }
        val primaryBrowserPkg = preferences.preferredBrowserPackage
            ?.takeIf { it in detectedBrowsers }
            ?: visibleBrowserPackages.firstOrNull()

        val visibleStorePackages = visibleApps
            .map { it.packageName }
            .filter { it in detectedStores }
        val primaryStorePkg = preferences.preferredStorePackage
            ?.takeIf { it in detectedStores }
            ?: visibleStorePackages.firstOrNull()

        var safariEmitted = false
        var appStoreEmitted = false
        val result = mutableListOf<DesktopAppPresentation>()

        for (app in visibleApps) {
            when {
                app.packageName in detectedBrowsers -> {
                    if (!safariEmitted && primaryBrowserPkg != null) {
                        val targetApp = visibleApps.firstOrNull { it.packageName == primaryBrowserPkg } ?: app
                        result.add(
                            DesktopAppPresentation(
                                sourceApp = targetApp,
                                displayLabel = "Safari",
                                camouflageRole = CamouflageRole.SAFARI,
                                launchPackageName = primaryBrowserPkg,
                            )
                        )
                        safariEmitted = true
                    }
                    // Los navegadores secundarios se omiten del escritorio para evitar duplicados de "Safari"
                }

                app.packageName in detectedStores -> {
                    if (!appStoreEmitted && primaryStorePkg != null) {
                        val targetApp = visibleApps.firstOrNull { it.packageName == primaryStorePkg } ?: app
                        result.add(
                            DesktopAppPresentation(
                                sourceApp = targetApp,
                                displayLabel = "App Store",
                                camouflageRole = CamouflageRole.APP_STORE,
                                launchPackageName = primaryStorePkg,
                            )
                        )
                        appStoreEmitted = true
                    }
                    // Las tiendas secundarias se omiten del escritorio para evitar duplicados de "App Store"
                }

                else -> {
                    result.add(
                        DesktopAppPresentation(
                            sourceApp = app,
                            displayLabel = app.label,
                            camouflageRole = CamouflageRole.NONE,
                            launchPackageName = app.packageName,
                        )
                    )
                }
            }
        }

        return result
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

    fun categorizeApp(
        app: InstalledApp,
        detectedBrowsers: Set<String>,
        detectedStores: Set<String>,
    ): AppLibraryCategory {
        val pkg = app.packageName.lowercase()
        val lbl = app.label.lowercase()

        return when {
            pkg in detectedBrowsers ||
                listOf(
                    "youtube", "whatsapp", "telegram", "discord", "instagram",
                    "tiktok", "facebook", "twitter", "reddit", "spotify",
                    "netflix", "twitch", "mail", "gmail", "outlook", "browser",
                ).any { pkg.contains(it) || lbl.contains(it) } -> AppLibraryCategory.INTERNET

            listOf(
                "game", "juego", "playgames", "roblox", "minecraft", "pubg",
                "freefire", "brawl", "clash", "unity", "godot", "retroarch", "ppsspp",
            ).any { pkg.contains(it) || lbl.contains(it) } -> AppLibraryCategory.GAMES

            listOf(
                "calculator", "calculadora", "files", "archivos", "clock", "reloj",
                "calendar", "calendario", "notes", "notas", "camera", "camara",
                "gallery", "galeria", "photos", "fotos", "weather", "clima",
                "compass", "recorder", "scanner", "docs", "drive",
            ).any { pkg.contains(it) || lbl.contains(it) } -> AppLibraryCategory.TOOLS

            app.isSystemApp ||
                pkg in detectedStores ||
                listOf("settings", "ajustes", "phone", "dialer", "contacts", "android.")
                    .any { pkg.contains(it) || lbl.contains(it) } -> AppLibraryCategory.SYSTEM

            else -> AppLibraryCategory.OTHER
        }
    }

    private fun isBrowserKeyword(app: InstalledApp): Boolean {
        val pkg = app.packageName.lowercase()
        val lbl = app.label.lowercase()
        return listOf("chrome", "firefox", "brave", "opera", "edge", "browser", "navegador")
            .any { kw -> pkg.contains(kw) || lbl.contains(kw) }
    }
}
