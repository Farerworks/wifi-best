package io.github.farerworks.wifibest.about

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashRecorderTest {
    @Test fun `keeps types and frames but drops messages`() {
        val error = IllegalStateException("SSID MyHomeWifi failed", RuntimeException("bssid aa:bb:cc:dd:ee:ff"))
        val text = CrashRecorder.summarize(error)
        assertTrue(text.startsWith("java.lang.IllegalStateException"))
        assertTrue(text.contains("Caused by: java.lang.RuntimeException"))
        assertTrue(text.contains("  at "))
        assertFalse(text.contains("MyHomeWifi"))
        assertFalse(text.contains("aa:bb"))
    }
}
