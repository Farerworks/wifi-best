package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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

/** Speed test result as two big numbers counting up, or the failure message. */
@Composable
private fun SpeedResultBox(result: SpeedResult, previousMbps: Double?) {
    val c = LocalWbColors.current
    if (result.downloadMbps == null && result.pingMs == null) {
        Text(stringResource(R.string.measure_failed), style = MaterialTheme.typography.bodyMedium, color = c.poor)
        return
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.page, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
    Row {
        val mbps = result.downloadMbps
        val shown = remember(result) { Animatable(0f) }
        LaunchedEffect(result) { if (mbps != null) shown.animateTo(mbps.toFloat(), tween(800, easing = FastOutSlowInEasing)) }
        Column(Modifier.weight(1f)) {
            Stat(
                stringResource(R.string.measure_download),
                if (mbps != null) MeasurementText.mbps(shown.value.toDouble()) else stringResource(R.string.measure_unknown),
                "Mbps",
                Modifier,
            )
            if (mbps != null && previousMbps != null && previousMbps > 0) {
                val ratio = mbps / previousMbps
                when {
                    ratio >= 1.1 -> Text(stringResource(R.string.measure_faster), style = MaterialTheme.typography.bodySmall, color = c.good)
                    ratio <= 0.9 -> Text(stringResource(R.string.measure_slower), style = MaterialTheme.typography.bodySmall, color = c.fair)
                }
            }
        }
        Stat(
            stringResource(R.string.measure_upload),
            result.uploadMbps?.let { MeasurementText.mbps(it) } ?: stringResource(R.string.measure_unknown),
            "Mbps",
            Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(12.dp))
    Row {
        Stat(
            stringResource(R.string.measure_latency),
            result.pingMs?.toString() ?: stringResource(R.string.measure_unknown),
            "ms",
            Modifier.weight(1f),
        )
        Stat(
            stringResource(R.string.measure_loaded_latency),
            result.loadedPingMs?.toString() ?: stringResource(R.string.measure_unknown),
            "ms",
            Modifier.weight(1f),
        )
    }
    // What the two latencies mean together, in one line.
    val idle = result.pingMs
    val busy = result.loadedPingMs
    if (idle != null && busy != null) {
        val lags = busy - idle >= io.github.farerworks.wifibest.measure.LAG_UNDER_LOAD_MS
        Text(
            stringResource(if (lags) R.string.measure_lag_yes else R.string.measure_lag_no),
            style = MaterialTheme.typography.titleSmall,
            color = if (lags) c.fair else c.good,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
    }
}

@Composable
private fun Stat(label: String, value: String, unit: String, modifier: Modifier) {
    val c = LocalWbColors.current
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
            Text(" $unit", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 4.dp))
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
        PlaceHistoryList(network, state)
        if (state.placeHistory.none { it.record.ssid == network.group.key }) {
            lastMeasurementText(state.lastMeasurements[network.group.key])?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                Spacer(Modifier.height(12.dp))
            }
        }
        if (network.group.isConnected) {
            state.sessionResult?.takeIf { it.first == network.group.key }?.let { (_, result) ->
                SpeedResultBox(result, state.previousMbps)
                Spacer(Modifier.height(12.dp))
            }
            DataCompareResults(network, state, onOpenWifiSettings)
            // The two tests side by side, each with its time and data cost underneath, instead of
            // two full-width buttons with a paragraph each.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    PrimaryButton(
                        stringResource(if (state.measuring) R.string.measuring else R.string.tool_measure),
                        onClick = { onMeasure(network) },
                        enabled = !state.measuring,
                    )
                    Note(stringResource(R.string.tool_measure_sub))
                }
                Column(Modifier.weight(1f)) {
                    SecondaryButton(
                        stringResource(if (state.comparingWithData) R.string.comparing_short else R.string.compare_data_short),
                        onClick = { onCompareData(network) },
                        enabled = !state.comparingWithData,
                        modifier = Modifier.height(io.github.farerworks.wifibest.ui.theme.Sizes.button),
                    )
                    Note(stringResource(R.string.tool_data_sub))
                }
            }
            if (state.measuring) {
                androidx.compose.material3.LinearProgressIndicator(
                    color = c.accent,
                    trackColor = c.track,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
                state.measurePhase?.let { phase ->
                    Note(
                        when (phase) {
                            io.github.farerworks.wifibest.measure.SpeedPhase.LATENCY -> stringResource(R.string.measuring_latency)
                            io.github.farerworks.wifibest.measure.SpeedPhase.DOWNLOAD -> stringResource(R.string.measuring_download)
                            io.github.farerworks.wifibest.measure.SpeedPhase.UPLOAD -> stringResource(R.string.measuring_upload)
                        },
                    )
                }
            }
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

/** "비슷한 자리 · 85 Mbps · 끊김 없음 · 3일 전", or null when nothing was recorded here before. */
@Composable
fun recallText(recall: io.github.farerworks.wifibest.measure.SeatRecall?, nowMs: Long = System.currentTimeMillis()): String? {
    recall ?: return null
    val r = recall.record
    val parts = mutableListOf(
        recall.seatName?.let { stringResource(R.string.recall_named_seat, it) }
            ?: stringResource(if (recall.similarSeat) R.string.recall_similar_seat else R.string.recall_same_place),
    )
    r.downloadMbps?.let { parts += "${MeasurementText.mbps(it)} Mbps" }
    r.stability?.let { s ->
        parts += if (s.drops == 0) stringResource(R.string.recall_no_drops) else stringResource(R.string.recall_drops, s.drops)
    }
    if (parts.size == 1) return null
    val age = MeasurementText.age(nowMs, r.measuredAtEpochMs)
    parts += when (age.unit) {
        AgeUnit.JUST_NOW -> stringResource(R.string.ago_just_now)
        AgeUnit.MINUTES -> stringResource(R.string.ago_minutes, age.value)
        AgeUnit.HOURS -> stringResource(R.string.ago_hours, age.value)
        AgeUnit.DAYS -> stringResource(R.string.ago_days, age.value)
    }
    return parts.joinToString(" · ")
}

/** Up to three past records of [network] at this place, newest first. */
@Composable
fun PlaceHistoryList(network: ScoredNetwork, state: MainUiState) {
    val c = LocalWbColors.current
    val rows = state.placeHistory.filter { it.record.ssid == network.group.key }.take(3)
    if (rows.isEmpty()) return
    Column {
        Text(stringResource(R.string.place_history_title), style = MaterialTheme.typography.titleSmall, color = c.textSecondary)
        rows.forEach { recallText(it)?.let { t -> Text("• $t", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary) } }
        Spacer(Modifier.height(12.dp))
    }
}
