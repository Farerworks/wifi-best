package io.github.farerworks.wifibest.scoring

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * One check of the connected network, taken every couple of seconds.
 *
 * [rttMs] is the time to reach the router, or null when the check got no answer in time.
 * [rssiDbm] is the signal at that moment, or null when the phone was not connected.
 * [probed] is false when no response check was attempted (no router found to check, or a router
 * that ignores the check); such samples count for signal only, never as lost.
 */
data class ProbeSample(val timeMs: Long, val rttMs: Int?, val rssiDbm: Int?, val probed: Boolean = true)

/** How steady a connection has been over a recent window, with the numbers behind the score. */
data class StabilityStats(
    val sampleCount: Int,
    val windowMs: Long,
    /** Share of checks that got no answer, 0..1. */
    val lossRate: Double,
    /** Average change in response time between consecutive answered checks. */
    val jitterMs: Double,
    /** Standard deviation of the signal, in dB. */
    val rssiStdDb: Double,
    /** Times the phone lost the Wi-Fi connection in the window. */
    val drops: Int,
    val score: Double,
    val lossPenalty: Double,
    val dropPenalty: Double,
    val jitterPenalty: Double,
    val signalPenalty: Double,
    /** Taken from an earlier visit at a similar seat, not measured right now. */
    val fromHistory: Boolean = false,
    /** For [fromHistory] stats: when that visit was recorded (epoch ms). */
    val recordedAtMs: Long? = null,
) {
    /** Too few checks to say anything yet. */
    val isReliable: Boolean get() = sampleCount >= StabilityCalculator.MIN_SAMPLES

    val windowMinutes: Int get() = ((windowMs + 59_999) / 60_000).toInt()
}

/**
 * Turns recent checks into a 0-100 stability score.
 *
 * Each problem costs points, capped so no single one dominates:
 * - drops: 15 per drop, at most 45
 * - unanswered checks: 3 per percent, at most 60 (5% lost costs 15)
 * - response-time jitter: half a point per ms above 20 ms, at most 25
 * - signal swing: 3 per dB of standard deviation above 4 dB, at most 20
 *
 * score = 100 - all costs, clamped to 0..100.
 */
object StabilityCalculator {
    const val WINDOW_MS = 5 * 60_000L

    /** Thirty seconds of checks at one every two seconds. */
    const val MIN_SAMPLES = 15

    const val DROP_COST = 15.0
    const val DROP_CAP = 45.0
    const val LOSS_COST_PER_PERCENT = 3.0
    const val LOSS_CAP = 60.0
    const val JITTER_FREE_MS = 20.0
    const val JITTER_COST_PER_MS = 0.5
    const val JITTER_CAP = 25.0
    const val SIGNAL_FREE_DB = 4.0
    const val SIGNAL_COST_PER_DB = 3.0
    const val SIGNAL_CAP = 20.0

    fun calculate(
        samples: List<ProbeSample>,
        drops: Int,
        nowMs: Long,
        windowMs: Long = WINDOW_MS,
    ): StabilityStats {
        val recent = samples.filter { nowMs - it.timeMs in 0..windowMs }.sortedBy { it.timeMs }
        val probed = recent.filter { it.probed }
        val answered = probed.mapNotNull { it.rttMs }
        val lossRate = if (probed.isEmpty()) 0.0 else (probed.size - answered.size).toDouble() / probed.size
        val jitter = if (answered.size < 2) 0.0 else answered.zipWithNext { a, b -> abs(b - a).toDouble() }.average()
        val rssi = recent.mapNotNull { it.rssiDbm }
        val rssiStd = if (rssi.size < 2) 0.0 else {
            val mean = rssi.average()
            sqrt(rssi.sumOf { (it - mean) * (it - mean) } / rssi.size)
        }

        return fromSummary(recent.size, windowMs, lossRate, jitter, rssiStd, drops)
    }

    /**
     * Builds stats from the stored numbers of an earlier visit, with the same formula, so a past
     * record scores exactly as it did when it was measured.
     */
    fun fromSummary(
        sampleCount: Int,
        windowMs: Long,
        lossRate: Double,
        jitterMs: Double,
        rssiStdDb: Double,
        drops: Int,
        fromHistory: Boolean = false,
        recordedAtMs: Long? = null,
    ): StabilityStats {
        val dropPenalty = (drops * DROP_COST).coerceAtMost(DROP_CAP)
        val lossPenalty = (lossRate * 100 * LOSS_COST_PER_PERCENT).coerceAtMost(LOSS_CAP)
        val jitterPenalty = ((jitterMs - JITTER_FREE_MS) * JITTER_COST_PER_MS).coerceIn(0.0, JITTER_CAP)
        val signalPenalty = ((rssiStdDb - SIGNAL_FREE_DB) * SIGNAL_COST_PER_DB).coerceIn(0.0, SIGNAL_CAP)
        val score = (100.0 - dropPenalty - lossPenalty - jitterPenalty - signalPenalty).coerceIn(0.0, 100.0)
        return StabilityStats(
            sampleCount = sampleCount,
            windowMs = windowMs,
            lossRate = lossRate,
            jitterMs = jitterMs,
            rssiStdDb = rssiStdDb,
            drops = drops,
            score = score,
            lossPenalty = lossPenalty,
            dropPenalty = dropPenalty,
            jitterPenalty = jitterPenalty,
            signalPenalty = signalPenalty,
            fromHistory = fromHistory,
            recordedAtMs = recordedAtMs,
        )
    }
}
