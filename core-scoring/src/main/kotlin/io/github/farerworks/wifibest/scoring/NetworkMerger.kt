package io.github.farerworks.wifibest.scoring

/** Groups access points that broadcast the same SSID. Hidden networks stay one group per AP. */
object NetworkMerger {

    fun merge(accessPoints: List<AccessPoint>): List<NetworkGroup> {
        // Scans can report the same BSSID twice; keep the stronger reading.
        val unique = accessPoints
            .groupBy { it.bssid.lowercase() }
            .map { (_, dupes) -> dupes.maxBy { it.rssiDbm } }

        val (hidden, named) = unique.partition { it.isHidden }
        val namedGroups = named
            .groupBy { it.ssid!! }
            .map { (ssid, aps) -> NetworkGroup(key = ssid, ssid = ssid, accessPoints = aps) }
        val hiddenGroups = hidden.map { NetworkGroup(key = it.bssid, ssid = null, accessPoints = listOf(it)) }
        return namedGroups + hiddenGroups
    }
}
