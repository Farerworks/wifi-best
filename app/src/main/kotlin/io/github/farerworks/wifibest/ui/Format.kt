package io.github.farerworks.wifibest.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.NetworkGroup
import io.github.farerworks.wifibest.scoring.PenaltyText
import io.github.farerworks.wifibest.ui.theme.LocalScoreColors

@Composable
fun scoreColor(score: Int): Color {
    val c = LocalScoreColors.current
    return when {
        score >= 75 -> c.good
        score >= 50 -> c.fair
        else -> c.poor
    }
}

@Composable
fun networkName(group: NetworkGroup): String =
    group.ssid?.takeUnless { it.isBlank() } ?: stringResource(R.string.hidden_network)

/** Korean is the default; English only when the phone is set to English, matching values-en. */
@Composable
fun penaltyText(): PenaltyText {
    val lang = LocalConfiguration.current.locales[0].language
    return if (lang == "en") PenaltyText.ENGLISH else PenaltyText.KOREAN
}

@Composable
fun ageText(ageMs: Long): String {
    val seconds = (ageMs / 1000).toInt()
    return when {
        seconds < 2 -> stringResource(R.string.age_just_now)
        seconds < 60 -> stringResource(R.string.age_seconds, seconds)
        else -> stringResource(R.string.age_minutes, seconds / 60)
    }
}

fun mmss(ms: Long): String {
    val total = ((ms + 999) / 1000).toInt()
    return "%d:%02d".format(total / 60, total % 60)
}

/** The word and the "what you can do" line for a score; the same three bands everywhere. */
data class Grade(val word: String, val use: String)

@Composable
fun scoreGrade(score: Int): Grade = when {
    score >= 75 -> Grade(stringResource(R.string.grade_good), stringResource(R.string.use_good))
    score >= 50 -> Grade(stringResource(R.string.grade_fair), stringResource(R.string.use_fair))
    else -> Grade(stringResource(R.string.grade_poor), stringResource(R.string.use_poor))
}

/** Signal strength (sub-score 0-100) as a word, so lists do not need dBm. */
@Composable
fun signalWord(rssiScore: Double): String = stringResource(
    when {
        rssiScore >= 75 -> R.string.signal_great
        rssiScore >= 50 -> R.string.signal_good
        rssiScore >= 25 -> R.string.signal_fair
        else -> R.string.signal_weak
    },
)

/** How much a part counts, in words instead of "비중 45%". */
@Composable
fun impactWord(weight: Double): String = stringResource(
    when {
        weight >= 0.3 -> R.string.impact_big
        weight >= 0.15 -> R.string.impact_mid
        else -> R.string.impact_small
    },
)
