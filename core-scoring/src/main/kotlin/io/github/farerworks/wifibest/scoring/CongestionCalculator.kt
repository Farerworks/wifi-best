package io.github.farerworks.wifibest.scoring

import io.github.farerworks.wifibest.scoring.ScoringConstants.ADJACENT_WEIGHTS_2_4
import io.github.farerworks.wifibest.scoring.ScoringConstants.CONGESTION_POINTS_PER_AP
import kotlin.math.abs

/** How crowded an AP's channel is, with the numbers behind it so the UI can show the reasoning. */
data class CongestionDetail(
    /** Other APs on exactly the same channel. */
    val sameChannelCount: Int,
    /** Other 2.4 GHz APs one or two channels away. Always 0 on 5 and 6 GHz. */
    val adjacentChannelCount: Int,
    /** Sum of interference weights (same channel = 1, one away = 0.5, two away = 0.25). */
    val load: Double,
    val score: Double,
)

/**
 * Counts interference from other access points.
 *
 * - 2.4 GHz: an AP on the same channel counts 1, one channel away 0.5, two away 0.25. Channels
 *   1, 6 and 11 are five apart, so they do not interfere with each other.
 * - 5 and 6 GHz: only APs on the same channel count. Channel width is not known from every scan,
 *   so it is ignored.
 * - APs of the same network (same SSID) are left out: a mesh coordinates its own radios, and they
 *   are not competitors the user could avoid by picking that network.
 *
 * score = 100 - 12 * load, clamped to 0..100.
 */
object CongestionCalculator {

    fun calculate(target: AccessPoint, all: List<AccessPoint>): CongestionDetail {
        var same = 0
        var adjacent = 0
        var load = 0.0
        for (other in all) {
            if (other.bssid == target.bssid || other.band != target.band) continue
            if (!target.isHidden && other.ssid == target.ssid) continue
            val distance = abs(other.channel - target.channel)
            val weight = when (target.band) {
                Band.GHZ_2_4 -> ADJACENT_WEIGHTS_2_4.getOrElse(distance) { 0.0 }
                Band.GHZ_5, Band.GHZ_6 -> if (distance == 0) 1.0 else 0.0
            }
            if (weight == 0.0) continue
            if (distance == 0) same++ else adjacent++
            load += weight
        }
        val score = (100.0 - CONGESTION_POINTS_PER_AP * load).coerceIn(0.0, 100.0)
        return CongestionDetail(same, adjacent, load, score)
    }
}
