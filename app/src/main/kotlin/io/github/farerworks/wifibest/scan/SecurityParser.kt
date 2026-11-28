package io.github.farerworks.wifibest.scan

import io.github.farerworks.wifibest.scoring.Security

/**
 * Reads the security type from ScanResult.capabilities, e.g. "[WPA2-PSK-CCMP][RSN-PSK-CCMP][ESS]".
 * The string format works on every Android version this app supports.
 */
object SecurityParser {

    fun parse(capabilities: String?): Security {
        val c = capabilities?.uppercase() ?: return Security.UNKNOWN
        val sae = "SAE" in c
        val psk = "PSK" in c
        val eap = "EAP" in c
        return when {
            eap && ("SUITE_B" in c || "SUITE-B" in c || "WPA3" in c) -> Security.WPA3_ENTERPRISE
            eap -> Security.WPA2_ENTERPRISE
            sae && psk -> Security.WPA2_WPA3
            sae -> Security.WPA3
            "OWE" in c -> Security.OWE
            psk && ("WPA2" in c || "RSN" in c) -> Security.WPA2
            psk || "[WPA-" in c -> Security.WPA
            "WEP" in c -> Security.WEP
            else -> Security.OPEN
        }
    }
}
