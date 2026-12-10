package com.example.launcher.data.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Build
import com.example.launcher.domain.model.SystemStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Monitor del sistema en tiempo real para la barra de estado estilo iPadOS 18:
 * - Hora y fecha actuales
 * - Porcentaje real de batería y estado de carga
 * - Conectividad Wi-Fi activa mediante ConnectivityManager
 */
class SystemStatusMonitor(context: Context) {

    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun observeStatus(): Flow<SystemStatus> = callbackFlow {
        var currentBattery = readInitialBattery()
        var currentWifi = isWifiCurrentlyConnected()

        fun emitCurrent() {
            val (time, date) = formatCurrentDateTime()
            trySend(
                SystemStatus(
                    timeText = time,
                    dateText = date,
                    batteryPercent = currentBattery.first,
                    isCharging = currentBattery.second,
                    isWifiConnected = currentWifi,
                )
            )
        }

        // Emisión inicial inmediata
        emitCurrent()

        // Ticker ligero para mantener la hora sincronizada al segundo exacto del minuto
        val tickerJob = launch {
            while (true) {
                emitCurrent()
                val millisUntilNextSecond = 1000L - (System.currentTimeMillis() % 1000L)
                delay(millisUntilNextSecond.coerceAtLeast(250L))
            }
        }

        // Receptor de batería y cambios de hora/zona horaria
        val systemReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_BATTERY_CHANGED -> {
                        currentBattery = parseBatteryIntent(intent)
                        emitCurrent()
                    }
                    Intent.ACTION_TIME_TICK,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> {
                        emitCurrent()
                    }
                }
            }
        }

        val systemFilter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(systemReceiver, systemFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            appContext.registerReceiver(systemReceiver, systemFilter)
        }

        // Callback de conectividad Wi-Fi en tiempo real
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                currentWifi = isWifiCurrentlyConnected()
                emitCurrent()
            }

            override fun onLost(network: Network) {
                currentWifi = isWifiCurrentlyConnected()
                emitCurrent()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                currentWifi = isWifiCurrentlyConnected()
                emitCurrent()
            }
        }

        val wifiRequest = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()

        runCatching {
            connectivityManager.registerNetworkCallback(wifiRequest, networkCallback)
        }

        awaitClose {
            tickerJob.cancel()
            runCatching { appContext.unregisterReceiver(systemReceiver) }
            runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
        }
    }

    private fun readInitialBattery(): Pair<Int, Boolean> {
        val stickyIntent = appContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )
        return if (stickyIntent != null) {
            parseBatteryIntent(stickyIntent)
        } else {
            val batteryManager =
                appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                .coerceIn(0, 100)
            level to batteryManager.isCharging
        }
    }

    private fun parseBatteryIntent(intent: Intent): Pair<Int, Boolean> {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else {
            100
        }
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return percent to charging
    }

    private fun isWifiCurrentlyConnected(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun formatCurrentDateTime(): Pair<String, String> {
        val now = Date()
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val spanishLocale = Locale.forLanguageTag("es-ES")
        val dateFormat = SimpleDateFormat("EEE, d MMM", spanishLocale)
        val rawDate = dateFormat.format(now)
            .replace(".", "")
            .replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(spanishLocale) else ch.toString()
            }
        return timeFormat.format(now) to rawDate
    }
}
