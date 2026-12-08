package io.github.farerworks.wifibest.measure

import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.history.StabilitySummary
import io.github.farerworks.wifibest.scoring.Fingerprint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeatMemoryTest {
    private val now = 100L * 24 * 60 * 60 * 1000
    private val day = 24 * 60 * 60 * 1000L

    private val here = Fingerprint(mapOf("a" to -45, "b" to -60, "c" to -70, "d" to -75))
    private val sameSeat = Fingerprint(mapOf("a" to -47, "b" to -58, "c" to -72, "d" to -74))
    private val otherSeat = Fingerprint(mapOf("a" to -75, "b" to -48, "c" to -55, "d" to -60))
    private val elsewhere = Fingerprint(mapOf("x" to -45, "y" to -60, "z" to -70, "w" to -75))

    private val steady = StabilitySummary(150, 300_000, 0.0, 5.0, 2.0, 0)

    private fun rec(ssid: String, fp: Fingerprint, ageDays: Long, mbps: Double? = null, stab: StabilitySummary? = null) =
        Measurement(ssid, "bb", now - ageDays * day, mbps, null, fp.encode(), stab)

    @Test fun `similar seat beats a newer record elsewhere in the place`() {
        val r = SeatMemory.recall(here, listOf(rec("Cafe", otherSeat, 1, 40.0), rec("Cafe", sameSeat, 5, 85.0)), now)
        assertTrue(r.getValue("Cafe").similarSeat)
        assertEquals(85.0, r.getValue("Cafe").record.downloadMbps)
    }

    @Test fun `other places are ignored`() {
        assertTrue(SeatMemory.recall(here, listOf(rec("Cafe", elsewhere, 1, 40.0)), now).isEmpty())
    }

    @Test fun `records older than 30 days are ignored`() {
        assertTrue(SeatMemory.recall(here, listOf(rec("Cafe", sameSeat, 31, 40.0)), now).isEmpty())
    }

    @Test fun `only similar-seat records lend stability`() {
        val r = SeatMemory.recall(here, listOf(rec("Near", sameSeat, 1, stab = steady), rec("Far", otherSeat, 1, stab = steady)), now)
        val s = SeatMemory.stability(r)
        assertTrue("Near" in s)
        assertFalse("Far" in s)
        assertTrue(s.getValue("Near").fromHistory)
    }
}
