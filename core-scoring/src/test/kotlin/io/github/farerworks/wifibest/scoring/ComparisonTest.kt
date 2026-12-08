package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparisonTest {
    private val scorer = NetworkScorer()

    private fun pair(vararg aps: AccessPoint, stability: Map<String, StabilityStats> = emptyMap()): Comparison {
        val r = scorer.score(aps.toList(), stability)
        return NetworkComparer.compare(r.networks.first(), r.connected!!)
    }

    @Test fun `5 GHz best beats a 2_4 GHz connection on band`() {
        val c = pair(ap("Best", -55, channel = 36), ap("Mine", -55, channel = 6, connected = true))
        val first = c.bestIsBetter.first()
        assertTrue(first is Difference.FasterBand)
        assertEquals(0.25 * (85 - 50), first.impact, 1e-9)
    }

    @Test fun `differences are ordered by impact`() {
        val crowd = List(4) { ap("N$it", -80, channel = 6) }
        val c = pair(ap("Best", -50, channel = 36), ap("Mine", -70, channel = 6, connected = true), *crowd.toTypedArray())
        assertTrue(c.bestIsBetter.zipWithNext().all { (a, b) -> a.impact >= b.impact })
        assertTrue(c.bestIsBetter.any { it is Difference.Signal })
        assertTrue(c.bestIsBetter.any { it is Difference.QuieterChannel })
    }

    @Test fun `where the current network is better is reported too`() {
        // Current: stronger signal on 2.4 GHz. Best: weaker but on 5 GHz.
        val c = pair(ap("Best", -55, channel = 36), ap("Mine", -48, channel = 1, connected = true))
        assertTrue(c.currentIsBetter.single() is Difference.Signal)
        val s = c.currentIsBetter.single() as Difference.Signal
        assertEquals(-48, s.betterDbm)
        assertEquals(-55, s.worseDbm)
    }

    @Test fun `equal factors are not reported`() {
        val c = pair(ap("Best", -50, channel = 36, security = Security.WPA3), ap("Mine", -50, channel = 149, security = Security.WPA2, connected = true))
        assertEquals(listOf(Difference.SaferSecurity::class), c.bestIsBetter.map { it::class })
        assertTrue(c.currentIsBetter.isEmpty())
    }

    @Test fun `stability weights on the current network do not create fake differences`() {
        // Same radio numbers; current is watched and perfectly steady, so nothing should differ.
        val now = 1_000_000L
        val steady = StabilityCalculator.calculate(List(30) { ProbeSample(now - it * 2000L, 5, -50) }, 0, now)
        val c = pair(
            ap("Best", -50, channel = 36),
            ap("Mine", -50, channel = 149, connected = true),
            stability = mapOf("Mine" to steady),
        )
        assertTrue(c.bestIsBetter.isEmpty())
    }

    @Test fun `an unsteady current network is called out`() {
        val now = 1_000_000L
        val flaky = StabilityCalculator.calculate(List(30) { ProbeSample(now - it * 2000L, if (it % 10 == 0) null else 5, -50) }, 2, now)
        val r = scorer.score(listOf(ap("Best", -50, channel = 36), ap("Mine", -45, channel = 149, connected = true)), mapOf("Mine" to flaky))
        val c = NetworkComparer.compare(r.networks.first { it.group.ssid == "Best" }, r.connected!!)
        val u = c.bestIsBetter.filterIsInstance<Difference.Unsteady>().single()
        assertEquals(2, u.drops)
        assertEquals(10, u.lostPercent)
    }

    @Test fun `korean text`() {
        val ko = DifferenceText.KOREAN
        assertEquals("5GHz라 더 빨라요 (지금 2.4GHz)", ko.describe(Difference.FasterBand(Band.GHZ_5, Band.GHZ_2_4, 8.75), "지금"))
        assertEquals("신호가 더 세요 (-52dBm, 지금 -75dBm)", ko.describe(Difference.Signal(-52, -75, 5.0), "지금"))
        assertEquals("암호화돼 있어요 (지금 공개망)", ko.describe(Difference.SaferSecurity(Security.WPA2, Security.OPEN, 4.0), "지금"))
        assertEquals(
            "지금 와이파이가 불안정해요 (최근 5분간 끊김 2번, 응답 없음 7%)",
            ko.describe(Difference.Unsteady(2, 7, 5, 6.0), "지금"),
        )
    }

    @Test fun `english text`() {
        assertEquals(
            "Quieter channel (1 vs 4 APs on the same channel now)",
            DifferenceText.ENGLISH.describe(Difference.QuieterChannel(1, 4, 3.6), "now"),
        )
    }
}
