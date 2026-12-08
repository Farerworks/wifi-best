package io.github.farerworks.wifibest.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.SpotCheck
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.measure.SeatSignal
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** Readings arrive every 2 seconds. */
private const val READING_SECONDS = 2

/** The seat finder from the app state: the connected network's live signal and this visit's spot tests. */
@Composable
fun SeatFinderPage(state: MainUiState, onCheck: () -> Unit, onName: (Int, String) -> Unit) {
    val rssi = state.monitor.samples.mapNotNull { it.rssiDbm }
    val haptics = LocalHapticFeedback.current
    val level = SeatSignal.smoothed(rssi)?.let(SeatSignal::level)
    val best = SeatSignal.best(rssi)
    var lastLevel by remember { mutableStateOf<Int?>(null) }
    var lastBest by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(level, best?.first) {
        val newBest = best != null && best.second == 0 && lastBest != null && best.first > lastBest!!
        when {
            // A new best: two short taps.
            newBest -> {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                kotlinx.coroutines.delay(120)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            // One more bar: one short tap. Getting worse stays quiet, or walking would buzz all the time.
            level != null && lastLevel != null && level > lastLevel!! -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        lastLevel = level
        if (best != null) lastBest = best.first
    }
    SeatFinderContent(
        name = state.monitor.key?.takeIf { rssi.isNotEmpty() },
        rssi = rssi,
        spots = state.spotChecks,
        checking = state.spotChecking,
        onCheck = onCheck,
        onName = onName,
    )
}

@Composable
fun SeatFinderContent(
    name: String?,
    rssi: List<Int>,
    spots: List<SpotCheck>,
    checking: Boolean,
    onCheck: () -> Unit,
    onName: (Int, String) -> Unit,
) {
    val c = LocalWbColors.current
    val now = SeatSignal.smoothed(rssi)
    val level = now?.let(SeatSignal::level)
    val color = level?.let { levelColor(it) }
    val tint by animateColorAsState(
        if (color == null) c.card else color.copy(alpha = 0.10f).compositeOver(c.card),
        tween(300),
        label = "seatTint",
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(tint)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(name ?: "", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            Spacer(Modifier.height(16.dp))
            Bars(level ?: 0, color ?: c.track)
            Spacer(Modifier.height(16.dp))
            if (now == null || level == null) {
                Text(
                    stringResource(R.string.seat_finder_need_wifi),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textSecondary,
                )
                return@Column
            }
            Text(
                stringResource(levelWord(level)),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                color = c.textPrimary,
            )
            Spacer(Modifier.height(6.dp))
            val best = SeatSignal.best(rssi)
            val atBest = best != null && rssi.size >= 3 && now >= best.first
            val trend = SeatSignal.trend(rssi)
            Text(
                when {
                    atBest -> stringResource(R.string.seat_at_best)
                    trend == SeatSignal.Trend.UP -> stringResource(R.string.seat_up)
                    trend == SeatSignal.Trend.DOWN -> stringResource(R.string.seat_down)
                    else -> stringResource(R.string.seat_same)
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = when {
                    atBest || trend == SeatSignal.Trend.UP -> c.accentText
                    trend == SeatSignal.Trend.DOWN -> c.textSecondary
                    else -> c.textTertiary
                },
            )
            Spacer(Modifier.height(18.dp))
            Strip(now, best?.first)
            if (best != null && !atBest) {
                Text(
                    stringResource(R.string.seat_best_was, stringResource(levelWord(SeatSignal.level(best.first))), best.second * READING_SECONDS),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
        if (now != null) {
            RawSignal(rssi)
            SecondaryButton(
                stringResource(if (checking) R.string.seat_checking else R.string.seat_check),
                onCheck,
                Modifier.fillMaxWidth().height(io.github.farerworks.wifibest.ui.theme.Sizes.button),
                enabled = !checking,
            )
            Text(
                stringResource(R.string.seat_check_note),
                style = MaterialTheme.typography.bodySmall,
                color = c.textTertiary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        if (spots.isNotEmpty()) Spots(spots, onName)
    }
}

/** Five bars of rising height; as many lit as the signal step. */
@Composable
private fun Bars(lit: Int, color: Color, modifier: Modifier = Modifier, tallest: androidx.compose.ui.unit.Dp = 96.dp, barWidth: androidx.compose.ui.unit.Dp = 28.dp, gap: androidx.compose.ui.unit.Dp = 8.dp) {
    val c = LocalWbColors.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.Bottom) {
        for (i in 1..5) {
            val on by animateColorAsState(if (i <= lit) color else c.track, tween(200), label = "bar$i")
            Box(
                Modifier
                    .width(barWidth)
                    .height(tallest * (0.28f + 0.18f * (i - 1)))
                    .clip(RoundedCornerShape(barWidth / 4))
                    .background(on),
            )
        }
    }
}

/** Weak to great, with a dot for now and a star for the best so far. */
@Composable
private fun Strip(now: Int, best: Int?) {
    val c = LocalWbColors.current
    // A thick strip, filled in full colour up to "now" and faded beyond, so it reads like a level
    // at arm's length; a big knob for now and a star above it for the best so far.
    val stripH = 18.dp
    val knob = 30.dp
    val starRow = 22.dp
    val pos by androidx.compose.animation.core.animateFloatAsState(SeatSignal.strip(now), tween(300), label = "strip")
    Column(Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(starRow + knob)) {
            val w = maxWidth
            val stripTop = starRow + (knob - stripH) / 2
            val gradient = Brush.horizontalGradient(listOf(c.poor, c.fair, c.good))
            Box(
                Modifier
                    .offset(y = stripTop)
                    .fillMaxWidth()
                    .height(stripH)
                    .clip(RoundedCornerShape(stripH / 2))
                    .background(gradient),
            ) {
                // Fade the part past "now".
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth((1f - pos).coerceIn(0f, 1f))
                        .height(stripH)
                        .background(c.card.copy(alpha = 0.72f)),
                )
            }
            if (best != null) {
                Text(
                    "★",
                    color = c.accentText,
                    fontSize = 20.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.offset(x = w * SeatSignal.strip(best) - 10.dp, y = 0.dp),
                )
            }
            Box(
                Modifier
                    .offset(x = (w * pos - knob / 2).coerceIn(0.dp, w - knob), y = starRow)
                    .size(knob)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(c.card)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(c.textPrimary),
            )
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Text(stringResource(R.string.seat_strip_weak), style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.weight(1f))
            Text(stringResource(R.string.seat_strip_great), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
    }
}

/** The dBm number and the last two minutes, folded away for people who want them. */
@Composable
private fun RawSignal(rssi: List<Int>) {
    val c = LocalWbColors.current
    var open by rememberSaveable { mutableStateOf(false) }
    WbCard(padding = 16.dp) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.seat_raw), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(1f))
            Text(if (open) "▴" else "▾", color = c.textTertiary)
        }
        if (!open) return@WbCard
        Spacer(Modifier.height(10.dp))
        Text("${rssi.last()} dBm", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
        Spacer(Modifier.height(8.dp))
        val recent = rssi.takeLast(60)
        Canvas(Modifier.fillMaxWidth().height(60.dp).background(c.page, MaterialTheme.shapes.small)) {
            if (recent.size < 2) return@Canvas
            fun y(r: Int) = size.height * (1f - ((r + 90).coerceIn(0, 60) / 60f))
            val path = Path()
            recent.forEachIndexed { i, s ->
                val x = size.width * i / (recent.size - 1).toFloat()
                if (i == 0) path.moveTo(x, y(s)) else path.lineTo(x, y(s))
            }
            drawPath(path, c.accentText, style = Stroke(width = 4f))
        }
        Text(stringResource(R.string.seat_finder_note), style = MaterialTheme.typography.bodySmall, color = c.textTertiary, modifier = Modifier.padding(top = 8.dp))
    }
}

/** This visit's "test here" results; the fastest gets a star, and a tap names a spot. */
@Composable
private fun Spots(spots: List<SpotCheck>, onName: (Int, String) -> Unit) {
    val c = LocalWbColors.current
    var naming by remember { mutableStateOf<SpotCheck?>(null) }
    val fastest = spots.filter { it.downloadMbps != null }.maxByOrNull { it.downloadMbps!! }
    WbCard(padding = 16.dp) {
        @Composable fun label(s: SpotCheck) = s.name ?: stringResource(R.string.seat_spot_default, s.number)
        if (fastest != null && spots.size >= 3) {
            Text(
                stringResource(R.string.seat_spots_best, label(fastest), MeasurementText.mbps(fastest.downloadMbps!!)),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.textPrimary,
            )
            Spacer(Modifier.height(4.dp))
        }
        Text(stringResource(R.string.seat_spots, spots.size), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        spots.forEachIndexed { i, s ->
            if (i > 0) HorizontalDivider(color = c.track)
            Row(
                Modifier.fillMaxWidth().clickable { naming = s }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        (if (s == fastest) "★ " else "") + label(s),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (s == fastest) FontWeight.SemiBold else FontWeight.Normal),
                        color = c.textPrimary,
                    )
                    if (s.name == null) Text(stringResource(R.string.seat_spot_tap), style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                }
                s.rssiDbm?.let { Bars(SeatSignal.level(it), levelColor(SeatSignal.level(it)), Modifier.padding(end = 12.dp), tallest = 18.dp, barWidth = 5.dp, gap = 2.dp) }
                Text(
                    s.downloadMbps?.let { "${MeasurementText.mbps(it)} Mbps" + (s.pingMs?.let { p -> " · ${p}ms" } ?: "") }
                        ?: stringResource(R.string.seat_spot_failed),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (s.downloadMbps == null) c.textTertiary else c.textPrimary,
                )
            }
        }
    }
    naming?.let { spot ->
        var text by remember(spot.number) { mutableStateOf(spot.name ?: "") }
        AlertDialog(
            onDismissRequest = { naming = null },
            title = { Text(stringResource(R.string.seat_spot_name_title)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(30) },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.seat_placeholder)) },
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        stringResource(R.string.seat_presets).split('|').forEach { preset ->
                            val picked = text == preset
                            Text(
                                preset,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (picked) c.onAccent else c.accentText,
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .background(if (picked) c.accent else c.accentSoft)
                                    .clickable { text = preset }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { onName(spot.number, text); naming = null }) { Text(stringResource(R.string.seat_save)) } },
            dismissButton = { TextButton(onClick = { naming = null }) { Text(stringResource(android.R.string.cancel)) } },
        )
    }
}

@Composable
private fun levelColor(level: Int): Color {
    val c = LocalWbColors.current
    return when {
        level >= 4 -> c.good
        level == 3 -> c.fair
        else -> c.poor
    }
}

private fun levelWord(level: Int) = when (level) {
    5 -> R.string.seat_level_5
    4 -> R.string.seat_level_4
    3 -> R.string.seat_level_3
    2 -> R.string.seat_level_2
    else -> R.string.seat_level_1
}
