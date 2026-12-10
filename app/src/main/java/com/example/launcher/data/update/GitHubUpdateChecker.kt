package com.example.launcher.data.update

import com.example.BuildConfig
import com.example.launcher.domain.model.UpdateStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Verificador oficial de actualizaciones contra GitHub Releases.
 * Solo confía en el repositorio oficial anyelo888ra-ux/PadLauncher para proteger
 * al usuario contra APKs alterados o software malicioso.
 */
object GitHubUpdateChecker {

    const val OFFICIAL_API_URL =
        "https://api.github.com/repos/anyelo888ra-ux/PadLauncher/releases/latest"
    const val OFFICIAL_RELEASES_WEB_URL =
        "https://github.com/anyelo888ra-ux/PadLauncher/releases/latest"

    suspend fun checkForUpdates(
        currentVersion: String = BuildConfig.VERSION_NAME,
    ): UpdateStatus = withContext(Dispatchers.IO) {
        val connection = runCatching {
            (URL(OFFICIAL_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "PadLauncher/$currentVersion")
            }
        }.getOrNull() ?: return@withContext UpdateStatus(
            currentVersion = currentVersion,
            checkCompleted = true,
        )

        return@withContext try {
            val code = connection.responseCode
            if (code !in 200..299) {
                UpdateStatus(
                    currentVersion = currentVersion,
                    checkCompleted = true,
                )
            } else {
                val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(jsonText)
                val tagName = json.optString("tag_name").trim()
                val htmlUrl = json.optString("html_url")
                    .takeIf { it.startsWith("https://github.com/anyelo888ra-ux/PadLauncher") }
                    ?: OFFICIAL_RELEASES_WEB_URL
                val body = json.optString("body").trim()

                val isNewer = isRemoteVersionNewer(
                    remoteVersion = tagName,
                    currentVersion = currentVersion,
                )

                UpdateStatus(
                    currentVersion = currentVersion,
                    latestVersion = tagName.takeIf { it.isNotBlank() },
                    releaseUrl = htmlUrl,
                    releaseNotes = body,
                    isUpdateAvailable = isNewer,
                    isChecking = false,
                    checkCompleted = true,
                )
            }
        } catch (_: Exception) {
            UpdateStatus(
                currentVersion = currentVersion,
                checkCompleted = true,
            )
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Compara versiones semánticas (ej. "v1.2.3" > "1.2.2" -> true).
     */
    fun isRemoteVersionNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = parseSemVer(remoteVersion)
        val currentParts = parseSemVer(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun parseSemVer(version: String): List<Int> {
        val clean = version.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (clean.isBlank()) return emptyList()
        return clean.split(".").map { segment ->
            segment.filter { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}
