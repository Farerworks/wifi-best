package io.github.farerworks.wifibest.scoring

import io.github.farerworks.wifibest.scoring.ScoringConstants.CONGESTION_PENALTY_BELOW
import io.github.farerworks.wifibest.scoring.ScoringConstants.WEAK_SIGNAL_DBM
import kotlin.math.roundToInt

/** The four sub-scores (each 0-100) and the weighted total for one access point. */
data class ScoreBreakdown(
    val rssiScore: Double,
    val bandScore: Double,
    val congestionScore: Double,
    val securityScore: Double,
    val total: Double,
    val congestion: CongestionDetail,
)

/** A network with its score, its place in the ranking and the reasons it lost points. */
data class ScoredNetwork(
    val rank: Int,
    val group: NetworkGroup,
    /** Final score, 0-100. */
    val score: Int,
    /** The AP of this network that scored best. The score and breakdown come from it. */
    val bestAccessPoint: AccessPoint,
    val breakdown: ScoreBreakdown,
    /** Most costly reason first. */
    val penalties: List<Penalty>,
)

data class ScoringResult(val networks: List<ScoredNetwork>) {
    val connected: ScoredNetwork? get() = networks.firstOrNull { it.group.isConnected }

    /** True when the user is connected to a network that is not first. */
    val betterCandidateExists: Boolean
        get() = connected.let { it != null && it.rank > 1 && networks.first().score > it.score }
}

/**
 * Entry point: scan results in, ranked networks out.
 *
 * Each AP is scored on its own, then APs are merged by SSID. A network's score is the score of its
 * best AP, since that is the one the phone can end up on; the RSSI shown for the network is still
 * its strongest AP. Scoring the strongest AP instead would undersell dual-band routers, whose
 * 2.4 GHz radio usually reads stronger than the faster 5 GHz one.
 */
class NetworkScorer(private val weights: ScoringWeights = ScoringWeights.DEFAULT) {

    fun score(accessPoints: List<AccessPoint>): ScoringResult {
        val groups = NetworkMerger.merge(accessPoints)
        val allAps = groups.flatMap { it.accessPoints }

        val scored = groups.map { group ->
            val perAp = group.accessPoints.map { ap -> ap to breakdownFor(ap, allAps) }
            val (bestAp, breakdown) = perAp.maxWith(
                compareBy<Pair<AccessPoint, ScoreBreakdown>> { it.second.total }.thenBy { it.first.rssiDbm },
            )
            Triple(group, bestAp, breakdown)
        }

        val ordered = scored.sortedWith(
            compareByDescending<Triple<NetworkGroup, AccessPoint, ScoreBreakdown>> { it.third.total }
                .thenByDescending { it.first.strongest.rssiDbm }
                .thenBy { it.first.ssid ?: "￿" },
        )

        return ScoringResult(
            ordered.mapIndexed { index, (group, bestAp, breakdown) ->
                ScoredNetwork(
                    rank = index + 1,
                    group = group,
                    score = breakdown.total.roundToInt(),
                    bestAccessPoint = bestAp,
                    breakdown = breakdown,
                    penalties = penaltiesFor(bestAp, breakdown),
                )
            },
        )
    }

    fun breakdownFor(ap: AccessPoint, all: List<AccessPoint>): ScoreBreakdown {
        val rssi = SignalScorer.score(ap.rssiDbm)
        val band = ScoringConstants.bandScore(ap.band)
        val congestion = CongestionCalculator.calculate(ap, all)
        val security = ScoringConstants.securityScore(ap.security)
        val total = weights.rssi * rssi + weights.band * band +
            weights.congestion * congestion.score + weights.security * security
        return ScoreBreakdown(rssi, band, congestion.score, security, total, congestion)
    }

    private fun penaltiesFor(ap: AccessPoint, b: ScoreBreakdown): List<Penalty> {
        val list = mutableListOf<Penalty>()
        if (ap.rssiDbm <= WEAK_SIGNAL_DBM) {
            list += Penalty.WeakSignal(ap.rssiDbm, weights.rssi * (100 - b.rssiScore))
        }
        if (ap.band == Band.GHZ_2_4) {
            list += Penalty.SlowBand(ap.band, weights.band * (100 - b.bandScore))
        }
        if (b.congestionScore < CONGESTION_PENALTY_BELOW) {
            list += Penalty.ChannelCongestion(
                b.congestion.sameChannelCount,
                b.congestion.adjacentChannelCount,
                weights.congestion * (100 - b.congestionScore),
            )
        }
        when (ap.security) {
            Security.OPEN -> list += Penalty.NoEncryption(weights.security * (100 - b.securityScore))
            Security.WEP, Security.WPA ->
                list += Penalty.LegacyEncryption(ap.security, weights.security * (100 - b.securityScore))
            else -> Unit
        }
        return list.sortedByDescending { it.pointsLost }
    }
}
