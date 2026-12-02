package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.CompareStep
import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.DataVerdict
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.scoring.InternetStatus
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scoring.ScoringResult
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import kotlin.math.roundToInt

/** Stability below this, once known, counts as a bad connection worth warning about. */
const val UNSTEADY_BELOW = 60.0

/** Why the connected Wi-Fi is bad right now, or null when it is fine (or not known yet). */
@Composable
fun badConnectionReason(state: MainUiState): String? {
    val connected = state.result?.connected ?: return null
    if (state.monitor.key != connected.group.key) return null
    return when {
        state.monitor.internet == InternetStatus.NO_INTERNET -> stringResource(R.string.bad_no_internet)
        state.monitor.internet == InternetStatus.SIGN_IN_REQUIRED -> stringResource(R.string.bad_sign_in)
        state.stability?.isReliable == true && state.stability.score < UNSTEADY_BELOW ->
            stringResource(R.string.bad_unsteady, state.stability.drops, (state.stability.lossRate * 100).roundToInt())
        else -> null
    }
}

/** Warning card at the top of the list when the connected Wi-Fi is bad. */
@Composable
fun BadConnectionNotice(reason: String, connectedName: String, hasBetter: Boolean, onCompare: () -> Unit, onSwitch: () -> Unit) {
    val c = LocalWbColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.card, MaterialTheme.shapes.large)
            .padding(20.dp),
    ) {
        Text(stringResource(R.string.bad_title, connectedName), style = MaterialTheme.typography.titleMedium, color = c.poor)
        Spacer(Modifier.height(4.dp))
        Text(reason, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        Spacer(Modifier.height(14.dp))
        // With a better network around, the top card right below already offers the switch.
        if (!hasBetter) {
            PrimaryButton(stringResource(R.string.open_wifi_settings_full), onSwitch)
            Spacer(Modifier.height(8.dp))
        }
        SecondaryButton(stringResource(R.string.compare_data_button), onCompare)
    }
}

/** Detail-sheet block: test Wi-Fi against mobile data, then show the verdict and what to do. */
@Composable
fun DataCompareResults(
    network: ScoredNetwork,
    state: MainUiState,
    onOpenWifiSettings: () -> Unit,
) {
    val result = state.dataComparison?.takeIf { it.first == network.group.key }?.second ?: return
    Column {
        DataCompareResult(result)
        if (result.verdict == DataVerdict.DATA_BETTER) {
            Spacer(Modifier.height(12.dp))
            AvoidGuide(networkName(network.group), onOpenWifiSettings)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DataCompareResult(r: DataComparison) {
    val c = LocalWbColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.page, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        Row {
            Side(stringResource(R.string.side_wifi), r.wifi, Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Side(stringResource(R.string.side_data), r.data, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        val times = r.timesFaster?.let { String.format(java.util.Locale.ROOT, "%.1f", it) }
        val (text, color) = when (r.verdict) {
            DataVerdict.DATA_BETTER ->
                (times?.let { stringResource(R.string.verdict_data_times, it) } ?: stringResource(R.string.verdict_data)) to c.poor
            DataVerdict.WIFI_BETTER ->
                (times?.let { stringResource(R.string.verdict_wifi_times, it) } ?: stringResource(R.string.verdict_wifi)) to c.good
            DataVerdict.SIMILAR -> stringResource(R.string.verdict_similar) to c.textPrimary
            DataVerdict.NO_DATA -> stringResource(R.string.verdict_no_data) to c.textSecondary
            DataVerdict.BOTH_FAILED -> stringResource(R.string.verdict_both_failed) to c.poor
        }
        Text(text, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun Side(label: String, r: SpeedResult?, modifier: Modifier) {
    val c = LocalWbColors.current
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        val mbps = r?.downloadMbps
        Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
            Text(
                mbps?.let { MeasurementText.mbps(it) } ?: "-",
                style = MaterialTheme.typography.headlineSmall,
                color = c.textPrimary,
            )
            Text(" Mbps", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text(
            r?.uploadMbps?.let { stringResource(R.string.history_up, MeasurementText.mbps(it) + " Mbps") } ?: stringResource(R.string.compare_up_unknown),
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
        )
        Text(
            r?.pingMs?.let { stringResource(R.string.latency_short, it) } ?: stringResource(R.string.measure_unknown),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
        )
    }
}

/**
 * The tools tab's own comparison page: one button, a progress line naming the network being
 * tested, and the two results side by side with a one-line verdict.
 */
@Composable
fun DataComparePage(
    network: ScoredNetwork,
    state: MainUiState,
    onCompare: (ScoredNetwork) -> Unit,
    onOpenWifiSettings: () -> Unit,
) {
    val c = LocalWbColors.current
    Column {
        Text(stringResource(R.string.compare_page_intro, networkName(network.group)), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        Spacer(Modifier.height(12.dp))
        DataCompareResults(network, state, onOpenWifiSettings)
        PrimaryButton(
            stringResource(if (state.comparingWithData) R.string.comparing_short else R.string.compare_data_button),
            onClick = { onCompare(network) },
            enabled = !state.comparingWithData,
        )
        Text(stringResource(R.string.tool_data_sub), style = MaterialTheme.typography.bodySmall, color = c.textTertiary, modifier = Modifier.padding(top = 4.dp))
        if (state.comparingWithData) {
            androidx.compose.material3.LinearProgressIndicator(
                color = c.accent,
                trackColor = c.track,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            state.compareStep?.let { step ->
                Text(
                    stringResource(if (step == CompareStep.WIFI) R.string.comparing_wifi else R.string.comparing_data),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/** How to stop the phone from joining this Wi-Fi again. Apps cannot change this themselves. */
@Composable
fun AvoidGuide(name: String, onOpenWifiSettings: () -> Unit) {
    val c = LocalWbColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.accentSoft, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        Text(stringResource(R.string.avoid_title, name), style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.avoid_steps, name), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        Spacer(Modifier.height(4.dp))
        BlueTextButton(stringResource(R.string.open_wifi_settings_full), onOpenWifiSettings)
    }
}

/**
 * Seoul's free Wi-Fi: "SEOUL" needs the sign-in page every time, while "SEOUL_Secure" (ID and
 * password both "seoul", per the city) signs in once, then connects automatically and is
 * encrypted. Shown when both are around and the phone is not already on the secure one.
 */
fun ScoringResult.showSeoulTip(): Boolean {
    val names = networks.mapNotNull { it.group.ssid }.toSet()
    val onSecure = connected?.group?.ssid?.startsWith("SEOUL_Secure") == true
    return "SEOUL" in names && names.any { it.startsWith("SEOUL_Secure") } && !onSecure
}

@Composable
fun SeoulTip() {
    val c = LocalWbColors.current
    WbCard {
        Text(stringResource(R.string.tip_seoul_title), style = MaterialTheme.typography.titleSmall, color = c.accentText)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.tip_seoul_body), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
    }
}
