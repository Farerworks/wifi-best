package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InternetStatusTest {
    private val scorer = NetworkScorer()

    @Test fun `no internet caps the score at 10 and ranks last`() {
        val r = scorer.score(
            listOf(ap("Strong", -40, channel = 36, connected = true), ap("Weak", -80, channel = 36)),
            internet = mapOf("Strong" to InternetStatus.NO_INTERNET),
        )
        val strong = r.networks.single { it.group.ssid == "Strong" }
        assertEquals(10, strong.score)
        assertEquals("Weak", r.networks.first().group.ssid)
        assertTrue(strong.penalties.first() is Penalty.NoInternet)
    }

    @Test fun `sign-in page costs 15 points`() {
        val r = scorer.score(listOf(ap("Public", -40, channel = 36, connected = true)), internet = mapOf("Public" to InternetStatus.SIGN_IN_REQUIRED))
        assertEquals(94 - 15, r.networks.single().score)
    }

    @Test fun `working internet changes nothing`() {
        val r = scorer.score(listOf(ap("Home", -40, channel = 36, connected = true)), internet = mapOf("Home" to InternetStatus.OK))
        assertEquals(94, r.networks.single().score)
        assertTrue(r.networks.single().penalties.isEmpty())
    }

    @Test fun `comparison names no internet first`() {
        val r = scorer.score(
            listOf(ap("Best", -55, channel = 36), ap("Mine", -45, channel = 149, connected = true)),
            internet = mapOf("Mine" to InternetStatus.NO_INTERNET),
        )
        val c = NetworkComparer.compare(r.networks.first(), r.connected!!)
        assertTrue(c.bestIsBetter.first() is Difference.CurrentInternet)
        assertEquals("지금 와이파이는 인터넷이 안 돼요", DifferenceText.KOREAN.describe(c.bestIsBetter.first(), "지금"))
    }

    @Test fun `penalty text`() {
        assertEquals("인터넷 안 됨", PenaltyText.KOREAN.describe(Penalty.NoInternet(1.0)))
        assertEquals("로그인 필요(공공와이파이 등)", PenaltyText.KOREAN.describe(Penalty.SignInRequired(1.0)))
    }
}
