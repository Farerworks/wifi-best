package io.github.farerworks.wifibest.measure

import android.net.Network
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** One response check: how long the answer took, or null when none came in time. */
data class LineSample(val atMs: Long, val ms: Int?)

/** How well the connection suits one kind of use. */
enum class Fit { GOOD, SOMETIMES, BAD }

enum class LineVerdict { GOOD, OK, POOR, NO_INTERNET }

/** What a line check found: typical response, how much it wobbles, and answers that never came. */
data class LineSummary(
    val medianMs: Int?,
    /** Average change between one answer and the next: high means calls stutter. */
    val jitterMs: Int?,
    val lost: Int,
    val total: Int,
    val call: Fit,
    val game: Fit,
    val video: Fit,
    val verdict: LineVerdict,
) {
    val lossPercent: Double get() = if (total == 0) 0.0 else lost * 100.0 / total
}

/**
 * The steadiness check: for [DURATION_MS], asks the speed-test server for nothing every
 * [INTERVAL_MS] and times each answer. Speed tests say how fast a line is; this says how even it
 * is, which is what video calls and games feel. Each request is a few hundred bytes, so the whole
 * check uses well under 0.1 MB.
 */
object LineCheck {
    const val DURATION_MS = 30_000L
    const val INTERVAL_MS = 500L
    const val TIMEOUT_MS = 2_000

    /**
     * Runs the check over [network], reporting every sample as it comes. Returns all samples;
     * stops early when the caller's coroutine is cancelled.
     */
    suspend fun run(network: Network, onSample: (List<LineSample>) -> Unit): List<LineSample> = withContext(Dispatchers.IO) {
        val url = URL(SpeedTestConfig.LATENCY_URL)
        runCatching { ask(network, url) } // Warm up: DNS and the TLS handshake are not response time.
        val samples = mutableListOf<LineSample>()
        val start = SystemClock.elapsedRealtime()
        while (SystemClock.elapsedRealtime() - start < DURATION_MS) {
            val t0 = SystemClock.elapsedRealtimeNanos()
            val ok = runCatching { ask(network, url) }.isSuccess
            val ms = ((SystemClock.elapsedRealtimeNanos() - t0) / 1_000_000).toInt().coerceAtLeast(1)
            samples += LineSample(SystemClock.elapsedRealtime() - start, if (ok && ms <= TIMEOUT_MS) ms else null)
            onSample(samples.toList())
            delay((INTERVAL_MS - ms).coerceAtLeast(0))
        }
        samples.toList()
    }

    private fun ask(network: Network, url: URL) {
        val conn = (network.openConnection(url) as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            useCaches = false
        }
        try {
            conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Rules of thumb, kept simple and stated in the UI as "about":
     * - video calls want answers under about 150 ms that wobble less than 30 ms, with almost none lost
     * - online games want under about 60 ms and very little wobble
     * - watching video buffers ahead, so only heavy loss or very slow answers hurt
     */
    fun summarize(samples: List<LineSample>): LineSummary {
        val answered = samples.mapNotNull { it.ms }
        val lost = samples.size - answered.size
        if (answered.isEmpty()) {
            return LineSummary(null, null, lost, samples.size, Fit.BAD, Fit.BAD, Fit.BAD, LineVerdict.NO_INTERNET)
        }
        val median = answered.sorted()[answered.size / 2]
        val jitter = if (answered.size < 2) 0 else answered.zipWithNext { a, b -> kotlin.math.abs(a - b) }.average().toInt()
        val loss = lost * 100.0 / samples.size
        val call = when {
            median <= 150 && jitter <= 30 && loss <= 1.0 -> Fit.GOOD
            median > 300 || jitter > 60 || loss > 5.0 -> Fit.BAD
            else -> Fit.SOMETIMES
        }
        val game = when {
            median <= 60 && jitter <= 15 && loss <= 1.0 -> Fit.GOOD
            median > 150 || jitter > 40 || loss > 3.0 -> Fit.BAD
            else -> Fit.SOMETIMES
        }
        val video = when {
            median <= 300 && loss <= 5.0 -> Fit.GOOD
            median > 800 || loss > 20.0 -> Fit.BAD
            else -> Fit.SOMETIMES
        }
        val verdict = when (call) {
            Fit.GOOD -> LineVerdict.GOOD
            Fit.SOMETIMES -> LineVerdict.OK
            Fit.BAD -> LineVerdict.POOR
        }
        return LineSummary(median, jitter, lost, samples.size, call, game, video, verdict)
    }
}
