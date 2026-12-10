package com.example.launcher.data.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Cargador asíncrono y caché en memoria (LruCache) para los fondos vectoriales SVG
 * empaquetados en app/src/main/assets/wallpapers/.
 */
class SvgWallpaperLoader(context: Context) {

    private val appContext = context.applicationContext
    private val bitmapCache = object : LruCache<String, ImageBitmap>(24) {}

    suspend fun loadSvgBitmap(
        fileName: String,
        targetWidth: Int,
        targetHeight: Int,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "${fileName}_${targetWidth}x${targetHeight}"
        bitmapCache.get(cacheKey)?.let { return@withContext it }

        runCatching {
            appContext.assets.open("wallpapers/$fileName").use { stream ->
                val svg = SVG.getFromInputStream(stream)
                svg.setDocumentWidth("100%")
                svg.setDocumentHeight("100%")
                val bitmap = Bitmap.createBitmap(
                    targetWidth.coerceAtLeast(160),
                    targetHeight.coerceAtLeast(100),
                    Bitmap.Config.ARGB_8888,
                )
                val canvas = Canvas(bitmap)
                svg.renderToCanvas(canvas)
                bitmap.asImageBitmap().also { rendered ->
                    bitmapCache.put(cacheKey, rendered)
                }
            }
        }.getOrNull()
    }
}
