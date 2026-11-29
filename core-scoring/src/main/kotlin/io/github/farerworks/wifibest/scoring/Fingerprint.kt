package io.github.farerworks.wifibest.scoring

import kotlin.math.abs

/**
 * What the radio surroundings look like at one spot: the strongest access points and their
 * signal. Stands in for "where am I" without GPS: the same café shows mostly the same access
 * points, and a different seat in it shows them at different strengths.
 *
 * Stored on the phone only, like the rest of the history.
 */
data class Fingerprint(val rssiByBssid: Map<String, Int>) {

    /** "bssid=rssi;bssid=rssi" for storage. */
    fun encode(): String = rssiByBssid.entries.joinToString(";") { "${it.key}=${it.value}" }

    companion object {
        /** How many of the strongest access points make up a fingerprint. */
        const val SIZE = 12

        fun of(accessPoints: List<AccessPoint>): Fingerprint = Fingerprint(
            accessPoints
                .groupBy { it.bssid.lowercase() }
                .mapValues { (_, aps) -> aps.maxOf { it.rssiDbm } }
                .entries.sortedByDescending { it.value }
                .take(SIZE)
                .associate { it.key to it.value },
        )

        fun decode(text: String?): Fingerprint? {
            if (text.isNullOrBlank()) return null
            val map = text.split(';').mapNotNull { part ->
                val i = part.lastIndexOf('=')
                if (i <= 0) return@mapNotNull null
                part.substring(i + 1).toIntOrNull()?.let { part.substring(0, i) to it }
            }.toMap()
            return if (map.isEmpty()) null else Fingerprint(map)
        }
    }
}

/** How two fingerprints relate. */
data class PlaceMatch(
    /** Share of access points the two have in common (Jaccard), 0..1. */
    val overlap: Double,
    /** Signal difference in dB over the access points both saw, strong ones weighing more. */
    val meanDiffDb: Double,
) {
    /** Mostly the same access points around: the same place. */
    val samePlace: Boolean get() = overlap >= PlaceMatcher.SAME_PLACE_OVERLAP

    /** The same place, and the signals look alike: a nearby seat. */
    val similarSeat: Boolean get() = samePlace && meanDiffDb <= PlaceMatcher.SIMILAR_SEAT_DB
}

/**
 * Compares fingerprints.
 *
 * - Same place: at least [SAME_PLACE_OVERLAP] of the access points are shared.
 * - Similar seat: also, the access points both saw differ by at most [SIMILAR_SEAT_DB] dB on
 *   average. Signal readings wobble by several dB on their own, so this tells apart rooms and
 *   areas a few metres apart, not tables.
 *
 * Only shared access points are compared: weak ones (a neighbour's router) drop in and out of the
 * strongest [Fingerprint.SIZE] from one scan to the next, and counting them as missing made the
 * same seat look like another one. Each is weighted by how strong it is: the nearby router's
 * signal changes a lot from room to room while faint far-away ones barely move, so a plain
 * average made two rooms look alike.
 */
object PlaceMatcher {
    const val SAME_PLACE_OVERLAP = 0.4
    const val SIMILAR_SEAT_DB = 6.0

    fun compare(a: Fingerprint, b: Fingerprint): PlaceMatch {
        val keysA = a.rssiByBssid.keys
        val keysB = b.rssiByBssid.keys
        val union = keysA + keysB
        if (union.isEmpty()) return PlaceMatch(0.0, Double.MAX_VALUE)
        val overlap = (keysA intersect keysB).size.toDouble() / union.size
        val shared = keysA intersect keysB
        val meanDiff = if (shared.isEmpty()) Double.MAX_VALUE
        else {
            var sum = 0.0
            var weights = 0.0
            shared.forEach {
                val ra = a.rssiByBssid.getValue(it)
                val rb = b.rssiByBssid.getValue(it)
                val w = ((ra + rb) / 2.0 + 95).coerceAtLeast(1.0)
                sum += w * abs(ra - rb)
                weights += w
            }
            sum / weights
        }
        return PlaceMatch(overlap, meanDiff)
    }
}
