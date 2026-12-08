package io.github.farerworks.wifibest.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.ConnectionDetails
import io.github.farerworks.wifibest.measure.Fit
import io.github.farerworks.wifibest.measure.LineCheck
import io.github.farerworks.wifibest.measure.LineSample
import io.github.farerworks.wifibest.measure.LineVerdict
import io.github.farerworks.wifibest.measure.SpeedTester
import io.github.farerworks.wifibest.scoring.AccessPoint
import io.github.farerworks.wifibest.scoring.Security
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Where a line check is: not started, running with the samples so far, or done. */
data class LineCheckUi(val running: Boolean = false, val samples: List<LineSample> = emptyList(), val done: Boolean = false)

private val TOTAL_SAMPLES = (LineCheck.DURATION_MS / LineCheck.INTERVAL_MS).toInt()

/** The steadiness check page; owns its test, which stops when the page is left. */
@Composable
fun LineCheckPage(state: MainUiState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var ui by remember { mutableStateOf(LineCheckUi()) }
    var job by remember { mutableStateOf<Job?>(null) }
    val view = LocalView.current
    DisposableEffect(ui.running) {
        view.keepScreenOn = ui.running
        onDispose { view.keepScreenOn = false }
    }
    LineCheckContent(
        connected = state.result?.connected != null,
        ui = ui,
        onStart = {
            job = scope.launch {
                val network = SpeedTester(context).wifiNetwork()
                if (network == null) {
                    ui = LineCheckUi(done = true)
                    return@launch
                }
                ui = LineCheckUi(running = true)
                val all = LineCheck.run(network) { ui = LineCheckUi(running = true, samples = it) }
                ui = LineCheckUi(samples = all, done = true)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        },
        onStop = {
            job?.cancel()
            ui = if (ui.samples.size >= 10) LineCheckUi(samples = ui.samples, done = true) else LineCheckUi()
        },
    )
}

@Composable
fun LineCheckContent(connected: Boolean, ui: LineCheckUi, onStart: () -> Unit, onStop: () -> Unit) {
    val c = LocalWbColors.current
    if (!connected) {
        WbCard { Text(stringResource(R.string.tools_not_connected), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
        return
    }
    when {
        ui.running -> WbCard {
            val n = ui.samples.size
            Text(stringResource(R.string.line_running), style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Spacer(Modifier.height(4.dp))
            val left = ((TOTAL_SAMPLES - n) * LineCheck.INTERVAL_MS / 1000).toInt().coerceAtLeast(1)
            Text(stringResource(R.string.line_progress, n, TOTAL_SAMPLES, left), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            Spacer(Modifier.height(16.dp))
            LineChart(ui.samples)
            Spacer(Modifier.height(16.dp))
            val s = LineCheck.summarize(ui.samples)
            LineStats(s.medianMs, s.jitterMs, s.lost)
            Spacer(Modifier.height(16.dp))
            SecondaryButton(stringResource(R.string.compare_stop), onStop, Modifier.fillMaxWidth())
        }
        ui.done -> {
            val s = LineCheck.summarize(ui.samples)
            WbCard {
                val (title, color) = when (s.verdict) {
                    LineVerdict.GOOD -> stringResource(R.string.line_verdict_good) to c.textPrimary
                    LineVerdict.OK -> stringResource(R.string.line_verdict_ok) to c.textPrimary
                    LineVerdict.POOR -> stringResource(R.string.line_verdict_poor) to c.textPrimary
                    LineVerdict.NO_INTERNET -> stringResource(R.string.line_verdict_none) to c.poor
                }
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
                Spacer(Modifier.height(4.dp))
                val sub = when (s.verdict) {
                    LineVerdict.GOOD -> R.string.line_verdict_good_sub
                    LineVerdict.OK -> R.string.line_verdict_ok_sub
                    LineVerdict.POOR -> R.string.line_verdict_poor_sub
                    LineVerdict.NO_INTERNET -> R.string.line_verdict_none_sub
                }
                Text(stringResource(sub), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                if (ui.samples.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    LineChart(ui.samples)
                    Spacer(Modifier.height(16.dp))
                    LineStats(s.medianMs, s.jitterMs, s.lost)
                }
            }
            if (s.verdict != LineVerdict.NO_INTERNET) {
                WbCard {
                    Text(stringResource(R.string.line_uses_title), style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    FitRow(stringResource(R.string.line_use_call), s.call)
                    FitRow(stringResource(R.string.line_use_game), s.game)
                    FitRow(stringResource(R.string.line_use_video), s.video)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.line_note), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                }
            }
            PrimaryButton(stringResource(R.string.line_again), onStart, Modifier.fillMaxWidth())
        }
        else -> WbCard {
            Text(stringResource(R.string.line_intro_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.textPrimary)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.line_intro_body), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            Spacer(Modifier.height(20.dp))
            PrimaryButton(stringResource(R.string.line_start), onStart, Modifier.fillMaxWidth())
        }
    }
}

/** Three numbers side by side: typical answer, wobble, answers lost. */
@Composable
private fun LineStats(median: Int?, jitter: Int?, lost: Int) {
    val c = LocalWbColors.current
    Row(Modifier.fillMaxWidth()) {
        Stat(stringResource(R.string.line_stat_response), median?.let { "$it ms" } ?: "-", Modifier.weight(1f))
        Stat(stringResource(R.string.line_stat_jitter), jitter?.let { "±$it ms" } ?: "-", Modifier.weight(1f))
        Stat(stringResource(R.string.line_stat_lost), stringResource(R.string.line_lost_count, lost), Modifier.weight(1f), if (lost > 0) c.poor else null)
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier, color: Color? = null) {
    val c = LocalWbColors.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color ?: c.textPrimary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
    }
}

@Composable
private fun FitRow(use: String, fit: Fit) {
    val c = LocalWbColors.current
    val (word, color) = when (fit) {
        Fit.GOOD -> stringResource(R.string.line_fit_good) to c.good
        Fit.SOMETIMES -> stringResource(R.string.line_fit_sometimes) to c.fair
        Fit.BAD -> stringResource(R.string.line_fit_bad) to c.poor
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(use, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, modifier = Modifier.weight(1f))
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.padding(start = 6.dp))
        Text(word, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
    }
}

/**
 * One thin bar per check, height = answer time up to 300 ms. A lost answer is a full-height red
 * bar, so a drop stands out at a glance. Empty slots show how much of the check is left.
 */
@Composable
private fun LineChart(samples: List<LineSample>) {
    val c = LocalWbColors.current
    Canvas(Modifier.fillMaxWidth().height(96.dp)) {
        val slot = size.width / TOTAL_SAMPLES
        val bar = (slot * 0.6f).coerceAtLeast(2f)
        val radius = CornerRadius(bar / 2, bar / 2)
        for (i in 0 until TOTAL_SAMPLES) {
            val x = i * slot + (slot - bar) / 2
            val s = samples.getOrNull(i)
            val (h, color) = when {
                s == null -> 4f to c.track
                s.ms == null -> size.height to c.poor
                else -> (size.height * (s.ms.coerceAtMost(300) / 300f)).coerceAtLeast(4f) to (if (s.ms > 150) c.fair else c.accent)
            }
            drawRoundRect(color, Offset(x, size.height - h), Size(bar, h), radius)
        }
    }
}

/** The connection info page: a plain-language summary, then every detail Android gives. */
@Composable
fun ConnectionInfoPage(state: MainUiState) {
    val context = LocalContext.current
    var details by remember { mutableStateOf(ConnectionDetails.read(context)) }
    // Signal and link rate change as you move; refresh every two seconds while the page is open.
    LaunchedEffect(Unit) {
        while (true) {
            delay(2_000)
            details = ConnectionDetails.read(context)
        }
    }
    val network = state.result?.connected
    ConnectionInfoContent(
        name = network?.let { networkName(it.group) },
        ap = network?.group?.accessPoints?.firstOrNull { it.isConnected } ?: network?.bestAccessPoint,
        details = details,
        onOpenRouter = { address ->
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("http://$address"))) }
        },
    )
}

@Composable
fun ConnectionInfoContent(name: String?, ap: AccessPoint?, details: ConnectionDetails?, onOpenRouter: (String) -> Unit) {
    val c = LocalWbColors.current
    if (name == null || details == null) {
        WbCard { Text(stringResource(R.string.info_not_connected), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
        return
    }
    val gen = details.generation
    val genText = when (gen) {
        null -> null
        0 -> stringResource(R.string.info_gen_legacy)
        else -> stringResource(R.string.info_gen, gen)
    }
    WbCard {
        Text(
            listOfNotNull(genText, ap?.band?.label).joinToString(" · ").ifEmpty { name },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = c.textPrimary,
        )
        Spacer(Modifier.height(12.dp))
        when {
            gen == null -> Unit
            ConnectionDetails.isOld(gen) -> Hint(stringResource(R.string.info_hint_old), c.poor)
            gen >= 6 -> Hint(stringResource(R.string.info_hint_new), c.good)
            else -> Hint(stringResource(R.string.info_hint_mid), c.fair)
        }
        details.linkDownMbps?.let { Hint(stringResource(R.string.info_hint_link, it), c.accent) }
        when (ap?.security) {
            Security.OPEN -> Hint(stringResource(R.string.info_hint_open), c.poor)
            Security.WEP, Security.WPA -> Hint(stringResource(R.string.info_hint_old_security), c.poor)
            Security.WPA3, Security.WPA2_WPA3, Security.WPA3_ENTERPRISE -> Hint(stringResource(R.string.info_hint_wpa3), c.good)
            else -> Unit
        }
    }
    WbCard {
        InfoRow(stringResource(R.string.info_name), name)
        Divider()
        InfoRow(stringResource(R.string.info_generation), genText ?: stringResource(R.string.info_unknown))
        Divider()
        val freq = ap?.let { stringResource(R.string.info_band_channel, it.band.label, it.channel) }
        InfoRow(stringResource(R.string.info_band), freq ?: stringResource(R.string.info_unknown))
        Divider()
        InfoRow(stringResource(R.string.info_signal), details.rssiDbm?.let { "$it dBm" } ?: stringResource(R.string.info_unknown))
        Divider()
        val link = when {
            details.linkDownMbps != null && details.linkUpMbps != null -> stringResource(R.string.info_link_both, details.linkDownMbps, details.linkUpMbps)
            details.linkDownMbps != null -> "${details.linkDownMbps} Mbps"
            else -> stringResource(R.string.info_unknown)
        }
        InfoRow(stringResource(R.string.info_link), link, sub = stringResource(R.string.info_link_sub))
        Divider()
        InfoRow(stringResource(R.string.info_security), ap?.security?.let { securityText(it) } ?: stringResource(R.string.info_unknown))
        Divider()
        InfoRow(stringResource(R.string.info_my_address), details.myAddress ?: stringResource(R.string.info_unknown))
        Divider()
        InfoRow(stringResource(R.string.info_router), details.routerAddress ?: stringResource(R.string.info_unknown))
        if (details.dns.isNotEmpty()) {
            Divider()
            InfoRow(stringResource(R.string.info_dns), details.dns.joinToString("\n"))
        }
    }
    details.routerAddress?.let { address ->
        SecondaryButton(stringResource(R.string.info_open_router), { onOpenRouter(address) }, Modifier.fillMaxWidth())
        Text(
            stringResource(R.string.info_open_router_note),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun Divider() = HorizontalDivider(color = LocalWbColors.current.track)

@Composable
private fun Hint(text: String, dot: Color) {
    val c = LocalWbColors.current
    Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.padding(top = 7.dp).size(8.dp).background(dot, CircleShape))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
    }
}

@Composable
fun securityText(s: Security): String = stringResource(
    when (s) {
        Security.OPEN -> R.string.sec_open
        Security.OWE -> R.string.sec_owe
        Security.WEP -> R.string.sec_wep
        Security.WPA -> R.string.sec_wpa
        Security.WPA2 -> R.string.sec_wpa2
        Security.WPA2_ENTERPRISE -> R.string.sec_wpa2_ent
        Security.WPA2_WPA3 -> R.string.sec_wpa2_wpa3
        Security.WPA3 -> R.string.sec_wpa3
        Security.WPA3_ENTERPRISE -> R.string.sec_wpa3_ent
        Security.UNKNOWN -> R.string.info_unknown
    },
)

/**
 * The connected network as the tools tab's lead card: name and band on top, then the last speed
 * test of this Wi-Fi as three numbers. Tapping opens the connection info page.
 */
@Composable
fun ConnectionCard(name: String, band: String, last: io.github.farerworks.wifibest.history.Measurement?, onClick: () -> Unit, nowMs: Long = System.currentTimeMillis()) {
    val c = LocalWbColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(c.card)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(c.accentSoft, CircleShape), contentAlignment = Alignment.Center) {
                LineIcon(WifiIcon, tint = c.accentText, size = 26.dp)
            }
            Spacer(Modifier.padding(start = 16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.info_card_label, band), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1)
            }
            LineIcon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.KeyboardArrowRight, tint = c.textTertiary)
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = c.track)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth()) {
            val dash = "–"
            Stat(stringResource(R.string.tools_stat_down), last?.downloadMbps?.let { "${io.github.farerworks.wifibest.measure.MeasurementText.mbps(it)} Mbps" } ?: dash, Modifier.weight(1f))
            Stat(stringResource(R.string.tools_stat_up), last?.uploadMbps?.let { "${io.github.farerworks.wifibest.measure.MeasurementText.mbps(it)} Mbps" } ?: dash, Modifier.weight(1f))
            Stat(stringResource(R.string.tools_stat_ping), last?.pingMs?.let { "$it ms" } ?: dash, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        val caption = if (last == null) {
            stringResource(R.string.tools_never)
        } else {
            val age = io.github.farerworks.wifibest.measure.MeasurementText.age(nowMs, last.measuredAtEpochMs)
            val ago = when (age.unit) {
                io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit.JUST_NOW -> stringResource(R.string.ago_just_now)
                io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit.MINUTES -> stringResource(R.string.ago_minutes, age.value)
                io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit.HOURS -> stringResource(R.string.ago_hours, age.value)
                io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit.DAYS -> stringResource(R.string.ago_days, age.value)
            }
            stringResource(R.string.tools_last_ago, ago)
        }
        Text(caption, style = MaterialTheme.typography.bodySmall, color = c.textTertiary, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
