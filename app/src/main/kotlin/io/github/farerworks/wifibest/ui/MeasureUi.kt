package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.scoring.ScoredNetwork

/** "지난 실측: 85 Mbps (3일 전)", or null when there is no stored download speed. */
@Composable
fun lastMeasurementText(m: Measurement?, nowMs: Long = System.currentTimeMillis()): String? {
    val mbps = m?.downloadMbps ?: return null
    val age = MeasurementText.age(nowMs, m.measuredAtEpochMs)
    val ago = when (age.unit) {
        AgeUnit.JUST_NOW -> stringResource(R.string.ago_just_now)
        AgeUnit.MINUTES -> stringResource(R.string.ago_minutes, age.value)
        AgeUnit.HOURS -> stringResource(R.string.ago_hours, age.value)
        AgeUnit.DAYS -> stringResource(R.string.ago_days, age.value)
    }
    return stringResource(R.string.last_measured, MeasurementText.mbps(mbps), ago)
}

@Composable
private fun speedResultText(result: SpeedResult): String {
    if (result.downloadMbps == null && result.pingMs == null) return stringResource(R.string.measure_failed)
    val down = result.downloadMbps?.let { MeasurementText.mbps(it) } ?: stringResource(R.string.measure_unknown)
    val ping = result.pingMs?.let { stringResource(R.string.measure_ping, it) } ?: stringResource(R.string.measure_unknown)
    return stringResource(R.string.measure_result, down, ping)
}

/** Buttons at the top of the detail sheet: connect for other networks, speed test for the connected one. */
@Composable
fun DetailActions(
    network: ScoredNetwork,
    state: MainUiState,
    onConnect: () -> Unit,
    onMeasure: (ScoredNetwork) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lastMeasurementText(state.lastMeasurements[network.group.key])?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
        if (network.group.isConnected) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { onMeasure(network) }, enabled = !state.measuring) {
                    Text(stringResource(if (state.measuring) R.string.measuring else R.string.measure_button))
                }
                if (state.measuring) {
                    Spacer(Modifier.width(12.dp))
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }
            Text(
                stringResource(R.string.measure_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.sessionResult?.takeIf { it.first == network.group.key }?.let { (_, result) ->
                Text(speedResultText(result), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            OutlinedButton(onClick = onConnect) { Text(stringResource(R.string.connect_button)) }
            Text(
                stringResource(R.string.connect_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
