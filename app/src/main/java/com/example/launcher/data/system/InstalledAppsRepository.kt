package com.example.launcher.data.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.launcher.domain.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

/**
 * Repositorio optimizado para descubrir aplicaciones reales instaladas usando PackageManager
 * en Dispatchers.IO y mantener una caché en memoria (LruCache) de sus iconos rasterizados
 * para evitar bloqueos o saltos de frames en el hilo principal.
 */
class InstalledAppsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val packageManager: PackageManager = appContext.packageManager
    private val loadMutex = Mutex()

    // Caché en memoria compartida de iconos decodificados por packageName
    private val iconCache = object : LruCache<String, ImageBitmap>(MAX_CACHED_ICONS) {}

    @Volatile
    private var cachedAppsList: List<InstalledApp>? = null

    /**
     * Observa cambios en paquetes instalados/desinstalados e invalida la caché afectada.
     */
    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val changedPkg = intent?.data?.schemeSpecificPart
                if (changedPkg != null) {
                    iconCache.remove(changedPkg)
                }
                cachedAppsList = null
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            appContext.registerReceiver(receiver, filter)
        }

        awaitClose {
            runCatching { appContext.unregisterReceiver(receiver) }
        }
    }

    /**
     * Carga las aplicaciones en Dispatchers.IO reutilizando los iconos ya cacheados en memoria.
     */
    suspend fun loadInstalledApps(forceRefresh: Boolean = false): List<InstalledApp> =
        withContext(Dispatchers.IO) {
            loadMutex.withLock {
                if (!forceRefresh) {
                    cachedAppsList?.let { return@withLock it }
                } else {
                    iconCache.evictAll()
                }

                val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }

                val resolveInfos: List<ResolveInfo> =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        packageManager.queryIntentActivities(
                            launcherIntent,
                            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.queryIntentActivities(launcherIntent, 0)
                    }

                val collator = Collator.getInstance(Locale.getDefault()).apply {
                    strength = Collator.PRIMARY
                }

                val ownPackage = appContext.packageName
                val seenPackages = HashSet<String>()

                val result = resolveInfos
                    .asSequence()
                    .filter { info ->
                        val pkg = info.activityInfo?.packageName
                        pkg != null && pkg != ownPackage && seenPackages.add(pkg)
                    }
                    .map { info ->
                        val activityInfo = info.activityInfo
                        val pkgName = activityInfo.packageName
                        val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                            .ifEmpty { pkgName }
                        val isSystem =
                            (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                        // Reutiliza el icono en memoria caché antes de decodificarlo de PackageManager
                        val iconBitmap = iconCache.get(pkgName) ?: runCatching {
                            info.loadIcon(packageManager)?.toSquareImageBitmap(ICON_RENDER_SIZE_PX)
                        }.getOrNull()?.also { decoded ->
                            iconCache.put(pkgName, decoded)
                        }

                        InstalledApp(
                            packageName = pkgName,
                            activityName = activityInfo.name.orEmpty(),
                            label = label,
                            iconBitmap = iconBitmap,
                            isSystemApp = isSystem,
                        )
                    }
                    .sortedWith { a, b -> collator.compare(a.label, b.label) }
                    .toList()

                cachedAppsList = result
                result
            }
        }

    fun launchApp(packageName: String): Boolean {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false

        return runCatching {
            appContext.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openDefaultHomeSettings(): Boolean {
        val homeIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(homeIntent)
            true
        }.getOrElse {
            openSystemSettings()
        }
    }

    fun openSystemSettings(): Boolean {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openWifiQuickPanel(): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrElse {
            val fallback = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                appContext.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun openUrlInBrowser(url: String, preferredBrowserPackage: String? = null): Boolean {
        val uri = Uri.parse(url)
        if (!preferredBrowserPackage.isNullOrBlank()) {
            val targeted = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(preferredBrowserPackage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { appContext.startActivity(targeted) }.isSuccess) {
                return true
            }
        }
        val generic = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            appContext.startActivity(generic)
            true
        }.getOrDefault(false)
    }

    private fun Drawable.toSquareImageBitmap(sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bitmap.asImageBitmap()
    }

    companion object {
        private const val ICON_RENDER_SIZE_PX = 144
        private const val MAX_CACHED_ICONS = 200
    }
}
