package io.github.farerworks.wifibest.notify

import io.github.farerworks.wifibest.scoring.AccessPoint
import io.github.farerworks.wifibest.scoring.ChannelMath
import io.github.farerworks.wifibest.scoring.InternetStatus
import io.github.farerworks.wifibest.scoring.NetworkScorer
import io.github.farerworks.wifibest.scoring.Security
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotifyRulesTest {
    private var n = 0
    private fun ap(ssid: String, rssi: Int, freq: Int, connected: Boolean = false) = AccessPoint(
        ssid, "aa:bb:cc:dd:ee:%02x".format(n++), rssi, freq, ChannelMath.channelOf(freq)!!, ChannelMath.bandOf(freq)!!,
        Security.WPA2, connected,
    )

    private val now = 10_000_000L
    private val scorer = NetworkScorer()

    @Test fun `big gap notifies`() {
        val r = scorer.score(listOf(ap("Best", -50, 5180), ap("Mine", -72, 2437, connected = true)))
        val d = NotifyRules.decide(r, InternetStatus.OK, null, 0, now)
        assertTrue(d is NotifyDecision.Better)
        assertEquals("better:Mine->Best", d!!.dedupeKey)
    }

    @Test fun `small gap stays quiet`() {
        val r = scorer.score(listOf(ap("Best", -50, 5180), ap("Mine", -52, 5745, connected = true)))
        assertNull(NotifyRules.decide(r, InternetStatus.OK, null, 0, now))
    }

    @Test fun `already on the best stays quiet`() {
        val r = scorer.score(listOf(ap("Mine", -45, 5180, connected = true), ap("Other", -75, 2437)))
        assertNull(NotifyRules.decide(r, InternetStatus.OK, null, 0, now))
    }

    @Test fun `not connected stays quiet`() {
        val r = scorer.score(listOf(ap("A", -45, 5180), ap("B", -75, 2437)))
        assertNull(NotifyRules.decide(r, null, null, 0, now))
    }

    @Test fun `no internet notifies even when connected network is first`() {
        val r = scorer.score(listOf(ap("Mine", -45, 5180, connected = true)))
        val d = NotifyRules.decide(r, InternetStatus.NO_INTERNET, null, 0, now)
        assertTrue(d is NotifyDecision.BadInternet)
    }

    @Test fun `same announcement within an hour is not repeated`() {
        val r = scorer.score(listOf(ap("Best", -50, 5180), ap("Mine", -72, 2437, connected = true)))
        assertNull(NotifyRules.decide(r, InternetStatus.OK, "better:Mine->Best", now - 30 * 60_000L, now))
        assertTrue(NotifyRules.decide(r, InternetStatus.OK, "better:Mine->Best", now - 61 * 60_000L, now) != null)
    }

    @Test fun `a different situation is announced right away`() {
        val r = scorer.score(listOf(ap("Best", -50, 5180), ap("Mine", -72, 2437, connected = true)))
        assertTrue(NotifyRules.decide(r, InternetStatus.OK, "better:Elsewhere->X", now - 60_000L, now) != null)
    }
}
