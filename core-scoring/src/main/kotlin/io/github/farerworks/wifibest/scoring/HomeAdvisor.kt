package io.github.farerworks.wifibest.scoring

/** One piece of advice for whoever owns the router the phone is connected to. */
sealed interface HomeTip {
    /** Another channel has less interference from the neighbours. */
    data class ChangeChannel(val band: Band, val from: Int, val to: Int, val fromLoad: Double, val toLoad: Double) : HomeTip

    /** The same router also broadcasts a 5 GHz network under a related name. */
    data class UseFiveGhz(val sibling: String) : HomeTip

    /** The signal is weak where the phone is. */
    data class MoveCloser(val rssiDbm: Int) : HomeTip
}

/**
 * Advice about the connected network for the person who owns its router: which channel would be
 * quieter, whether a faster 5 GHz twin exists, and whether the signal is simply too weak here.
 */
object HomeAdvisor {
    /** The three non-overlapping 2.4 GHz channels. */
    val CHANNELS_2_4 = listOf(1, 6, 11)

    /** 5 GHz channels without radar checks (DFS), usable everywhere including Korea. */
    val CHANNELS_5 = listOf(36, 40, 44, 48, 149, 153, 157, 161)

    /** Suggest a channel only if it removes at least this much interference (one same-channel AP). */
    const val MIN_LOAD_GAIN = 1.0

    const val WEAK_DBM = -70

    fun advise(connected: AccessPoint, all: List<AccessPoint>): List<HomeTip> {
        val tips = mutableListOf<HomeTip>()
        channelTip(connected, all)?.let { tips += it }
        fiveGhzSibling(connected, all)?.let { tips += HomeTip.UseFiveGhz(it) }
        if (connected.rssiDbm <= WEAK_DBM) tips += HomeTip.MoveCloser(connected.rssiDbm)
        return tips
    }

    private fun channelTip(connected: AccessPoint, all: List<AccessPoint>): HomeTip.ChangeChannel? {
        val candidates = when (connected.band) {
            Band.GHZ_2_4 -> CHANNELS_2_4
            Band.GHZ_5 -> CHANNELS_5
            Band.GHZ_6 -> return null
        }
        val current = CongestionCalculator.calculate(connected, all).load
        val best = candidates
            .filter { it != connected.channel }
            .map { ch -> ch to CongestionCalculator.calculate(connected.copy(channel = ch), all).load }
            .minByOrNull { it.second } ?: return null
        return if (current - best.second >= MIN_LOAD_GAIN) {
            HomeTip.ChangeChannel(connected.band, connected.channel, best.first, current, best.second)
        } else {
            null
        }
    }

    /**
     * Many routers broadcast "Name" on 2.4 GHz and "Name_5G" (or "Name5G", "Name-5GHz") on 5 GHz.
     * Matches names that share the base once a 5G suffix is removed.
     */
    private fun fiveGhzSibling(connected: AccessPoint, all: List<AccessPoint>): String? {
        if (connected.band != Band.GHZ_2_4) return null
        val base = baseName(connected.ssid ?: return null)
        return all.firstOrNull { ap ->
            ap.band != Band.GHZ_2_4 && ap.ssid != null && ap.ssid != connected.ssid && baseName(ap.ssid) == base
        }?.ssid
    }

    private val suffix = Regex("""[\s_\-.]*(5\s?g(hz)?|5\.0\s?g?)$""", RegexOption.IGNORE_CASE)
    private val suffix24 = Regex("""[\s_\-.]*(2\.?4\s?g(hz)?)$""", RegexOption.IGNORE_CASE)

    private fun baseName(ssid: String) = ssid.trim().replace(suffix, "").replace(suffix24, "").lowercase()
}

/** Turns home tips into short sentences. */
interface HomeTipText {
    fun describe(tip: HomeTip): String

    companion object {
        val KOREAN: HomeTipText = KoreanHomeTipText
        val ENGLISH: HomeTipText = EnglishHomeTipText
    }
}

private fun load(v: Double) = "%.2f".format(java.util.Locale.ROOT, v).trimEnd('0').trimEnd('.')

private object KoreanHomeTipText : HomeTipText {
    override fun describe(tip: HomeTip): String = when (tip) {
        is HomeTip.ChangeChannel ->
            "공유기 채널을 ${tip.from}번에서 ${tip.to}번으로 바꾸면 이웃 공유기 간섭이 줄어요 (간섭 ${load(tip.fromLoad)} → ${load(tip.toLoad)})"
        is HomeTip.UseFiveGhz -> "같은 공유기의 5GHz 와이파이(${tip.sibling})에 연결하면 더 빨라요"
        is HomeTip.MoveCloser -> "여기서는 신호가 약해요(${tip.rssiDbm}dBm). 공유기를 집 가운데로 옮기거나 가까이에서 써 보세요"
    }
}

private object EnglishHomeTipText : HomeTipText {
    override fun describe(tip: HomeTip): String = when (tip) {
        is HomeTip.ChangeChannel ->
            "Switch the router from channel ${tip.from} to ${tip.to} for less interference from neighbours (${load(tip.fromLoad)} → ${load(tip.toLoad)})"
        is HomeTip.UseFiveGhz -> "Join the same router's 5 GHz network (${tip.sibling}) for more speed"
        is HomeTip.MoveCloser -> "The signal is weak here (${tip.rssiDbm} dBm). Move the router to the middle of the home or sit closer"
    }
}
