package com.example.launcher.data.system

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.example.launcher.domain.model.SystemResourcesInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

/**
 * Lee en tiempo real el uso de memoria RAM (ActivityManager) y almacenamiento libre (StatFs)
 * para el Widget de Estado del Sistema y para la gestión adaptativa de PadAI Core.
 */
class SystemResourcesMonitor(context: Context) {

    private val appContext = context.applicationContext
    private val activityManager =
        appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    fun observeResources(intervalMs: Long = 5_000L): Flow<SystemResourcesInfo> = flow {
        while (currentCoroutineContext().isActive) {
            emit(readSnapshot())
            delay(intervalMs)
        }
    }.flowOn(Dispatchers.IO)

    fun readSnapshot(): SystemResourcesInfo {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceIn(0L, totalMb)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPercent = ((usedMb * 100f) / totalMb).toInt().coerceIn(0, 100)

        val (freeGb, totalGb) = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val freeBytes = stat.availableBytes.toFloat()
            val totalBytes = stat.totalBytes.toFloat()
            val gbDiv = 1024f * 1024f * 1024f
            (freeBytes / gbDiv) to (totalBytes / gbDiv)
        }.getOrDefault(0f to 0f)

        return SystemResourcesInfo(
            usedRamMb = usedMb,
            totalRamMb = totalMb,
            ramUsagePercent = ramPercent,
            availableRamMb = availMb,
            freeStorageGb = freeGb,
            totalStorageGb = totalGb,
        )
    }
}
