package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StabilityTest {
    private val now = 1_000_000L

    /** One sample every 2 s ending at [now]. */
    private fun samples(n: Int, rtt: (Int) -> Int? = { 5 }, rssi: (Int) -> Int? = { -50 }) =
        List(n) { i -> ProbeSample(now - (n - 1 - i) * 2_000L, rtt(i), rssi(i)) }

    @Test fun `steady connection scores 100`() {
        val s = StabilityCalculator.calculate(samples(30), drops = 0, nowMs = now)
        assertEquals(100.0, s.score, 1e-9)
        assertTrue(s.isReliable)
    }

    @Test fun `each drop costs 15, capped at 45`() {
        assertEquals(70.0, StabilityCalculator.calculate(samples(30), drops = 2, nowMs = now).score, 1e-9)
        assertEquals(55.0, StabilityCalculator.calculate(samples(30), drops = 9, nowMs = now).score, 1e-9)
    }

    @Test fun `lost checks cost 3 per percent`() {
        // 5 of 100 unanswered = 5% -> 15 points.
        val s = StabilityCalculator.calculate(samples(100, rtt = { if (it % 20 == 0) null else 5 }), 0, now, windowMs = 1_000_000)
        assertEquals(0.05, s.lossRate, 1e-9)
        assertEquals(85.0, s.score, 1e-9)
    }

    @Test fun `jitter above 20 ms costs half a point per ms`() {
        // Alternating 10 and 70 ms: every step changes by 60 ms -> (60-20)/2 = 20 points.
        val s = StabilityCalculator.calculate(samples(30, rtt = { if (it % 2 == 0) 10 else 70 }), 0, now)
        assertEquals(60.0, s.jitterMs, 1e-9)
        assertEquals(80.0, s.score, 1e-9)
    }

    @Test fun `small jitter is free`() {
        val s = StabilityCalculator.calculate(samples(30, rtt = { if (it % 2 == 0) 5 else 20 }), 0, now)
        assertEquals(100.0, s.score, 1e-9)
    }

    @Test fun `swinging signal costs points above 4 dB`() {
        // -50 and -70 alternating: standard deviation 10 dB -> (10-4)*3 = 18 points.
        val s = StabilityCalculator.calculate(samples(30, rssi = { if (it % 2 == 0) -50 else -70 }), 0, now)
        assertEquals(10.0, s.rssiStdDb, 1e-9)
        assertEquals(82.0, s.score, 1e-9)
    }

    @Test fun `samples outside the window are ignored`() {
        val old = ProbeSample(now - StabilityCalculator.WINDOW_MS - 1, null, -90)
        val s = StabilityCalculator.calculate(samples(20) + old, 0, now)
        assertEquals(20, s.sampleCount)
        assertEquals(0.0, s.lossRate, 1e-9)
    }

    @Test fun `unprobed samples never count as lost`() {
        val signalOnly = List(30) { i -> ProbeSample(now - i * 2_000L, null, -50, probed = false) }
        val s = StabilityCalculator.calculate(signalOnly, 0, now)
        assertEquals(0.0, s.lossRate, 1e-9)
        assertEquals(100.0, s.score, 1e-9)
    }

    @Test fun `too few samples are not reliable`() {
        assertFalse(StabilityCalculator.calculate(samples(10), 0, now).isReliable)
    }

    @Test fun `score never goes below 0`() {
        val s = StabilityCalculator.calculate(samples(30, rtt = { null }, rssi = { if (it % 2 == 0) -40 else -90 }), 5, now)
        assertEquals(0.0, s.score, 1e-9)
    }

    @Test fun `scorer uses stability weights for a watched network`() {
        val ap = ap("Mine", -40, channel = 36, security = Security.WPA2)
        val steady = StabilityCalculator.calculate(samples(30), 0, now)
        val n = NetworkScorer().score(listOf(ap), mapOf("Mine" to steady)).networks.single()
        assertEquals(0.35 * 100 + 0.20 * 85 + 0.15 * 100 + 0.10 * 80 + 0.20 * 100, n.breakdown.total, 1e-9)
        assertEquals(ScoringWeights.WITH_STABILITY, n.breakdown.weights)
    }

    @Test fun `unreliable stability falls back to the original formula`() {
        val ap = ap("Mine", -40, channel = 36, security = Security.WPA2)
        val tooShort = StabilityCalculator.calculate(samples(5), 0, now)
        val n = NetworkScorer().score(listOf(ap), mapOf("Mine" to tooShort)).networks.single()
        assertEquals(94, n.score)
        assertEquals(null, n.breakdown.stability)
    }

    @Test fun `an unstable network drops below a steady one`() {
        // Same radio conditions; one keeps dropping.
        val a = ap("Steady", -50, channel = 36)
        val b = ap("Flaky", -45, channel = 149)
        val flaky = StabilityCalculator.calculate(samples(30, rtt = { if (it % 5 == 0) null else 5 }), 3, now)
        val steady = StabilityCalculator.calculate(samples(30), 0, now)
        val result = NetworkScorer().score(listOf(a, b), mapOf("Steady" to steady, "Flaky" to flaky))
        assertEquals("Steady", result.networks.first().group.ssid)
        val reasons = result.networks.single { it.group.ssid == "Flaky" }.penalties
        assertTrue(reasons.any { it is Penalty.FrequentDrops && it.count == 3 })
        assertTrue(reasons.any { it is Penalty.LostChecks && it.percent == 20 })
    }

    @Test fun `stability penalty text`() {
        assertEquals("끊김(최근 5분간 3번)", PenaltyText.KOREAN.describe(Penalty.FrequentDrops(3, 5, 1.0)))
        assertEquals("응답 없음(8%)", PenaltyText.KOREAN.describe(Penalty.LostChecks(8, 1.0)))
        assertEquals("신호 흔들림(±9dB)", PenaltyText.KOREAN.describe(Penalty.SwingingSignal(9, 1.0)))
        assertEquals("Dropped 3 times in 5 min", PenaltyText.ENGLISH.describe(Penalty.FrequentDrops(3, 5, 1.0)))
    }
}
