package io.github.farerworks.wifibest.ui

import androidx.annotation.StringRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.CompareStep
import io.github.farerworks.wifibest.measure.DataAvailability
import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.DataVerdict
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.Pretendard
import java.util.Locale
import kotlin.math.roundToInt

/*
 * Wi-Fi vs mobile data, the "versus card" of docs/design/COMPARE.md: both networks side by side
 * with bars on one scale, so the winner shows before any number is read.
 */

/** What one comparison means for the user, a finer split than [DataVerdict]. */
enum class CompareOutcome {
    DATA_WINS,
    WIFI_NO_INTERNET,

    /** Wi-Fi test failed although Android says the Wi-Fi reaches the internet: say "could not measure", not "no internet". */
    WIFI_NOT_MEASURED,
    WIFI_WINS,
    DATA_FAILED,
    SIMILAR,
    NO_DATA,
    BOTH_FAILED,
}

fun DataComparison.outcome(): CompareOutcome = when (verdict) {
    DataVerdict.DATA_BETTER -> when {
        wifi.downloadMbps != null -> CompareOutcome.DATA_WINS
        wifiValidated -> CompareOutcome.WIFI_NOT_MEASURED
        else -> CompareOutcome.WIFI_NO_INTERNET
    }
    DataVerdict.WIFI_BETTER -> if (data?.downloadMbps == null) CompareOutcome.DATA_FAILED else CompareOutcome.WIFI_WINS
    DataVerdict.SIMILAR -> CompareOutcome.SIMILAR
    DataVerdict.NO_DATA -> CompareOutcome.NO_DATA
    DataVerdict.BOTH_FAILED -> CompareOutcome.BOTH_FAILED
}

/** "2.3" below ten, "12" from ten up, with the phone's decimal mark. */
fun formatTimes(times: Double, locale: Locale = Locale.getDefault()): String =
    if (times >= 10) times.roundToInt().toString() else String.format(locale, "%.1f", times)

/** Estimated length of a whole comparison, for the progress bar and the seconds left. */
private const val COMPARE_ESTIMATE_MS = 18_000L

enum class Winner { WIFI, DATA, NONE }

/** What one side of the card shows in place of its big number. */
sealed interface SideValue {
    data object Unknown : SideValue
    data class Speed(val mbps: Double) : SideValue

    /** A word instead of a number; [bad] words ("failed") are red. */
    data class Word(@StringRes val text: Int, val bad: Boolean = false) : SideValue
}

data class SideState(
    val label: String,
    val name: String?,
    val value: SideValue,
    val dim: Boolean = false,
    val pulsing: Boolean = false,
)

/** Everything the comparison page needs from the activity. */
interface CompareActions {
    fun compare(network: ScoredNetwork)
    fun stop()
    fun recheck()
    fun useData()
    fun turnOnData()
    fun openAirplaneSettings()
    fun connectWifi()
    fun openWifiSettings()
}

/** The two sides and the conclusion under them. */
@Composable
fun VersusCard(
    wifi: SideState,
    data: SideState,
    winner: Winner,
    background: Color = LocalWbColors.current.card,
    top: (@Composable ColumnScope.() -> Unit)? = null,
    conclusion: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalWbColors.current
    val speeds = listOf(wifi.value, data.value).filterIsInstance<SideValue.Speed>().map { it.mbps }
    val scale = speeds.maxOrNull()?.takeIf { it > 0 }
    val bothMeasured = speeds.size == 2
    Column(
        Modifier
            .fillMaxWidth()
            .background(background, MaterialTheme.shapes.large)
            .padding(24.dp),
    ) {
        top?.invoke(this)
        Row(Modifier.fillMaxWidth()) {
            Side(wifi, WifiIcon, scale, winner == Winner.WIFI, winner == Winner.NONE, bothMeasured && winner == Winner.WIFI, Modifier.weight(1f))
            Box(Modifier.padding(horizontal = 8.dp, vertical = 8.dp).width(1.dp).height(150.dp).background(c.track))
            Side(data, BarsIcon, scale, winner == Winner.DATA, winner == Winner.NONE, bothMeasured && winner == Winner.DATA, Modifier.weight(1f))
        }
        Box(Modifier.padding(vertical = 16.dp).fillMaxWidth().height(1.dp).background(c.track))
        conclusion()
    }
}

@Composable
private fun Side(
    s: SideState,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    scale: Double?,
    won: Boolean,
    even: Boolean,
    chip: Boolean,
    modifier: Modifier,
) {
    val c = LocalWbColors.current
    val pulse = if (s.pulsing) {
        rememberInfiniteTransition(label = "pulse").animateFloat(1f, 0.45f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse").value
    } else {
        1f
    }
    Column(modifier.alpha(if (s.dim) 0.5f else 1f)) {
        Box(
            Modifier.size(40.dp).alpha(pulse).clip(CircleShape).background(c.accentSoft),
            contentAlignment = Alignment.Center,
        ) { LineIcon(icon, tint = c.accentText, size = 24.dp) }
        Spacer(Modifier.height(10.dp))
        Text(s.label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(s.name ?: " ", style = MaterialTheme.typography.bodySmall, color = c.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        val big = TextStyle(fontFamily = Pretendard, fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp, fontFeatureSettings = "tnum")
        Box(Modifier.height(40.dp), contentAlignment = Alignment.BottomStart) {
            when (val v = s.value) {
                SideValue.Unknown -> Text("?", style = big, color = c.textTertiary)
                is SideValue.Speed -> Row(verticalAlignment = Alignment.Bottom) {
                    Text(MeasurementText.mbps(v.mbps), style = big, color = c.textPrimary, maxLines = 1)
                    Text(" Mbps", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 6.dp))
                }
                is SideValue.Word -> Text(
                    stringResource(v.text),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (v.bad) c.poor else c.textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        val target = (s.value as? SideValue.Speed)?.let { v -> scale?.let { (v.mbps / it).toFloat().coerceIn(0f, 1f) } } ?: 0f
        val fraction by animateFloatAsState(target, tween(300), label = "bar")
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(c.track)) {
            if (s.value is SideValue.Speed) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .widthIn(min = 8.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(if (won || even || s.pulsing) c.accent else c.textTertiary),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(22.dp), contentAlignment = Alignment.CenterEnd) {
            if (chip) {
                Text(
                    stringResource(R.string.compare_faster_chip),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.accentText,
                    modifier = Modifier
                        .background(c.accentSoft, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

/** The conclusion: a big black line (the multiple in blue) and what to do, in grey. */
@Composable
private fun Conclusion(title: AnnotatedString, sub: String?, badge: String? = null) {
    val c = LocalWbColors.current
    Row(verticalAlignment = Alignment.Top) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        badge?.let {
            Spacer(Modifier.width(8.dp))
            Text(it, style = MaterialTheme.typography.labelSmall, color = c.accentText, modifier = Modifier.padding(top = 4.dp).background(c.accentSoft, CircleShape).padding(horizontal = 8.dp, vertical = 3.dp))
        }
    }
    sub?.let {
        Spacer(Modifier.height(4.dp))
        Text(it, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
    }
}

/** [id] with its one `%1$s` filled by [value] in the accent colour. */
@Composable
private fun highlighted(@StringRes id: Int, value: String): AnnotatedString {
    val c = LocalWbColors.current
    val raw = stringResource(id, "\u0000")
    val i = raw.indexOf('\u0000')
    return buildAnnotatedString {
        append(raw.substring(0, i))
        withStyle(SpanStyle(color = c.accentText)) { append(value) }
        append(raw.substring(i + 1))
    }
}

private fun plain(text: String) = AnnotatedString(text)

/** The two sides as they stand after a finished comparison. */
@Composable
private fun resultSides(r: DataComparison, wifiName: String?, carrier: String?): Pair<SideState, SideState> {
    val failed = SideValue.Word(R.string.compare_failed, bad = true)
    val wifiFailed = if (r.outcome() == CompareOutcome.WIFI_NOT_MEASURED) SideValue.Word(R.string.compare_not_measured) else failed
    val wifi = SideState(stringResource(R.string.side_wifi), wifiName, r.wifi.downloadMbps?.let { SideValue.Speed(it) } ?: wifiFailed)
    val data = SideState(stringResource(R.string.side_data), carrier, r.data?.downloadMbps?.let { SideValue.Speed(it) } ?: failed)
    return wifi to data
}

private fun CompareOutcome.winner() = when (this) {
    CompareOutcome.DATA_WINS, CompareOutcome.WIFI_NO_INTERNET -> Winner.DATA
    CompareOutcome.WIFI_WINS, CompareOutcome.DATA_FAILED -> Winner.WIFI
    else -> Winner.NONE
}

@Composable
private fun ResultConclusion(r: DataComparison) {
    val times = r.timesFaster?.let { formatTimes(it) }
    when (r.outcome()) {
        CompareOutcome.DATA_WINS -> Conclusion(
            times?.let { highlighted(R.string.verdict_data_times, it) } ?: plain(stringResource(R.string.compare_do_data)),
            stringResource(R.string.compare_do_data),
        )
        CompareOutcome.WIFI_NO_INTERNET -> Conclusion(plain(stringResource(R.string.compare_wifi_failed)), stringResource(R.string.compare_wifi_failed_do))
        CompareOutcome.WIFI_NOT_MEASURED -> Conclusion(plain(stringResource(R.string.compare_wifi_not_measured)), stringResource(R.string.compare_wifi_not_measured_do))
        CompareOutcome.WIFI_WINS -> Conclusion(
            times?.let { highlighted(R.string.verdict_wifi_times, it) } ?: plain(stringResource(R.string.compare_do_wifi)),
            stringResource(R.string.compare_do_wifi),
        )
        CompareOutcome.DATA_FAILED -> Conclusion(plain(stringResource(R.string.compare_data_failed)), stringResource(R.string.compare_data_failed_do))
        CompareOutcome.SIMILAR -> Conclusion(plain(stringResource(R.string.verdict_similar)), stringResource(R.string.compare_do_similar))
        CompareOutcome.NO_DATA -> Conclusion(plain(stringResource(R.string.verdict_no_data)), stringResource(R.string.compare_no_data_do))
        CompareOutcome.BOTH_FAILED -> Conclusion(plain(stringResource(R.string.verdict_both_failed)), stringResource(R.string.compare_both_do))
    }
    // Why the Wi-Fi test failed, so "no answer in time" and "address not found" can be told apart.
    r.wifi.failure?.let { f ->
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.compare_failure_reason, stringResource(failureText(f))),
            style = MaterialTheme.typography.bodySmall,
            color = LocalWbColors.current.textTertiary,
        )
    }
}

@StringRes
fun failureText(f: io.github.farerworks.wifibest.measure.MeasureFailure): Int = when (f) {
    io.github.farerworks.wifibest.measure.MeasureFailure.DNS -> R.string.failure_dns
    io.github.farerworks.wifibest.measure.MeasureFailure.TIMEOUT -> R.string.failure_timeout
    io.github.farerworks.wifibest.measure.MeasureFailure.SECURE -> R.string.failure_secure
    io.github.farerworks.wifibest.measure.MeasureFailure.REFUSED -> R.string.failure_refused
    io.github.farerworks.wifibest.measure.MeasureFailure.OTHER -> R.string.failure_other
}

/** A finished result on its own, for the detail sheet: the card and, when data won, how to avoid this Wi-Fi. */
@Composable
fun DataCompareResults(network: ScoredNetwork, state: MainUiState, onOpenWifiSettings: () -> Unit) {
    val result = state.dataComparison?.takeIf { it.first == network.group.key }?.second ?: return
    val (wifi, data) = resultSides(result, networkName(network.group), null)
    Column {
        VersusCard(wifi, data, result.outcome().winner(), background = LocalWbColors.current.page) { ResultConclusion(result) }
        if (result.verdict == DataVerdict.DATA_BETTER) {
            Spacer(Modifier.height(12.dp))
            AvoidGuide(networkName(network.group), onOpenWifiSettings)
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** Download, upload and response time of both sides, the better value of each row marked. */
@Composable
private fun DetailCard(r: DataComparison) {
    val c = LocalWbColors.current
    WbCard {
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(0.8f))
            Text(stringResource(R.string.side_wifi), style = MaterialTheme.typography.bodySmall, color = c.textTertiary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            Text(stringResource(R.string.side_data), style = MaterialTheme.typography.bodySmall, color = c.textTertiary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
        }
        DetailRow(stringResource(R.string.compare_row_down), r.wifi.downloadMbps, r.data?.downloadMbps, higherIsBetter = true) { MeasurementText.mbps(it) + " Mbps" }
        DetailRow(stringResource(R.string.compare_row_up), r.wifi.uploadMbps, r.data?.uploadMbps, higherIsBetter = true) { MeasurementText.mbps(it) + " Mbps" }
        DetailRow(stringResource(R.string.compare_row_ping), r.wifi.pingMs?.toDouble(), r.data?.pingMs?.toDouble(), higherIsBetter = false) { "${it.roundToInt()} ms" }
        Text(stringResource(R.string.compare_ping_note), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
    }
}

@Composable
private fun DetailRow(label: String, wifi: Double?, data: Double?, higherIsBetter: Boolean, format: (Double) -> String) {
    val c = LocalWbColors.current
    val better = if (wifi != null && data != null && wifi != data) {
        if ((wifi > data) == higherIsBetter) Winner.WIFI else Winner.DATA
    } else {
        Winner.NONE
    }
    @Composable
    fun Value(v: Double?, won: Boolean, modifier: Modifier) = Text(
        v?.let { format(it) + if (won) " ✓" else "" } ?: "-",
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (won) FontWeight.SemiBold else FontWeight.Normal, fontFeatureSettings = "tnum"),
        color = if (won) c.accentText else c.textSecondary,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = modifier,
    )
    Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.weight(0.8f))
        Value(wifi, better == Winner.WIFI, Modifier.weight(1f))
        Value(data, better == Winner.DATA, Modifier.weight(1f))
    }
}

/** "Just now · 3:12 PM" or "12 min ago · 3:12 PM". */
@Composable
private fun measuredAtText(at: Long, now: Long): String {
    val time = android.text.format.DateFormat.getTimeFormat(LocalContext.current).format(java.util.Date(at))
    val minutes = ((now - at) / 60_000).toInt()
    return if (minutes < 1) stringResource(R.string.compare_time_now, time) else stringResource(R.string.compare_time_ago, minutes, time)
}

/** One line for the tools tab card: the last result, or the question. */
@Composable
fun compareCardLine(state: MainUiState, now: Long = System.currentTimeMillis()): String {
    val r = state.dataComparison?.second
    val at = state.dataComparedAt
    if (r == null || at == null) return stringResource(R.string.compare_ask) + "\n" + stringResource(R.string.tool_data_sub)
    val minutes = ((now - at) / 60_000).toInt()
    val ago = if (minutes < 1) stringResource(R.string.compare_ago_now) else stringResource(R.string.compare_ago_min, minutes)
    val times = r.timesFaster?.let { formatTimes(it) }
    val what = when (r.outcome()) {
        CompareOutcome.DATA_WINS -> times?.let { stringResource(R.string.compare_card_data, it) } ?: stringResource(R.string.compare_do_data)
        CompareOutcome.WIFI_WINS -> times?.let { stringResource(R.string.compare_card_wifi, it) } ?: stringResource(R.string.compare_do_wifi)
        CompareOutcome.SIMILAR -> stringResource(R.string.compare_card_similar)
        CompareOutcome.WIFI_NO_INTERNET -> stringResource(R.string.compare_wifi_failed)
        CompareOutcome.WIFI_NOT_MEASURED -> stringResource(R.string.compare_wifi_not_measured)
        else -> stringResource(R.string.compare_card_failed)
    }
    return "$ago · $what"
}

/**
 * The tools tab's comparison page. Before a test it shows the empty card with "?" (or why it
 * cannot run: data off, airplane mode, no SIM, no Wi-Fi); while testing, the numbers climb in
 * place; afterwards, the result, the details and the one thing to do.
 */
@Composable
fun DataComparePage(
    network: ScoredNetwork?,
    state: MainUiState,
    carrier: String?,
    actions: CompareActions,
    now: Long = System.currentTimeMillis(),
) {
    val c = LocalWbColors.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { actions.recheck() }
    val wifiLabel = stringResource(R.string.side_wifi)
    val dataLabel = stringResource(R.string.side_data)
    val wifiName = network?.let { networkName(it.group) }
    val result = network?.let { n -> state.dataComparison?.takeIf { it.first == n.group.key }?.second }

    // A short buzz when a comparison finishes on screen.
    val haptic = LocalHapticFeedback.current
    var wasComparing by remember { mutableStateOf(state.comparingWithData) }
    LaunchedEffect(state.comparingWithData) {
        if (wasComparing && !state.comparingWithData && result != null) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        wasComparing = state.comparingWithData
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            network == null -> {
                VersusCard(
                    SideState(wifiLabel, null, SideValue.Word(R.string.compare_not_connected)),
                    SideState(dataLabel, carrier, SideValue.Unknown),
                    Winner.NONE,
                ) { Conclusion(plain(stringResource(R.string.compare_no_wifi)), null) }
                PrimaryButton(stringResource(R.string.compare_connect_wifi), actions::connectWifi)
            }
            state.comparingWithData -> Running(state, wifiLabel, wifiName, dataLabel, carrier, actions)
            result != null -> {
                val (wifi, data) = resultSides(result, wifiName, carrier)
                val outcome = result.outcome()
                VersusCard(wifi, data, outcome.winner()) {
                    ResultConclusion(result)
                    state.dataComparedAt?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(measuredAtText(it, now), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                    }
                }
                if (outcome != CompareOutcome.NO_DATA && outcome != CompareOutcome.BOTH_FAILED) DetailCard(result)
                when (outcome) {
                    CompareOutcome.DATA_WINS, CompareOutcome.WIFI_NO_INTERNET -> {
                        PrimaryButton(stringResource(R.string.compare_use_data), actions::useData)
                        AgainLine { actions.compare(network) }
                        WbCard(padding = 4.dp) {
                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Collapsible(stringResource(R.string.compare_avoid_fold)) {
                                    AvoidGuide(networkName(network.group), actions::openWifiSettings)
                                    Spacer(Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                    CompareOutcome.BOTH_FAILED, CompareOutcome.WIFI_NOT_MEASURED -> {
                        PrimaryButton(stringResource(R.string.compare_again), { actions.compare(network) })
                        Note(stringResource(R.string.tool_data_sub))
                    }
                    else -> AgainLine { actions.compare(network) }
                }
                if (result.timesFaster != null) {
                    var sharing by rememberSaveable { mutableStateOf(false) }
                    SecondaryButton(stringResource(R.string.compare_share), { sharing = true })
                    if (sharing) ShareDialog(result, wifiName, state.dataComparedAt ?: now) { sharing = false }
                }
            }
            else -> Before(state.dataAvailability, wifiLabel, wifiName, dataLabel, carrier, network, actions)
        }
    }
}

@Composable
private fun AgainLine(onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BlueTextButton(stringResource(R.string.compare_again), onClick, icon = RefreshIcon)
        Note(stringResource(R.string.tool_data_sub))
    }
}

@Composable
private fun Note(text: String) {
    val c = LocalWbColors.current
    Text(text, style = MaterialTheme.typography.bodySmall, color = c.textTertiary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun Before(
    availability: DataAvailability?,
    wifiLabel: String,
    wifiName: String?,
    dataLabel: String,
    carrier: String?,
    network: ScoredNetwork,
    actions: CompareActions,
) {
    val wifi = SideState(wifiLabel, wifiName, SideValue.Unknown)
    when (availability) {
        DataAvailability.OFF -> {
            VersusCard(wifi, SideState(dataLabel, carrier, SideValue.Word(R.string.compare_off), dim = true), Winner.NONE) {
                Conclusion(plain(stringResource(R.string.compare_data_off)), stringResource(R.string.compare_data_off_sub))
            }
            PrimaryButton(stringResource(R.string.compare_turn_on_data), actions::turnOnData)
        }
        DataAvailability.AIRPLANE -> {
            VersusCard(wifi.copy(dim = true), SideState(dataLabel, carrier, SideValue.Word(R.string.compare_off), dim = true), Winner.NONE) {
                Conclusion(plain(stringResource(R.string.compare_airplane)), stringResource(R.string.compare_airplane_sub))
            }
            PrimaryButton(stringResource(R.string.compare_open_settings), actions::openAirplaneSettings)
        }
        DataAvailability.NONE -> {
            VersusCard(wifi, SideState(dataLabel, null, SideValue.Word(R.string.compare_none), dim = true), Winner.NONE) {
                Conclusion(plain(stringResource(R.string.compare_no_mobile)), stringResource(R.string.compare_no_mobile_sub))
            }
        }
        else -> {
            VersusCard(wifi, SideState(dataLabel, carrier, SideValue.Unknown), Winner.NONE) {
                Conclusion(plain(stringResource(R.string.compare_ask)), stringResource(R.string.compare_ask_sub))
            }
            PrimaryButton(stringResource(R.string.compare_start), { actions.compare(network) })
            Note(stringResource(R.string.tool_data_sub))
        }
    }
}

@Composable
private fun Running(
    state: MainUiState,
    wifiLabel: String,
    wifiName: String?,
    dataLabel: String,
    carrier: String?,
    actions: CompareActions,
) {
    val c = LocalWbColors.current
    val p = state.compareProgress
    val step = p?.step ?: CompareStep.WIFI
    val started = state.compareStartedAt
    val elapsed by produceState(0L, started) {
        while (true) {
            value = started?.let { android.os.SystemClock.elapsedRealtime() - it } ?: 0L
            kotlinx.coroutines.delay(250)
        }
    }
    val failed = SideValue.Word(R.string.compare_failed, bad = true)
    val wifiValue = when {
        step == CompareStep.WIFI -> p?.liveMbps?.let { SideValue.Speed(it) } ?: SideValue.Unknown
        else -> p?.wifi?.downloadMbps?.let { SideValue.Speed(it) } ?: failed
    }
    val dataValue = if (step == CompareStep.DATA) p?.liveMbps?.let { SideValue.Speed(it) } ?: SideValue.Unknown else SideValue.Unknown
    VersusCard(
        SideState(wifiLabel, wifiName, wifiValue, pulsing = step == CompareStep.WIFI),
        SideState(dataLabel, carrier, dataValue, dim = step == CompareStep.WIFI, pulsing = step == CompareStep.DATA),
        Winner.NONE,
        top = {
            val progress = (elapsed.toFloat() / COMPARE_ESTIMATE_MS).coerceIn(0f, 0.95f)
            val left = ((COMPARE_ESTIMATE_MS - elapsed + 999) / 1000).toInt().coerceAtLeast(1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = c.accent,
                    trackColor = c.track,
                    drawStopIndicator = {},
                    modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape),
                )
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.compare_left, left), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            Spacer(Modifier.height(16.dp))
        },
    ) {
        Conclusion(
            plain(stringResource(if (step == CompareStep.WIFI) R.string.compare_testing_wifi else R.string.compare_testing_data)),
            null,
            badge = if (step == CompareStep.WIFI) "1/2" else "2/2",
        )
    }
    SecondaryButton(stringResource(R.string.compare_stop), actions::stop)
}
