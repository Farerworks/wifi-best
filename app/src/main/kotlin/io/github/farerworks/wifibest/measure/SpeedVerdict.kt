package io.github.farerworks.wifibest.measure

import kotlin.math.log10

/** Everyday things a connection is good for, from easiest to hardest. */
enum class SpeedUse { CHAT, HD, CALL, UHD, GAME }

/** The one-line conclusion under a speed test result: the hardest thing that works. */
enum class SpeedHeadline { UHD_AND_CALL, UHD, CALL, HD, CHAT, NONE }

/**
 * What a speed test result is good enough for. The thresholds are the usual public recommendations
 * (video services' speed guides, video call apps' requirements), kept here so they are easy to tune.
 */
object SpeedVerdict {
    const val CHAT_MBPS = 1.0
    const val HD_MBPS = 5.0
    const val HD_SOMETIMES_MBPS = 3.0
    const val UHD_MBPS = 25.0
    const val UHD_SOMETIMES_MBPS = 15.0
    const val CALL_MBPS = 3.0
    const val CALL_PING_MS = 100
    const val GAME_PING_MS = 50
    const val GAME_SOMETIMES_PING_MS = 100

    fun uses(r: SpeedResult): Map<SpeedUse, Fit> {
        val down = r.downloadMbps ?: 0.0
        val up = r.uploadMbps
        val ping = r.pingMs
        val lags = ping != null && r.loadedPingMs != null && r.loadedPingMs - ping >= LAG_UNDER_LOAD_MS
        return mapOf(
            SpeedUse.CHAT to if (down >= CHAT_MBPS) Fit.GOOD else Fit.BAD,
            SpeedUse.HD to steps(down, HD_MBPS, HD_SOMETIMES_MBPS),
            SpeedUse.CALL to when {
                // Without an upload result the download stands in for both directions.
                down >= CALL_MBPS && (up ?: down) >= CALL_MBPS && ping != null && ping < CALL_PING_MS ->
                    if (lags) Fit.SOMETIMES else Fit.GOOD
                else -> Fit.BAD
            },
            SpeedUse.UHD to steps(down, UHD_MBPS, UHD_SOMETIMES_MBPS),
            SpeedUse.GAME to when {
                ping == null || down < CHAT_MBPS -> Fit.BAD
                ping < GAME_PING_MS && !lags -> Fit.GOOD
                ping < GAME_SOMETIMES_PING_MS -> Fit.SOMETIMES
                else -> Fit.BAD
            },
        )
    }

    fun headline(r: SpeedResult): SpeedHeadline {
        val u = uses(r)
        return when {
            u[SpeedUse.UHD] == Fit.GOOD && u[SpeedUse.CALL] == Fit.GOOD -> SpeedHeadline.UHD_AND_CALL
            u[SpeedUse.UHD] == Fit.GOOD -> SpeedHeadline.UHD
            u[SpeedUse.CALL] == Fit.GOOD -> SpeedHeadline.CALL
            u[SpeedUse.HD] == Fit.GOOD -> SpeedHeadline.HD
            u[SpeedUse.CHAT] == Fit.GOOD -> SpeedHeadline.CHAT
            else -> SpeedHeadline.NONE
        }
    }

    /** How full the ring is for [mbps], on a log scale with marks at 1, 10, 100 and 1000 Mbps. */
    fun ringFraction(mbps: Double?): Float {
        if (mbps == null || mbps <= 0) return 0f
        return (log10(1 + mbps) / log10(1001.0)).toFloat().coerceIn(0f, 1f)
    }

    /** Where the 1, 10, 100 and 1000 Mbps marks sit on the ring, as fractions of a turn. */
    val ringMarks: List<Float> = listOf(1.0, 10.0, 100.0, 1000.0).map { ringFraction(it) }

    /** "faster", "slower" or "about the same" against [previous]: a change under 10% is the same. */
    fun change(now: Double?, previous: Double?): Int? {
        if (now == null || previous == null || previous <= 0) return null
        val ratio = now / previous
        return when {
            ratio >= 1.1 -> 1
            ratio <= 0.9 -> -1
            else -> 0
        }
    }

    /** Where [now] stands among all download speeds of this network (including [now] itself). */
    fun rank(now: Double?, all: List<Double>): SpeedRank? {
        if (now == null || all.size < 3) return null
        return when {
            now >= all.max() -> SpeedRank.FASTEST
            now < all.average() -> SpeedRank.BELOW_AVERAGE
            else -> SpeedRank.ABOVE_AVERAGE
        }
    }

    private fun steps(v: Double, good: Double, sometimes: Double) = when {
        v >= good -> Fit.GOOD
        v >= sometimes -> Fit.SOMETIMES
        else -> Fit.BAD
    }
}

enum class SpeedRank { FASTEST, ABOVE_AVERAGE, BELOW_AVERAGE }

/** Signal, in the five plain steps the seat finder shows, and which way it is going. */
object SeatSignal {
    /** 5 (great) to 1 (very weak). */
    fun level(rssi: Int): Int = when {
        rssi >= -55 -> 5
        rssi >= -62 -> 4
        rssi >= -70 -> 3
        rssi >= -78 -> 2
        else -> 1
    }

    enum class Trend { UP, DOWN, SAME }

    /** Readings come every 2 s and wobble, so the last three are averaged against the three before. */
    fun trend(rssi: List<Int>, thresholdDb: Double = 3.0): Trend {
        if (rssi.size < 6) return Trend.SAME
        val now = rssi.takeLast(3).average()
        val before = rssi.dropLast(3).takeLast(3).average()
        return when {
            now - before >= thresholdDb -> Trend.UP
            before - now >= thresholdDb -> Trend.DOWN
            else -> Trend.SAME
        }
    }

    /** The smoothed signal now: the average of the last three readings. */
    fun smoothed(rssi: List<Int>): Int? = rssi.takeLast(3).takeIf { it.isNotEmpty() }?.average()?.let { Math.round(it).toInt() }

    /**
     * The best smoothed signal seen in [rssi], and how many readings ago it was. Averaging three
     * readings keeps one lucky reading from becoming the best.
     */
    fun best(rssi: List<Int>): Pair<Int, Int>? {
        if (rssi.isEmpty()) return null
        var best = Int.MIN_VALUE
        var at = 0
        for (i in rssi.indices) {
            val avg = Math.round(rssi.subList(maxOf(0, i - 2), i + 1).average()).toInt()
            if (avg >= best) { best = avg; at = i }
        }
        return best to (rssi.size - 1 - at)
    }

    /** Position on the weak-to-great strip, 0 at -90 dBm and 1 at -40 dBm. */
    fun strip(rssi: Int): Float = ((rssi + 90) / 50f).coerceIn(0f, 1f)
}
