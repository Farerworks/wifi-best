package io.github.farerworks.wifibest.advanced

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.AccessPoint
import io.github.farerworks.wifibest.scoring.Band
import io.github.farerworks.wifibest.ui.BlueTextButton
import io.github.farerworks.wifibest.ui.SectionTitle
import io.github.farerworks.wifibest.ui.WbCard
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** Tools for people who want more than the score: the channel picture and a live signal meter. */
@Composable
fun AdvancedScreen(state: MainUiState, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val c = LocalWbColors.current
    Box(
        Modifier
            .fillMaxSize()
            .background(c.page)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BlueTextButton(stringResource(R.string.back), onBack, icon = Icons.AutoMirrored.Rounded.ArrowBack)
            Text(stringResource(R.string.advanced_title), style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)

            SeatFinder(state)

            SectionTitle(stringResource(R.string.channel_graph_title))
            ChannelSection(state)
        }
    }
}

/** The channel graph card: band switch, one-line conclusion, the hills and how to read them. */
@Composable
private fun ChannelSection(state: MainUiState) {
    val c = LocalWbColors.current
    var band by rememberSaveable { mutableStateOf(Band.GHZ_2_4) }
    WbCard {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Band.entries.forEach { b ->
                val selected = b == band
                Text(
                    b.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) c.onAccent else c.textSecondary,
                    modifier = Modifier
                        .background(if (selected) c.accent else c.page, MaterialTheme.shapes.small)
                        .clickable { band = b }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        val aps = state.result?.networks?.flatMap { it.group.accessPoints }.orEmpty().filter { it.band == band }
        if (aps.isEmpty()) {
            Text(stringResource(R.string.channel_graph_empty), style = MaterialTheme.typography.bodyMedium, color = c.textTertiary)
        } else {
            ChannelConclusion(aps, band)
            Spacer(Modifier.height(8.dp))
            ChannelGraph(aps, band)
        }
        Text(
            stringResource(R.string.channel_graph_note),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** Channels worth suggesting: the three that do not overlap on 2.4 GHz, the common ones elsewhere. */
private fun candidates(band: Band) = when (band) {
    Band.GHZ_2_4 -> listOf(1, 6, 11)
    Band.GHZ_5 -> listOf(36, 40, 44, 48, 149, 153, 157, 161)
    Band.GHZ_6 -> listOf(5, 21, 37, 53, 69, 85, 101, 117)
}

/**
 * How busy a channel is: each access point counts by how close it sits, weighted by signal so a
 * faint far-away router matters less. On 2.4 GHz, channels within 4 of each other overlap.
 */
internal fun channelLoad(channel: Int, aps: List<AccessPoint>, band: Band): Double = aps.sumOf { ap ->
    val gap = kotlin.math.abs(ap.channel - channel)
    val overlap = if (band == Band.GHZ_2_4) (1.0 - gap / 5.0).coerceAtLeast(0.0) else if (gap < 4) 1.0 else 0.0
    val strength = ((ap.rssiDbm + 95).coerceIn(0, 65)) / 65.0
    overlap * (0.3 + 0.7 * strength)
}

/** The graph's conclusion in one line: the least busy channel, compared with the connected one. */
@Composable
private fun ChannelConclusion(aps: List<AccessPoint>, band: Band) {
    val c = LocalWbColors.current
    val connected = aps.firstOrNull { it.isConnected }
    // Leave the connected router itself out, so its own signal does not make its channel look busy.
    val others = aps.filter { it.bssid != connected?.bssid }
    val best = candidates(band).minByOrNull { channelLoad(it, others, band) } ?: return
    val text = when {
        connected == null -> stringResource(R.string.channel_conclusion_quiet, best)
        connected.channel == best ||
            channelLoad(connected.channel, others, band) <= channelLoad(best, others, band) + 0.3 ->
            stringResource(R.string.channel_conclusion_best, connected.channel)
        else -> stringResource(R.string.channel_conclusion_move, best, connected.channel)
    }
    Text(text, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
}

/** Channel range drawn for each band: 2.4 GHz 1-14, 5 GHz 36-165, 6 GHz 1-233. */
private fun rangeOf(band: Band) = when (band) {
    Band.GHZ_2_4 -> -2..16
    Band.GHZ_5 -> 30..170
    Band.GHZ_6 -> -2..236
}

/** Half a 20 MHz channel, in channel numbers (channels are 5 MHz apart on every band). */
@Suppress("UNUSED_PARAMETER")
private fun halfWidth(band: Band) = 2f

/**
 * Each access point drawn as a hill centred on its channel, height = signal. Overlapping hills
 * on 2.4 GHz show interference at a glance; the connected one is drawn in the accent colour.
 */
@Composable
private fun ChannelGraph(aps: List<AccessPoint>, band: Band) {
    val c = LocalWbColors.current
    val measurer = rememberTextMeasurer()
    val range = rangeOf(band)
    val palette = listOf(Color(0xFF8E9AAF), Color(0xFF9FB3C8), Color(0xFFA8B5A2), Color(0xFFC0A9BD), Color(0xFFB8A99A))
    val labelStyle = TextStyle(fontSize = 9.sp, color = c.textSecondary)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(c.page, MaterialTheme.shapes.small),
    ) {
        val bottom = size.height - 18.dp.toPx()
        fun x(ch: Float) = size.width * (ch - range.first) / (range.last - range.first).toFloat()
        fun y(rssi: Int) = bottom * (1f - ((rssi + 95).coerceIn(0, 65) / 65f))

        // Axis labels: 1/6/11 on 2.4 GHz, a few anchors elsewhere.
        val ticks = when (band) {
            Band.GHZ_2_4 -> listOf(1, 6, 11, 14)
            Band.GHZ_5 -> listOf(36, 52, 100, 149, 165)
            Band.GHZ_6 -> listOf(1, 65, 129, 193, 233)
        }
        ticks.forEach { t ->
            val layout = measurer.measure(t.toString(), labelStyle)
            drawText(layout, topLeft = Offset(x(t.toFloat()) - layout.size.width / 2f, bottom + 4.dp.toPx()))
        }

        // Name only the connected network and the three strongest, so labels do not pile up.
        val labelled = (aps.sortedByDescending { it.rssiDbm }.take(3) + aps.filter { it.isConnected }).map { it.bssid }.toSet()
        aps.sortedBy { it.rssiDbm }.forEachIndexed { i, ap ->
            val color = if (ap.isConnected) c.accentText else palette[i % palette.size]
            val left = x(ap.channel - halfWidth(band))
            val right = x(ap.channel + halfWidth(band))
            val top = y(ap.rssiDbm)
            val path = Path().apply {
                moveTo(left, bottom)
                cubicTo(left + (right - left) * 0.15f, top, right - (right - left) * 0.15f, top, right, bottom)
            }
            drawPath(path, color.copy(alpha = 0.18f))
            drawPath(path, color, style = Stroke(width = if (ap.isConnected) 4f else 2f))
            if (ap.bssid !in labelled) return@forEachIndexed
            val name = (ap.ssid ?: "?").take(12)
            val layout = measurer.measure(name, labelStyle.copy(color = if (ap.isConnected) c.accentText else c.textSecondary))
            drawText(layout, topLeft = Offset((x(ap.channel.toFloat()) - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width), (top - layout.size.height - 2f).coerceAtLeast(0f)))
        }
    }
}

/**
 * "Find a better seat": the connected network's signal, big and live (read every 2 seconds
 * without scanning), with its recent trend. Walk around and watch the number.
 */
@Composable
private fun SeatFinder(state: MainUiState) {
    val c = LocalWbColors.current
    SectionTitle(stringResource(R.string.seat_finder_title))
    val samples = state.monitor.samples.filter { it.rssiDbm != null }
    val now = samples.lastOrNull()?.rssiDbm
    val level = now?.let { meterLevel(it) }
    val haptics = LocalHapticFeedback.current
    var lastLevel by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(level) {
        val before = lastLevel
        if (level != null && before != null && level > before) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        lastLevel = level
    }
    val tint by animateColorAsState(
        if (now == null) c.card else meterColor(now).copy(alpha = 0.12f).compositeOver(c.card),
        tween(300),
        label = "seat",
    )
    Column(
        Modifier
            .fillMaxWidth()
            .background(tint, MaterialTheme.shapes.large)
            .padding(20.dp),
    ) {
        if (state.monitor.key == null || now == null) {
            Text(stringResource(R.string.seat_finder_need_wifi), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            return@Column
        }
        val best = samples.takeLast(60).maxOf { it.rssiDbm!! }
        Text(state.monitor.key, style = MaterialTheme.typography.titleSmall, color = c.textSecondary)
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$now", style = MaterialTheme.typography.displaySmall.copy(fontSize = 56.sp), color = meterColor(now))
            Text(" dBm", style = MaterialTheme.typography.titleMedium, color = c.textSecondary, modifier = Modifier.padding(bottom = 10.dp))
        }
        Text(stringResource(meterWord(now)), style = MaterialTheme.typography.titleMedium, color = meterColor(now))
        Text(stringResource(R.string.seat_finder_best, best), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
        Spacer(Modifier.height(12.dp))
        val recent = samples.takeLast(60)
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(c.page, MaterialTheme.shapes.small),
        ) {
            if (recent.size < 2) return@Canvas
            fun y(r: Int) = size.height * (1f - ((r + 90).coerceIn(0, 60) / 60f))
            val path = Path()
            recent.forEachIndexed { i, s ->
                val x = size.width * i / (recent.size - 1).toFloat()
                if (i == 0) path.moveTo(x, y(s.rssiDbm!!)) else path.lineTo(x, y(s.rssiDbm!!))
            }
            drawPath(path, c.accentText, style = Stroke(width = 4f))
        }
        Text(
            stringResource(R.string.seat_finder_note),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun meterColor(rssi: Int): Color {
    val c = LocalWbColors.current
    return when {
        rssi >= -55 -> c.good
        rssi >= -70 -> c.fair
        else -> c.poor
    }
}

/** 0 (weak) to 3 (great), the same steps as [meterWord]. */
private fun meterLevel(rssi: Int) = when {
    rssi >= -55 -> 3
    rssi >= -67 -> 2
    rssi >= -75 -> 1
    else -> 0
}

private fun meterWord(rssi: Int) = when {
    rssi >= -55 -> R.string.meter_great
    rssi >= -67 -> R.string.meter_good
    rssi >= -75 -> R.string.meter_fair
    else -> R.string.meter_poor
}

/** The tools tab: the connected Wi-Fi on top, then the tools as cards; each opens its own page with a back button. */
@Composable
fun ToolsScreen(
    state: MainUiState,
    compare: @Composable () -> Unit = {},
    // Tablets and phones without a SIM cannot compare, so the card is hidden there.
    hasMobileData: Boolean = io.github.farerworks.wifibest.measure.DataComparer.hasMobileData(androidx.compose.ui.platform.LocalContext.current),
    measure: @Composable () -> Unit,
) {
    val c = LocalWbColors.current
    var tool by rememberSaveable { mutableStateOf<String?>(null) }
    if (tool != null) BackHandler { tool = null }
    val scroll = rememberScrollState()
    Column(
        Modifier
            .fillMaxSize()
            .background(c.page)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val title = when (tool) {
            "measure" -> R.string.tool_measure
            "data" -> R.string.tool_data
            "seat" -> R.string.seat_finder_title
            "channel" -> R.string.channel_graph_title
            "line" -> R.string.tool_line
            "info" -> R.string.info_title
            else -> R.string.tab_tools
        }
        val back: (() -> Unit)? = if (tool != null) {
            { tool = null }
        } else {
            null
        }
        io.github.farerworks.wifibest.ui.WbTopBar(stringResource(title), scrolled = scroll.value > 0, onBack = back)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (tool) {
                "measure" -> WbCard { measure() }
                "data" -> compare()
                "seat" -> {
                    // Walking around with the phone: keep the screen on while this page is open.
                    val view = androidx.compose.ui.platform.LocalView.current
                    androidx.compose.runtime.DisposableEffect(Unit) {
                        view.keepScreenOn = true
                        onDispose { view.keepScreenOn = false }
                    }
                    SeatFinder(state)
                }
                "channel" -> ChannelSection(state)
                "line" -> io.github.farerworks.wifibest.ui.LineCheckPage(state)
                "info" -> io.github.farerworks.wifibest.ui.ConnectionInfoPage(state)
                else -> {
                    val connected = state.result?.connected
                    // The connected Wi-Fi as a card that opens its details, with the last speed test
                    // of it, so the tab answers "what am I on and how fast was it" at a glance.
                    if (connected != null) {
                        io.github.farerworks.wifibest.ui.ConnectionCard(
                            name = io.github.farerworks.wifibest.ui.networkName(connected.group),
                            band = (connected.group.accessPoints.firstOrNull { it.isConnected } ?: connected.bestAccessPoint).band.label,
                            last = state.lastMeasurements[connected.group.key],
                            onClick = { tool = "info" },
                        )
                    } else {
                        Text(
                            stringResource(R.string.tools_not_connected),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                    // The showcase tool on top, full width; hidden on devices without mobile data.
                    if (hasMobileData) {
                        CompareToolCard(io.github.farerworks.wifibest.ui.compareCardLine(state)) { tool = "data" }
                    }
                    Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToolCard(io.github.farerworks.wifibest.ui.GaugeIcon, stringResource(R.string.tool_measure), stringResource(R.string.tool_measure_sub), Modifier.weight(1f)) { tool = "measure" }
                        ToolCard(io.github.farerworks.wifibest.ui.PulseIcon, stringResource(R.string.tool_line), stringResource(R.string.tool_line_sub), Modifier.weight(1f)) { tool = "line" }
                    }
                    Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToolCard(io.github.farerworks.wifibest.ui.PinIcon, stringResource(R.string.seat_finder_title), stringResource(R.string.tool_seat_sub), Modifier.weight(1f)) { tool = "seat" }
                        ToolCard(io.github.farerworks.wifibest.ui.BarsIcon, stringResource(R.string.channel_graph_title), stringResource(R.string.tool_channel_sub), Modifier.weight(1f)) { tool = "channel" }
                    }
                }
            }
        }
    }
}

/** The comparison as one wide card: icon, title, and the last result or the question. */
@Composable
private fun CompareToolCard(line: String, onClick: () -> Unit) {
    val c = LocalWbColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .clip(MaterialTheme.shapes.large)
            .background(c.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape).background(c.accentSoft),
            contentAlignment = Alignment.Center,
        ) { io.github.farerworks.wifibest.ui.LineIcon(io.github.farerworks.wifibest.ui.UpDownIcon, tint = c.accentText, size = 26.dp) }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.tool_data), style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(line, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2)
        }
        io.github.farerworks.wifibest.ui.LineIcon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.KeyboardArrowRight, tint = c.textTertiary)
    }
}

@Composable
private fun ToolCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    sub: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val c = LocalWbColors.current
    // At least 120 high, taller when large text needs it, so the second line is never cut.
    Column(
        modifier
            .fillMaxHeight()
            .heightIn(min = 148.dp)
            .clip(MaterialTheme.shapes.large)
            .background(c.card)
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            Modifier.size(44.dp).clip(MaterialTheme.shapes.medium).background(c.accentSoft),
            contentAlignment = Alignment.Center,
        ) { io.github.farerworks.wifibest.ui.LineIcon(icon, tint = c.accentText, size = 24.dp) }
        Column {
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(sub, style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
        }
    }
}
