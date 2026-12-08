package io.github.farerworks.wifibest.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.Fit
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit
import io.github.farerworks.wifibest.measure.SpeedHeadline
import io.github.farerworks.wifibest.measure.SpeedPhase
import io.github.farerworks.wifibest.measure.SpeedProgress
import io.github.farerworks.wifibest.measure.SpeedRank
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.measure.SpeedUse
import io.github.farerworks.wifibest.measure.SpeedVerdict
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.Pretendard
import kotlin.math.max

/** About how long the full test takes: response ~1 s, download up to 8 s, upload up to 6 s. */
private const val TEST_SECONDS = 15

/** What the speed test page shows: a test running, a result, or neither yet. */
data class SpeedUi(
    val running: Boolean = false,
    val progress: SpeedProgress? = null,
    val wave: List<Float> = emptyList(),
    val elapsedMs: Long = 0,
    val result: SpeedResult? = null,
)

/** This network's earlier tests, to say faster or slower. */
data class SpeedPast(
    val previousMbps: Double? = null,
    val previousAtMs: Long? = null,
    /** Every stored download speed of this network, the new result included once it is stored. */
    val allMbps: List<Double> = emptyList(),
)

/** The speed test page from the app state: the ring meter for the connected network. */
@Composable
fun SpeedTestPage(state: MainUiState, network: ScoredNetwork, onStart: () -> Unit, onStop: () -> Unit) {
    val key = network.group.key
    // Tick while running so the time left counts down between progress updates.
    var nowTick by remember { mutableStateOf(android.os.SystemClock.elapsedRealtime()) }
    LaunchedEffect(state.measuring) {
        while (state.measuring) {
            nowTick = android.os.SystemClock.elapsedRealtime()
            kotlinx.coroutines.delay(500)
        }
    }
    val haptics = LocalHapticFeedback.current
    var wasRunning by remember { mutableStateOf(false) }
    LaunchedEffect(state.measuring) {
        if (wasRunning && !state.measuring && state.sessionResult != null) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        wasRunning = state.measuring
    }
    val ui = SpeedUi(
        running = state.measuring,
        progress = state.measureProgress,
        wave = state.measureWave,
        elapsedMs = state.measureStartedAt?.let { nowTick - it } ?: 0,
        result = state.sessionResult?.takeIf { it.first == key }?.second,
    )
    val past = SpeedPast(
        previousMbps = state.previousMbps.takeIf { ui.result != null } ?: state.lastMeasurements[key]?.downloadMbps,
        previousAtMs = state.previousAtMs.takeIf { ui.result != null } ?: state.lastMeasurements[key]?.measuredAtEpochMs,
        allMbps = state.records.filter { it.ssid == key }.mapNotNull { it.downloadMbps },
    )
    val band = (network.group.accessPoints.firstOrNull { it.isConnected } ?: network.bestAccessPoint).band.label
    SpeedTestContent(networkName(network.group), band, ui, past, onStart, onStop)
}

@Composable
fun SpeedTestContent(
    name: String,
    band: String?,
    ui: SpeedUi,
    past: SpeedPast,
    onStart: () -> Unit,
    onStop: () -> Unit,
    nowMs: Long = System.currentTimeMillis(),
) {
    val c = LocalWbColors.current
    val result = ui.result.takeIf { !ui.running }
    val failed = result != null && result.downloadMbps == null && result.pingMs == null
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WbCard(padding = 20.dp) {
            if (ui.running) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { (ui.elapsedMs / (TEST_SECONDS * 1000f)).coerceIn(0f, 1f) },
                    color = c.accent,
                    trackColor = c.track,
                    drawStopIndicator = {},
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                )
                Spacer(Modifier.height(12.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    listOfNotNull(name, band).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                val right = when {
                    ui.running -> stringResource(R.string.speed_left, max(1, TEST_SECONDS - (ui.elapsedMs / 1000).toInt()))
                    result != null -> stringResource(R.string.ago_just_now)
                    past.previousMbps != null -> stringResource(R.string.speed_last, MeasurementText.mbps(past.previousMbps))
                    else -> null
                }
                right?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { RingMeter(ui, result, failed) }
            if (ui.running && ui.wave.size >= 2) {
                Spacer(Modifier.height(12.dp))
                Wave(ui.wave, if (ui.progress?.phase == SpeedPhase.UPLOAD) c.accentText.copy(alpha = 0.6f) else c.accent)
            }
            Spacer(Modifier.height(16.dp))
            PartCells(ui, result)
            if (result != null) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = c.track)
                Spacer(Modifier.height(16.dp))
                if (failed) {
                    Text(stringResource(R.string.speed_failed), style = MaterialTheme.typography.titleMedium, color = c.poor)
                    Text(
                        stringResource(result.failure?.let(::failureText) ?: R.string.measure_failed),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                } else {
                    Verdict(result)
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = c.track)
                    Spacer(Modifier.height(16.dp))
                    Compared(result, past, nowMs)
                }
            }
        }
        if (result != null && !failed && result.loadedPingMs != null) Details(result)
        when {
            ui.running -> SecondaryButton(stringResource(R.string.speed_stop), onStop, Modifier.fillMaxWidth().height(io.github.farerworks.wifibest.ui.theme.Sizes.button))
            result != null -> SecondaryButton(stringResource(R.string.speed_again), onStart, Modifier.fillMaxWidth().height(io.github.farerworks.wifibest.ui.theme.Sizes.button))
            else -> {
                PrimaryButton(stringResource(R.string.speed_start), onStart)
                Text(
                    stringResource(R.string.speed_start_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** The ring: a full circle filled by speed on a log scale, with the number in the middle. */
@Composable
private fun RingMeter(ui: SpeedUi, result: SpeedResult?, failed: Boolean) {
    val c = LocalWbColors.current
    val phase = ui.progress?.phase
    val upload = ui.running && phase == SpeedPhase.UPLOAD
    val value: Double? = when {
        ui.running && phase == SpeedPhase.DOWNLOAD -> ui.progress?.liveMbps
        upload -> ui.progress?.liveMbps
        result != null -> result.downloadMbps
        else -> null
    }
    val fraction by animateFloatAsState(SpeedVerdict.ringFraction(value), tween(250), label = "ring")
    val arc = if (upload) c.accentText.copy(alpha = 0.6f) else c.accent
    val latency = ui.running && (phase == null || phase == SpeedPhase.LATENCY)
    val spin by rememberInfiniteTransition(label = "spin").animateFloat(
        0f, 360f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "spin",
    )
    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(200.dp)) {
            val stroke = 14.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(c.track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            if (latency) {
                drawArc(c.accent, spin - 90f, 40f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            } else if (fraction > 0f) {
                drawArc(arc, -90f, 360f * fraction, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            // Marks at 1, 10, 100 and 1000 Mbps, just inside the ring.
            val r = size.width / 2
            val markR = r - stroke - 6.dp.toPx()
            SpeedVerdict.ringMarks.forEach { f ->
                val a = Math.toRadians((360.0 * f) - 90.0)
                drawCircle(c.textTertiary, 1.5.dp.toPx(), Offset(r + markR * Math.cos(a).toFloat(), r + markR * Math.sin(a).toFloat()))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when {
                latency -> Text(
                    stringResource(R.string.speed_latency_running),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = c.textPrimary,
                )
                failed -> Text(stringResource(R.string.speed_failed), style = MaterialTheme.typography.titleMedium, color = c.poor)
                value == null && !ui.running -> {
                    Text("–", style = TextStyle(fontFamily = Pretendard, fontSize = 32.sp, fontWeight = FontWeight.Bold), color = c.textTertiary)
                    Text("Mbps", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                else -> {
                    Text(
                        stringResource(if (upload) R.string.speed_up_label else R.string.speed_down_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                    Text(
                        value?.let { MeasurementText.mbps(it) } ?: "–",
                        style = TextStyle(fontFamily = Pretendard, fontSize = 56.sp, fontWeight = FontWeight.Bold, lineHeight = 60.sp, fontFeatureSettings = "tnum"),
                        color = c.textPrimary,
                    )
                    Text("Mbps", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
            }
        }
    }
}

/** The current part's speed over time, as a filled line. */
@Composable
private fun Wave(points: List<Float>, color: Color) {
    val c = LocalWbColors.current
    Canvas(Modifier.fillMaxWidth().height(40.dp)) {
        val top = max(points.max(), 1f)
        fun at(i: Int) = Offset(size.width * i / (points.size - 1), size.height * (1f - points[i] / top * 0.9f))
        val line = Path().apply { points.indices.forEach { i -> if (i == 0) moveTo(at(i).x, at(i).y) else lineTo(at(i).x, at(i).y) } }
        val fill = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(fill, color.copy(alpha = 0.12f))
        drawPath(line, color, style = Stroke(2.dp.toPx()))
        drawLine(c.track, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
    }
}

/** Response, download and upload, filled in as each part finishes; the running part is outlined. */
@Composable
private fun PartCells(ui: SpeedUi, result: SpeedResult?) {
    val p = ui.progress
    val ping = result?.pingMs ?: p?.pingMs
    val down = result?.downloadMbps ?: p?.downloadMbps
    val up = result?.uploadMbps
    val active = if (ui.running) p?.phase ?: SpeedPhase.LATENCY else null
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Cell(stringResource(R.string.speed_ping), ping?.toString(), "ms", active == SpeedPhase.LATENCY, Modifier.weight(1f))
        Cell(
            stringResource(R.string.speed_down), (if (active == SpeedPhase.DOWNLOAD) p?.liveMbps else down)?.let { MeasurementText.mbps(it) },
            "Mbps", active == SpeedPhase.DOWNLOAD, Modifier.weight(1f),
        )
        Cell(
            stringResource(R.string.speed_up), (if (active == SpeedPhase.UPLOAD) p?.liveMbps else up)?.let { MeasurementText.mbps(it) },
            "Mbps", active == SpeedPhase.UPLOAD, Modifier.weight(1f),
        )
    }
}

@Composable
private fun Cell(label: String, value: String?, unit: String, active: Boolean, modifier: Modifier) {
    val c = LocalWbColors.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .clip(shape)
            .background(c.page)
            .then(if (active) Modifier.border(1.5.dp, c.accent, shape) else Modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value ?: "–",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                color = if (value == null) c.textTertiary else c.textPrimary,
            )
            if (value != null) {
                Text(" $unit", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
    }
}

/** "4K 영상과 영상통화도 OK예요" and a chip for each everyday use. */
@Composable
private fun Verdict(result: SpeedResult) {
    val c = LocalWbColors.current
    Text(
        stringResource(
            when (SpeedVerdict.headline(result)) {
                SpeedHeadline.UHD_AND_CALL -> R.string.speed_head_uhd_call
                SpeedHeadline.UHD -> R.string.speed_head_uhd
                SpeedHeadline.CALL -> R.string.speed_head_call
                SpeedHeadline.HD -> R.string.speed_head_hd
                SpeedHeadline.CHAT -> R.string.speed_head_chat
                SpeedHeadline.NONE -> R.string.speed_head_none
            },
        ),
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = c.textPrimary,
    )
    Spacer(Modifier.height(10.dp))
    val uses = SpeedVerdict.uses(result)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SpeedUse.entries.forEach { use ->
            val fit = uses[use] ?: Fit.BAD
            val label = stringResource(
                when (use) {
                    SpeedUse.CHAT -> R.string.speed_use_chat
                    SpeedUse.HD -> R.string.speed_use_hd
                    SpeedUse.CALL -> R.string.speed_use_call
                    SpeedUse.UHD -> R.string.speed_use_uhd
                    SpeedUse.GAME -> R.string.speed_use_game
                },
            )
            val mark = when (fit) {
                Fit.GOOD -> "✓"
                Fit.SOMETIMES -> "△"
                Fit.BAD -> "✕"
            }
            Text(
                "$mark $label",
                style = MaterialTheme.typography.labelMedium,
                color = if (fit == Fit.GOOD) c.accentText else c.textSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (fit == Fit.GOOD) c.accentSoft else c.page)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}

/** Against the previous test of this network: one line, two bars, and the rank among all tests. */
@Composable
private fun Compared(result: SpeedResult, past: SpeedPast, nowMs: Long) {
    val c = LocalWbColors.current
    val now = result.downloadMbps
    val before = past.previousMbps
    val change = SpeedVerdict.change(now, before)
    if (now == null || before == null || change == null) {
        Text(stringResource(R.string.speed_first), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        return
    }
    val diff = MeasurementText.mbps(kotlin.math.abs(now - before))
    Text(
        when (change) {
            1 -> stringResource(R.string.speed_faster_by, diff)
            -1 -> stringResource(R.string.speed_slower_by, diff)
            else -> stringResource(R.string.speed_same)
        },
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = c.textPrimary,
    )
    Spacer(Modifier.height(8.dp))
    val top = max(now, before)
    val beforeLabel = past.previousAtMs?.let { ago(it, nowMs) } ?: stringResource(R.string.speed_before)
    CompareBar(beforeLabel, before, (before / top).toFloat(), c.textTertiary)
    Spacer(Modifier.height(6.dp))
    CompareBar(stringResource(R.string.speed_now), now, (now / top).toFloat(), c.accent)
    SpeedVerdict.rank(now, past.allMbps)?.let { rank ->
        Text(
            when (rank) {
                SpeedRank.FASTEST -> stringResource(R.string.speed_rank_fastest, past.allMbps.size)
                SpeedRank.ABOVE_AVERAGE -> stringResource(R.string.speed_rank_above)
                SpeedRank.BELOW_AVERAGE -> stringResource(R.string.speed_rank_below)
            },
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun CompareBar(label: String, mbps: Double, fraction: Float, color: Color) {
    val c = LocalWbColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.width(76.dp), maxLines = 1)
        Box(Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(c.track)) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0.02f, 1f)).height(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        }
        Text(
            "${MeasurementText.mbps(mbps)} Mbps",
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = c.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(76.dp),
        )
    }
}

/** "자세히 · 많이 쓸 때 응답 48 ms", opening to what it means. */
@Composable
private fun Details(result: SpeedResult) {
    val c = LocalWbColors.current
    var open by rememberSaveable { mutableStateOf(false) }
    val busy = result.loadedPingMs ?: return
    WbCard(padding = 16.dp) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.speed_details, busy), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f))
            Text(if (open) "▴" else "▾", color = c.textTertiary)
        }
        if (open) {
            val idle = result.pingMs
            val lags = idle != null && busy - idle >= io.github.farerworks.wifibest.measure.LAG_UNDER_LOAD_MS
            Text(
                stringResource(if (lags) R.string.measure_lag_yes else R.string.measure_lag_no),
                style = MaterialTheme.typography.bodySmall,
                color = if (lags) c.fair else c.textSecondary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun ago(atMs: Long, nowMs: Long): String {
    val age = MeasurementText.age(nowMs, atMs)
    return when (age.unit) {
        AgeUnit.JUST_NOW -> stringResource(R.string.ago_just_now)
        AgeUnit.MINUTES -> stringResource(R.string.ago_minutes, age.value)
        AgeUnit.HOURS -> stringResource(R.string.ago_hours, age.value)
        AgeUnit.DAYS -> stringResource(R.string.ago_days, age.value)
    }
}
