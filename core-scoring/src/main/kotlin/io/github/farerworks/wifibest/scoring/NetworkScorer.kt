package io.github.farerworks.wifibest.scoring

import io.github.farerworks.wifibest.scoring.ScoringConstants.CONGESTION_PENALTY_BELOW
import io.github.farerworks.wifibest.scoring.ScoringConstants.LOSS_REASON_FROM
import io.github.farerworks.wifibest.scoring.ScoringConstants.WEAK_SIGNAL_DBM
import kotlin.math.roundToInt

/**
 * Whether the connected Wi-Fi actually reaches the internet, as Android's own check reports it.
 * Only known for the connected network.
 */
enum class InternetStatus {
    OK,

    /** A sign-in page (captive portal) must be passed first, as on much public Wi-Fi. */
    SIGN_IN_REQUIRED,

    /** Connected, but Android could not reach the internet through it. */
    NO_INTERNET,
}

/** The sub-scores (each 0-100), the weights used and the weighted total for one access point. */
data class ScoreBreakdown(
    val rssiScore: Double,
    val bandScore: Double,
    val congestionScore: Double,
    val securityScore: Double,
    val total: Double,
    val congestion: CongestionDetail,
    /** Null when the app has not watched this network long enough. */
    val stability: StabilityStats? = null,
    val weights: ScoringWeights = ScoringWeights.DEFAULT,
    val internet: InternetStatus? = null,
    /** Points taken off [total] because of [internet]. */
    val internetCost: Double = 0.0,
) {
    val stabilityScore: Double? get() = stability?.score
}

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
 *
 * When the app has watched a network long enough to know how steady it is ([StabilityStats]
 * keyed by [NetworkGroup.key]), that network is scored with [stabilityWeights], which give
 * stability a fifth of the score. Other networks keep [weights].
 */
class NetworkScorer(
    private val weights: ScoringWeights = ScoringWeights.DEFAULT,
    private val stabilityWeights: ScoringWeights = ScoringWeights.WITH_STABILITY,
) {

    fun score(
        accessPoints: List<AccessPoint>,
        stability: Map<String, StabilityStats> = emptyMap(),
        internet: Map<String, InternetStatus> = emptyMap(),
    ): ScoringResult {
        val groups = NetworkMerger.merge(accessPoints)
        val allAps = groups.flatMap { it.accessPoints }

        val lookalikeLost = mutableMapOf<String, Double>()
        val scored = groups.map { group ->
            val known = stability[group.key]?.takeIf { it.isReliable }
            val status = internet[group.key]
            val perAp = group.accessPoints.map { ap -> ap to breakdownFor(ap, allAps, known, status) }
            val (bestAp, raw) = perAp.maxWith(
                compareBy<Pair<AccessPoint, ScoreBreakdown>> { it.second.total }.thenBy { it.first.rssiDbm },
            )
            // A possible fake is never recommended, however strong it is.
            val breakdown = if (group.lookalike) raw.copy(total = minOf(raw.total, LOOKALIKE_CAP)) else raw
            if (group.lookalike) lookalikeLost[group.key] = (raw.total - breakdown.total).coerceAtLeast(1.0)
            Triple(group, bestAp, breakdown)
        }

        // Hidden networks go last: without knowing the name nobody can join one, so it is never
        // the recommendation (mesh backhaul and set-top boxes often run several of them).
        val ordered = scored.sortedWith(
            compareBy<Triple<NetworkGroup, AccessPoint, ScoreBreakdown>> { it.first.isHidden && !it.first.isConnected }
                .thenByDescending { it.third.total }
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
                    penalties = penaltiesFor(bestAp, breakdown, lookalikeLost[group.key]),
                )
            },
        )
    }

    /**
     * A Wi-Fi without internet is useless whatever its signal, so its score is capped at
     * [NO_INTERNET_CAP]. One that needs a sign-in page loses [SIGN_IN_COST].
     */
    fun breakdownFor(
        ap: AccessPoint,
        all: List<AccessPoint>,
        stability: StabilityStats? = null,
        internet: InternetStatus? = null,
    ): ScoreBreakdown {
        val w = if (stability != null) stabilityWeights else weights
        val rssi = SignalScorer.score(ap.rssiDbm)
        val band = ScoringConstants.bandScore(ap.band)
        val congestion = CongestionCalculator.calculate(ap, all)
        val security = ScoringConstants.securityScore(ap.security)
        val raw = w.rssi * rssi + w.band * band + w.congestion * congestion.score +
            w.security * security + w.stability * (stability?.score ?: 0.0)
        val cost = when (internet) {
            InternetStatus.NO_INTERNET -> (raw - NO_INTERNET_CAP).coerceAtLeast(0.0)
            InternetStatus.SIGN_IN_REQUIRED -> SIGN_IN_COST.coerceAtMost(raw)
            InternetStatus.OK, null -> 0.0
        }
        return ScoreBreakdown(rssi, band, congestion.score, security, raw - cost, congestion, stability, w, internet, cost)
    }

    private fun penaltiesFor(ap: AccessPoint, b: ScoreBreakdown, lookalikeLost: Double? = null): List<Penalty> {
        val w = b.weights
        val list = mutableListOf<Penalty>()
        if (lookalikeLost != null) list += Penalty.Lookalike(lookalikeLost)
        if (ap.rssiDbm <= WEAK_SIGNAL_DBM) {
            list += Penalty.WeakSignal(ap.rssiDbm, w.rssi * (100 - b.rssiScore))
        }
        if (ap.band == Band.GHZ_2_4) {
            list += Penalty.SlowBand(ap.band, w.band * (100 - b.bandScore))
        }
        if (b.congestionScore < CONGESTION_PENALTY_BELOW) {
            list += Penalty.ChannelCongestion(
                b.congestion.sameChannelCount,
                b.congestion.adjacentChannelCount,
                w.congestion * (100 - b.congestionScore),
            )
        }
        when (ap.security) {
            Security.OPEN -> list += Penalty.NoEncryption(w.security * (100 - b.securityScore))
            Security.WEP, Security.WPA ->
                list += Penalty.LegacyEncryption(ap.security, w.security * (100 - b.securityScore))
            else -> Unit
        }
        when (b.internet) {
            InternetStatus.NO_INTERNET -> list += Penalty.NoInternet(b.internetCost)
            InternetStatus.SIGN_IN_REQUIRED -> list += Penalty.SignInRequired(b.internetCost)
            else -> Unit
        }
        b.stability?.let { s ->
            val past = s.fromHistory
            if (s.drops > 0) list += Penalty.FrequentDrops(s.drops, s.windowMinutes, w.stability * s.dropPenalty, past)
            if (s.lossRate >= LOSS_REASON_FROM) {
                list += Penalty.LostChecks((s.lossRate * 100).roundToInt(), w.stability * s.lossPenalty, past)
            }
            if (s.jitterPenalty > 0) list += Penalty.UnsteadyResponse(s.jitterMs.roundToInt(), w.stability * s.jitterPenalty, past)
            if (s.signalPenalty > 0) list += Penalty.SwingingSignal(s.rssiStdDb.roundToInt(), w.stability * s.signalPenalty, past)
        }
        return list.sortedByDescending { it.pointsLost }
    }

    companion object {
        const val NO_INTERNET_CAP = 10.0
        const val SIGN_IN_COST = 15.0

        /** Highest score an open copy of a locked network's name can get. */
        const val LOOKALIKE_CAP = 15.0
    }
}
