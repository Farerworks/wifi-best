package io.github.farerworks.wifibest.scan

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.LocationManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import io.github.farerworks.wifibest.scoring.AccessPoint
import io.github.farerworks.wifibest.scoring.ChannelMath
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** A batch of access points and when the newest of them was seen (elapsedRealtime, ms). */
data class ScanSnapshot(val accessPoints: List<AccessPoint>, val newestSeenElapsedMs: Long?)

/**
 * Thin wrapper over WifiManager. Callers must hold the scan permissions (see PermissionState)
 * before using it; without them the system returns empty results instead of failing.
 */
class WifiScanner(context: Context) {
    private val appContext = context.applicationContext
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    val isWifiEnabled: Boolean get() = wifiManager.isWifiEnabled

    /** Null below Android 11, where the app cannot ask. */
    val isSystemThrottleEnabled: Boolean?
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) wifiManager.isScanThrottleEnabled else null

    /** Asks for a fresh scan. False means the system refused, usually because of throttling. */
    @Suppress("DEPRECATION") // startScan is deprecated but is still the only way to request a scan.
    fun startScan(): Boolean = wifiManager.startScan()

    /** Emits every time the system finishes a scan, ours or anyone else's. */
    fun scanCompletions(): Flow<Boolean> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, true))
            }
        }
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        awaitClose { appContext.unregisterReceiver(receiver) }
    }

    /** The latest results the system holds, even if we did not start the scan. */
    @SuppressLint("MissingPermission")
    fun snapshot(): ScanSnapshot {
        val results = wifiManager.scanResults.orEmpty()
        val connected = connectedBssid()
        val aps = results.mapNotNull { it.toAccessPoint(connected) }
        val newest = results.maxOfOrNull { it.timestamp }?.let { it / 1000 }
        return ScanSnapshot(aps, newest)
    }

    @Suppress("DEPRECATION") // connectionInfo is the simplest way that works from API 26 to 37.
    fun connectedBssid(): String? {
        val bssid = wifiManager.connectionInfo?.bssid ?: return null
        return bssid.takeUnless { it == REDACTED_BSSID }?.lowercase()
    }

    private fun ScanResult.toAccessPoint(connectedBssid: String?): AccessPoint? {
        val band = ChannelMath.bandOf(frequency) ?: return null
        val channel = ChannelMath.channelOf(frequency) ?: return null
        return AccessPoint(
            ssid = ssidText(),
            bssid = BSSID.lowercase(),
            rssiDbm = level,
            frequencyMhz = frequency,
            channel = channel,
            band = band,
            security = SecurityParser.parse(capabilities),
            isConnected = connectedBssid != null && BSSID.equals(connectedBssid, ignoreCase = true),
        )
    }

    @Suppress("DEPRECATION")
    private fun ScanResult.ssidText(): String? {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            wifiSsid?.toString()?.removeSurrounding("\"")
        } else {
            SSID
        }
        return raw?.takeUnless { it.isBlank() || it == UNKNOWN_SSID }
    }

    companion object {
        private const val REDACTED_BSSID = "02:00:00:00:00:00"
        private const val UNKNOWN_SSID = "<unknown ssid>"

        /** Wi-Fi scan results stay empty while location services are off. */
        fun isLocationEnabled(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                lm.isLocationEnabled
            } else {
                @Suppress("DEPRECATION")
                Settings.Secure.getInt(
                    context.contentResolver,
                    Settings.Secure.LOCATION_MODE,
                    Settings.Secure.LOCATION_MODE_OFF,
                ) != Settings.Secure.LOCATION_MODE_OFF
            }
        }
    }
}
