package io.github.farerworks.wifibest.measure

import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.scoring.Fingerprint
import io.github.farerworks.wifibest.scoring.PlaceMatcher
import io.github.farerworks.wifibest.scoring.StabilityCalculator
import io.github.farerworks.wifibest.scoring.StabilityStats

/** The most useful past record of one network at the current place. */
data class SeatRecall(val record: Measurement, val similarSeat: Boolean)

/**
 * Finds what the phone has recorded before at the place it is now. Plain Kotlin, so it is tested
 * without a device.
 *
 * Per network, a record at a similar seat beats one elsewhere in the same place, and a newer one
 * beats an older one. Only similar-seat records lend their stability to the ranking: signal and
 * drops depend on where you sit.
 */
object SeatMemory {
    /** Records older than this are ignored: routers and crowds change. */
    const val MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000

    fun recall(current: Fingerprint, records: List<Measurement>, nowMs: Long): Map<String, SeatRecall> {
        val matches = records.mapNotNull { r ->
            if (nowMs - r.measuredAtEpochMs > MAX_AGE_MS) return@mapNotNull null
            val fp = Fingerprint.decode(r.fingerprint) ?: return@mapNotNull null
            val m = PlaceMatcher.compare(current, fp)
            if (!m.samePlace) null else SeatRecall(r, m.similarSeat)
        }
        return matches.groupBy { it.record.ssid }.mapValues { (_, list) ->
            list.sortedWith(compareByDescending<SeatRecall> { it.similarSeat }.thenByDescending { it.record.measuredAtEpochMs }).first()
        }
    }

    /** Every record at this place, newest first, at most [limit]. */
    fun placeHistory(current: Fingerprint, records: List<Measurement>, nowMs: Long, limit: Int = 30): List<SeatRecall> =
        records.asSequence()
            .filter { nowMs - it.measuredAtEpochMs <= MAX_AGE_MS }
            .mapNotNull { r ->
                val fp = Fingerprint.decode(r.fingerprint) ?: return@mapNotNull null
                val m = PlaceMatcher.compare(current, fp)
                if (m.samePlace) SeatRecall(r, m.similarSeat) else null
            }
            .sortedByDescending { it.record.measuredAtEpochMs }
            .take(limit)
            .toList()

    /** Stability from similar-seat records, for networks the phone is not watching live. */
    fun stability(recalls: Map<String, SeatRecall>): Map<String, StabilityStats> = recalls.mapNotNull { (key, recall) ->
        val s = recall.record.stability ?: return@mapNotNull null
        if (!recall.similarSeat) return@mapNotNull null
        key to StabilityCalculator.fromSummary(
            s.samples, s.windowMs, s.lossRate, s.jitterMs, s.rssiStdDb, s.drops,
            fromHistory = true, recordedAtMs = recall.record.measuredAtEpochMs,
        )
    }.toMap()
}
