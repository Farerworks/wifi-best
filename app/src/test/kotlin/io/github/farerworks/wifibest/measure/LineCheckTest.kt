package io.github.farerworks.wifibest.measure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LineCheckTest {
    private fun samples(vararg ms: Int?) = ms.mapIndexed { i, v -> LineSample(i * 500L, v) }

    @Test fun steadyFastLineIsGoodForEverything() {
        val s = LineCheck.summarize(samples(*Array(60) { 20 + it % 3 }))
        assertEquals(21, s.medianMs)
        assertEquals(LineVerdict.GOOD, s.verdict)
        assertEquals(Fit.GOOD, s.call)
        assertEquals(Fit.GOOD, s.game)
        assertEquals(Fit.GOOD, s.video)
        assertEquals(0, s.lost)
    }

    @Test fun wobblyLineIsOkForCallsButNotGames() {
        // Alternating 40 / 90 ms: 50 ms wobble.
        val s = LineCheck.summarize(samples(*Array(60) { if (it % 2 == 0) 40 else 90 }))
        assertEquals(LineVerdict.OK, s.verdict)
        assertEquals(Fit.SOMETIMES, s.call)
        assertEquals(Fit.BAD, s.game)
        assertEquals(Fit.GOOD, s.video)
    }

    @Test fun dropsMakeCallsBad() {
        // 6 of 60 lost = 10 %.
        val s = LineCheck.summarize(samples(*Array(60) { if (it % 10 == 0) null else 30 }))
        assertEquals(6, s.lost)
        assertEquals(10.0, s.lossPercent, 0.01)
        assertEquals(LineVerdict.POOR, s.verdict)
        assertEquals(Fit.BAD, s.call)
        assertEquals(Fit.SOMETIMES, s.video)
    }

    @Test fun noAnswersMeansNoInternet() {
        val s = LineCheck.summarize(samples(null, null, null))
        assertEquals(LineVerdict.NO_INTERNET, s.verdict)
        assertNull(s.medianMs)
    }

    @Test fun wifiStandardsMapToGenerations() {
        assertEquals(0, ConnectionDetails.generationOf(1))
        assertEquals(4, ConnectionDetails.generationOf(4))
        assertEquals(5, ConnectionDetails.generationOf(5))
        assertEquals(6, ConnectionDetails.generationOf(6))
        assertEquals(7, ConnectionDetails.generationOf(8))
        assertNull(ConnectionDetails.generationOf(0))
        assertEquals(true, ConnectionDetails.isOld(4))
        assertEquals(false, ConnectionDetails.isOld(5))
    }
}
