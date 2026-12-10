package com.example.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.launcher.domain.model.SystemStatus

/**
 * Barra de estado superior estilo iPadOS 18 con hora, fecha, Wi-Fi y batería real.
 * Tocar la esquina superior derecha (Wi-Fi y batería) despliega el Centro de Control.
 */
@Composable
fun IosStatusBar(
    status: SystemStatus,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.35f),
        offset = Offset(0f, 1.5f),
        blurRadius = 4f,
    )
    val contentColor = Color.White
    val controlCenterCd = stringResource(R.string.cd_control_center_trigger)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 20.dp, vertical = 2.dp)
            .testTag("ios_status_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Izquierda: Hora y fecha en tiempo real
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 4.dp),
        ) {
            Text(
                text = status.timeText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    shadow = textShadow,
                ),
                modifier = Modifier.testTag("status_time_text"),
            )
            if (status.dateText.isNotEmpty()) {
                Text(
                    text = status.dateText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = contentColor.copy(alpha = 0.92f),
                        shadow = textShadow,
                    ),
                    modifier = Modifier.testTag("status_date_text"),
                )
            }
        }

        // Derecha: Wi-Fi + Batería real — al tocar despliega el Centro de Control
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .clickable(
                    role = Role.Button,
                    onClick = onOpenControlCenter,
                )
                .semantics { contentDescription = controlCenterCd }
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .testTag("status_control_center_trigger"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = if (status.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = stringResource(R.string.cd_wifi_status),
                    tint = if (status.isWifiConnected) contentColor else contentColor.copy(alpha = 0.65f),
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    text = stringResource(
                        if (status.isWifiConnected) R.string.status_wifi_connected
                        else R.string.status_wifi_disconnected
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = contentColor.copy(alpha = if (status.isWifiConnected) 0.95f else 0.72f),
                        shadow = textShadow,
                    ),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.testTag("status_battery_cluster"),
            ) {
                Text(
                    text = "${status.batteryPercent}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor,
                        shadow = textShadow,
                    ),
                    modifier = Modifier.testTag("status_battery_percent"),
                )
                IosBatteryGlyph(
                    percent = status.batteryPercent,
                    isCharging = status.isCharging,
                )
                if (status.isCharging) {
                    Spacer(modifier = Modifier.width(1.dp))
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = stringResource(R.string.cd_battery_status),
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun IosBatteryGlyph(
    percent: Int,
    isCharging: Boolean,
) {
    val fillColor = when {
        isCharging -> Color(0xFF30D158)
        percent <= 20 -> Color(0xFFFF453A)
        else -> Color.White
    }

    Canvas(
        modifier = Modifier
            .width(26.dp)
            .height(13.dp),
    ) {
        val bodyWidth = size.width - 3.dp.toPx()
        val bodyHeight = size.height
        val strokeWidth = 1.4.dp.toPx()

        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset.Zero,
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = strokeWidth),
        )

        drawRoundRect(
            color = Color.White.copy(alpha = 0.75f),
            topLeft = Offset(bodyWidth + 1.2.dp.toPx(), bodyHeight * 0.28f),
            size = Size(1.8.dp.toPx(), bodyHeight * 0.44f),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
        )

        val inset = 2.2.dp.toPx()
        val maxFillWidth = (bodyWidth - inset * 2).coerceAtLeast(0f)
        val fraction = (percent.coerceIn(0, 100)) / 100f
        if (fraction > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(inset, inset),
                size = Size((maxFillWidth * fraction).coerceAtLeast(2.dp.toPx()), bodyHeight - inset * 2),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}
