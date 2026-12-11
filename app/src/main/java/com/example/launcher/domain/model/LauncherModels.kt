package com.example.launcher.domain.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import com.example.BuildConfig

/**
 * Representa una aplicación real instalada en el dispositivo y descubierta vía PackageManager.
 */
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconBitmap: ImageBitmap?,
    val isSystemApp: Boolean,
)

enum class CamouflageRole {
    NONE,
    SAFARI,
    APP_STORE,
}

/**
 * Representación visual de un ícono en el escritorio/dock (real o camuflado estilo iOS).
 */
data class DesktopAppPresentation(
    val sourceApp: InstalledApp,
    val displayLabel: String,
    val camouflageRole: CamouflageRole,
    val launchPackageName: String,
)

enum class AppLibraryCategory {
    INTERNET,
    GAMES,
    TOOLS,
    SYSTEM,
    OTHER,
}

data class SvgWallpaperItem(
    val fileName: String,
    val title: String,
    val subtitle: String,
)

object SvgWallpaperCatalog {
    const val DEFAULT_SVG = "ios18_liquid_blue.svg"

    val items: List<SvgWallpaperItem> = listOf(
        SvgWallpaperItem(
            fileName = "ios18_liquid_blue.svg",
            title = "iOS 18 Liquid Blue",
            subtitle = "Ondas vítreas azules",
        ),
        SvgWallpaperItem(
            fileName = "ipados_sunset_mesh.svg",
            title = "iPadOS Sunset Mesh",
            subtitle = "Malla coral y violeta",
        ),
        SvgWallpaperItem(
            fileName = "midnight_aurora_dark.svg",
            title = "Midnight Aurora",
            subtitle = "Aurora nocturna OLED",
        ),
        SvgWallpaperItem(
            fileName = "titanium_abstract.svg",
            title = "Titanium Abstract",
            subtitle = "Geometría titanio pro",
        ),
        SvgWallpaperItem(
            fileName = "emerald_glass_wave.svg",
            title = "Emerald Glass",
            subtitle = "Cristal esmeralda y cian",
        ),
        SvgWallpaperItem(
            fileName = "ios18_solar_glow.svg",
            title = "iOS 18 Solar Glow",
            subtitle = "Brillo solar cálido",
        ),
        SvgWallpaperItem(
            fileName = "ipados_deep_ocean.svg",
            title = "iPadOS Deep Ocean",
            subtitle = "Profundidad oceánica",
        ),
        SvgWallpaperItem(
            fileName = "cyber_grid_dark.svg",
            title = "Cyber Grid Dark",
            subtitle = "Retícula neón nocturna",
        ),
        SvgWallpaperItem(
            fileName = "pastel_lavender_mesh.svg",
            title = "Pastel Lavender",
            subtitle = "Seda lavanda y rosa",
        ),
        SvgWallpaperItem(
            fileName = "ai_nebula_horizon.svg",
            title = "Nebula Horizon AI",
            subtitle = "Nebulosa cósmica 3D",
        ),
        SvgWallpaperItem(
            fileName = "ai_liquid_titanium.svg",
            title = "Liquid Titanium AI",
            subtitle = "Ondas de titanio líquido",
        ),
        SvgWallpaperItem(
            fileName = "ai_aurora_mountains.svg",
            title = "Aurora Mountains AI",
            subtitle = "Montañas y aurora boreal",
        ),
        SvgWallpaperItem(
            fileName = "ai_prism_waves.svg",
            title = "Prism Waves AI",
            subtitle = "Cristal prismático multicolor",
        ),
    )
}

/**
 * Regla personalizada de pregunta/respuesta entrenada por el usuario y persistida en SharedPreferences.
 */
data class SiriTrainingRule(
    val id: String,
    val question: String,
    val answer: String,
)

data class SiriMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
)

data class ControlCenterState(
    val volumeFraction: Float = 0.6f,
    val isMuted: Boolean = false,
    val brightnessFraction: Float = 0.75f,
)

data class UpdateStatus(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val latestVersion: String? = null,
    val releaseUrl: String = "https://github.com/anyelo888ra-ux/PadLauncher/releases/latest",
    val releaseNotes: String = "",
    val isUpdateAvailable: Boolean = false,
    val isChecking: Boolean = false,
    val checkCompleted: Boolean = false,
)

enum class WeatherCondition {
    SUNNY,
    PARTLY_CLOUDY,
    CLOUDY,
    RAIN,
    STORM,
    SNOW,
    NIGHT,
}

data class HourlyWeatherSlot(
    val hourLabel: String,
    val temperatureC: Int,
    val condition: WeatherCondition,
)

data class WeatherState(
    val cityName: String = "Madrid, España",
    val latitude: Double = 40.4168,
    val longitude: Double = -3.7038,
    val temperatureC: Int? = null,
    val apparentTempC: Int? = null,
    val humidityPercent: Int? = null,
    val windSpeedKmh: Int? = null,
    val condition: WeatherCondition = WeatherCondition.SUNNY,
    val conditionLabel: String = "Despejado",
    val isDay: Boolean = true,
    val hourlyForecast: List<HourlyWeatherSlot> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

data class CitySearchResult(
    val name: String,
    val admin1: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
) {
    val displayTitle: String
        get() = listOf(name, admin1, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

data class SystemResourcesInfo(
    val usedRamMb: Long = 0L,
    val totalRamMb: Long = 4096L,
    val ramUsagePercent: Int = 0,
    val availableRamMb: Long = 1024L,
    val freeStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f,
)

sealed interface DynamicIslandEvent {
    data object Idle : DynamicIslandEvent
    data class ChargingChanged(val batteryPercent: Int, val isCharging: Boolean) : DynamicIslandEvent
    data class VolumeChanged(val volumePercent: Int, val isMuted: Boolean) : DynamicIslandEvent
    data object SiriActivated : DynamicIslandEvent
}

/**
 * Preferencias persistentes del launcher almacenadas localmente en SharedPreferences.
 */
data class LauncherPreferences(
    val wallpaperId: String = WallpaperCatalog.DEFAULT_ID,
    val svgWallpaperAsset: String? = SvgWallpaperCatalog.DEFAULT_SVG,
    val customWallpaperPath: String? = null,
    val isDarkMode: Boolean = false,
    val hiddenPackages: Set<String> = emptySet(),
    val siriRules: List<SiriTrainingRule> = emptyList(),
    val brightnessFraction: Float = 0.75f,
    val iosCamouflageEnabled: Boolean = true,
    val preferredBrowserPackage: String? = null,
    val preferredStorePackage: String? = null,
    val showDesktopWidgets: Boolean = true,
    val parallaxAndBlurEnabled: Boolean = true,
    val weatherCityName: String = "Madrid, España",
    val weatherLatitude: Double = 40.4168,
    val weatherLongitude: Double = -3.7038,
)

data class SystemStatus(
    val timeText: String = "--:--",
    val dateText: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = true,
)

sealed interface DesktopOverlay {
    data object None : DesktopOverlay
    data object Settings : DesktopOverlay
    data object AppLibrary : DesktopOverlay
    data object SiriPanel : DesktopOverlay
    data object ControlCenter : DesktopOverlay
    data object Camera : DesktopOverlay
    data object Weather : DesktopOverlay
}

data class WallpaperPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val lightColors: List<Color>,
    val darkColors: List<Color>,
    val orbPrimary: Color,
    val orbSecondary: Color,
)

object WallpaperCatalog {
    const val DEFAULT_ID = "ios18_azul"

    val presets: List<WallpaperPreset> = listOf(
        WallpaperPreset(
            id = "ios18_azul",
            name = "iOS 18 Azul",
            subtitle = "Degradado clásico dinámico",
            lightColors = listOf(Color(0xFF38BDF8), Color(0xFF2563EB), Color(0xFF4F46E5)),
            darkColors = listOf(Color(0xFF061229), Color(0xFF0F2B5B), Color(0xFF1E1B4B)),
            orbPrimary = Color(0xFF60A5FA),
            orbSecondary = Color(0xFFA855F7),
        ),
        WallpaperPreset(
            id = "aurora_boreal",
            name = "Aurora Boreal",
            subtitle = "Cian, esmeralda y cobalto",
            lightColors = listOf(Color(0xFF2DD4BF), Color(0xFF0EA5E9), Color(0xFF6366F1)),
            darkColors = listOf(Color(0xFF042F2E), Color(0xFF0C4A6E), Color(0xFF1E1B4B)),
            orbPrimary = Color(0xFF34D399),
            orbSecondary = Color(0xFF38BDF8),
        ),
        WallpaperPreset(
            id = "atardecer_pacifico",
            name = "Atardecer Pacífico",
            subtitle = "Ámbar cálido y coral",
            lightColors = listOf(Color(0xFFFB923C), Color(0xFFF43F5E), Color(0xFF7C3AED)),
            darkColors = listOf(Color(0xFF431407), Color(0xFF4C0519), Color(0xFF2E1065)),
            orbPrimary = Color(0xFFFBBF24),
            orbSecondary = Color(0xFFFB7185),
        ),
        WallpaperPreset(
            id = "lavanda_medianoche",
            name = "Lavanda Medianoche",
            subtitle = "Violeta satinado e índigo",
            lightColors = listOf(Color(0xFFC084FC), Color(0xFF818CF8), Color(0xFF3B82F6)),
            darkColors = listOf(Color(0xFF1E1035), Color(0xFF1E1B4B), Color(0xFF0F172A)),
            orbPrimary = Color(0xFFE879F9),
            orbSecondary = Color(0xFF60A5FA),
        ),
        WallpaperPreset(
            id = "esmeralda_solar",
            name = "Esmeralda Solar",
            subtitle = "Menta luminosa y jade",
            lightColors = listOf(Color(0xFF4ADE80), Color(0xFF10B981), Color(0xFF0284C7)),
            darkColors = listOf(Color(0xFF052E16), Color(0xFF064E3B), Color(0xFF082F49)),
            orbPrimary = Color(0xFFA3E635),
            orbSecondary = Color(0xFF2DD4BF),
        ),
        WallpaperPreset(
            id = "rosa_crepusculo",
            name = "Rosa Crepúsculo",
            subtitle = "Magenta suave y rubí",
            lightColors = listOf(Color(0xFFF472B6), Color(0xFFEC4899), Color(0xFF6366F1)),
            darkColors = listOf(Color(0xFF500724), Color(0xFF3B0764), Color(0xFF111827)),
            orbPrimary = Color(0xFFF9A8D4),
            orbSecondary = Color(0xFFA78BFA),
        ),
        WallpaperPreset(
            id = "titanio_grafito",
            name = "Titanio Grafito",
            subtitle = "Minimalista profesional",
            lightColors = listOf(Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF334155)),
            darkColors = listOf(Color(0xFF090D16), Color(0xFF111827), Color(0xFF1E293B)),
            orbPrimary = Color(0xFFCBD5E1),
            orbSecondary = Color(0xFF64748B),
        ),
        WallpaperPreset(
            id = "oceano_artico",
            name = "Océano Ártico",
            subtitle = "Turquesa glacial y azul marino",
            lightColors = listOf(Color(0xFF67E8F9), Color(0xFF06B6D4), Color(0xFF1D4ED8)),
            darkColors = listOf(Color(0xFF083344), Color(0xFF0C4A6E), Color(0xFF172554)),
            orbPrimary = Color(0xFF22D3EE),
            orbSecondary = Color(0xFF3B82F6),
        ),
    )

    fun findById(id: String): WallpaperPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()
}
