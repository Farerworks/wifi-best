package io.github.farerworks.wifibest.scoring

import io.github.farerworks.wifibest.scoring.ScoringConstants.RSSI_BEST_DBM
import io.github.farerworks.wifibest.scoring.ScoringConstants.RSSI_WORST_DBM

/** Maps RSSI linearly: -40 dBm is 100, -85 dBm is 0, anything outside is clamped. */
object SignalScorer {
    fun score(rssiDbm: Int): Double {
        val ratio = (rssiDbm - RSSI_WORST_DBM).toDouble() / (RSSI_BEST_DBM - RSSI_WORST_DBM)
        return (ratio * 100.0).coerceIn(0.0, 100.0)
    }
}
