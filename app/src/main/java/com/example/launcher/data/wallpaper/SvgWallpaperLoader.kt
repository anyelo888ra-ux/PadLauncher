package com.example.launcher.data.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Cargador asíncrono y caché en memoria (LruCache) para los fondos vectoriales SVG
 * empaquetados en app/src/main/assets/wallpapers/ y fondos PNG/JPG importados desde Galería.
 */
class SvgWallpaperLoader(context: Context) {

    private val appContext = context.applicationContext
    private val bitmapCache = object : LruCache<String, ImageBitmap>(28) {}

    suspend fun loadSvgBitmap(
        fileName: String,
        targetWidth: Int,
        targetHeight: Int,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "svg_${fileName}_${targetWidth}x${targetHeight}"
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

    suspend fun importCustomWallpaper(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(appContext.filesDir, "custom_wallpapers").apply { mkdirs() }
            val tempFile = File(dir, "wallpaper_${System.currentTimeMillis()}.img")

            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            // Valida que el archivo realmente sea una imagen decodificable
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                tempFile.delete()
                return@withContext null
            }

            // Limpia archivos previos de fondos importados para no acumular almacenamiento
            dir.listFiles()?.forEach { existing ->
                if (existing.absolutePath != tempFile.absolutePath) {
                    existing.delete()
                }
            }

            tempFile.absolutePath
        }.getOrNull()
    }

    suspend fun loadCustomWallpaperBitmap(
        filePath: String,
        maxDimension: Int = 1920,
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext null

        val cacheKey = "file_${filePath}_${maxDimension}"
        bitmapCache.get(cacheKey)?.let { return@withContext it }

        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(filePath, boundsOpts)
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

            var sampleSize = 1
            while (
                (boundsOpts.outWidth / sampleSize) > maxDimension ||
                (boundsOpts.outHeight / sampleSize) > maxDimension
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(filePath, decodeOpts)
                ?.asImageBitmap()
                ?.also { bitmap -> bitmapCache.put(cacheKey, bitmap) }
        }.getOrNull()
    }
}

