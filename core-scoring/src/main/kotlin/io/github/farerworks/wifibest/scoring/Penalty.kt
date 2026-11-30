package io.github.farerworks.wifibest.scoring

/**
 * One reason a network lost points. Holds data only; [PenaltyText] turns it into words, so the
 * same penalty can be shown in Korean or English.
 *
 * [pointsLost] is how many points of the final score this reason cost, used to show the most
 * important reasons first.
 */
sealed interface Penalty {
    val pointsLost: Double

    data class WeakSignal(val rssiDbm: Int, override val pointsLost: Double) : Penalty

    data class SlowBand(val band: Band, override val pointsLost: Double) : Penalty

    data class ChannelCongestion(
        val sameChannelCount: Int,
        val adjacentChannelCount: Int,
        override val pointsLost: Double,
    ) : Penalty

    data class NoEncryption(override val pointsLost: Double) : Penalty

    data class LegacyEncryption(val security: Security, override val pointsLost: Double) : Penalty

    /** The connection dropped [count] times in the last [minutes] minutes. */
    data class FrequentDrops(val count: Int, val minutes: Int, override val pointsLost: Double, val past: Boolean = false) : Penalty

    /** [percent] of checks to the router got no answer. */
    data class LostChecks(val percent: Int, override val pointsLost: Double, val past: Boolean = false) : Penalty

    /** Response time jumped by [jitterMs] on average between checks. */
    data class UnsteadyResponse(val jitterMs: Int, override val pointsLost: Double, val past: Boolean = false) : Penalty

    /** The connected Wi-Fi does not reach the internet. */
    data class NoInternet(override val pointsLost: Double) : Penalty

    /** The connected Wi-Fi needs a sign-in page first. */
    data class SignInRequired(override val pointsLost: Double) : Penalty

    /** An open copy of a password-protected network's name; it may be a fake. */
    data class Lookalike(override val pointsLost: Double) : Penalty

    /** The signal swung by about [stdDb] dB. */
    data class SwingingSignal(val stdDb: Int, override val pointsLost: Double, val past: Boolean = false) : Penalty
}

/** Turns penalties into short user-facing text. */
interface PenaltyText {
    fun describe(penalty: Penalty): String

    companion object {
        val KOREAN: PenaltyText = KoreanPenaltyText
        val ENGLISH: PenaltyText = EnglishPenaltyText
    }
}

private object KoreanPenaltyText : PenaltyText {
    override fun describe(penalty: Penalty): String = when (penalty) {
        is Penalty.WeakSignal -> "신호 약함(${penalty.rssiDbm}dBm)"
        is Penalty.SlowBand -> "${penalty.band.label} 대역(느리고 간섭 많음)"
        is Penalty.ChannelCongestion -> buildString {
            append("채널 혼잡(동일 채널 AP ${penalty.sameChannelCount}개")
            if (penalty.adjacentChannelCount > 0) append(", 인접 채널 AP ${penalty.adjacentChannelCount}개")
            append(")")
        }
        is Penalty.NoEncryption -> "암호화 없음(공개망)"
        is Penalty.LegacyEncryption -> "구형 암호화(${penalty.security.name})"
        is Penalty.FrequentDrops ->
            if (penalty.past) "지난번 끊김(${penalty.minutes}분간 ${penalty.count}번)" else "끊김(최근 ${penalty.minutes}분간 ${penalty.count}번)"
        is Penalty.LostChecks -> (if (penalty.past) "지난번 " else "") + "응답 없음(${penalty.percent}%)"
        is Penalty.UnsteadyResponse -> (if (penalty.past) "지난번 " else "") + "응답 속도 들쭉날쭉(평균 ${penalty.jitterMs}ms 차이)"
        is Penalty.SwingingSignal -> (if (penalty.past) "지난번 " else "") + "신호 흔들림(±${penalty.stdDb}dB)"
        is Penalty.NoInternet -> "인터넷 안 됨"
        is Penalty.SignInRequired -> "로그인 필요(공공와이파이 등)"
        is Penalty.Lookalike -> "가짜 의심(같은 이름에 잠금 있는 와이파이가 따로 있음)"
    }
}

private object EnglishPenaltyText : PenaltyText {
    override fun describe(penalty: Penalty): String = when (penalty) {
        is Penalty.WeakSignal -> "Weak signal (${penalty.rssiDbm} dBm)"
        is Penalty.SlowBand -> "${penalty.band.label} band (slower, more interference)"
        is Penalty.ChannelCongestion -> buildString {
            append("Busy channel (${penalty.sameChannelCount} APs on the same channel")
            if (penalty.adjacentChannelCount > 0) append(", ${penalty.adjacentChannelCount} on adjacent channels")
            append(")")
        }
        is Penalty.NoEncryption -> "No encryption (open network)"
        is Penalty.LegacyEncryption -> "Outdated encryption (${penalty.security.name})"
        is Penalty.FrequentDrops -> (if (penalty.past) "Last visit: " else "") + "Dropped ${penalty.count} times in ${penalty.minutes} min"
        is Penalty.LostChecks -> (if (penalty.past) "Last visit: " else "") + "No response (${penalty.percent}%)"
        is Penalty.UnsteadyResponse -> (if (penalty.past) "Last visit: " else "") + "Unsteady response (±${penalty.jitterMs} ms)"
        is Penalty.SwingingSignal -> (if (penalty.past) "Last visit: " else "") + "Signal swings (±${penalty.stdDb} dB)"
        is Penalty.NoInternet -> "No internet"
        is Penalty.SignInRequired -> "Sign-in required (public Wi-Fi etc.)"
        is Penalty.Lookalike -> "Possible fake (a locked Wi-Fi uses the same name)"
    }
}
