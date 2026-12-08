package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkMergerTest {

    @Test fun `APs with the same SSID become one network`() {
        val groups = NetworkMerger.merge(
            listOf(ap("Cafe", -70), ap("Cafe", -50), ap("Cafe", -60), ap("Other", -55)),
        )
        assertEquals(2, groups.size)
        val cafe = groups.single { it.ssid == "Cafe" }
        assertEquals(3, cafe.apCount)
        assertEquals(-50, cafe.strongest.rssiDbm)
    }

    @Test fun `hidden networks are never merged`() {
        val groups = NetworkMerger.merge(listOf(ap(null), ap(""), ap(" ")))
        assertEquals(3, groups.size)
        assertTrue(groups.all { it.isHidden && it.apCount == 1 })
    }

    @Test fun `duplicate BSSID keeps the stronger reading`() {
        val groups = NetworkMerger.merge(
            listOf(ap("Cafe", -70, bssid = "aa:bb"), ap("Cafe", -55, bssid = "AA:BB")),
        )
        assertEquals(1, groups.single().apCount)
        assertEquals(-55, groups.single().strongest.rssiDbm)
    }

    @Test fun `group is connected when any of its APs is`() {
        val groups = NetworkMerger.merge(listOf(ap("Cafe"), ap("Cafe", connected = true)))
        assertTrue(groups.single().isConnected)
    }

    @Test fun `SSID match is case sensitive`() {
        assertEquals(2, NetworkMerger.merge(listOf(ap("cafe"), ap("Cafe"))).size)
    }

    @Test fun `an open AP named like a locked network is split off as a lookalike`() {
        val groups = NetworkMerger.merge(
            listOf(ap("Cafe", -60), ap("Cafe", -65), ap("Cafe", -40, security = Security.OPEN)),
        )
        assertEquals(2, groups.size)
        val real = groups.single { !it.lookalike }
        val fake = groups.single { it.lookalike }
        assertEquals(2, real.apCount)
        assertEquals("Cafe", fake.ssid)
        assertTrue(fake.key != real.key)
    }

    @Test fun `an all-open network is not a lookalike`() {
        val groups = NetworkMerger.merge(listOf(ap("Free", security = Security.OPEN), ap("Free", security = Security.OPEN)))
        assertEquals(1, groups.size)
        assertTrue(!groups.single().lookalike)
    }

    @Test fun `OWE next to open is not a lookalike`() {
        val groups = NetworkMerger.merge(listOf(ap("Free", security = Security.OPEN), ap("Free", security = Security.OWE)))
        assertEquals(1, groups.size)
    }
}
