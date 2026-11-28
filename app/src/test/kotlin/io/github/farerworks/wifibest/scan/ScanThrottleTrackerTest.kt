package io.github.farerworks.wifibest.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanThrottleTrackerTest {
    private var now = 0L
    private val tracker = ScanThrottleTracker(clock = { now })

    @Test fun `allows four scans then blocks`() {
        repeat(4) {
            assertTrue(tracker.canScanNow())
            tracker.recordScan()
            now += 10_000
        }
        assertFalse(tracker.canScanNow())
        assertEquals(0, tracker.scansLeft())
    }

    @Test fun `cooldown counts down to the oldest scan leaving the window`() {
        repeat(4) { tracker.recordScan(); now += 5_000 } // scans at 0, 5, 10, 15 s
        now = 20_000
        assertEquals(100_000, tracker.cooldownRemainingMs())
        now = 120_000
        assertEquals(0, tracker.cooldownRemainingMs())
        assertEquals(1, tracker.scansLeft())
    }

    @Test fun `disabled tracker never blocks`() {
        tracker.enabled = false
        repeat(10) { tracker.recordScan() }
        assertTrue(tracker.canScanNow())
        assertEquals(0, tracker.cooldownRemainingMs())
    }

    @Test fun `refused scan fills the window`() {
        tracker.recordScan()
        tracker.recordRejected()
        assertFalse(tracker.canScanNow())
        assertEquals(120_000, tracker.cooldownRemainingMs())
    }
}
