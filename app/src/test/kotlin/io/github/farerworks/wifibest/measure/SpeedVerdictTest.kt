package io.github.farerworks.wifibest.measure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedVerdictTest {
    @Test fun fastLineIsGoodFor4kAndCalls() {
        val r = SpeedResult(downloadMbps = 89.0, pingMs = 23, uploadMbps = 31.0, loadedPingMs = 48)
        assertEquals(SpeedHeadline.UHD_AND_CALL, SpeedVerdict.headline(r))
        assertEquals(Fit.GOOD, SpeedVerdict.uses(r)[SpeedUse.GAME])
    }

    @Test fun lagUnderLoadMakesCallsAndGamesUnsure() {
        val r = SpeedResult(downloadMbps = 40.0, pingMs = 30, uploadMbps = 10.0, loadedPingMs = 200)
        assertEquals(Fit.SOMETIMES, SpeedVerdict.uses(r)[SpeedUse.CALL])
        assertEquals(Fit.SOMETIMES, SpeedVerdict.uses(r)[SpeedUse.GAME])
        assertEquals(SpeedHeadline.UHD, SpeedVerdict.headline(r))
    }

    @Test fun slowUploadStopsCalls() {
        val r = SpeedResult(downloadMbps = 8.0, pingMs = 40, uploadMbps = 1.0)
        assertEquals(Fit.BAD, SpeedVerdict.uses(r)[SpeedUse.CALL])
        assertEquals(SpeedHeadline.HD, SpeedVerdict.headline(r))
    }

    @Test fun nearlyNothing() {
        assertEquals(SpeedHeadline.NONE, SpeedVerdict.headline(SpeedResult(downloadMbps = 0.4, pingMs = 300)))
        assertEquals(SpeedHeadline.CHAT, SpeedVerdict.headline(SpeedResult(downloadMbps = 2.0, pingMs = 300)))
    }

    @Test fun ringIsLogScale() {
        assertEquals(0f, SpeedVerdict.ringFraction(null))
        assertEquals(1f, SpeedVerdict.ringFraction(1000.0), 0.001f)
        assertTrue(SpeedVerdict.ringFraction(100.0) in 0.6f..0.7f)
    }

    @Test fun changeAndRank() {
        assertEquals(1, SpeedVerdict.change(89.0, 77.0))
        assertEquals(0, SpeedVerdict.change(80.0, 77.0))
        assertEquals(-1, SpeedVerdict.change(50.0, 77.0))
        assertNull(SpeedVerdict.rank(89.0, listOf(77.0, 89.0)))
        assertEquals(SpeedRank.FASTEST, SpeedVerdict.rank(89.0, listOf(77.0, 60.0, 89.0)))
        assertEquals(SpeedRank.BELOW_AVERAGE, SpeedVerdict.rank(40.0, listOf(77.0, 60.0, 40.0)))
    }

    @Test fun seatLevelsAndTrend() {
        assertEquals(5, SeatSignal.level(-50))
        assertEquals(4, SeatSignal.level(-60))
        assertEquals(3, SeatSignal.level(-70))
        assertEquals(2, SeatSignal.level(-75))
        assertEquals(1, SeatSignal.level(-85))
        assertEquals(SeatSignal.Trend.UP, SeatSignal.trend(listOf(-70, -71, -69, -64, -63, -62)))
        assertEquals(SeatSignal.Trend.DOWN, SeatSignal.trend(listOf(-60, -61, -60, -66, -67, -68)))
        assertEquals(SeatSignal.Trend.SAME, SeatSignal.trend(listOf(-60, -62, -61, -61, -60, -62)))
        assertEquals(SeatSignal.Trend.SAME, SeatSignal.trend(listOf(-60, -50)))
    }

    @Test fun bestIgnoresOneLuckyReading() {
        // One -45 among -70s averages out; the steady -58 stretch at the end is the best.
        val (best, ago) = SeatSignal.best(listOf(-70, -70, -45, -70, -70, -58, -58, -58, -66))!!
        assertEquals(-58, best)
        assertEquals(1, ago)
    }
}
