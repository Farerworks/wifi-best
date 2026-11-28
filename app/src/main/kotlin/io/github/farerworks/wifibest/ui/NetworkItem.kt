package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.clickable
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
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** "5GHz · AP 3개 · -52dBm" */
@Composable
fun networkSubtitle(network: ScoredNetwork): String {
    val parts = mutableListOf(network.bestAccessPoint.band.label)
    if (network.group.apCount > 1) parts += stringResource(R.string.ap_count, network.group.apCount)
    parts += "${network.group.strongest.rssiDbm}dBm"
    return parts.joinToString(" · ")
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
) {
    val c = LocalWbColors.current
    val group = network.group
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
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
        ScoreText(network.score)
    }
}

@Composable
fun ScoreText(score: Int, big: Boolean = false) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            "$score",
            style = if (big) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleLarge,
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
