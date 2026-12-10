package com.example.launcher.ui.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.launcher.domain.model.CitySearchResult
import com.example.launcher.domain.model.HourlyWeatherSlot
import com.example.launcher.domain.model.WeatherCondition
import com.example.launcher.domain.model.WeatherState

/**
 * Aplicación integrada de "Clima" estilo iOS 18 conectada a Open-Meteo (sin API Key).
 * Cambia su degradado dinámicamente según el estado del tiempo (soleado, nublado, lluvia o noche).
 */
@Composable
fun WeatherAppScreen(
    weatherState: WeatherState,
    citySearchResults: List<CitySearchResult>,
    isSearchingCity: Boolean,
    onSearchCityQuery: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onRefreshWeather: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchText by remember { mutableStateOf("") }
    val gradientColors = weatherConditionGradient(weatherState.condition)
    val windowShape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("weather_app_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxSize()
                .shadow(24.dp, windowShape)
                .clip(windowShape)
                .background(Brush.verticalGradient(gradientColors))
                .border(1.dp, Color.White.copy(alpha = 0.28f), windowShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(24.dp),
        ) {
            // Barra superior: título, buscador de ciudades y botones de recarga / cerrar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.weather_app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }

                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        onSearchCityQuery(it)
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.weather_search_hint),
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.White,
                        )
                    },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchText = ""
                                    onSearchCityQuery("")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.siri_close),
                                    tint = Color.White,
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { onSearchCityQuery(searchText) }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.White.copy(alpha = 0.16f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                        focusedBorderColor = Color.White.copy(alpha = 0.55f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        cursorColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("weather_city_search_input"),
                )

                IconButton(
                    onClick = onRefreshWeather,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .testTag("weather_refresh_button"),
                ) {
                    if (weatherState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.weather_retry),
                            tint = Color.White,
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .testTag("weather_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.siri_close),
                        tint = Color.White,
                    )
                }
            }

            // Resultados de búsqueda de ciudades Open-Meteo Geocoding
            if (searchText.trim().length >= 2 && (isSearchingCity || citySearchResults.isNotEmpty())) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.34f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isSearchingCity && citySearchResults.isEmpty()) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.weather_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                            )
                        }
                    } else {
                        citySearchResults.forEach { city ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectCity(city)
                                        searchText = ""
                                        onSearchCityQuery("")
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("weather_city_result_${city.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = city.displayTitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Hero principal estilo iOS Weather
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Text(
                        text = weatherState.cityName,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(
                            imageVector = weatherConditionIcon(weatherState.condition),
                            contentDescription = weatherState.conditionLabel,
                            tint = weatherConditionTint(weatherState.condition),
                            modifier = Modifier.size(64.dp),
                        )
                        Text(
                            text = weatherState.temperatureC?.let { "$it°" } ?: "--°",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Light,
                            ),
                            color = Color.White,
                        )
                    }

                    Text(
                        text = weatherState.conditionLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White.copy(alpha = 0.92f),
                    )

                    if (weatherState.errorMessage != null && weatherState.temperatureC == null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRefreshWeather,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(stringResource(R.string.weather_retry))
                        }
                    }
                }

                // Tarjetas de métricas reales: Sensación, Humedad, Viento
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    WeatherMetricCard(
                        icon = Icons.Rounded.Thermostat,
                        label = stringResource(R.string.weather_feels_like),
                        value = weatherState.apparentTempC?.let { "$it°C" } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                    WeatherMetricCard(
                        icon = Icons.Rounded.WaterDrop,
                        label = stringResource(R.string.weather_humidity),
                        value = weatherState.humidityPercent?.let { "$it%" } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                    WeatherMetricCard(
                        icon = Icons.Rounded.Air,
                        label = stringResource(R.string.weather_wind),
                        value = weatherState.windSpeedKmh?.let { "$it km/h" } ?: "--",
                        modifier = Modifier.weight(1f),
                    )
                }

                // Pronóstico por horas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                ) {
                    Text(
                        text = stringResource(R.string.weather_hourly_forecast),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (weatherState.hourlyForecast.isEmpty()) {
                        Text(
                            text = if (weatherState.isLoading) {
                                stringResource(R.string.weather_loading)
                            } else {
                                weatherState.errorMessage ?: stringResource(R.string.weather_loading)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 6.dp),
                        ) {
                            items(weatherState.hourlyForecast) { slot ->
                                HourlyForecastTile(slot = slot)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}

@Composable
private fun HourlyForecastTile(slot: HourlyWeatherSlot) {
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = slot.hourLabel,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
        )
        Icon(
            imageVector = weatherConditionIcon(slot.condition),
            contentDescription = null,
            tint = weatherConditionTint(slot.condition),
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = "${slot.temperatureC}°",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
        )
    }
}

fun weatherConditionGradient(condition: WeatherCondition): List<Color> {
    return when (condition) {
        WeatherCondition.SUNNY -> listOf(Color(0xFF0EA5E9), Color(0xFF2563EB), Color(0xFF1E3A8A))
        WeatherCondition.PARTLY_CLOUDY -> listOf(Color(0xFF38BDF8), Color(0xFF3B82F6), Color(0xFF334155))
        WeatherCondition.CLOUDY -> listOf(Color(0xFF475569), Color(0xFF334155), Color(0xFF1E293B))
        WeatherCondition.RAIN -> listOf(Color(0xFF1E3A5F), Color(0xFF0F172A), Color(0xFF0B1120))
        WeatherCondition.STORM -> listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF090D16))
        WeatherCondition.SNOW -> listOf(Color(0xFF64748B), Color(0xFF475569), Color(0xFF1E293B))
        WeatherCondition.NIGHT -> listOf(Color(0xFF090D1A), Color(0xFF172554), Color(0xFF1E1B4B))
    }
}

fun weatherConditionIcon(condition: WeatherCondition): ImageVector {
    return when (condition) {
        WeatherCondition.SUNNY -> Icons.Rounded.WbSunny
        WeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
        WeatherCondition.CLOUDY -> Icons.Rounded.Cloud
        WeatherCondition.RAIN -> Icons.Rounded.Grain
        WeatherCondition.STORM -> Icons.Rounded.Thunderstorm
        WeatherCondition.SNOW -> Icons.Rounded.AcUnit
        WeatherCondition.NIGHT -> Icons.Rounded.NightsStay
    }
}

fun weatherConditionTint(condition: WeatherCondition): Color {
    return when (condition) {
        WeatherCondition.SUNNY -> Color(0xFFFDE047)
        WeatherCondition.PARTLY_CLOUDY -> Color(0xFFFEF08A)
        WeatherCondition.CLOUDY -> Color(0xFFE2E8F0)
        WeatherCondition.RAIN -> Color(0xFF7DD3FC)
        WeatherCondition.STORM -> Color(0xFFC4B5FD)
        WeatherCondition.SNOW -> Color(0xFFE0F2FE)
        WeatherCondition.NIGHT -> Color(0xFFBAE6FD)
    }
}
