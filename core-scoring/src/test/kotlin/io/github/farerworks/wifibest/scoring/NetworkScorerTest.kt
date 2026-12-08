package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkScorerTest {
    private val scorer = NetworkScorer()

    @Test fun `formula matches the spec`() {
        // -40 dBm (100), 5 GHz (85), alone (100), WPA2 (80)
        val result = scorer.score(listOf(ap("Me", -40, channel = 36, security = Security.WPA2)))
        val n = result.networks.single()
        assertEquals(0.45 * 100 + 0.25 * 85 + 0.20 * 100 + 0.10 * 80, n.breakdown.total, 1e-9)
        assertEquals(94, n.score)
    }

    @Test fun `ranks by score, best first, with ranks 1 to n`() {
        val result = scorer.score(
            listOf(ap("Weak", -80, channel = 36), ap("Strong", -45, channel = 149), ap("Mid", -60, channel = 44)),
        )
        assertEquals(listOf("Strong", "Mid", "Weak"), result.networks.map { it.group.ssid })
        assertEquals(listOf(1, 2, 3), result.networks.map { it.rank })
    }

    @Test fun `merged network shows strongest RSSI and AP count`() {
        val result = scorer.score(listOf(ap("Cafe", -70), ap("Cafe", -48), ap("Cafe", -66)))
        val n = result.networks.single()
        assertEquals(3, n.group.apCount)
        assertEquals(-48, n.group.strongest.rssiDbm)
    }

    @Test fun `dual-band network is scored by its best AP, not its strongest`() {
        // The 2.4 GHz radio is stronger, but the 5 GHz one scores higher overall.
        val twoFour = ap("Home", -50, channel = 6)
        val five = ap("Home", -56, channel = 36)
        val n = scorer.score(listOf(twoFour, five)).networks.single()
        assertEquals(five.bssid, n.bestAccessPoint.bssid)
        assertEquals(-50, n.group.strongest.rssiDbm)
    }

    @Test fun `penalties are listed most costly first`() {
        // Open, weak, 2.4 GHz, crowded channel 1.
        val me = ap("Free", -80, channel = 1, security = Security.OPEN)
        val crowd = List(6) { ap("N$it", -60, channel = 1) }
        val n = scorer.score(listOf(me) + crowd).networks.single { it.group.ssid == "Free" }
        val kinds = n.penalties.map { it::class }
        assertEquals(4, kinds.size)
        assertEquals(Penalty.WeakSignal::class, kinds.first())
        assertTrue(n.penalties.zipWithNext().all { (a, b) -> a.pointsLost >= b.pointsLost })
    }

    @Test fun `a good network has no penalties`() {
        val n = scorer.score(listOf(ap("Good", -45, channel = 36, security = Security.WPA3))).networks.single()
        assertTrue(n.penalties.isEmpty())
    }

    @Test fun `connected network that is not first gives a hint`() {
        val result = scorer.score(
            listOf(ap("Best", -45, channel = 149), ap("Mine", -75, channel = 6, connected = true)),
        )
        assertEquals("Mine", result.connected?.group?.ssid)
        assertTrue(result.betterCandidateExists)
    }

    @Test fun `no hint when connected network is first`() {
        val result = scorer.score(
            listOf(ap("Mine", -45, channel = 149, connected = true), ap("Other", -75, channel = 6)),
        )
        assertFalse(result.betterCandidateExists)
    }

    @Test fun `no hint when not connected`() {
        assertFalse(scorer.score(listOf(ap("A"), ap("B"))).betterCandidateExists)
    }

    @Test fun `empty scan gives empty result`() {
        assertTrue(scorer.score(emptyList()).networks.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `weights must add up to 1`() {
        ScoringWeights(rssi = 0.5, band = 0.5, congestion = 0.5, security = 0.5)
    }

    @Test fun `custom weights change the ranking`() {
        val signalOnly = NetworkScorer(ScoringWeights(rssi = 1.0, band = 0.0, congestion = 0.0, security = 0.0))
        val aps = listOf(ap("Strong24", -45, channel = 1), ap("Weak5", -65, channel = 36))
        assertEquals("Strong24", signalOnly.score(aps).networks.first().group.ssid)
    }

    @Test fun `a strong lookalike is never recommended`() {
        val result = NetworkScorer().score(
            listOf(ap("Cafe", -70), ap("Cafe", -35, security = Security.OPEN), ap("Other", -80)),
        )
        val fake = result.networks.single { it.group.lookalike }
        assertTrue(fake.score <= NetworkScorer.LOOKALIKE_CAP.toInt())
        assertTrue(fake.penalties.first() is Penalty.Lookalike)
        assertEquals("Cafe", result.networks.first().group.ssid)
        assertTrue(!result.networks.first().group.lookalike)
    }

    @Test fun `hidden networks go last, unless connected`() {
        val result = scorer.score(listOf(ap(null, -40, channel = 149), ap("Cafe", -75, channel = 36), ap(null, -45, channel = 44, connected = true)))
        assertEquals(listOf<String?>(null, "Cafe", null), result.networks.map { it.group.ssid })
        assertTrue(result.networks.first().group.isConnected)
        assertFalse(result.networks.last().group.isConnected)
    }
}
