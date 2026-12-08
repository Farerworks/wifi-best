package io.github.farerworks.wifibest.measure

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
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

    /** Upload part of the comparison: at most 3 MB or 3 s per network. */
    const val COMPARE_MAX_UPLOAD_BYTES = 3_000_000L
    const val COMPARE_MAX_UPLOAD_MS = 3_000L

    /** Upload: random bytes sent to Cloudflare, which throws them away. At most 10 MB or 6 s. */
    const val UPLOAD_URL = "https://speed.cloudflare.com/__up"
    const val MAX_UPLOAD_BYTES = 10_000_000L
    const val MAX_UPLOAD_MS = 6_000L

    /** While downloading, a small request every this often measures latency under load. */
    const val LOADED_PING_INTERVAL_MS = 250L
}

data class SpeedResult(
    val downloadMbps: Double?,
    val pingMs: Int?,
    val uploadMbps: Double? = null,
    /** Median response time while the download ran; much higher than [pingMs] means lag when busy. */
    val loadedPingMs: Int? = null,
    /** Why the download failed, when it did; shown so a failure can be told apart from "no internet". */
    val failure: MeasureFailure? = null,
)

/** The kind of error behind a failed test, in words people can act on. */
enum class MeasureFailure {
    DNS, TIMEOUT, SECURE, REFUSED, OTHER;

    companion object {
        fun of(e: Throwable): MeasureFailure = when (e) {
            is java.net.UnknownHostException -> DNS
            is java.net.SocketTimeoutException -> TIMEOUT
            is javax.net.ssl.SSLException -> SECURE
            is java.net.ConnectException -> REFUSED
            else -> OTHER
        }
    }
}

/** Which part of the speed test is running, for the progress line. */
enum class SpeedPhase { LATENCY, DOWNLOAD, UPLOAD }

/** Where a running speed test is: the part, its live speed, and the parts already done. */
data class SpeedProgress(
    val phase: SpeedPhase,
    val liveMbps: Double? = null,
    val pingMs: Int? = null,
    val downloadMbps: Double? = null,
)

/** Loaded latency this much above idle latency feels like lag in calls and games. */
const val LAG_UNDER_LOAD_MS = 100

/**
 * Measures the network the phone is connected to over Wi-Fi.
 *
 * Requests are bound to the Wi-Fi network, so a Wi-Fi without internet fails the test instead of
 * silently measuring mobile data. Apps cannot send ICMP ping, so latency is the median time of
 * small HTTPS requests over an already open connection. Uploads go to the same Cloudflare test
 * service and are random bytes, nothing from the phone.
 */
class SpeedTester(context: Context) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    /**
     * The Wi-Fi network to test. Some phones hold more than one Wi-Fi network (a second
     * connection, a local-only one), so the one Android has confirmed reaches the internet wins.
     */
    fun wifiNetwork(): Network? {
        val wifi = connectivity.allNetworksCompat().mapNotNull { net ->
            connectivity.getNetworkCapabilities(net)?.takeIf { it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) }?.let { net to it }
        }
        return (
            wifi.firstOrNull { it.second.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && it.second.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) }
                ?: wifi.firstOrNull { it.second.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) }
                ?: wifi.firstOrNull()
            )?.first
    }

    /** Whether Android itself has confirmed that [network] reaches the internet. */
    fun isValidated(network: Network): Boolean =
        connectivity.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true

    /**
     * The full test: idle latency, then download while timing small requests alongside it
     * (latency under load), then upload.
     */
    suspend fun run(onProgress: (SpeedProgress) -> Unit = {}): SpeedResult = withContext(Dispatchers.IO) {
        val network = wifiNetwork() ?: return@withContext SpeedResult(null, null)
        onProgress(SpeedProgress(SpeedPhase.LATENCY))
        val ping = runCatching { latency(network) }.getOrNull()
        onProgress(SpeedProgress(SpeedPhase.DOWNLOAD, pingMs = ping))
        val loaded = java.util.Collections.synchronizedList(mutableListOf<Long>())
        val download = coroutineScope {
            val pinger = launch(Dispatchers.IO) {
                delay(500) // Let the download get going first.
                val url = URL(SpeedTestConfig.LATENCY_URL)
                while (isActive) {
                    val start = SystemClock.elapsedRealtimeNanos()
                    if (runCatching { request(network, url) }.isSuccess) loaded += (SystemClock.elapsedRealtimeNanos() - start) / 1_000_000
                    delay(SpeedTestConfig.LOADED_PING_INTERVAL_MS)
                }
            }
            val mbps = runCatching {
                download(network, SpeedTestConfig.DOWNLOAD_URL, SpeedTestConfig.MAX_DOWNLOAD_MS) {
                    onProgress(SpeedProgress(SpeedPhase.DOWNLOAD, it, ping))
                }
            }.getOrNull()
            pinger.cancel()
            mbps
        }
        val loadedPing = loaded.toList().sorted().takeIf { it.size >= 3 }?.let { it[it.size / 2].toInt() }
        onProgress(SpeedProgress(SpeedPhase.UPLOAD, pingMs = ping, downloadMbps = download))
        val upload = runCatching {
            upload(network, SpeedTestConfig.MAX_UPLOAD_BYTES, SpeedTestConfig.MAX_UPLOAD_MS) {
                onProgress(SpeedProgress(SpeedPhase.UPLOAD, it, ping, download))
            }
        }.getOrNull()
        SpeedResult(download, ping, upload, loadedPing)
    }

    /**
     * Latency, download and upload over [network]: downloads from [downloadUrl] for at most [maxMs],
     * then uploads at most [uploadBytes] or for [uploadMs]. No upload when [uploadBytes] is 0.
     */
    suspend fun measure(
        network: Network,
        downloadUrl: String,
        maxMs: Long,
        uploadBytes: Long = 0,
        uploadMs: Long = 0,
        onDownloadMbps: (Double) -> Unit = {},
    ): SpeedResult = withContext(Dispatchers.IO) {
        var firstError: Throwable? = null
        fun <T> attempt(block: () -> T): T? = runCatching(block).onFailure { if (firstError == null) firstError = it }.getOrNull()
        val ping = attempt { latency(network) }
        val download = attempt { download(network, downloadUrl, maxMs, onDownloadMbps) }
        val upload = if (uploadBytes > 0) attempt { upload(network, uploadBytes, uploadMs) } else null
        SpeedResult(download, ping, upload, failure = if (download == null) firstError?.let(MeasureFailure::of) ?: MeasureFailure.OTHER else null)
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

    /**
     * Downloads for up to [maxMs] and returns megabits per second. [onMbps] gets the speed so far
     * about five times a second, for a number that climbs while the test runs.
     */
    private fun download(network: Network, url: String, maxMs: Long, onMbps: (Double) -> Unit = {}): Double {
        val conn = open(network, URL(url))
        try {
            conn.inputStream.use { input ->
                val buffer = ByteArray(64 * 1024)
                val start = SystemClock.elapsedRealtime()
                var bytes = 0L
                var lastReport = start
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    bytes += n
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastReport >= 200) {
                        lastReport = now
                        onMbps(bytes * 8 / ((now - start).coerceAtLeast(1) / 1000.0) / 1_000_000)
                    }
                    if (now - start >= maxMs) break
                }
                val seconds = (SystemClock.elapsedRealtime() - start).coerceAtLeast(1) / 1000.0
                if (bytes == 0L) throw IOException("No data received")
                return bytes * 8 / seconds / 1_000_000
            }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Sends random bytes, at most [maxBytes] or for [maxMs], and returns megabits per second.
     * [onMbps] gets the rate written so far about five times a second.
     */
    private fun upload(network: Network, maxBytes: Long, maxMs: Long, onMbps: (Double) -> Unit = {}): Double {
        val conn = open(network, URL(SpeedTestConfig.UPLOAD_URL)).apply {
            requestMethod = "POST"
            doOutput = true
            setChunkedStreamingMode(64 * 1024)
            setRequestProperty("Content-Type", "application/octet-stream")
        }
        try {
            val buffer = ByteArray(64 * 1024).also { kotlin.random.Random.nextBytes(it) }
            val start = SystemClock.elapsedRealtime()
            var bytes = 0L
            var lastReport = start
            conn.outputStream.use { out ->
                while (bytes < maxBytes && SystemClock.elapsedRealtime() - start < maxMs) {
                    out.write(buffer)
                    bytes += buffer.size
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastReport >= 200) {
                        lastReport = now
                        onMbps(bytes * 8 / ((now - start).coerceAtLeast(1) / 1000.0) / 1_000_000)
                    }
                }
            }
            val code = conn.responseCode // Waits until the server has the last byte.
            val seconds = (SystemClock.elapsedRealtime() - start).coerceAtLeast(1) / 1000.0
            if (code !in 200..299 || bytes == 0L) throw IOException("Upload failed: $code")
            return bytes * 8 / seconds / 1_000_000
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
