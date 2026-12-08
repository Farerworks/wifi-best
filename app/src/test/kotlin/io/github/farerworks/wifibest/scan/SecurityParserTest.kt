package io.github.farerworks.wifibest.scan

import io.github.farerworks.wifibest.scoring.Security
import org.junit.Assert.assertEquals
import org.junit.Test

class SecurityParserTest {
    private fun p(c: String?) = SecurityParser.parse(c)

    @Test fun open() = assertEquals(Security.OPEN, p("[ESS]"))

    @Test fun wpa2() = assertEquals(Security.WPA2, p("[WPA2-PSK-CCMP][RSN-PSK-CCMP][ESS]"))

    @Test fun wpa3() = assertEquals(Security.WPA3, p("[RSN-SAE-CCMP][ESS]"))

    @Test fun transition() = assertEquals(Security.WPA2_WPA3, p("[RSN-PSK+SAE-CCMP][ESS]"))

    @Test fun enterprise() = assertEquals(Security.WPA2_ENTERPRISE, p("[WPA2-EAP/SHA1-CCMP][RSN-EAP/SHA1-CCMP][ESS]"))

    @Test fun wpa3Enterprise() = assertEquals(Security.WPA3_ENTERPRISE, p("[RSN-EAP_SUITE_B_192-GCMP-256][ESS]"))

    @Test fun owe() = assertEquals(Security.OWE, p("[RSN-OWE-CCMP][ESS]"))

    @Test fun wpa1() = assertEquals(Security.WPA, p("[WPA-PSK-TKIP][ESS]"))

    @Test fun wep() = assertEquals(Security.WEP, p("[WEP][ESS]"))

    @Test fun missing() = assertEquals(Security.UNKNOWN, p(null))
}
