package io.github.farerworks.wifibest.measure

import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.history.SeatLabel
import io.github.farerworks.wifibest.scoring.Fingerprint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SeatLabelTest {
    private val window = Fingerprint(mapOf("a" to -45, "b" to -75, "c" to -80, "d" to -65))
    private val back = Fingerprint(mapOf("a" to -72, "b" to -50, "c" to -58, "d" to -66))
    private val labels = listOf(SeatLabel(1, "창가", window.encode()), SeatLabel(2, "안쪽", back.encode()))

    @Test fun `finds the named seat you are at`() {
        val nearWindow = Fingerprint(mapOf("a" to -47, "b" to -73, "c" to -79, "d" to -67))
        assertEquals("창가", SeatMemory.labelFor(nearWindow, labels)?.name)
    }

    @Test fun `no name between seats`() {
        val middle = Fingerprint(mapOf("a" to -60, "b" to -62, "c" to -69, "d" to -66))
        assertNull(SeatMemory.labelFor(middle, labels))
    }

    @Test fun `recalls carry the name of the seat they were made at`() {
        val rec = SeatRecall(Measurement("Cafe", "bb", 0, 50.0, 10, back.encode()), similarSeat = false)
        assertEquals("안쪽", SeatMemory.withNames(listOf(rec), labels).single().seatName)
    }
}
