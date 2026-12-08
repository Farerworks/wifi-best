package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Test

class CongestionCalculatorTest {

    @Test fun `alone on a channel scores 100`() {
        val me = ap("Me", channel = 6)
        val d = CongestionCalculator.calculate(me, listOf(me))
        assertEquals(0, d.sameChannelCount)
        assertEquals(100.0, d.score, 1e-9)
    }

    @Test fun `each same-channel AP costs 12 points`() {
        val me = ap("Me", channel = 36)
        val others = List(3) { ap("N$it", channel = 36) }
        val d = CongestionCalculator.calculate(me, others + me)
        assertEquals(3, d.sameChannelCount)
        assertEquals(64.0, d.score, 1e-9)
    }

    @Test fun `2_4 GHz adjacent channels count half and quarter`() {
        val me = ap("Me", channel = 6)
        val all = listOf(me, ap("A", channel = 5), ap("B", channel = 7), ap("C", channel = 4))
        val d = CongestionCalculator.calculate(me, all)
        assertEquals(0, d.sameChannelCount)
        assertEquals(3, d.adjacentChannelCount)
        assertEquals(0.5 + 0.5 + 0.25, d.load, 1e-9)
        assertEquals(100 - 12 * 1.25, d.score, 1e-9)
    }

    @Test fun `channels 1, 6 and 11 do not interfere`() {
        val me = ap("Me", channel = 6)
        val all = listOf(me, ap("A", channel = 1), ap("B", channel = 11), ap("C", channel = 3), ap("D", channel = 9))
        val d = CongestionCalculator.calculate(me, all)
        assertEquals(0.0, d.load, 1e-9)
        assertEquals(100.0, d.score, 1e-9)
    }

    @Test fun `5 GHz counts only the same channel`() {
        val me = ap("Me", channel = 36)
        val all = listOf(me, ap("A", channel = 36), ap("B", channel = 40), ap("C", channel = 44))
        val d = CongestionCalculator.calculate(me, all)
        assertEquals(1, d.sameChannelCount)
        assertEquals(0, d.adjacentChannelCount)
        assertEquals(88.0, d.score, 1e-9)
    }

    @Test fun `different bands never interfere`() {
        val me = ap("Me", channel = 6)
        val five = ap("Five", channel = 36)
        val six = ap("Six", channel = 6, band = Band.GHZ_6)
        assertEquals(0.0, CongestionCalculator.calculate(me, listOf(me, five, six)).load, 1e-9)
    }

    @Test fun `APs of the same network are not counted`() {
        val me = ap("Cafe", channel = 36)
        val all = listOf(me, ap("Cafe", channel = 36), ap("Cafe", channel = 36), ap("Other", channel = 36))
        assertEquals(1, CongestionCalculator.calculate(me, all).sameChannelCount)
    }

    @Test fun `hidden APs interfere with each other`() {
        val me = ap(null, channel = 36)
        val all = listOf(me, ap(null, channel = 36))
        assertEquals(1, CongestionCalculator.calculate(me, all).sameChannelCount)
    }

    @Test fun `score never goes below 0`() {
        val me = ap("Me", channel = 1)
        val all = listOf(me) + List(20) { ap("N$it", channel = 1) }
        assertEquals(0.0, CongestionCalculator.calculate(me, all).score, 1e-9)
    }
}
