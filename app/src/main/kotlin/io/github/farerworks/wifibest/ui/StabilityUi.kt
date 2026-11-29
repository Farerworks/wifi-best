package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.ConnectionMonitor
import io.github.farerworks.wifibest.measure.MonitorState
import io.github.farerworks.wifibest.scoring.Penalty
import io.github.farerworks.wifibest.scoring.ProbeSample
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scoring.StabilityCalculator
import io.github.farerworks.wifibest.scoring.StabilityStats
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import kotlin.math.roundToInt

/** A line of text with its colour. */
data class Note(val text: String, val color: Color)

private fun Penalty.isStability() =
    this is Penalty.FrequentDrops || this is Penalty.LostChecks || this is Penalty.UnsteadyResponse || this is Penalty.SwingingSignal

/** One-line stability status for the connected network, or null for any other network. */
@Composable
fun stabilityNote(network: ScoredNetwork, state: MainUiState): Note? {
    if (!network.group.isConnected || state.monitor.key != network.group.key) return null
    val c = LocalWbColors.current
    val stats = state.stability
    if (stats == null || !stats.isReliable) {
        val left = ((StabilityCalculator.MIN_SAMPLES - (stats?.sampleCount ?: 0)) * ConnectionMonitor.INTERVAL_MS / 1000)
            .coerceAtLeast(1)
        return Note(stringResource(R.string.stability_checking, left), c.textTertiary)
    }
    val worst = network.penalties.firstOrNull { it.isStability() }
    return if (worst != null) {
        Note(penaltyText().describe(worst), if (stats.score < 60) c.poor else c.fair)
    } else {
        Note(stringResource(R.string.stability_ok, stats.windowMinutes.coerceAtMost(minutesWatched(stats))), c.good)
    }
}

private fun minutesWatched(s: StabilityStats) =
    ((s.sampleCount * ConnectionMonitor.INTERVAL_MS + 59_999) / 60_000).toInt().coerceAtLeast(1)

/** Detail-sheet section for the connected network: score, charts and the numbers behind them. */
@Composable
fun StabilitySection(state: MainUiState) {
    val c = LocalWbColors.current
    val stats = state.stability ?: return
    Column {
        Row {
            Text(
                stringResource(R.string.stability_title),
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (stats.isReliable) {
                Text(
                    stringResource(R.string.points, stats.score.roundToInt()),
                    style = MaterialTheme.typography.titleMedium,
                    color = scoreColor(stats.score.roundToInt()),
                )
            }
        }
        Text(
            stringResource(R.string.stability_window, minutesWatched(stats)),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
        )
        // The charts' conclusion in one line, so nobody has to read the bars.
        val minutes = minutesWatched(stats).coerceAtMost(stats.windowMinutes)
        Text(
            if (stats.drops > 0) stringResource(R.string.stability_conclusion_drops, minutes, stats.drops)
            else stringResource(R.string.stability_conclusion_ok, minutes),
            style = MaterialTheme.typography.titleSmall,
            color = if (stats.drops > 0) c.poor else c.good,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(12.dp))

        val now = state.monitor.samples.lastOrNull()?.timeMs ?: 0L
        if (state.monitor.responseCheckAvailable) {
            ChartLabel(stringResource(R.string.stability_chart_response))
            ResponseChart(state.monitor, now)
            Spacer(Modifier.height(12.dp))
        }
        ChartLabel(stringResource(R.string.stability_chart_signal))
        SignalChart(state.monitor, now)
        Spacer(Modifier.height(8.dp))

        InfoRow(
            stringResource(R.string.stability_drops),
            stringResource(R.string.times, stats.drops),
            valueColor = if (stats.drops > 0) c.poor else c.good,
        )
        if (state.monitor.responseCheckAvailable) {
            InfoRow(
                stringResource(R.string.stability_lost),
                "${(stats.lossRate * 100).roundToInt()}%",
                valueColor = if (stats.lossRate >= 0.01) c.poor else c.good,
            )
            InfoRow(
                stringResource(R.string.stability_jitter),
                sub = stringResource(R.string.stability_jitter_sub),
                value = "${stats.jitterMs.roundToInt()}ms",
                valueColor = if (stats.jitterPenalty > 0) c.fair else c.textPrimary,
            )
        }
        InfoRow(
            stringResource(R.string.stability_signal_swing),
            "±${stats.rssiStdDb.roundToInt()}dB",
            valueColor = if (stats.signalPenalty > 0) c.fair else c.textPrimary,
        )
        Text(
            stringResource(
                if (state.monitor.responseCheckAvailable) R.string.stability_how else R.string.stability_how_no_router,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ChartLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = LocalWbColors.current.textSecondary)
    Spacer(Modifier.height(4.dp))
}

private fun xOf(t: Long, now: Long, width: Float) =
    width * (1f - (now - t).toFloat() / StabilityCalculator.WINDOW_MS)

/** Bars of router response time; red full-height bars where no answer came, red lines at drops. */
@Composable
private fun ResponseChart(m: MonitorState, now: Long) {
    val c = LocalWbColors.current
    val answered = m.samples.mapNotNull { it.rttMs }
    val top = maxOf(50, answered.maxOrNull() ?: 0).toFloat()
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(c.page, MaterialTheme.shapes.small),
    ) {
        val barW = (size.width / (StabilityCalculator.WINDOW_MS / ConnectionMonitor.INTERVAL_MS)).coerceAtLeast(2f)
        m.samples.filter { it.probed }.forEach { s: ProbeSample ->
            val x = xOf(s.timeMs, now, size.width)
            val h = if (s.rttMs == null) size.height else (s.rttMs!! / top * size.height).coerceAtLeast(2f)
            drawRect(
                color = if (s.rttMs == null) c.poor else c.accent,
                topLeft = Offset(x - barW, size.height - h),
                size = Size(barW * 0.8f, h),
            )
        }
        m.dropTimesMs.forEach { t ->
            val x = xOf(t, now, size.width)
            drawLine(c.poor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 3f)
        }
    }
}

/** Signal strength over time, -90 dBm at the bottom to -30 dBm at the top; gaps while disconnected. */
@Composable
private fun SignalChart(m: MonitorState, now: Long) {
    val c = LocalWbColors.current
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(c.page, MaterialTheme.shapes.small),
    ) {
        fun y(rssi: Int) = size.height * (1f - ((rssi + 90).coerceIn(0, 60) / 60f))
        val path = Path()
        var penDown = false
        m.samples.forEach { s ->
            val rssi = s.rssiDbm
            if (rssi == null) {
                penDown = false
            } else {
                val x = xOf(s.timeMs, now, size.width)
                if (penDown) path.lineTo(x, y(rssi)) else path.moveTo(x, y(rssi))
                penDown = true
            }
        }
        drawPath(path, c.accent, style = Stroke(width = 4f, cap = StrokeCap.Round))
        m.dropTimesMs.forEach { t ->
            val x = xOf(t, now, size.width)
            drawLine(c.poor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 3f)
        }
    }
}
