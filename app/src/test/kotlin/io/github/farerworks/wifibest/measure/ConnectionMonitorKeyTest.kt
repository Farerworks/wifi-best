package io.github.farerworks.wifibest.measure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConnectionMonitorKeyTest {
    @Test fun `quoted SSID loses its quotes`() = assertEquals("Cafe", ConnectionMonitor.keyOf("\"Cafe\"", "AA:BB"))

    @Test fun `hidden network falls back to lowercase BSSID`() =
        assertEquals("aa:bb:cc:dd:ee:ff", ConnectionMonitor.keyOf("<unknown ssid>", "AA:BB:CC:DD:EE:FF"))

    @Test fun `redacted BSSID and no SSID gives no key`() = assertNull(ConnectionMonitor.keyOf("", "02:00:00:00:00:00"))
}
