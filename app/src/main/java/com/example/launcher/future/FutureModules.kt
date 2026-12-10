package com.example.launcher.future

import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato modular reservado para la v2.0: Motor de Siri entrenable localmente.
 *
 * En la próxima actualización se podrá conectar una implementación respaldada por
 * SharedPreferences o Room para registrar comandos de voz/texto personalizados,
 * alias de aplicaciones y rutinas rápidas 100% offline.
 */
interface LocalSiriEngine {
    val isReady: StateFlow<Boolean>

    suspend fun trainPhrase(phrase: String, targetPackageName: String)

    suspend fun resolveCommand(input: String): SiriResolutionResult
}

sealed interface SiriResolutionResult {
    data object NotTrainedYet : SiriResolutionResult
    data class LaunchPackage(val packageName: String, val spokenFeedback: String) : SiriResolutionResult
    data class Unrecognized(val suggestion: String) : SiriResolutionResult
}

/**
 * Contrato modular reservado para la v2.0: Centro de Control deslizante estilo iPadOS 18.
 *
 * Permitirá abrir el panel translúcido desde la esquina superior derecha para ajustar
 * brillo, volumen, Wi-Fi, Bluetooth y accesos rápidos sin salir del escritorio.
 */
interface ControlCenterController {
    val isExpanded: StateFlow<Boolean>

    fun open()

    fun close()
}
