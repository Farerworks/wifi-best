package io.github.farerworks.wifibest.scoring

/** Converts a centre frequency to a band and channel number (IEEE 802.11 numbering). */
object ChannelMath {

    fun bandOf(frequencyMhz: Int): Band? = when (frequencyMhz) {
        in 2400..2500 -> Band.GHZ_2_4
        in 4900..5924 -> Band.GHZ_5
        in 5925..7125 -> Band.GHZ_6
        else -> null
    }

    fun channelOf(frequencyMhz: Int): Int? = when (bandOf(frequencyMhz)) {
        Band.GHZ_2_4 -> if (frequencyMhz == 2484) 14 else (frequencyMhz - 2407) / 5
        Band.GHZ_5 -> (frequencyMhz - 5000) / 5
        // 5935 MHz is channel 2; every other 6 GHz channel counts from 5950 MHz.
        Band.GHZ_6 -> if (frequencyMhz == 5935) 2 else (frequencyMhz - 5950) / 5
        null -> null
    }
}
