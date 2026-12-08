package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import io.github.farerworks.wifibest.scoring.InternetStatus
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
