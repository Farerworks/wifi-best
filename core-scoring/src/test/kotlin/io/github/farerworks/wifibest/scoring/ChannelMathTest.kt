package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChannelMathTest {
    @Test fun `2_4 GHz channels`() {
        assertEquals(1, ChannelMath.channelOf(2412))
        assertEquals(6, ChannelMath.channelOf(2437))
        assertEquals(13, ChannelMath.channelOf(2472))
        assertEquals(14, ChannelMath.channelOf(2484))
        assertEquals(Band.GHZ_2_4, ChannelMath.bandOf(2437))
    }

    @Test fun `5 GHz channels`() {
        assertEquals(36, ChannelMath.channelOf(5180))
        assertEquals(165, ChannelMath.channelOf(5825))
        assertEquals(Band.GHZ_5, ChannelMath.bandOf(5180))
    }

    @Test fun `6 GHz channels`() {
        assertEquals(1, ChannelMath.channelOf(5955))
        assertEquals(2, ChannelMath.channelOf(5935))
        assertEquals(233, ChannelMath.channelOf(7115))
        assertEquals(Band.GHZ_6, ChannelMath.bandOf(5955))
    }

    @Test fun `unknown frequency`() {
        assertNull(ChannelMath.bandOf(60000))
        assertNull(ChannelMath.channelOf(60000))
    }
}
