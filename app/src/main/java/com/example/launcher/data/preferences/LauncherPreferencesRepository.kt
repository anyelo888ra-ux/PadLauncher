package com.example.launcher.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.example.launcher.domain.model.LauncherPreferences
import com.example.launcher.domain.model.SiriTrainingRule
import com.example.launcher.domain.model.SvgWallpaperCatalog
import com.example.launcher.domain.model.WallpaperCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Repositorio local basado exclusivamente en SharedPreferences para guardar:
 * - Fondo de pantalla SVG o degradado seleccionado
 * - Modo Claro / Modo Oscuro
 * - Lista de paquetes ocultos del escritorio
 * - Reglas entrenadas de Siri local
 * - Nivel de brillo preferido
 * - Camuflaje y apps predeterminadas de iOS (Safari / App Store)
 */
class LauncherPreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(readFromPrefs())
    val preferences: StateFlow<LauncherPreferences> = _preferences.asStateFlow()

    private fun readFromPrefs(): LauncherPreferences {
        val wallpaperId = prefs.getString(KEY_WALLPAPER_ID, WallpaperCatalog.DEFAULT_ID)
            ?: WallpaperCatalog.DEFAULT_ID
        val svgWallpaper = if (prefs.contains(KEY_SVG_WALLPAPER)) {
            prefs.getString(KEY_SVG_WALLPAPER, null)?.takeIf { it.isNotBlank() }
        } else {
            SvgWallpaperCatalog.DEFAULT_SVG
        }
        val isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)
        val hiddenPackages = prefs.getStringSet(KEY_HIDDEN_PACKAGES, emptySet())
            ?.toSet()
            ?: emptySet()
        val siriRules = decodeSiriRules(prefs.getString(KEY_SIRI_RULES, null))
        val brightness = prefs.getFloat(KEY_BRIGHTNESS, 0.75f).coerceIn(0.1f, 1.0f)
        val iosCamouflageEnabled = prefs.getBoolean(KEY_IOS_CAMOUFLAGE, true)
        val preferredBrowser = prefs.getString(KEY_PREFERRED_BROWSER, null)?.takeIf { it.isNotBlank() }
        val preferredStore = prefs.getString(KEY_PREFERRED_STORE, null)?.takeIf { it.isNotBlank() }

        return LauncherPreferences(
            wallpaperId = wallpaperId,
            svgWallpaperAsset = svgWallpaper,
            isDarkMode = isDarkMode,
            hiddenPackages = hiddenPackages,
            siriRules = siriRules,
            brightnessFraction = brightness,
            iosCamouflageEnabled = iosCamouflageEnabled,
            preferredBrowserPackage = preferredBrowser,
            preferredStorePackage = preferredStore,
        )
    }

    fun setWallpaper(wallpaperId: String) {
        prefs.edit()
            .putString(KEY_WALLPAPER_ID, wallpaperId)
            .putString(KEY_SVG_WALLPAPER, "")
            .apply()
        _preferences.update {
            it.copy(wallpaperId = wallpaperId, svgWallpaperAsset = null)
        }
    }

    fun setSvgWallpaper(fileName: String) {
        prefs.edit()
            .putString(KEY_SVG_WALLPAPER, fileName)
            .apply()
        _preferences.update { it.copy(svgWallpaperAsset = fileName) }
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _preferences.update { it.copy(isDarkMode = enabled) }
    }

    fun setBrightnessFraction(fraction: Float) {
        val clamped = fraction.coerceIn(0.1f, 1.0f)
        prefs.edit().putFloat(KEY_BRIGHTNESS, clamped).apply()
        _preferences.update { it.copy(brightnessFraction = clamped) }
    }

    fun setPackageHidden(packageName: String, hidden: Boolean) {
        val updatedSet = _preferences.value.hiddenPackages.toMutableSet().apply {
            if (hidden) add(packageName) else remove(packageName)
        }.toSet()
        prefs.edit().putStringSet(KEY_HIDDEN_PACKAGES, HashSet(updatedSet)).apply()
        _preferences.update { it.copy(hiddenPackages = updatedSet) }
    }

    fun setIosCamouflageEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IOS_CAMOUFLAGE, enabled).apply()
        _preferences.update { it.copy(iosCamouflageEnabled = enabled) }
    }

    fun setPreferredBrowserPackage(packageName: String?) {
        prefs.edit().putString(KEY_PREFERRED_BROWSER, packageName ?: "").apply()
        _preferences.update { it.copy(preferredBrowserPackage = packageName) }
    }

    fun setPreferredStorePackage(packageName: String?) {
        prefs.edit().putString(KEY_PREFERRED_STORE, packageName ?: "").apply()
        _preferences.update { it.copy(preferredStorePackage = packageName) }
    }

    fun addSiriRule(question: String, answer: String) {
        val trimmedQ = question.trim()
        val trimmedA = answer.trim()
        if (trimmedQ.isEmpty() || trimmedA.isEmpty()) return

        val updatedRules = _preferences.value.siriRules
            .filterNot { it.question.equals(trimmedQ, ignoreCase = true) } +
            SiriTrainingRule(
                id = UUID.randomUUID().toString(),
                question = trimmedQ,
                answer = trimmedA,
            )

        prefs.edit().putString(KEY_SIRI_RULES, encodeSiriRules(updatedRules)).apply()
        _preferences.update { it.copy(siriRules = updatedRules) }
    }

    fun removeSiriRule(ruleId: String) {
        val updatedRules = _preferences.value.siriRules.filterNot { it.id == ruleId }
        prefs.edit().putString(KEY_SIRI_RULES, encodeSiriRules(updatedRules)).apply()
        _preferences.update { it.copy(siriRules = updatedRules) }
    }

    private fun encodeSiriRules(rules: List<SiriTrainingRule>): String {
        val array = JSONArray()
        rules.forEach { rule ->
            array.put(
                JSONObject().apply {
                    put("id", rule.id)
                    put("question", rule.question)
                    put("answer", rule.answer)
                }
            )
        }
        return array.toString()
    }

    private fun decodeSiriRules(rawJson: String?): List<SiriTrainingRule> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val q = obj.optString("question")
                    val a = obj.optString("answer")
                    if (id.isNotBlank() && q.isNotBlank() && a.isNotBlank()) {
                        add(SiriTrainingRule(id = id, question = q, answer = a))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "pad_launcher_prefs"
        private const val KEY_WALLPAPER_ID = "key_wallpaper_id"
        private const val KEY_SVG_WALLPAPER = "key_svg_wallpaper"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_HIDDEN_PACKAGES = "key_hidden_packages"
        private const val KEY_SIRI_RULES = "key_siri_rules"
        private const val KEY_BRIGHTNESS = "key_brightness"
        private const val KEY_IOS_CAMOUFLAGE = "key_ios_camouflage"
        private const val KEY_PREFERRED_BROWSER = "key_preferred_browser"
        private const val KEY_PREFERRED_STORE = "key_preferred_store"
    }
}
