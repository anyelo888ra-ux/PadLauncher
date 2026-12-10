package com.example.launcher.data.siri

import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.SiriTrainingRule
import com.example.launcher.domain.model.SystemStatus
import java.text.Normalizer

sealed interface SiriAction {
    data object None : SiriAction
    data object OpenPadSettings : SiriAction
    data object CycleWallpaper : SiriAction
    data class SetDarkMode(val enabled: Boolean) : SiriAction
    data object OpenControlCenter : SiriAction
    data class LaunchApp(val app: InstalledApp) : SiriAction
}

data class SiriResponse(
    val replyText: String,
    val action: SiriAction = SiriAction.None,
)

/**
 * Motor local de Siri 100% offline.
 * Prioriza las respuestas entrenadas por el usuario en SharedPreferences y luego
 * ejecuta comandos básicos locales del launcher.
 */
object LocalSiriProcessor {

    fun processQuery(
        rawQuery: String,
        trainedRules: List<SiriTrainingRule>,
        systemStatus: SystemStatus,
        installedApps: List<InstalledApp>,
    ): SiriResponse {
        val normalized = normalize(rawQuery)
        if (normalized.isEmpty()) {
            return SiriResponse("Escribe una pregunta o comando para empezar.")
        }

        // 1. Coincidencia exacta o parcial con reglas entrenadas localmente por el usuario
        val exactTrained = trainedRules.firstOrNull { normalize(it.question) == normalized }
        if (exactTrained != null) {
            return SiriResponse(replyText = exactTrained.answer)
        }

        val partialTrained = trainedRules.firstOrNull { rule ->
            val qNorm = normalize(rule.question)
            qNorm.length >= 3 && (normalized.contains(qNorm) || qNorm.contains(normalized))
        }
        if (partialTrained != null) {
            return SiriResponse(replyText = partialTrained.answer)
        }

        // 2. Comandos integrados del sistema y launcher
        return when {
            normalized.contains("abrir ajustes") ||
                normalized.contains("pad settings") ||
                normalized == "ajustes" ||
                normalized.contains("configuracion") -> {
                SiriResponse(
                    replyText = "Abriendo Pad Settings.",
                    action = SiriAction.OpenPadSettings,
                )
            }

            normalized.contains("centro de control") ||
                normalized.contains("control center") -> {
                SiriResponse(
                    replyText = "Desplegando el Centro de Control.",
                    action = SiriAction.OpenControlCenter,
                )
            }

            normalized.contains("cambiar fondo") ||
                normalized.contains("siguiente fondo") ||
                normalized.contains("otro fondo") -> {
                SiriResponse(
                    replyText = "Cambiando el fondo de pantalla al siguiente degradado iOS 18.",
                    action = SiriAction.CycleWallpaper,
                )
            }

            normalized.contains("modo oscuro") || normalized.contains("tema oscuro") -> {
                SiriResponse(
                    replyText = "Activando el Modo Oscuro en todo el launcher.",
                    action = SiriAction.SetDarkMode(true),
                )
            }

            normalized.contains("modo claro") || normalized.contains("tema claro") -> {
                SiriResponse(
                    replyText = "Activando el Modo Claro en todo el launcher.",
                    action = SiriAction.SetDarkMode(false),
                )
            }

            normalized.contains("que hora") ||
                normalized == "hora" ||
                normalized.contains("dime la hora") -> {
                val datePart = if (systemStatus.dateText.isNotBlank()) " (${systemStatus.dateText})" else ""
                SiriResponse(replyText = "Son las ${systemStatus.timeText}$datePart.")
            }

            normalized.contains("bateria") -> {
                val chargingNote = if (systemStatus.isCharging) " y cargando" else ""
                SiriResponse(replyText = "La batería actual es del ${systemStatus.batteryPercent}%$chargingNote.")
            }

            normalized.startsWith("abrir ") -> {
                val targetName = normalized.removePrefix("abrir ").trim()
                val matchedApp = installedApps.firstOrNull { app ->
                    normalize(app.label).contains(targetName)
                }
                if (matchedApp != null) {
                    SiriResponse(
                        replyText = "Abriendo ${matchedApp.label}.",
                        action = SiriAction.LaunchApp(matchedApp),
                    )
                } else {
                    SiriResponse(
                        replyText = "No encontré ninguna aplicación llamada \"$targetName\". Puedes enseñarme respuestas en la pestaña \"Entrenar Siri\"."
                    )
                }
            }

            else -> {
                SiriResponse(
                    replyText = "Aún no conozco esa respuesta. Puedes enseñármela al instante en la pestaña \"Entrenar Siri\"."
                )
            }
        }
    }

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[¿?¡!.,;:]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
