package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeAdvisorTest {

    @Test fun `crowded channel 6 is told to move to the quietest of 1 and 11`() {
        val home = ap("Home", -50, channel = 6, connected = true)
        val all = listOf(home) + List(3) { ap("N$it", -60, channel = 6) } + ap("M", -70, channel = 1)
        val tip = HomeAdvisor.advise(home, all).filterIsInstance<HomeTip.ChangeChannel>().single()
        assertEquals(6, tip.from)
        assertEquals(11, tip.to)
        assertEquals(3.0, tip.fromLoad, 1e-9)
        assertEquals(0.0, tip.toLoad, 1e-9)
    }

    @Test fun `no channel tip when the current channel is already quiet`() {
        val home = ap("Home", -50, channel = 1, connected = true)
        val all = listOf(home, ap("N", -60, channel = 6), ap("M", -60, channel = 11))
        assertTrue(HomeAdvisor.advise(home, all).none { it is HomeTip.ChangeChannel })
    }

    @Test fun `5 GHz picks the emptiest non-radar channel`() {
        val home = ap("Home", -50, channel = 36, connected = true)
        val all = listOf(home) + List(2) { ap("N$it", -60, channel = 36) } +
            listOf(40, 44, 48, 149, 153, 157).map { ap("C$it", -70, channel = it) }
        val tip = HomeAdvisor.advise(home, all).filterIsInstance<HomeTip.ChangeChannel>().single()
        assertEquals(161, tip.to)
    }

    @Test fun `own mesh access points do not count as interference`() {
        val home = ap("Home", -50, channel = 6, connected = true)
        val all = listOf(home, ap("Home", -60, channel = 6), ap("Home", -62, channel = 6))
        assertTrue(HomeAdvisor.advise(home, all).none { it is HomeTip.ChangeChannel })
    }

    @Test fun `finds the 5G twin of a 2_4 GHz network`() {
        for (twin in listOf("iptime5G", "iptime_5G", "iptime-5GHz", "IPTIME 5G")) {
            val home = ap("iptime", -50, channel = 1, connected = true)
            val tips = HomeAdvisor.advise(home, listOf(home, ap(twin, -55, channel = 36)))
            assertEquals(twin, tips.filterIsInstance<HomeTip.UseFiveGhz>().single().sibling)
        }
    }

    @Test fun `2_4G suffix is matched too`() {
        val home = ap("Home_2.4G", -50, channel = 1, connected = true)
        val tips = HomeAdvisor.advise(home, listOf(home, ap("Home_5G", -55, channel = 36)))
        assertEquals("Home_5G", tips.filterIsInstance<HomeTip.UseFiveGhz>().single().sibling)
    }

    @Test fun `unrelated 5 GHz network is not a twin`() {
        val home = ap("Home", -50, channel = 1, connected = true)
        assertTrue(HomeAdvisor.advise(home, listOf(home, ap("Neighbour_5G", -55, channel = 36))).none { it is HomeTip.UseFiveGhz })
    }

    @Test fun `weak signal suggests moving closer`() {
        val home = ap("Home", -76, channel = 36, connected = true)
        assertTrue(HomeAdvisor.advise(home, listOf(home)).any { it is HomeTip.MoveCloser })
    }

    @Test fun text() {
        assertEquals(
            "공유기 채널을 6번에서 11번으로 바꾸면 이웃 공유기 간섭이 줄어요 (간섭 3.5 → 0)",
            HomeTipText.KOREAN.describe(HomeTip.ChangeChannel(Band.GHZ_2_4, 6, 11, 3.5, 0.0)),
        )
    }
}
