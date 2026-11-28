package io.github.farerworks.wifibest.measure

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Where the speed test downloads from. The default is Cloudflare's public speed test endpoint,
 * a third-party service; README.md says so. Change the URLs here to use another server that
 * serves an arbitrary number of bytes.
 */
object SpeedTestConfig {
    const val DOWNLOAD_URL = "https://speed.cloudflare.com/__down?bytes=25000000"
    const val LATENCY_URL = "https://speed.cloudflare.com/__down?bytes=0"
    const val LATENCY_SAMPLES = 5
    const val MAX_DOWNLOAD_MS = 8_000L
    const val TIMEOUT_MS = 10_000

    /** Smaller test for the Wi-Fi vs mobile data comparison: at most 5 MB or 4 s per network. */
    const val COMPARE_DOWNLOAD_URL = "https://speed.cloudflare.com/__down?bytes=5000000"
    const val COMPARE_MAX_MS = 4_000L
}

data class SpeedResult(val downloadMbps: Double?, val pingMs: Int?)

/**
 * Measures the network the phone is connected to over Wi-Fi.
 *
 * Requests are bound to the Wi-Fi network, so a Wi-Fi without internet fails the test instead of
 * silently measuring mobile data. Apps cannot send ICMP ping, so latency is the median time of
 * small HTTPS requests over an already open connection.
 */
class SpeedTester(context: Context) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    fun wifiNetwork(): Network? = connectivity.allNetworksCompat().firstOrNull { net ->
        connectivity.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    }

    suspend fun run(): SpeedResult = withContext(Dispatchers.IO) {
        val network = wifiNetwork() ?: return@withContext SpeedResult(null, null)
        measure(network, SpeedTestConfig.DOWNLOAD_URL, SpeedTestConfig.MAX_DOWNLOAD_MS)
    }

    /** Latency and download over [network], downloading from [downloadUrl] for at most [maxMs]. */
    suspend fun measure(network: Network, downloadUrl: String, maxMs: Long): SpeedResult = withContext(Dispatchers.IO) {
        val ping = runCatching { latency(network) }.getOrNull()
        val download = runCatching { download(network, downloadUrl, maxMs) }.getOrNull()
        SpeedResult(download, ping)
    }

    private fun latency(network: Network): Int {
        val url = URL(SpeedTestConfig.LATENCY_URL)
        request(network, url) // Warm up: DNS and TLS handshake are not latency.
        val samples = List(SpeedTestConfig.LATENCY_SAMPLES) {
            val start = SystemClock.elapsedRealtimeNanos()
            request(network, url)
            (SystemClock.elapsedRealtimeNanos() - start) / 1_000_000
        }
        return samples.sorted()[samples.size / 2].toInt()
    }

    private fun request(network: Network, url: URL) {
        val conn = open(network, url)
        try {
            conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }

    /** Downloads for up to [maxMs] and returns megabits per second. */
    private fun download(network: Network, url: String, maxMs: Long): Double {
        val conn = open(network, URL(url))
        try {
            conn.inputStream.use { input ->
                val buffer = ByteArray(64 * 1024)
                val start = SystemClock.elapsedRealtime()
                var bytes = 0L
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    bytes += n
                    if (SystemClock.elapsedRealtime() - start >= maxMs) break
                }
                val seconds = (SystemClock.elapsedRealtime() - start).coerceAtLeast(1) / 1000.0
                if (bytes == 0L) throw IOException("No data received")
                return bytes * 8 / seconds / 1_000_000
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun open(network: Network, url: URL): HttpURLConnection =
        (network.openConnection(url) as HttpURLConnection).apply {
            connectTimeout = SpeedTestConfig.TIMEOUT_MS
            readTimeout = SpeedTestConfig.TIMEOUT_MS
            useCaches = false
        }

    @Suppress("DEPRECATION") // allNetworks is deprecated but there is no simpler way down to API 26.
    private fun ConnectivityManager.allNetworksCompat(): List<Network> = allNetworks.toList()
}
