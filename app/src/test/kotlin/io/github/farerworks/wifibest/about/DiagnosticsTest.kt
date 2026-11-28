package io.github.farerworks.wifibest.about

import io.github.farerworks.wifibest.screenshots.SampleScan
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticsTest {
    @Test fun `contains versions and counts but no network names or addresses`() {
        val state = SampleScan.state()
        val text = Diagnostics.build(state, "0.7.0", "16", 36, "Samsung SM-S928N")
        assertTrue(text.contains("Wi-Fi Best 0.7.0"))
        assertTrue(text.contains("API 36"))
        assertTrue(text.contains("networks=13"))
        for (network in state.result!!.networks) {
            network.group.ssid?.let { assertFalse("leaks $it", text.contains(it)) }
            network.group.accessPoints.forEach { assertFalse("leaks ${it.bssid}", text.contains(it.bssid)) }
        }
    }
}
