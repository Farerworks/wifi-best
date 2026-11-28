package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.Band
import io.github.farerworks.wifibest.scoring.ScoredNetwork

@Composable
fun NetworkItem(
    network: ScoredNetwork,
    lastMeasurement: String?,
    betterCandidateHint: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val group = network.group
    val color = scoreColor(network.score)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = if (group.isConnected) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.rank, network.rank),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        networkName(group),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Row(
                    Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BandBadge(network.bestAccessPoint.band)
                    if (group.isConnected) Tag(stringResource(R.string.connected), highlight = true)
                    if (group.apCount > 1) Tag(stringResource(R.string.ap_count, group.apCount))
                    Text(
                        "${group.strongest.rssiDbm} dBm",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LinearProgressIndicator(
                    progress = { (network.breakdown.rssiScore / 100.0).toFloat() },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .widthIn(max = 220.dp)
                        .fillMaxWidth(),
                )
                if (network.penalties.isNotEmpty()) {
                    val text = penaltyText()
                    FlowRow(
                        Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        network.penalties.take(3).forEach { Tag(text.describe(it)) }
                    }
                }
                if (lastMeasurement != null) {
                    Text(
                        lastMeasurement,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (betterCandidateHint) {
                    Text(
                        stringResource(R.string.better_candidate_short),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.semantics {
                    contentDescription = "${network.score}"
                },
            ) {
                Text(
                    "${network.score}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
                Text(stringResource(R.string.score_label), style = MaterialTheme.typography.labelSmall, color = color)
            }
        }
    }
}

@Composable
fun BandBadge(band: Band) {
    val label = when (band) {
        Band.GHZ_2_4 -> "2.4G"
        Band.GHZ_5 -> "5G"
        Band.GHZ_6 -> "6G"
    }
    Surface(
        color = when (band) {
            Band.GHZ_2_4 -> MaterialTheme.colorScheme.surfaceVariant
            Band.GHZ_5 -> MaterialTheme.colorScheme.primaryContainer
            Band.GHZ_6 -> MaterialTheme.colorScheme.tertiaryContainer
        },
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun Tag(text: String, highlight: Boolean = false) {
    Surface(
        color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (highlight) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
