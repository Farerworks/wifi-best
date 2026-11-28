package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(
    network: ScoredNetwork,
    onDismiss: () -> Unit,
    extra: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
) {
    @Suppress("DEPRECATION") // The replacement is not in every Material 3 version this builds with.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LocalWbColors.current.card,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        DetailContent(network, actions, extra)
    }
}

/** The sheet's body; internal so screenshot tests can render it without the sheet animation. */
@Composable
internal fun DetailContent(network: ScoredNetwork, actions: @Composable () -> Unit, extra: @Composable () -> Unit = {}) {
    val c = LocalWbColors.current
    val b = network.breakdown
    val w = b.weights
    val group = network.group
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
    ) {
        Text(stringResource(R.string.rank, network.rank), style = MaterialTheme.typography.titleSmall, color = c.accent)
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(networkName(group), style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(networkSubtitle(network), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                    if (group.isConnected) {
                        Spacer(Modifier.width(8.dp))
                        Pill(stringResource(R.string.connected), strong = true)
                    }
                }
            }
            ScoreText(network.score, big = true)
        }
        Spacer(Modifier.height(20.dp))
        actions()

        Divider()
        Heading(stringResource(R.string.detail_score_breakdown))
        SubScoreRow(stringResource(R.string.detail_signal), b.rssiScore, w.rssi)
        SubScoreRow(stringResource(R.string.detail_band), b.bandScore, w.band)
        SubScoreRow(stringResource(R.string.detail_congestion), b.congestionScore, w.congestion)
        SubScoreRow(stringResource(R.string.detail_security), b.securityScore, w.security)
        b.stabilityScore?.let {
            val label = stringResource(R.string.stability_title) +
                if (b.stability?.fromHistory == true) " " + stringResource(R.string.history_stability_suffix) else ""
            SubScoreRow(label, it, w.stability)
        }

        val extraShown = network.group.isConnected
        if (extraShown) {
            Divider()
            extra()
        }

        Divider()
        Heading(stringResource(R.string.detail_reasons))
        if (network.penalties.isEmpty()) {
            Text(stringResource(R.string.detail_no_reasons), style = MaterialTheme.typography.bodyMedium, color = c.good)
        } else {
            val text = penaltyText()
            network.penalties.forEach {
                InfoRow(
                    label = text.describe(it),
                    value = stringResource(R.string.points_lost, "%.1f".format(it.pointsLost)),
                    valueColor = c.poor,
                )
            }
        }

        Divider()
        Heading(stringResource(R.string.detail_congestion))
        val load = "%.2f".format(b.congestion.load).trimEnd('0').trimEnd('.')
        Text(
            stringResource(
                R.string.detail_congestion_basis,
                b.congestion.sameChannelCount,
                b.congestion.adjacentChannelCount,
                load,
                b.congestionScore.roundToInt(),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = c.textPrimary,
        )
        Text(
            stringResource(R.string.detail_congestion_basis_note),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(top = 6.dp),
        )

        Divider()
        Heading(stringResource(R.string.detail_access_points_count, group.apCount))
        group.accessPoints.sortedByDescending { it.rssiDbm }.forEach { ap ->
            val tags = buildList {
                if (ap.bssid == network.bestAccessPoint.bssid && group.apCount > 1) add(stringResource(R.string.detail_best_ap))
                if (ap.isConnected) add(stringResource(R.string.connected))
            }
            InfoRow(
                label = stringResource(R.string.detail_ap_label, ap.band.label, ap.channel) +
                    tags.joinToString("") { " · $it" },
                sub = "${ap.bssid} · ${ap.security.name}",
                value = "${ap.rssiDbm}dBm",
            )
        }
    }
}

@Composable
private fun Divider() {
    Spacer(
        Modifier
            .padding(vertical = 20.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalWbColors.current.track),
    )
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = LocalWbColors.current.textPrimary,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun SubScoreRow(label: String, score: Double, weight: Double) {
    InfoRow(
        label = label,
        sub = stringResource(R.string.detail_weight, (weight * 100).roundToInt()),
        value = stringResource(R.string.points, score.roundToInt()),
        valueColor = scoreColor(score.roundToInt()),
    )
}
