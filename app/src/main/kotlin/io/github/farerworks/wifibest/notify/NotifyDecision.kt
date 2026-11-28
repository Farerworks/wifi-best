package io.github.farerworks.wifibest.notify

import io.github.farerworks.wifibest.scoring.Comparison
import io.github.farerworks.wifibest.scoring.InternetStatus
import io.github.farerworks.wifibest.scoring.NetworkComparer
import io.github.farerworks.wifibest.scoring.ScoringResult

/** What, if anything, to tell the user from a background check. */
sealed interface NotifyDecision {
    /** Identifies the situation, so the same one is not announced twice in a row. */
    val dedupeKey: String

    data class Better(val comparison: Comparison) : NotifyDecision {
        override val dedupeKey get() = "better:${comparison.current.group.key}->${comparison.best.group.key}"
    }

    data class BadInternet(val connectedKey: String, val connectedName: String?, val status: InternetStatus, val betterName: String?) :
        NotifyDecision {
        override val dedupeKey get() = "internet:$connectedKey:$status"
    }
}

/**
 * Decides whether a background check is worth a notification. Pure logic, so it can be tested.
 *
 * - The connected Wi-Fi has no internet or needs a sign-in: always worth telling.
 * - Another network beats the connected one by at least [MIN_GAP] points: worth telling.
 * - Nothing is repeated within [REPEAT_AFTER_MS] of the same announcement.
 */
object NotifyRules {
    const val MIN_GAP = 10
    const val REPEAT_AFTER_MS = 60 * 60_000L

    fun decide(
        result: ScoringResult,
        internet: InternetStatus?,
        lastKey: String?,
        lastAtMs: Long,
        nowMs: Long,
    ): NotifyDecision? {
        val connected = result.connected ?: return null
        val best = result.networks.first()
        val decision: NotifyDecision? = when {
            internet == InternetStatus.NO_INTERNET || internet == InternetStatus.SIGN_IN_REQUIRED ->
                NotifyDecision.BadInternet(
                    connectedKey = connected.group.key,
                    connectedName = connected.group.ssid,
                    status = internet,
                    betterName = best.takeIf { it != connected }?.group?.ssid,
                )
            best != connected && best.score - connected.score >= MIN_GAP ->
                NotifyDecision.Better(NetworkComparer.compare(best, connected))
            else -> null
        }
        if (decision == null) return null
        if (decision.dedupeKey == lastKey && nowMs - lastAtMs < REPEAT_AFTER_MS) return null
        return decision
    }
}
