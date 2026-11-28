package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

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

/** Speed test result as two big numbers, or the failure message. */
@Composable
private fun SpeedResultBox(result: SpeedResult) {
    val c = LocalWbColors.current
    if (result.downloadMbps == null && result.pingMs == null) {
        Text(stringResource(R.string.measure_failed), style = MaterialTheme.typography.bodyMedium, color = c.poor)
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(c.page, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        Stat(
            stringResource(R.string.measure_download),
            result.downloadMbps?.let { MeasurementText.mbps(it) } ?: stringResource(R.string.measure_unknown),
            "Mbps",
            Modifier.weight(1f),
        )
        Stat(
            stringResource(R.string.measure_latency),
            result.pingMs?.toString() ?: stringResource(R.string.measure_unknown),
            "ms",
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun Stat(label: String, value: String, unit: String, modifier: Modifier) {
    val c = LocalWbColors.current
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
            Text(" $unit", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

/** The sheet's main action: switch to this network, or test the speed of the connected one. */
@Composable
fun DetailActions(
    network: ScoredNetwork,
    state: MainUiState,
    onConnect: () -> Unit,
    onMeasure: (ScoredNetwork) -> Unit,
    onCompareData: (ScoredNetwork) -> Unit = {},
    onOpenWifiSettings: () -> Unit = {},
) {
    val c = LocalWbColors.current
    Column {
        lastMeasurementText(state.lastMeasurements[network.group.key])?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(Modifier.height(12.dp))
        }
        if (network.group.isConnected) {
            state.sessionResult?.takeIf { it.first == network.group.key }?.let { (_, result) ->
                SpeedResultBox(result)
                Spacer(Modifier.height(12.dp))
            }
            PrimaryButton(
                stringResource(if (state.measuring) R.string.measuring else R.string.measure_button),
                onClick = { onMeasure(network) },
                enabled = !state.measuring,
            )
            Note(stringResource(R.string.measure_note))
            Spacer(Modifier.height(12.dp))
            DataCompareBlock(network, state, onCompareData, onOpenWifiSettings)
        } else {
            PrimaryButton(stringResource(R.string.hero_switch), onConnect)
            Note(stringResource(R.string.connect_note))
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = LocalWbColors.current.textTertiary,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
    )
}
