package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FingerprintTest {
    private fun fp(vararg pairs: Pair<String, Int>) = Fingerprint(pairs.toMap())

    @Test fun `keeps the strongest access points only`() {
        val aps = List(20) { ap("N$it", rssi = -40 - it, bssid = "b$it") }
        val f = Fingerprint.of(aps)
        assertEquals(Fingerprint.SIZE, f.rssiByBssid.size)
        assertTrue("b0" in f.rssiByBssid && "b19" !in f.rssiByBssid)
    }

    @Test fun `encode and decode round trip`() {
        val f = fp("aa:bb:cc:dd:ee:01" to -45, "aa:bb:cc:dd:ee:02" to -70)
        assertEquals(f, Fingerprint.decode(f.encode()))
        assertNull(Fingerprint.decode(""))
        assertNull(Fingerprint.decode(null))
    }

    @Test fun `same spot is a similar seat`() {
        val a = fp("a" to -45, "b" to -60, "c" to -70)
        val b = fp("a" to -48, "b" to -57, "c" to -73)
        val m = PlaceMatcher.compare(a, b)
        assertTrue(m.samePlace)
        assertTrue(m.similarSeat)
    }

    @Test fun `same seat stays a similar seat when weak neighbours come and go`() {
        val first = fp("a" to -45, "b" to -60, "c" to -70, "d" to -82, "e" to -84, "x" to -85)
        val later = fp("a" to -47, "b" to -58, "c" to -71, "d" to -83, "f" to -84, "y" to -86)
        val m = PlaceMatcher.compare(first, later)
        assertTrue(m.samePlace)
        assertTrue(m.similarSeat)
    }

    @Test fun `another room at home is another seat even though far routers barely change`() {
        // Own router (5 and 2.4 GHz) drops through a wall; the neighbours' faint ones stay put.
        val bedroom = fp("own5" to -45, "own24" to -50, "n1" to -80, "n2" to -85)
        val otherRoom = fp("own5" to -55, "own24" to -57, "n1" to -81, "n2" to -84)
        val m = PlaceMatcher.compare(bedroom, otherRoom)
        assertTrue(m.samePlace)
        assertFalse(m.similarSeat)
    }

    @Test fun `other side of the same cafe is the same place but not a similar seat`() {
        val window = fp("a" to -45, "b" to -75, "c" to -80, "d" to -65)
        val back = fp("a" to -72, "b" to -50, "c" to -58, "d" to -66)
        val m = PlaceMatcher.compare(window, back)
        assertTrue(m.samePlace)
        assertFalse(m.similarSeat)
    }

    @Test fun `another place shares too few access points`() {
        val cafe = fp("a" to -45, "b" to -60, "c" to -70, "d" to -72)
        val office = fp("x" to -45, "y" to -60, "z" to -70, "a" to -88)
        assertFalse(PlaceMatcher.compare(cafe, office).samePlace)
    }

    @Test fun `history stability scores the same as live`() {
        val live = StabilityCalculator.calculate(List(30) { ProbeSample(1_000_000L - it * 2000L, if (it % 10 == 0) null else 5, -50) }, 1, 1_000_000L)
        val stored = StabilityCalculator.fromSummary(live.sampleCount, live.windowMs, live.lossRate, live.jitterMs, live.rssiStdDb, live.drops, fromHistory = true)
        assertEquals(live.score, stored.score, 1e-9)
        assertTrue(stored.fromHistory)
    }

    @Test fun `history stability changes the ranking of a network that is not connected`() {
        val flakyBefore = StabilityCalculator.fromSummary(150, 300_000, 0.2, 5.0, 3.0, 3, fromHistory = true)
        val aps = listOf(ap("Flaky", -45, channel = 149), ap("Steady", -52, channel = 36))
        val without = NetworkScorer().score(aps)
        val with = NetworkScorer().score(aps, stability = mapOf("Flaky" to flakyBefore))
        assertEquals("Flaky", without.networks.first().group.ssid)
        assertEquals("Steady", with.networks.first().group.ssid)
    }
}
