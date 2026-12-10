package com.example.launcher.domain.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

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

/**
 * Regla personalizada de pregunta/respuesta entrenada por el usuario y persistida en SharedPreferences.
 */
data class SiriTrainingRule(
    val id: String,
    val question: String,
    val answer: String,
)

/**
 * Mensaje dentro de la conversación local de Siri.
 */
data class SiriMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
)

/**
 * Estado del Centro de Control rápido (volumen multimedia y brillo de ventana).
 */
data class ControlCenterState(
    val volumeFraction: Float = 0.6f,
    val isMuted: Boolean = false,
    val brightnessFraction: Float = 0.75f,
)

/**
 * Preferencias persistentes del launcher almacenadas localmente en SharedPreferences.
 */
data class LauncherPreferences(
    val wallpaperId: String = WallpaperCatalog.DEFAULT_ID,
    val isDarkMode: Boolean = false,
    val hiddenPackages: Set<String> = emptySet(),
    val siriRules: List<SiriTrainingRule> = emptyList(),
    val brightnessFraction: Float = 0.75f,
)

/**
 * Estado del sistema en tiempo real para la barra superior estilo iPadOS 18.
 */
data class SystemStatus(
    val timeText: String = "--:--",
    val dateText: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = true,
)

/**
 * Capas superpuestas / aplicaciones integradas del launcher.
 */
sealed interface DesktopOverlay {
    data object None : DesktopOverlay
    data object Settings : DesktopOverlay
    data object AppLibrary : DesktopOverlay
    data object SiriPanel : DesktopOverlay
    data object ControlCenter : DesktopOverlay
}

/**
 * Definición de un fondo degradado estilo iOS 18 / iPadOS 18 con variantes Claro y Oscuro.
 */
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
