package io.github.farerworks.wifibest.measure

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** Which way to go, after testing Wi-Fi and mobile data side by side. */
enum class DataVerdict {
    WIFI_BETTER,
    DATA_BETTER,
    SIMILAR,

    /** Mobile data could not be used (off, no signal, or no SIM). */
    NO_DATA,

    /** Neither network got through. */
    BOTH_FAILED,
}

data class DataComparison(val wifi: SpeedResult, val data: SpeedResult?, val verdict: DataVerdict)

/**
 * Decides between Wi-Fi and mobile data by download speed. One is better when it is at least
 * [MARGIN] times faster; a network whose download failed loses to one that worked.
 */
object DataVerdictRule {
    const val MARGIN = 1.5

    fun decide(wifi: SpeedResult, data: SpeedResult?): DataVerdict {
        if (data == null) return DataVerdict.NO_DATA
        val w = wifi.downloadMbps
        val d = data.downloadMbps
        return when {
            w == null && d == null -> DataVerdict.BOTH_FAILED
            w == null -> DataVerdict.DATA_BETTER
            d == null -> DataVerdict.WIFI_BETTER
            d >= w * MARGIN -> DataVerdict.DATA_BETTER
            w >= d * MARGIN -> DataVerdict.WIFI_BETTER
            else -> DataVerdict.SIMILAR
        }
    }
}

/**
 * Tests the connected Wi-Fi and mobile data one after the other with the same small download,
 * so the user can see whether this Wi-Fi is worth staying on. Android lets an app use mobile data
 * while Wi-Fi is connected by requesting a cellular network; that request is released right after.
 * Runs only when the user asks, and uses at most a few MB of mobile data.
 */
class DataComparer(context: Context, private val tester: SpeedTester) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    suspend fun run(): DataComparison {
        val wifiNet = tester.wifiNetwork()
        val wifi = if (wifiNet != null) {
            tester.measure(wifiNet, SpeedTestConfig.COMPARE_DOWNLOAD_URL, SpeedTestConfig.COMPARE_MAX_MS)
        } else {
            SpeedResult(null, null)
        }
        val data = withCellular { net ->
            tester.measure(net, SpeedTestConfig.COMPARE_DOWNLOAD_URL, SpeedTestConfig.COMPARE_MAX_MS)
        }
        return DataComparison(wifi, data, DataVerdictRule.decide(wifi, data))
    }

    /** Runs [block] on a mobile data network, or returns null if none comes up within 8 seconds. */
    private suspend fun <T> withCellular(block: suspend (Network) -> T): T? {
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        var callback: ConnectivityManager.NetworkCallback? = null
        try {
            val network = withTimeoutOrNull(CELLULAR_WAIT_MS) {
                suspendCancellableCoroutine<Network?> { cont ->
                    val cb = object : ConnectivityManager.NetworkCallback() {
                        override fun onAvailable(network: Network) {
                            if (cont.isActive) cont.resume(network)
                        }

                        override fun onUnavailable() {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                    callback = cb
                    runCatching { connectivity.requestNetwork(request, cb) }.onFailure { if (cont.isActive) cont.resume(null) }
                }
            } ?: return null
            return block(network)
        } finally {
            callback?.let { runCatching { connectivity.unregisterNetworkCallback(it) } }
        }
    }

    companion object {
        private const val CELLULAR_WAIT_MS = 8_000L
    }
}
