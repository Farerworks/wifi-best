package io.github.farerworks.wifibest.measure

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.SystemClock
import io.github.farerworks.wifibest.scoring.InternetStatus
import io.github.farerworks.wifibest.scoring.ProbeSample
import io.github.farerworks.wifibest.scoring.StabilityCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.InetAddress
import java.net.InetSocketAddress

/** What the monitor has seen of the current Wi-Fi connection. */
data class MonitorState(
    /** Network key as the scorer uses it: the SSID, or the BSSID for a hidden network. */
    val key: String? = null,
    val samples: List<ProbeSample> = emptyList(),
    /** elapsedRealtime of each time the connection dropped. */
    val dropTimesMs: List<Long> = emptyList(),
    /** False when no router answers the check, so only signal and drops are measured. */
    val responseCheckAvailable: Boolean = true,
    /**
     * Android's own verdict on whether this Wi-Fi reaches the internet. Null while Android is
     * still checking, which takes a few seconds after connecting.
     */
    val internet: InternetStatus? = null,
)

/**
 * Watches the connected Wi-Fi while the app is in the foreground, to measure how steady it is.
 *
 * Every [INTERVAL_MS]:
 * - reads the signal of the connected network (this needs no scan, so the scan limit does not apply)
 * - opens a TCP connection to the router (default gateway), bound to the Wi-Fi network, and times
 *   it. A refused connection still proves the router answered. No timely answer counts as lost.
 *   Nothing leaves the local network.
 *
 * A drop is the Wi-Fi network being lost and coming back with the same name. Moving to a
 * different network starts a fresh record. Some routers silently ignore connections; if the first
 * checks never get an answer while the connection works, response checks are turned off and only
 * signal and drops are counted, so such routers are not marked unstable.
 *
 * Internet reachability comes from Android itself, which tests every new network: a network it
 * validated works, one it flags as a captive portal needs a sign-in page, and one it has not
 * validated [VALIDATION_GRACE_MS] after connecting is treated as having no internet.
 */
class ConnectionMonitor(context: Context) {
    private val wifi = context.applicationContext.getSystemService(WifiManager::class.java)
    private val connectivity = context.applicationContext.getSystemService(ConnectivityManager::class.java)

    private val _state = MutableStateFlow(MonitorState())
    val state: StateFlow<MonitorState> = _state.asStateFlow()

    /** Guards [_state] between the probe loop and the network callback thread. */
    private val lock = Any()
    @Volatile private var wifiNetwork: Network? = null
    private var job: Job? = null
    private var callbackRegistered = false
    private var silentChecks = 0
    private var answeredOnce = false
    @Volatile private var wifiCaps: NetworkCapabilities? = null
    @Volatile private var availableSinceMs = 0L

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            wifiNetwork = network
            wifiCaps = null
            availableSinceMs = SystemClock.elapsedRealtime()
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            if (network == wifiNetwork) wifiCaps = caps
        }

        override fun onLost(network: Network) = synchronized(lock) {
            if (network == wifiNetwork) {
                wifiNetwork = null
                wifiCaps = null
                val s = _state.value
                if (s.key != null) _state.value = s.copy(dropTimesMs = s.dropTimesMs + SystemClock.elapsedRealtime())
            }
        }
    }

    fun start(scope: CoroutineScope) {
        if (job != null) return
        if (!callbackRegistered) {
            val request = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build()
            runCatching { connectivity.registerNetworkCallback(request, callback) }
                .onSuccess { callbackRegistered = true }
        }
        job = scope.launch(Dispatchers.IO) {
            while (isActive) {
                val started = SystemClock.elapsedRealtime()
                runCatching { tick() }
                delay((INTERVAL_MS - (SystemClock.elapsedRealtime() - started)).coerceAtLeast(200))
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        if (callbackRegistered) {
            runCatching { connectivity.unregisterNetworkCallback(callback) }
            callbackRegistered = false
        }
    }

    /**
     * One round. The router check runs outside the lock (it can take a second); the state update
     * after it re-reads the state so a drop recorded meanwhile is kept.
     */
    private fun tick() {
        val network = wifiNetwork
        val probeOn = _state.value.responseCheckAvailable
        val rtt = if (network != null && probeOn) probeRouter(network) else null
        synchronized(lock) { record(rtt, probeOn) }
    }

    @Suppress("DEPRECATION") // connectionInfo is the only way to read RSSI without a scan from API 26.
    private fun record(rtt: Int?, probeOn: Boolean) {
        val now = SystemClock.elapsedRealtime()
        val info = wifi.connectionInfo
        val connected = info != null && info.networkId != -1 && info.rssi > -127 && wifiNetwork != null
        val key = if (connected) keyOf(info.ssid, info.bssid) else null
        var s = _state.value

        when {
            // Moved to another network: start over.
            key != null && key != s.key -> {
                s = MonitorState(key = key)
                silentChecks = 0
                answeredOnce = false
            }
            // Disconnected: keep recording the outage as lost checks for a while, then give up.
            key == null && s.key != null -> {
                val lastConnected = s.samples.lastOrNull { it.rssiDbm != null }?.timeMs ?: now
                if (now - lastConnected > OUTAGE_GIVE_UP_MS) {
                    _state.value = MonitorState()
                    return
                }
                _state.value = s.withSample(ProbeSample(now, null, null, probed = true), now)
                return
            }
            key == null -> return
        }

        if (wifiNetwork == null) return
        if (probeOn) {
            if (rtt != null) answeredOnce = true else silentChecks++
            if (!answeredOnce && silentChecks >= SILENT_LIMIT) {
                // The router ignores us. Count signal only, and forget the checks that never could succeed.
                s = s.copy(responseCheckAvailable = false, samples = s.samples.map { it.copy(rttMs = null, probed = false) })
            }
        }
        _state.value = s.withSample(ProbeSample(now, rtt, info.rssi, probed = probeOn && s.responseCheckAvailable), now)
            .copy(internet = internetStatus(now))
    }

    private fun internetStatus(now: Long): InternetStatus? {
        val caps = wifiCaps
        return when {
            caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) == true -> InternetStatus.SIGN_IN_REQUIRED
            caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true -> InternetStatus.OK
            now - availableSinceMs >= VALIDATION_GRACE_MS -> InternetStatus.NO_INTERNET
            else -> null
        }
    }

    private fun MonitorState.withSample(sample: ProbeSample, now: Long) = copy(
        samples = (samples + sample).filter { now - it.timeMs <= StabilityCalculator.WINDOW_MS },
        dropTimesMs = dropTimesMs.filter { now - it <= StabilityCalculator.WINDOW_MS },
    )

    /** Milliseconds for the router to answer a TCP connection, or null if it did not in time. */
    private fun probeRouter(network: Network): Int? {
        val gateway = gatewayOf(connectivity.getLinkProperties(network)) ?: return null
        for (port in PORTS) {
            val start = SystemClock.elapsedRealtimeNanos()
            val socket = runCatching { network.socketFactory.createSocket() }.getOrNull() ?: return null
            try {
                socket.connect(InetSocketAddress(gateway, port), TIMEOUT_MS)
                return elapsedMs(start)
            } catch (e: ConnectException) {
                // Refused means the router is there and answered.
                if (e.message?.contains("ECONNREFUSED") == true || e.message?.contains("refused", true) == true) {
                    return elapsedMs(start)
                }
            } catch (_: IOException) {
                // Timed out or unreachable: try the next port, then give up.
            } finally {
                runCatching { socket.close() }
            }
        }
        return null
    }

    private fun elapsedMs(startNanos: Long) =
        ((SystemClock.elapsedRealtimeNanos() - startNanos) / 1_000_000).toInt().coerceAtLeast(1)

    private fun gatewayOf(lp: LinkProperties?): InetAddress? =
        lp?.routes?.firstOrNull { it.isDefaultRoute && it.gateway != null && !it.gateway!!.isAnyLocalAddress }?.gateway

    companion object {
        const val INTERVAL_MS = 2_000L
        private const val TIMEOUT_MS = 1_000
        private val PORTS = intArrayOf(53, 80)
        private const val SILENT_LIMIT = 5
        private const val OUTAGE_GIVE_UP_MS = 60_000L
        const val VALIDATION_GRACE_MS = 10_000L

        /** Same key the scorer uses: SSID, or BSSID for a hidden network. */
        fun keyOf(rawSsid: String?, bssid: String?): String? {
            val ssid = rawSsid?.removeSurrounding("\"")?.takeUnless { it.isBlank() || it == "<unknown ssid>" }
            return ssid ?: bssid?.lowercase()?.takeUnless { it == "02:00:00:00:00:00" }
        }
    }
}
