package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scoring.ScoringWeights
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(
    network: ScoredNetwork,
    onDismiss: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        DetailContent(network, actions)
    }
}

/** The sheet's body; internal so screenshot tests can render it without the sheet animation. */
@Composable
internal fun DetailContent(network: ScoredNetwork, actions: @Composable () -> Unit) {
    val b = network.breakdown
    val w = ScoringWeights.DEFAULT
    val group = network.group
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(networkName(group), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            Text(
                "${network.score}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = scoreColor(network.score),
            )
        }
        Spacer(Modifier.height(12.dp))
        actions()

        Section(stringResource(R.string.detail_score_breakdown))
        SubScore(stringResource(R.string.detail_signal), b.rssiScore, w.rssi)
        SubScore(stringResource(R.string.detail_band), b.bandScore, w.band)
        SubScore(stringResource(R.string.detail_congestion), b.congestionScore, w.congestion)
        SubScore(stringResource(R.string.detail_security), b.securityScore, w.security)

        Section(stringResource(R.string.detail_congestion))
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
        )
        Text(
            stringResource(R.string.detail_congestion_basis_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        Section(stringResource(R.string.detail_reasons))
        if (network.penalties.isEmpty()) {
            Text(stringResource(R.string.detail_no_reasons), style = MaterialTheme.typography.bodyMedium)
        } else {
            val text = penaltyText()
            network.penalties.forEach {
                Text("• " + text.describe(it) + "  (−%.1f)".format(it.pointsLost), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Section(stringResource(R.string.detail_access_points))
        group.accessPoints.sortedByDescending { it.rssiDbm }.forEach { ap ->
            val best = ap.bssid == network.bestAccessPoint.bssid
            Column(Modifier.padding(vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(ap.bssid, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
                    if (best) {
                        Spacer(Modifier.padding(start = 8.dp))
                        Tag(stringResource(R.string.detail_best_ap))
                    }
                    if (ap.isConnected) {
                        Spacer(Modifier.padding(start = 8.dp))
                        Tag(stringResource(R.string.connected), highlight = true)
                    }
                }
                Text(
                    stringResource(R.string.detail_ap_line, ap.band.label, "${ap.frequencyMhz} MHz", ap.channel, ap.rssiDbm),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.detail_security_line, ap.security.name),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 8.dp))
    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun SubScore(label: String, score: Double, weight: Double) {
    Text(
        stringResource(R.string.detail_subscore, label, score.roundToInt(), (weight * 100).roundToInt()),
        style = MaterialTheme.typography.bodyMedium,
    )
}
