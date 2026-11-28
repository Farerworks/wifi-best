package io.github.farerworks.wifibest.scoring

import kotlin.math.abs
import kotlin.math.roundToInt

/** One way two networks differ, with the facts needed to explain it. */
sealed interface Difference {
    /** Points this difference is worth, using the default weights. Always positive. */
    val impact: Double

    data class Signal(val betterDbm: Int, val worseDbm: Int, override val impact: Double) : Difference

    data class FasterBand(val better: Band, val worse: Band, override val impact: Double) : Difference

    data class QuieterChannel(val betterSameChannel: Int, val worseSameChannel: Int, override val impact: Double) : Difference

    data class SaferSecurity(val better: Security, val worse: Security, override val impact: Double) : Difference

    /** The current network has no internet, or needs a sign-in page. */
    data class CurrentInternet(val status: InternetStatus, override val impact: Double) : Difference

    /** The current network has been unsteady. The top network's stability is not known. */
    data class Unsteady(val drops: Int, val lostPercent: Int, val minutes: Int, override val impact: Double) : Difference
}

/**
 * Why [best] beats [current]: [bestIsBetter] lists what makes the gap, biggest first;
 * [currentIsBetter] lists where the current network still wins, so the advice stays honest.
 */
data class Comparison(
    val best: ScoredNetwork,
    val current: ScoredNetwork,
    val bestIsBetter: List<Difference>,
    val currentIsBetter: List<Difference>,
) {
    val gap: Int get() = best.score - current.score
}

/**
 * Compares two networks factor by factor.
 *
 * Sub-scores are compared directly and weighted with [ScoringWeights.DEFAULT], so a factor that
 * did not change is never reported just because the two networks were scored with different
 * weights. Differences worth less than [MIN_IMPACT] points are left out as noise.
 */
object NetworkComparer {
    const val MIN_IMPACT = 1.0

    fun compare(best: ScoredNetwork, current: ScoredNetwork): Comparison {
        val w = ScoringWeights.DEFAULT
        val b = best.breakdown
        val c = current.breakdown
        val bAp = best.bestAccessPoint
        val cAp = current.bestAccessPoint
        val forBest = mutableListOf<Difference>()
        val forCurrent = mutableListOf<Difference>()

        fun sort(impact: Double, ifBest: () -> Difference, ifCurrent: () -> Difference) {
            when {
                impact >= MIN_IMPACT -> forBest += ifBest()
                impact <= -MIN_IMPACT -> forCurrent += ifCurrent()
            }
        }

        val signal = w.rssi * (b.rssiScore - c.rssiScore)
        sort(signal, { Difference.Signal(bAp.rssiDbm, cAp.rssiDbm, signal) }, { Difference.Signal(cAp.rssiDbm, bAp.rssiDbm, -signal) })

        val band = w.band * (b.bandScore - c.bandScore)
        sort(band, { Difference.FasterBand(bAp.band, cAp.band, band) }, { Difference.FasterBand(cAp.band, bAp.band, -band) })

        val congestion = w.congestion * (b.congestionScore - c.congestionScore)
        sort(
            congestion,
            { Difference.QuieterChannel(b.congestion.sameChannelCount, c.congestion.sameChannelCount, congestion) },
            { Difference.QuieterChannel(c.congestion.sameChannelCount, b.congestion.sameChannelCount, -congestion) },
        )

        val security = w.security * (b.securityScore - c.securityScore)
        sort(
            security,
            { Difference.SaferSecurity(bAp.security, cAp.security, security) },
            { Difference.SaferSecurity(cAp.security, bAp.security, -security) },
        )

        if (c.internetCost >= MIN_IMPACT && c.internet != null) {
            forBest += Difference.CurrentInternet(c.internet, c.internetCost)
        }

        // Only the connected network has a stability record; report it when it costs points.
        c.stability?.let { s ->
            val cost = ScoringWeights.WITH_STABILITY.stability * (100 - s.score)
            if (cost >= MIN_IMPACT && (s.drops > 0 || s.lossRate >= ScoringConstants.LOSS_REASON_FROM || s.signalPenalty > 0)) {
                forBest += Difference.Unsteady(s.drops, (s.lossRate * 100).roundToInt(), s.windowMinutes, cost)
            }
        }

        return Comparison(
            best = best,
            current = current,
            bestIsBetter = forBest.sortedByDescending { it.impact },
            currentIsBetter = forCurrent.sortedByDescending { abs(it.impact) },
        )
    }
}

/**
 * Turns differences into short sentences about the better network. [other] names the worse
 * network in context: "지금"/"now" when explaining why the top network wins, "1위"/"on #1" when
 * explaining where the current network still wins.
 */
interface DifferenceText {
    fun describe(d: Difference, other: String): String

    companion object {
        val KOREAN: DifferenceText = KoreanDifferenceText
        val ENGLISH: DifferenceText = EnglishDifferenceText
    }
}

private fun Security.short(): String = when (this) {
    Security.OPEN -> "OPEN"
    Security.WPA2_WPA3 -> "WPA2/3"
    Security.WPA2_ENTERPRISE -> "WPA2-Enterprise"
    Security.WPA3_ENTERPRISE -> "WPA3-Enterprise"
    else -> name
}

private fun unsteadyParts(d: Difference.Unsteady, drops: (Int) -> String, lost: (Int) -> String, swing: String): String {
    val parts = mutableListOf<String>()
    if (d.drops > 0) parts += drops(d.drops)
    if (d.lostPercent > 0) parts += lost(d.lostPercent)
    if (parts.isEmpty()) parts += swing
    return parts.joinToString(", ")
}

private object KoreanDifferenceText : DifferenceText {
    override fun describe(d: Difference, other: String): String = when (d) {
        is Difference.Signal -> "신호가 더 세요 (${d.betterDbm}dBm, $other ${d.worseDbm}dBm)"
        is Difference.FasterBand -> "${d.better.label}라 더 빨라요 ($other ${d.worse.label})"
        is Difference.QuieterChannel ->
            "채널이 덜 붐벼요 (같은 채널 AP ${d.betterSameChannel}개, $other ${d.worseSameChannel}개)"
        is Difference.SaferSecurity -> if (d.worse == Security.OPEN) {
            "암호화돼 있어요 ($other 공개망)"
        } else {
            "보안이 더 좋아요 (${d.better.short()}, $other ${d.worse.short()})"
        }
        is Difference.CurrentInternet -> if (d.status == InternetStatus.NO_INTERNET) {
            "지금 와이파이는 인터넷이 안 돼요"
        } else {
            "지금 와이파이는 로그인해야 인터넷이 돼요"
        }
        is Difference.Unsteady ->
            "지금 와이파이가 불안정해요 (최근 ${d.minutes}분간 " +
                unsteadyParts(d, { "끊김 ${it}번" }, { "응답 없음 $it%" }, "신호 흔들림") + ")"
    }
}

private object EnglishDifferenceText : DifferenceText {
    override fun describe(d: Difference, other: String): String = when (d) {
        is Difference.Signal -> "Stronger signal (${d.betterDbm} dBm vs ${d.worseDbm} dBm $other)"
        is Difference.FasterBand -> "Faster band (${d.better.label} vs ${d.worse.label} $other)"
        is Difference.QuieterChannel ->
            "Quieter channel (${d.betterSameChannel} vs ${d.worseSameChannel} APs on the same channel $other)"
        is Difference.SaferSecurity -> if (d.worse == Security.OPEN) {
            "Encrypted (open network $other)"
        } else {
            "Better security (${d.better.short()} vs ${d.worse.short()} $other)"
        }
        is Difference.CurrentInternet -> if (d.status == InternetStatus.NO_INTERNET) {
            "Your current Wi-Fi has no internet"
        } else {
            "Your current Wi-Fi needs a sign-in page"
        }
        is Difference.Unsteady ->
            "Your current Wi-Fi is unsteady (last ${d.minutes} min: " +
                unsteadyParts(d, { "$it drops" }, { "$it% no answer" }, "signal swings") + ")"
    }
}
