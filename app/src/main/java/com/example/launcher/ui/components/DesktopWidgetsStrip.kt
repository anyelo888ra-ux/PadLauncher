package com.example.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.launcher.domain.model.SystemResourcesInfo
import com.example.launcher.domain.model.SystemStatus
import com.example.launcher.domain.model.WeatherState
import com.example.launcher.ui.weather.weatherConditionGradient
import com.example.launcher.ui.weather.weatherConditionIcon
import com.example.launcher.ui.weather.weatherConditionTint
import java.util.Locale

/**
 * Zona de Widgets interactivos estilo iPadOS 18 con vidrio translúcido (glassmorphism):
 * - Widget de Clima (al tocarlo abre la App de Clima)
 * - Widget de Reloj y Calendario estilo Apple
 * - Widget de Estado del Sistema (Batería, RAM y espacio libre real)
 */
@Composable
fun DesktopWidgetsPanel(
    weatherState: WeatherState,
    systemStatus: SystemStatus,
    systemResources: SystemResourcesInfo,
    isDarkMode: Boolean,
    isVerticalRail: Boolean,
    onOpenWeatherApp: () -> Unit,
    onOpenPadSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isVerticalRail) {
        Column(
            modifier = modifier
                .width(276.dp)
                .testTag("desktop_widgets_panel"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WeatherDesktopWidget(
                weatherState = weatherState,
                onClick = onOpenWeatherApp,
                modifier = Modifier.fillMaxWidth(),
            )
            ClockCalendarDesktopWidget(
                systemStatus = systemStatus,
                isDarkMode = isDarkMode,
                modifier = Modifier.fillMaxWidth(),
            )
            SystemStatusDesktopWidget(
                systemStatus = systemStatus,
                resources = systemResources,
                isDarkMode = isDarkMode,
                onClick = onOpenPadSettings,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .testTag("desktop_widgets_panel"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WeatherDesktopWidget(
                weatherState = weatherState,
                onClick = onOpenWeatherApp,
                modifier = Modifier.width(210.dp),
            )
            ClockCalendarDesktopWidget(
                systemStatus = systemStatus,
                isDarkMode = isDarkMode,
                modifier = Modifier.width(205.dp),
            )
            SystemStatusDesktopWidget(
                systemStatus = systemStatus,
                resources = systemResources,
                isDarkMode = isDarkMode,
                onClick = onOpenPadSettings,
                modifier = Modifier.width(225.dp),
            )
        }
    }
}

@Composable
private fun WeatherDesktopWidget(
    weatherState: WeatherState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val skyColors = weatherConditionGradient(weatherState.condition)

    Column(
        modifier = modifier
            .shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.28f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = skyColors.map { it.copy(alpha = 0.84f) }
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.34f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("widget_weather_card"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = weatherState.cityName.substringBefore(","),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = weatherConditionIcon(weatherState.condition),
                contentDescription = weatherState.conditionLabel,
                tint = weatherConditionTint(weatherState.condition),
                modifier = Modifier.size(24.dp),
            )
        }

        Text(
            text = weatherState.temperatureC?.let { "$it°" } ?: "--°",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
            ),
            color = Color.White,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (weatherState.isLoading && weatherState.temperatureC == null) {
                    stringResource(R.string.weather_loading)
                } else {
                    weatherState.conditionLabel
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.90f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (weatherState.apparentTempC != null) {
                Text(
                    text = "${stringResource(R.string.weather_feels_like)} ${weatherState.apparentTempC}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
        }
    }
}

@Composable
private fun ClockCalendarDesktopWidget(
    systemStatus: SystemStatus,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val glassBg = if (isDarkMode) Color(0x991C1F2E) else Color(0x66FFFFFF)
    val textColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val subTextColor = if (isDarkMode) Color.White.copy(alpha = 0.78f) else Color(0xFF334155)

    Row(
        modifier = modifier
            .shadow(10.dp, shape, ambientColor = Color.Black.copy(alpha = 0.22f))
            .clip(shape)
            .background(glassBg)
            .border(1.dp, Color.White.copy(alpha = 0.42f), shape)
            .padding(16.dp)
            .testTag("widget_clock_calendar_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = Color(0xFFFF3B30),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = systemStatus.dateText.ifBlank { stringResource(R.string.widget_clock_title) },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFFF3B30),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = systemStatus.timeText,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = textColor,
            )
            Text(
                text = stringResource(R.string.widget_clock_title),
                style = MaterialTheme.typography.labelSmall,
                color = subTextColor,
            )
        }
    }
}

@Composable
private fun SystemStatusDesktopWidget(
    systemStatus: SystemStatus,
    resources: SystemResourcesInfo,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    val glassBg = if (isDarkMode) Color(0xA6141926) else Color(0x991E293B)

    val totalRamGb = resources.totalRamMb / 1024f
    val usedRamGb = resources.usedRamMb / 1024f
    val ramLabel = String.format(Locale.US, "%.1f / %.1f GB", usedRamGb, totalRamGb)
    val freeStorageLabel = String.format(Locale.US, "%.1f GB", resources.freeStorageGb)

    Column(
        modifier = modifier
            .shadow(10.dp, shape, ambientColor = Color.Black.copy(alpha = 0.25f))
            .clip(shape)
            .background(glassBg)
            .border(1.dp, Color.White.copy(alpha = 0.30f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("widget_system_status_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.widget_system_title),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
        )

        // Batería
        SystemMetricRow(
            icon = if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            label = stringResource(R.string.widget_battery_label),
            valueText = "${systemStatus.batteryPercent}%",
            fraction = (systemStatus.batteryPercent / 100f).coerceIn(0f, 1f),
            tint = if (systemStatus.isCharging || systemStatus.batteryPercent > 25) Color(0xFF30D158) else Color(0xFFFF453A),
        )

        // RAM
        SystemMetricRow(
            icon = Icons.Rounded.Memory,
            label = stringResource(R.string.widget_ram_label),
            valueText = "${resources.ramUsagePercent}% ($ramLabel)",
            fraction = (resources.ramUsagePercent / 100f).coerceIn(0f, 1f),
            tint = Color(0xFF38BDF8),
        )

        // Almacenamiento libre
        val usedStorageFraction = if (resources.totalStorageGb > 0f) {
            ((resources.totalStorageGb - resources.freeStorageGb) / resources.totalStorageGb).coerceIn(0f, 1f)
        } else {
            0.35f
        }
        SystemMetricRow(
            icon = Icons.Rounded.Storage,
            label = stringResource(R.string.widget_storage_label),
            valueText = freeStorageLabel,
            fraction = usedStorageFraction,
            tint = Color(0xFFA78BFA),
        )
    }
}

@Composable
private fun SystemMetricRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valueText: String,
    fraction: Float,
    tint: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(12.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = tint,
            trackColor = Color.White.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
        )
    }
}
