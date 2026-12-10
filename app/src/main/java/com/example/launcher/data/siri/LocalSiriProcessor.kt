package com.example.launcher.data.siri

import com.example.launcher.domain.model.DesktopAppPresentation
import com.example.launcher.domain.model.InstalledApp
import com.example.launcher.domain.model.SiriTrainingRule
import com.example.launcher.domain.model.SystemResourcesInfo
import com.example.launcher.domain.model.SystemStatus
import com.example.launcher.domain.model.WeatherState
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.Normalizer
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

sealed interface SiriAction {
    data object None : SiriAction
    data object OpenPadSettings : SiriAction
    data object OpenControlCenter : SiriAction
    data object OpenCamera : SiriAction
    data object OpenWeather : SiriAction
    data object CycleWallpaper : SiriAction
    data class SetDarkMode(val enabled: Boolean) : SiriAction
    data class LaunchApp(val app: InstalledApp) : SiriAction
    data class LaunchPackage(val packageName: String, val displayLabel: String) : SiriAction
}

data class SiriResponse(
    val replyText: String,
    val action: SiriAction = SiriAction.None,
    val engineLabel: String = "PadAI Core",
)

/**
 * Motor de IA local propio y ultraligero ("PadAI Core < 5 MB"):
 * - 100% Kotlin puro, ejecución exclusiva en CPU (sin GPU ni descargas de modelos).
 * - Coincidencia semántica por tokens, sinónimos, distancia Levenshtein y similitud Jaccard.
 * - Evaluador matemático local para cálculos aritméticos y porcentajes.
 * - Aprendizaje continuo persistido en SharedPreferences con soporte de variaciones ("a | b").
 */
object LocalSiriProcessor {

    private val stopWords = setOf(
        "el", "la", "los", "las", "un", "una", "unos", "unas", "de", "del",
        "al", "a", "en", "con", "por", "para", "que", "es", "son", "me", "te",
        "se", "favor", "puedes", "dime", "quiero", "hola", "siri", "oye", "porfa",
    )

    private val synonymMap = mapOf(
        "configuracion" to "ajustes",
        "preferencias" to "ajustes",
        "settings" to "ajustes",
        "opciones" to "ajustes",
        "tiempo" to "clima",
        "temperatura" to "clima",
        "pronostico" to "clima",
        "lluvia" to "clima",
        "sol" to "clima",
        "weather" to "clima",
        "foto" to "camara",
        "fotos" to "camara",
        "selfie" to "camara",
        "camera" to "camara",
        "wallpaper" to "fondo",
        "tapiz" to "fondo",
        "nocturno" to "oscuro",
        "noche" to "oscuro",
        "dark" to "oscuro",
        "diurno" to "claro",
        "light" to "claro",
        "reloj" to "hora",
        "carga" to "bateria",
        "pila" to "bateria",
        "energia" to "bateria",
        "memoria" to "ram",
        "almacenamiento" to "sistema",
        "espacio" to "sistema",
        "abre" to "abrir",
        "inicia" to "abrir",
        "ejecuta" to "abrir",
        "lanza" to "abrir",
        "open" to "abrir",
        "calcula" to "calcular",
        "resuelve" to "calcular",
    )

    fun processQuery(
        rawQuery: String,
        trainedRules: List<SiriTrainingRule>,
        systemStatus: SystemStatus,
        installedApps: List<InstalledApp>,
        desktopPresentations: List<DesktopAppPresentation> = emptyList(),
        weatherState: WeatherState = WeatherState(),
        systemResources: SystemResourcesInfo = SystemResourcesInfo(),
    ): SiriResponse {
        val normalized = normalize(rawQuery)
        if (normalized.isEmpty()) {
            return SiriResponse("Escribe una pregunta, cálculo o comando para empezar.")
        }

        // 1. Reglas entrenadas por el usuario (exactas, variaciones con "|" o similitud semántica)
        val matchedRule = findBestTrainedRule(normalized, trainedRules)
        if (matchedRule != null) {
            return SiriResponse(replyText = matchedRule.answer)
        }

        // 2. Evaluador matemático local (ej. "cuánto es 25 * 4", "15% de 200")
        evaluateMathQuery(rawQuery)?.let { mathResult ->
            return SiriResponse(replyText = "Resultado: $mathResult")
        }

        val tokens = semanticTokens(normalized)
        val canonicalJoined = tokens.joinToString(" ")

        // 3. Intenciones inteligentes del sistema y aplicaciones integradas
        return when {
            hasIntent(tokens, "abrir", "ajustes") || canonicalJoined == "ajustes" ||
                normalized.contains("pad settings") -> {
                SiriResponse(
                    replyText = "Abriendo Pad Settings.",
                    action = SiriAction.OpenPadSettings,
                )
            }

            normalized.contains("centro de control") || normalized.contains("control center") -> {
                SiriResponse(
                    replyText = "Desplegando el Centro de Control.",
                    action = SiriAction.OpenControlCenter,
                )
            }

            hasIntent(tokens, "abrir", "camara") || canonicalJoined == "camara" -> {
                SiriResponse(
                    replyText = "Abriendo Cámara estilo iPhone.",
                    action = SiriAction.OpenCamera,
                )
            }

            hasIntent(tokens, "abrir", "clima") || canonicalJoined == "clima" -> {
                SiriResponse(
                    replyText = "Abriendo la app Clima para ${weatherState.cityName}.",
                    action = SiriAction.OpenWeather,
                )
            }

            "clima" in tokens -> {
                val tempInfo = if (weatherState.temperatureC != null) {
                    "En ${weatherState.cityName} hace ${weatherState.temperatureC}°C (${weatherState.conditionLabel}, sensación ${weatherState.apparentTempC ?: weatherState.temperatureC}°C)."
                } else {
                    "Abriendo Clima para consultar el pronóstico de ${weatherState.cityName}."
                }
                SiriResponse(
                    replyText = tempInfo,
                    action = if (weatherState.temperatureC == null) SiriAction.OpenWeather else SiriAction.None,
                )
            }

            "fondo" in tokens && ("cambiar" in tokens || "siguiente" in tokens || "otro" in tokens || "cambia" in tokens) -> {
                SiriResponse(
                    replyText = "Cambiando el fondo de pantalla al siguiente estilo iOS 18.",
                    action = SiriAction.CycleWallpaper,
                )
            }

            "oscuro" in tokens && ("modo" in tokens || "tema" in tokens || "activar" in tokens || "activa" in tokens || "pon" in tokens) -> {
                SiriResponse(
                    replyText = "Activando el Modo Oscuro en todo el launcher.",
                    action = SiriAction.SetDarkMode(true),
                )
            }

            "claro" in tokens && ("modo" in tokens || "tema" in tokens || "activar" in tokens || "activa" in tokens || "pon" in tokens) -> {
                SiriResponse(
                    replyText = "Activando el Modo Claro en todo el launcher.",
                    action = SiriAction.SetDarkMode(false),
                )
            }

            "hora" in tokens -> {
                val datePart = if (systemStatus.dateText.isNotBlank()) " (${systemStatus.dateText})" else ""
                SiriResponse(replyText = "Son las ${systemStatus.timeText}$datePart.")
            }

            ("fecha" in tokens || "dia" in tokens || "hoy" in tokens) && "bateria" !in tokens -> {
                val dateLabel = systemStatus.dateText.ifBlank { "hoy" }
                SiriResponse(replyText = "Hoy es $dateLabel y son las ${systemStatus.timeText}.")
            }

            "bateria" in tokens -> {
                val chargingNote = if (systemStatus.isCharging) " y cargando" else ""
                SiriResponse(replyText = "La batería actual es del ${systemStatus.batteryPercent}%$chargingNote.")
            }

            "ram" in tokens || "sistema" in tokens -> {
                val freeGb = String.format(Locale.US, "%.1f", systemResources.freeStorageGb)
                SiriResponse(
                    replyText = "Uso de RAM: ${systemResources.ramUsagePercent}% (${systemResources.usedRamMb} / ${systemResources.totalRamMb} MB). Almacenamiento libre: $freeGb GB."
                )
            }

            tokens.firstOrNull() == "abrir" || normalized.startsWith("abre ") || normalized.startsWith("abrir ") -> {
                val targetName = extractAppTarget(normalized)
                val presentationMatch = findBestPresentationMatch(targetName, desktopPresentations)
                if (presentationMatch != null) {
                    SiriResponse(
                        replyText = "Abriendo ${presentationMatch.displayLabel}.",
                        action = SiriAction.LaunchPackage(
                            packageName = presentationMatch.launchPackageName,
                            displayLabel = presentationMatch.displayLabel,
                        ),
                    )
                } else {
                    val appMatch = findBestInstalledAppMatch(targetName, installedApps)
                    if (appMatch != null) {
                        SiriResponse(
                            replyText = "Abriendo ${appMatch.label}.",
                            action = SiriAction.LaunchApp(appMatch),
                        )
                    } else {
                        SiriResponse(
                            replyText = "No encontré ninguna aplicación llamada \"$targetName\". Puedes enseñarme respuestas personalizadas en la pestaña \"Entrenar IA\"."
                        )
                    }
                }
            }

            normalized.contains("hola") || normalized.contains("buenos dias") || normalized.contains("buenas tardes") -> {
                SiriResponse("¡Hola! Soy PadAI Core funcionando 100% local en tu CPU. Puedo abrir apps, calcular operaciones, consultar el clima o aprender nuevas respuestas.")
            }

            else -> {
                SiriResponse(
                    replyText = "Aún no conozco esa respuesta. Puedes enseñármela al instante en la pestaña \"Entrenar IA\"."
                )
            }
        }
    }

    private fun findBestTrainedRule(
        normalizedQuery: String,
        trainedRules: List<SiriTrainingRule>,
    ): SiriTrainingRule? {
        if (trainedRules.isEmpty()) return null
        val queryTokens = semanticTokens(normalizedQuery).toSet()

        var bestRule: SiriTrainingRule? = null
        var bestScore = 0f

        for (rule in trainedRules) {
            val variations = rule.question.split("|")
                .map { normalize(it) }
                .filter { it.isNotBlank() }

            for (variant in variations) {
                if (variant == normalizedQuery) return rule
                if (variant.length >= 4 && (normalizedQuery.contains(variant) || variant.contains(normalizedQuery))) {
                    return rule
                }

                val variantTokens = semanticTokens(variant).toSet()
                val jaccard = if (queryTokens.isEmpty() || variantTokens.isEmpty()) {
                    0f
                } else {
                    val intersection = queryTokens.intersect(variantTokens).size.toFloat()
                    val union = queryTokens.union(variantTokens).size.toFloat()
                    intersection / union
                }
                val fuzzy = normalizedSimilarity(normalizedQuery, variant)
                val combinedScore = max(jaccard, fuzzy * 0.92f)
                if (combinedScore > bestScore) {
                    bestScore = combinedScore
                    bestRule = rule
                }
            }
        }

        return if (bestScore >= 0.58f) bestRule else null
    }

    private fun extractAppTarget(normalized: String): String {
        return normalized
            .removePrefix("abre ")
            .removePrefix("abrir ")
            .removePrefix("inicia ")
            .removePrefix("ejecuta ")
            .removePrefix("lanza ")
            .removePrefix("open ")
            .removePrefix("la app ")
            .removePrefix("aplicacion ")
            .trim()
    }

    private fun findBestPresentationMatch(
        target: String,
        presentations: List<DesktopAppPresentation>,
    ): DesktopAppPresentation? {
        if (target.isBlank() || presentations.isEmpty()) return null
        presentations.firstOrNull { normalize(it.displayLabel) == target }?.let { return it }
        presentations.firstOrNull { normalize(it.displayLabel).contains(target) }?.let { return it }

        var best: DesktopAppPresentation? = null
        var bestScore = 0.58f
        for (item in presentations) {
            val score = normalizedSimilarity(target, normalize(item.displayLabel))
            if (score > bestScore) {
                bestScore = score
                best = item
            }
        }
        return best
    }

    private fun findBestInstalledAppMatch(
        target: String,
        installedApps: List<InstalledApp>,
    ): InstalledApp? {
        if (target.isBlank() || installedApps.isEmpty()) return null
        installedApps.firstOrNull { normalize(it.label) == target }?.let { return it }
        installedApps.firstOrNull { normalize(it.label).contains(target) }?.let { return it }

        var best: InstalledApp? = null
        var bestScore = 0.58f
        for (app in installedApps) {
            val score = normalizedSimilarity(target, normalize(app.label))
            if (score > bestScore) {
                bestScore = score
                best = app
            }
        }
        return best
    }

    private fun hasIntent(tokens: List<String>, vararg required: String): Boolean {
        val set = tokens.toSet()
        return required.all { it in set }
    }

    private fun semanticTokens(normalized: String): List<String> {
        return normalized
            .split(" ")
            .filter { it.isNotBlank() && it !in stopWords }
            .map { token -> synonymMap[token] ?: token }
    }

    /**
     * Evaluador matemático seguro en Kotlin puro (soporta +, -, *, /, %, paréntesis y porcentajes).
     */
    fun evaluateMathQuery(rawQuery: String): String? {
        val cleaned = normalize(rawQuery)
            .replace("cuanto es", "")
            .replace("calcula", "")
            .replace("resuelve", "")
            .replace("por ciento de", "% de")
            .replace("porciento de", "% de")
            .replace(" x ", " * ")
            .replace("×", "*")
            .replace("÷", "/")
            .replace(" mas ", " + ")
            .replace(" menos ", " - ")
            .replace(" por ", " * ")
            .replace(" entre ", " / ")
            .replace(" dividido ", " / ")
            .trim()

        // Caso especial: "15% de 200"
        val percentRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*%\\s*de\\s*(\\d+(?:\\.\\d+)?)")
        percentRegex.find(cleaned)?.let { match ->
            val pct = match.groupValues[1].toDoubleOrNull() ?: return null
            val base = match.groupValues[2].toDoubleOrNull() ?: return null
            return formatMathNumber((pct / 100.0) * base)
        }

        val exprCandidate = cleaned.replace(" ", "")
        if (!exprCandidate.any { it in setOf('+', '-', '*', '/') }) return null
        if (!exprCandidate.all { it.isDigit() || it in setOf('+', '-', '*', '/', '.', '(', ')') }) return null

        val value = runCatching { MathParser(exprCandidate).parse() }.getOrNull() ?: return null
        if (value.isNaN() || value.isInfinite()) return null
        return formatMathNumber(value)
    }

    private fun formatMathNumber(value: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("#.####", symbols)
        return df.format(value)
    }

    private fun normalizedSimilarity(a: String, b: String): Float {
        if (a.isEmpty() || b.isEmpty()) return 0f
        if (a == b) return 1f
        val maxLen = max(a.length, b.length)
        val dist = levenshteinDistance(a, b)
        return 1f - (dist.toFloat() / maxLen.toFloat())
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
                prev = temp
            }
        }
        return dp[b.length]
    }

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[¿?¡!,;:]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private class MathParser(private val input: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < input.length) input[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < input.length) throw IllegalArgumentException("Unexpected char")
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+'.code) -> x + parseTerm()
                    eat('-'.code) -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*'.code) -> x * parseFactor()
                    eat('/'.code) -> x / parseFactor()
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            val startPos = pos
            val x: Double
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException("Missing closing paren")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = input.substring(startPos, pos).toDouble()
            } else {
                throw IllegalArgumentException("Unexpected char")
            }
            return x
        }
    }
}
