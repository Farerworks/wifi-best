package io.github.farerworks.wifibest.scoring

/** Radio band an access point transmits on. */
enum class Band(val label: String) {
    GHZ_2_4("2.4GHz"),
    GHZ_5("5GHz"),
    GHZ_6("6GHz"),
}

/** Security of a network, as far as a scan result can tell. */
enum class Security {
    OPEN,

    /** Enhanced Open: encrypted, but no password. */
    OWE,
    WEP,

    /** WPA1. */
    WPA,
    WPA2,
    WPA2_ENTERPRISE,

    /** WPA2/WPA3 transition mode. */
    WPA2_WPA3,
    WPA3,
    WPA3_ENTERPRISE,
    UNKNOWN,
}

/**
 * One access point from a scan.
 *
 * [ssid] is null or blank for a hidden network.
 */
data class AccessPoint(
    val ssid: String?,
    val bssid: String,
    val rssiDbm: Int,
    val frequencyMhz: Int,
    val channel: Int,
    val band: Band,
    val security: Security,
    val isConnected: Boolean = false,
) {
    val isHidden: Boolean get() = ssid.isNullOrBlank()
}

/**
 * Access points the user sees as one network: every AP broadcasting the same SSID (a mesh or a
 * dual-band router). A hidden network is never merged, because two hidden APs may be unrelated.
 */
data class NetworkGroup(
    /** Stable key: the SSID, or the BSSID for a hidden network. */
    val key: String,
    val ssid: String?,
    val accessPoints: List<AccessPoint>,
    /**
     * Open APs that share their name with a password-protected network nearby. Anyone can set up
     * such an "evil twin" to catch people who trust the name, so they are kept apart and flagged.
     */
    val lookalike: Boolean = false,
) {
    init {
        require(accessPoints.isNotEmpty()) { "A network group needs at least one access point" }
    }

    val isHidden: Boolean get() = ssid.isNullOrBlank()

    /** The strongest AP. Its RSSI is the one shown for the group. */
    val strongest: AccessPoint get() = accessPoints.maxBy { it.rssiDbm }

    val isConnected: Boolean get() = accessPoints.any { it.isConnected }

    val apCount: Int get() = accessPoints.size
}
