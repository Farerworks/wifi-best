package io.github.farerworks.wifibest.scoring

/**
 * How much each part counts toward the final 0-100 score. The weights must add up to 1.
 *
 * score = rssi * rssiScore + band * bandScore + congestion * congestionScore
 *       + security * securityScore + stability * stabilityScore
 */
data class ScoringWeights(
    val rssi: Double = 0.45,
    val band: Double = 0.25,
    val congestion: Double = 0.20,
    val security: Double = 0.10,
    val stability: Double = 0.0,
) {
    init {
        val sum = rssi + band + congestion + security + stability
        require(kotlin.math.abs(sum - 1.0) < 1e-9) { "Weights must add up to 1, got $sum" }
    }

    companion object {
        /** For networks whose stability is not known: the original formula. */
        val DEFAULT = ScoringWeights()

        /** For networks the app has watched long enough to know how steady they are. */
        val WITH_STABILITY = ScoringWeights(rssi = 0.35, band = 0.20, congestion = 0.15, security = 0.10, stability = 0.20)
    }
}

/** Fixed constants behind each sub-score. Kept in one place so they are easy to tune. */
object ScoringConstants {
    /** RSSI at or above this scores 100. */
    const val RSSI_BEST_DBM = -40

    /** RSSI at or below this scores 0. */
    const val RSSI_WORST_DBM = -85

    /** At or below this the signal counts as weak and gets a penalty reason. */
    const val WEAK_SIGNAL_DBM = -70

    const val BAND_6_GHZ = 100.0
    const val BAND_5_GHZ = 85.0
    const val BAND_2_4_GHZ = 50.0

    /** Points lost per interfering AP (an AP on the same channel counts as 1). */
    const val CONGESTION_POINTS_PER_AP = 12.0

    /** 2.4 GHz interference weight by channel distance: same channel, 1 apart, 2 apart. */
    val ADJACENT_WEIGHTS_2_4 = doubleArrayOf(1.0, 0.5, 0.25)

    /** Below this congestion score, the congestion becomes a penalty reason. */
    const val CONGESTION_PENALTY_BELOW = 70.0

    /** Lost checks below this share (1%) are noise and not shown as a reason. */
    const val LOSS_REASON_FROM = 0.01

    fun securityScore(security: Security): Double = when (security) {
        Security.WPA3, Security.WPA3_ENTERPRISE -> 100.0
        Security.WPA2_WPA3 -> 90.0
        Security.WPA2, Security.WPA2_ENTERPRISE -> 80.0
        Security.OWE -> 70.0
        Security.UNKNOWN -> 60.0
        Security.OPEN -> 40.0
        Security.WEP, Security.WPA -> 20.0
    }

    fun bandScore(band: Band): Double = when (band) {
        Band.GHZ_6 -> BAND_6_GHZ
        Band.GHZ_5 -> BAND_5_GHZ
        Band.GHZ_2_4 -> BAND_2_4_GHZ
    }
}
