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
