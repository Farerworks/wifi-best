package io.github.farerworks.wifibest.scoring

/**
 * Groups access points that broadcast the same SSID. Hidden networks stay one group per AP.
 * When a name has both open and password-protected APs, the open ones become a separate,
 * [NetworkGroup.lookalike] group: a real router does not drop its password on one radio.
 */
object NetworkMerger {

    fun merge(accessPoints: List<AccessPoint>): List<NetworkGroup> {
        // Scans can report the same BSSID twice; keep the stronger reading.
        val unique = accessPoints
            .groupBy { it.bssid.lowercase() }
            .map { (_, dupes) -> dupes.maxBy { it.rssiDbm } }

        val (hidden, named) = unique.partition { it.isHidden }
        val namedGroups = named
            .groupBy { it.ssid!! }
            .flatMap { (ssid, aps) ->
                val (open, rest) = aps.partition { it.security == Security.OPEN }
                if (open.isNotEmpty() && rest.any { it.security in LOCKED }) {
                    listOf(
                        NetworkGroup(key = ssid, ssid = ssid, accessPoints = rest),
                        NetworkGroup(key = ssid + LOOKALIKE_SUFFIX, ssid = ssid, accessPoints = open, lookalike = true),
                    )
                } else {
                    listOf(NetworkGroup(key = ssid, ssid = ssid, accessPoints = aps))
                }
            }
        val hiddenGroups = hidden.map { NetworkGroup(key = it.bssid, ssid = null, accessPoints = listOf(it)) }
        return namedGroups + hiddenGroups
    }

    /** Added to the key of a lookalike group so it never shares history with the real one. */
    const val LOOKALIKE_SUFFIX = " (open)"

    /** Security that needs a password. OWE and unknown are left out: neither proves a twin. */
    private val LOCKED = setOf(
        Security.WEP, Security.WPA, Security.WPA2, Security.WPA2_ENTERPRISE,
        Security.WPA2_WPA3, Security.WPA3, Security.WPA3_ENTERPRISE,
    )
}
