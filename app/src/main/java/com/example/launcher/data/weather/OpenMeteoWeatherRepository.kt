package com.example.launcher.data.weather

import com.example.launcher.domain.model.CitySearchResult
import com.example.launcher.domain.model.HourlyWeatherSlot
import com.example.launcher.domain.model.WeatherCondition
import com.example.launcher.domain.model.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

/**
 * Cliente gratuito y sin API Key para la API abierta de Open-Meteo.
 */
object OpenMeteoWeatherRepository {

    suspend fun fetchForecast(
        cityName: String,
        latitude: Double,
        longitude: Double,
    ): WeatherState = withContext(Dispatchers.IO) {
        val urlStr = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code,is_day" +
            "&timezone=auto&forecast_days=2"

        val jsonText = httpGet(urlStr)
            ?: return@withContext WeatherState(
                cityName = cityName,
                latitude = latitude,
                longitude = longitude,
                isLoading = false,
                errorMessage = "Sin conexión para actualizar el clima",
            )

        parseForecastJson(
            jsonText = jsonText,
            cityName = cityName,
            latitude = latitude,
            longitude = longitude,
        )
    }

    suspend fun searchCities(query: String): List<CitySearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val urlStr = "https://geocoding-api.open-meteo.com/v1/search" +
            "?name=$encoded&count=6&language=es&format=json"

        val jsonText = httpGet(urlStr) ?: return@withContext emptyList()
        parseGeocodingJson(jsonText)
    }

    fun parseForecastJson(
        jsonText: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
    ): WeatherState {
        return runCatching {
            val root = JSONObject(jsonText)
            val current = root.getJSONObject("current")
            val tempC = current.optDouble("temperature_2m", 20.0).roundToInt()
            val apparentC = current.optDouble("apparent_temperature", tempC.toDouble()).roundToInt()
            val humidity = current.optInt("relative_humidity_2m", 50)
            val wind = current.optDouble("wind_speed_10m", 0.0).roundToInt()
            val isDay = current.optInt("is_day", 1) == 1
            val wmoCode = current.optInt("weather_code", 0)
            val currentTimeStr = current.optString("time", "")

            val (condition, conditionLabel) = mapWmoCode(wmoCode, isDay)

            val hourlyObj = root.optJSONObject("hourly")
            val hourlySlots = if (hourlyObj != null) {
                val times = hourlyObj.optJSONArray("time")
                val temps = hourlyObj.optJSONArray("temperature_2m")
                val codes = hourlyObj.optJSONArray("weather_code")
                val isDays = hourlyObj.optJSONArray("is_day")

                if (times != null && temps != null && codes != null) {
                    val currentPrefix = currentTimeStr.take(13)
                    var startIndex = 0
                    if (currentPrefix.isNotEmpty()) {
                        for (i in 0 until times.length()) {
                            if (times.optString(i).startsWith(currentPrefix)) {
                                startIndex = i
                                break
                            }
                        }
                    }

                    buildList {
                        val endIndex = (startIndex + 12).coerceAtMost(times.length())
                        for (i in startIndex until endIndex) {
                            val rawTime = times.optString(i)
                            val hourText = rawTime.substringAfter("T", rawTime).take(5)
                            val slotTemp = temps.optDouble(i, tempC.toDouble()).roundToInt()
                            val slotCode = codes.optInt(i, wmoCode)
                            val slotIsDay = (isDays?.optInt(i, if (isDay) 1 else 0) ?: 1) == 1
                            val (slotCond, _) = mapWmoCode(slotCode, slotIsDay)
                            add(
                                HourlyWeatherSlot(
                                    hourLabel = if (i == startIndex) "Ahora" else hourText,
                                    temperatureC = slotTemp,
                                    condition = slotCond,
                                )
                            )
                        }
                    }
                } else {
                    emptyList()
                }
            } else {
                emptyList()
            }

            WeatherState(
                cityName = cityName,
                latitude = latitude,
                longitude = longitude,
                temperatureC = tempC,
                apparentTempC = apparentC,
                humidityPercent = humidity,
                windSpeedKmh = wind,
                condition = condition,
                conditionLabel = conditionLabel,
                isDay = isDay,
                hourlyForecast = hourlySlots,
                isLoading = false,
                errorMessage = null,
            )
        }.getOrElse {
            WeatherState(
                cityName = cityName,
                latitude = latitude,
                longitude = longitude,
                isLoading = false,
                errorMessage = "No se pudo interpretar el pronóstico",
            )
        }
    }

    fun parseGeocodingJson(jsonText: String): List<CitySearchResult> {
        return runCatching {
            val root = JSONObject(jsonText)
            val results = root.optJSONArray("results") ?: return emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val obj = results.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    if (name.isEmpty()) continue
                    add(
                        CitySearchResult(
                            name = name,
                            admin1 = obj.optString("admin1").trim(),
                            country = obj.optString("country").trim(),
                            latitude = obj.optDouble("latitude"),
                            longitude = obj.optDouble("longitude"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun mapWmoCode(wmoCode: Int, isDay: Boolean): Pair<WeatherCondition, String> {
        return when (wmoCode) {
            0 -> if (isDay) WeatherCondition.SUNNY to "Despejado" else WeatherCondition.NIGHT to "Noche despejada"
            1, 2 -> if (isDay) WeatherCondition.PARTLY_CLOUDY to "Parcialmente nublado" else WeatherCondition.NIGHT to "Noche con nubes"
            3, 45, 48 -> WeatherCondition.CLOUDY to "Nublado"
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN to "Lluvia"
            71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW to "Nieve"
            95, 96, 99 -> WeatherCondition.STORM to "Tormenta"
            else -> if (isDay) WeatherCondition.PARTLY_CLOUDY to "Variable" else WeatherCondition.NIGHT to "Noche"
        }
    }

    private fun httpGet(urlStr: String): String? {
        val connection = runCatching {
            (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "PadLauncher/1.3.0")
            }
        }.getOrNull() ?: return null

        return try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }
}
