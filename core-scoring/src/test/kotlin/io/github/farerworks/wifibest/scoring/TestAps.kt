package io.github.farerworks.wifibest.scoring

private var counter = 0

/** Builds an access point for tests; the band and frequency follow from [channel] unless given. */
fun ap(
    ssid: String? = "Cafe",
    rssi: Int = -60,
    channel: Int = 36,
    band: Band = if (channel <= 14) Band.GHZ_2_4 else Band.GHZ_5,
    security: Security = Security.WPA2,
    connected: Boolean = false,
    bssid: String = "00:00:00:00:00:%02x".format(++counter % 256),
): AccessPoint {
    val frequency = when (band) {
        Band.GHZ_2_4 -> 2407 + 5 * channel
        Band.GHZ_5 -> 5000 + 5 * channel
        Band.GHZ_6 -> 5950 + 5 * channel
    }
    return AccessPoint(ssid, bssid, rssi, frequency, channel, band, security, connected)
}
