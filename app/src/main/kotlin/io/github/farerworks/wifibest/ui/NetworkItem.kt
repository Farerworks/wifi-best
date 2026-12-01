package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scoring.Penalty
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.ScoreBig
import io.github.farerworks.wifibest.ui.theme.ScoreSmall

/** "5GHz · 신호 좋음 · 공유기 3대": words, not dBm; the numbers stay in the detail sheet. */
@Composable
fun networkSubtitle(network: ScoredNetwork): String {
    val parts = mutableListOf(network.bestAccessPoint.band.label, signalWord(network.breakdown.rssiScore))
    if (network.group.apCount > 1) parts += stringResource(R.string.ap_count, network.group.apCount)
    return parts.joinToString(" · ")
}

/** Up to two short tags for a list row: what stands out about this network. */
@Composable
fun summaryChips(network: ScoredNetwork): List<Pair<String, androidx.compose.ui.graphics.Color?>> {
    val c = LocalWbColors.current
    val b = network.breakdown
    val tags = mutableListOf<Pair<String, androidx.compose.ui.graphics.Color?>>()
    if (network.group.lookalike) tags += stringResource(R.string.chip_lookalike) to c.poor
    if (network.penalties.any { it is Penalty.FrequentDrops || it is Penalty.LostChecks }) tags += stringResource(R.string.chip_unsteady) to c.poor
    when {
        network.group.lookalike -> Unit
        network.penalties.any { it is Penalty.NoEncryption } -> tags += stringResource(R.string.chip_open) to c.fair
        network.penalties.any { it is Penalty.LegacyEncryption } -> tags += stringResource(R.string.chip_weak_security) to c.fair
    }
    if (b.bandScore >= 80 && b.rssiScore >= 50) tags += stringResource(R.string.chip_fast) to null
    if (b.congestionScore >= 80) tags += stringResource(R.string.chip_quiet) to null
    return tags.take(2)
}

/** One row of the ranked list: signal bars, name, details on the left; score on the right. */
@Composable
fun NetworkRow(
    network: ScoredNetwork,
    lastMeasurement: String?,
    betterCandidateHint: Boolean,
    onClick: () -> Unit,
    /** Stability status, shown for the connected network. */
    stability: Note? = null,
    modifier: Modifier = Modifier,
    /** Opens the Wi-Fi panel; shown as a small "바꾸기" under the score of a network you are not on. */
    onSwitch: (() -> Unit)? = null,
) {
    val c = LocalWbColors.current
    val group = network.group
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${network.rank}",
            style = MaterialTheme.typography.titleSmall,
            color = c.textTertiary,
            modifier = Modifier.width(22.dp),
        )
        SignalBars(network.breakdown.rssiScore)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    networkName(group),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (group.isConnected) Pill(stringResource(R.string.connected), strong = true)
            }
            Text(networkSubtitle(network), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            val chips = summaryChips(network)
            if (chips.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 3.dp)) {
                    chips.forEach { (text, color) -> Chip(text, color) }
                }
            }
            if (stability != null) {
                Text(stability.text, style = MaterialTheme.typography.bodySmall, color = stability.color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val note = when {
                betterCandidateHint -> stringResource(R.string.better_candidate_short)
                lastMeasurement != null -> lastMeasurement
                network.penalties.isNotEmpty() -> penaltyText().describe(network.penalties.first())
                else -> null
            }
            if (note != null) {
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (betterCandidateHint) c.fair else c.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            ScoreText(network.score)
            // Never offered for a possible fake.
            if (onSwitch != null && !group.isConnected && !group.lookalike) {
                Text(
                    stringResource(R.string.switch_short),
                    style = MaterialTheme.typography.labelMedium,
                    color = c.accentText,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(c.accentSoft)
                        .clickable(onClick = onSwitch)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/**
 * "지금 연결된 와이파이" with its name and score at the top of the list; tap for its details.
 * Says so plainly when the phone is on no Wi-Fi.
 */
@Composable
fun ConnectedStrip(connected: ScoredNetwork?, onOpen: () -> Unit) {
    val c = LocalWbColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(c.card)
            .clickable(enabled = connected != null, onClick = onOpen)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LineIcon(WifiIcon, tint = if (connected != null) c.accentText else c.textTertiary, size = 22.dp)
        Spacer(Modifier.width(14.dp))
        if (connected == null) {
            Text(stringResource(R.string.not_connected), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        } else {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.connected_now_label), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                Text(
                    networkName(connected.group),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            ScoreText(connected.score)
        }
    }
}

@Composable
fun ScoreText(score: Int, big: Boolean = false) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            "$score",
            style = if (big) ScoreBig else ScoreSmall,
            color = scoreColor(score),
        )
        Text(
            stringResource(R.string.score_label),
            style = if (big) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
            color = scoreColor(score),
            modifier = Modifier.padding(start = 2.dp, bottom = if (big) 6.dp else 3.dp),
        )
    }
}
