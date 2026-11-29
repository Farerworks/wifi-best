package io.github.farerworks.wifibest.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.HistoryGroups
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.measure.SeatSummary
import io.github.farerworks.wifibest.measure.SeatedRecord
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * The history tab: every record grouped by seat (default) or by day, a seat's own page, and
 * export to a spreadsheet file.
 */
@Composable
fun HistoryScreen(state: MainUiState, onExport: () -> Unit, onMeasure: () -> Unit) {
    val c = LocalWbColors.current
    var byDay by rememberSaveable { mutableStateOf(false) }
    var openSeat by rememberSaveable { mutableStateOf<String?>(null) }
    var openUnnamed by rememberSaveable { mutableStateOf(false) }
    val seated = remember(state.records, state.seatLabels) { HistoryGroups.seated(state.records, state.seatLabels) }
    val seats = remember(seated) { HistoryGroups.bySeat(seated) }

    val opened = when {
        openUnnamed -> seats.firstOrNull { it.name == null }
        openSeat != null -> seats.firstOrNull { it.name == openSeat }
        else -> null
    }
    if (opened != null) {
        BackHandler { openSeat = null; openUnnamed = false }
        SeatPage(opened, onBack = { openSeat = null; openUnnamed = false })
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(c.page).windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.tab_history), style = MaterialTheme.typography.headlineSmall, color = c.textPrimary, modifier = Modifier.weight(1f))
                if (seated.isNotEmpty()) BlueTextButton(stringResource(R.string.history_export), onExport, icon = Icons.Rounded.Share)
            }
        }
        if (seated.isEmpty()) {
            item {
                EmptyState(
                    PinIcon,
                    stringResource(R.string.history_empty),
                    stringResource(R.string.history_empty_button),
                    onMeasure,
                    extra = stringResource(R.string.history_empty_body),
                )
            }
            return@LazyColumn
        }
        item { Segmented(byDay, onChange = { byDay = it }) }
        if (!byDay) {
            items(seats, key = { it.name ?: "\u0000unnamed" }) { seat ->
                SeatCard(seat) { if (seat.name == null) openUnnamed = true else openSeat = seat.name }
            }
        } else {
            val days = seated.groupBy { dayStart(it.record.measuredAtEpochMs) }.toSortedMap(compareByDescending { it })
            days.forEach { (day, list) ->
                item(key = "day$day") { SectionTitle(dayLabel(day)) }
                item(key = "list$day") {
                    Column(Modifier.fillMaxWidth().background(c.card, MaterialTheme.shapes.large).padding(vertical = 6.dp)) {
                        list.sortedByDescending { it.record.measuredAtEpochMs }.forEach { RecordRow(it, showSeat = true) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun Segmented(byDay: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalWbColors.current
    Row(
        Modifier.fillMaxWidth().height(40.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).background(c.track).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(false to R.string.history_by_seat, true to R.string.history_by_day).forEach { (value, label) ->
            val selected = value == byDay
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    .background(if (selected) c.card else c.track)
                    .clickable { onChange(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(label), style = MaterialTheme.typography.titleSmall, color = if (selected) c.textPrimary else c.textSecondary)
            }
        }
    }
}

@Composable
private fun SeatCard(seat: SeatSummary, onClick: () -> Unit) {
    val c = LocalWbColors.current
    WbCard(Modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onClick), padding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LineIcon(PinIcon, tint = if (seat.name != null) c.accentText else c.textTertiary, size = 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        seat.name ?: stringResource(R.string.history_unnamed),
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                    )
                }
                if (seat.bestSsid != null && seat.bestMbps != null) {
                    Text(
                        stringResource(R.string.history_best_here, seat.bestSsid, MeasurementText.mbps(seat.bestMbps)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Text(
                    stringResource(R.string.history_seat_meta, seat.records.size, agoText(seat.lastAtMs)),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                    modifier = Modifier.padding(top = 2.dp),
                )
                if (seat.name == null) {
                    Text(stringResource(R.string.history_unnamed_hint), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                }
            }
            LineIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, tint = c.textTertiary)
        }
    }
}

/** One seat's own page: its best networks and every record made there. */
@Composable
private fun SeatPage(seat: SeatSummary, onBack: () -> Unit) {
    val c = LocalWbColors.current
    val perWifi = remember(seat) {
        seat.records.groupBy { it.record.ssid }.map { (ssid, list) ->
            Triple(ssid, list.mapNotNull { it.record.downloadMbps }.takeIf { it.isNotEmpty() }?.average(), list)
        }.sortedByDescending { it.second ?: -1.0 }
    }
    LazyColumn(
        Modifier.fillMaxSize().background(c.page).windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { BlueTextButton(stringResource(R.string.back), onBack, icon = Icons.AutoMirrored.Rounded.ArrowBack) }
        item {
            Text(
                seat.name ?: stringResource(R.string.history_unnamed),
                style = MaterialTheme.typography.headlineSmall,
                color = c.textPrimary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        item { SectionTitle(stringResource(R.string.history_wifi_here)) }
        item {
            Column(Modifier.fillMaxWidth().background(c.card, MaterialTheme.shapes.large).padding(vertical = 6.dp)) {
                perWifi.forEachIndexed { i, (ssid, avg, list) ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", style = MaterialTheme.typography.titleSmall, color = c.textTertiary, modifier = Modifier.width(22.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ssid, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                stringResource(R.string.history_wifi_meta, list.size, list.sumOf { it.record.stability?.drops ?: 0 }),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textTertiary,
                            )
                        }
                        if (avg != null) {
                            Text(stringResource(R.string.history_avg_mbps, MeasurementText.mbps(avg)), style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                        }
                    }
                }
            }
        }
        item { SectionTitle(stringResource(R.string.history_recent)) }
        item {
            Column(Modifier.fillMaxWidth().background(c.card, MaterialTheme.shapes.large).padding(vertical = 6.dp)) {
                seat.records.forEach { RecordRow(it, showSeat = false) }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

/** "오후 3:12  창가 · MoonCafe_5G" over "받기 85 · 보내기 20 Mbps · 응답 31ms · 끊김 0번". */
@Composable
private fun RecordRow(s: SeatedRecord, showSeat: Boolean) {
    val c = LocalWbColors.current
    val r = s.record
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        val where = listOfNotNull(if (showSeat) s.seatName ?: stringResource(R.string.history_unnamed) else null, r.ssid).joinToString(" · ")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(timeText(r.measuredAtEpochMs, withDay = !showSeat), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
            Spacer(Modifier.width(8.dp))
            Text(where, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val parts = buildList {
            r.downloadMbps?.let { add(stringResource(R.string.history_down, MeasurementText.mbps(it))) }
            r.uploadMbps?.let { add(stringResource(R.string.history_up, MeasurementText.mbps(it))) }
            r.pingMs?.let { add(stringResource(R.string.latency_short, it)) }
            r.stability?.let { st ->
                add(stringResource(R.string.recall_drops, st.drops).takeIf { st.drops > 0 } ?: stringResource(R.string.recall_no_drops))
                if (r.downloadMbps == null) add(stringResource(R.string.history_watched, (st.windowMs / 60_000).coerceAtLeast(1)))
            }
        }
        if (parts.isNotEmpty()) Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
    }
}

private fun dayStart(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = ms
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

@Composable
private fun dayLabel(day: Long): String {
    val today = dayStart(System.currentTimeMillis())
    return when (day) {
        today -> stringResource(R.string.history_today)
        dayStart(today - 1) -> stringResource(R.string.history_yesterday)
        else -> {
            val locale = LocalConfiguration.current.locales[0]
            java.text.SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, "MMMdEEE"), locale).format(Date(day))
        }
    }
}

@Composable
private fun timeText(ms: Long, withDay: Boolean): String {
    val locale = LocalConfiguration.current.locales[0]
    val skeleton = if (withDay) "MMMd ahmm" else "ahmm"
    return java.text.SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(Date(ms))
}

@Composable
private fun agoText(ms: Long): String {
    val age = MeasurementText.age(System.currentTimeMillis(), ms)
    return when (age.unit) {
        MeasurementText.AgeUnit.JUST_NOW -> stringResource(R.string.ago_just_now)
        MeasurementText.AgeUnit.MINUTES -> stringResource(R.string.ago_minutes, age.value)
        MeasurementText.AgeUnit.HOURS -> stringResource(R.string.ago_hours, age.value)
        MeasurementText.AgeUnit.DAYS -> stringResource(R.string.ago_days, age.value)
    }
}

/** Time in the phone's locale for the CSV file, e.g. "2026-11-29 15:12". */
fun csvTime(ms: Long): String = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(Date(ms))
