package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Test

class PenaltyTextTest {
    private val ko = PenaltyText.KOREAN
    private val en = PenaltyText.ENGLISH

    @Test fun `weak signal`() {
        assertEquals("신호 약함(-78dBm)", ko.describe(Penalty.WeakSignal(-78, 1.0)))
        assertEquals("Weak signal (-78 dBm)", en.describe(Penalty.WeakSignal(-78, 1.0)))
    }

    @Test fun `channel congestion, same channel only`() {
        assertEquals("채널 혼잡(동일 채널 AP 7개)", ko.describe(Penalty.ChannelCongestion(7, 0, 1.0)))
    }

    @Test fun `channel congestion with adjacent channels`() {
        assertEquals(
            "채널 혼잡(동일 채널 AP 2개, 인접 채널 AP 3개)",
            ko.describe(Penalty.ChannelCongestion(2, 3, 1.0)),
        )
        assertEquals(
            "Busy channel (2 APs on the same channel, 3 on adjacent channels)",
            en.describe(Penalty.ChannelCongestion(2, 3, 1.0)),
        )
    }

    @Test fun `open network`() = assertEquals("암호화 없음(공개망)", ko.describe(Penalty.NoEncryption(1.0)))

    @Test fun `legacy encryption`() =
        assertEquals("구형 암호화(WEP)", ko.describe(Penalty.LegacyEncryption(Security.WEP, 1.0)))

    @Test fun `slow band`() =
        assertEquals("2.4GHz 대역(느리고 간섭 많음)", ko.describe(Penalty.SlowBand(Band.GHZ_2_4, 1.0)))
}
