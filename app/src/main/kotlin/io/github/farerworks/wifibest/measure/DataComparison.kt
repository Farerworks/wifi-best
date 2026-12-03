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

data class DataComparison(
    val wifi: SpeedResult,
    val data: SpeedResult?,
    val verdict: DataVerdict,
    /** Android had confirmed the Wi-Fi reaches the internet: a failed Wi-Fi test is then our failure, not the Wi-Fi's. */
    val wifiValidated: Boolean = false,
) {
    /** How many times faster the winner downloads, for "2.3x faster". Null unless one side clearly won. */
    val timesFaster: Double?
        get() {
            val w = wifi.downloadMbps ?: return null
            val d = data?.downloadMbps ?: return null
            if (w <= 0 || d <= 0) return null
            return when (verdict) {
                DataVerdict.DATA_BETTER -> d / w
                DataVerdict.WIFI_BETTER -> w / d
                else -> null
            }
        }
}

/** Which network the comparison is testing right now, for the progress line. */
enum class CompareStep { WIFI, DATA }

/** Where a running comparison is: the network being tested, Wi-Fi's result once done, and the speed so far. */
data class CompareProgress(val step: CompareStep, val wifi: SpeedResult? = null, val liveMbps: Double? = null)

/** Whether mobile data can be compared at all, checked before the user starts. */
enum class DataAvailability {
    AVAILABLE,

    /** Mobile data is turned off or has no signal. */
    OFF,
    AIRPLANE,

    /** No SIM, or a device without mobile data (tablet). */
    NONE,
}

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
 * Runs only when the user asks, and uses at most 8 MB of mobile data (5 MB down, 3 MB up).
 */
class DataComparer(private val context: Context, private val tester: SpeedTester) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    suspend fun run(onProgress: (CompareProgress) -> Unit = {}): DataComparison {
        onProgress(CompareProgress(CompareStep.WIFI))
        suspend fun testWifi(): SpeedResult {
            val net = tester.wifiNetwork() ?: return SpeedResult(null, null)
            return measureOn(net) { onProgress(CompareProgress(CompareStep.WIFI, liveMbps = it)) }
        }
        var wifi = testWifi()
        // When Android says this Wi-Fi works but the test failed, try once more: the first
        // connection after joining a network sometimes fails while the route settles.
        val validated = tester.wifiNetwork()?.let(tester::isValidated) == true
        if (wifi.downloadMbps == null && validated) {
            kotlinx.coroutines.delay(1_000)
            wifi = testWifi()
        }
        onProgress(CompareProgress(CompareStep.DATA, wifi))
        val data = withCellular(CELLULAR_WAIT_MS) { net ->
            measureOn(net) { onProgress(CompareProgress(CompareStep.DATA, wifi, it)) }
        }
        return DataComparison(wifi, data, DataVerdictRule.decide(wifi, data), wifiValidated = validated)
    }

    /**
     * Whether mobile data is usable right now, so the page can say so before the user taps.
     * Asks for the mobile network for up to 3 seconds and lets it go at once; nothing is downloaded.
     */
    suspend fun availability(): DataAvailability {
        if (!hasMobileData(context)) return DataAvailability.NONE
        val airplane = android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        if (airplane) return DataAvailability.AIRPLANE
        val telephony = context.getSystemService(android.telephony.TelephonyManager::class.java)
        if (telephony?.simState == android.telephony.TelephonyManager.SIM_STATE_ABSENT) return DataAvailability.NONE
        return if (withCellular(CHECK_WAIT_MS) { true } == true) DataAvailability.AVAILABLE else DataAvailability.OFF
    }

    /** The same short test on either network: latency, then up to 5 MB down and 3 MB up. */
    private suspend fun measureOn(network: Network, onMbps: (Double) -> Unit) = tester.measure(
        network,
        SpeedTestConfig.COMPARE_DOWNLOAD_URL,
        SpeedTestConfig.COMPARE_MAX_MS,
        SpeedTestConfig.COMPARE_MAX_UPLOAD_BYTES,
        SpeedTestConfig.COMPARE_MAX_UPLOAD_MS,
        onMbps,
    )

    /** Runs [block] on a mobile data network, or returns null if none comes up within [waitMs]. */
    private suspend fun <T> withCellular(waitMs: Long, block: suspend (Network) -> T): T? {
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        var callback: ConnectivityManager.NetworkCallback? = null
        try {
            val network = withTimeoutOrNull(waitMs) {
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
        private const val CHECK_WAIT_MS = 3_000L

        /** False on tablets and other devices without mobile data, where the comparison is hidden. */
        fun hasMobileData(context: Context): Boolean =
            context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TELEPHONY)
    }
}
