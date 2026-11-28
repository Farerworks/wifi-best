package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scan.ScanThrottleTracker
import io.github.farerworks.wifibest.scoring.ScoredNetwork

/** Callbacks from the main screen to the activity, which owns intents and permission requests. */
interface MainActions {
    fun requestPermissions()
    fun openAppSettings()
    fun openLocationSettings()
    fun openWifiPanel()
    fun scan()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainUiState,
    actions: MainActions,
    permissionDenied: Boolean,
    lastMeasurementFor: @Composable (ScoredNetwork) -> String? = { null },
    detailActions: @Composable (ScoredNetwork) -> Unit = {},
) {
    var selectedKey by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
        if (!state.permissionsGranted) {
            PermissionScreen(permissionDenied, actions, Modifier.padding(padding))
            return@Scaffold
        }
        val result = state.result
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item { ScanStatusBar(state, onScan = actions::scan) }
            if (!state.wifiEnabled) {
                item { Banner(stringResource(R.string.wifi_off), stringResource(R.string.open_wifi_settings), actions::openWifiPanel) }
            }
            if (!state.locationEnabled) {
                item {
                    Banner(stringResource(R.string.location_off), stringResource(R.string.open_location_settings), actions::openLocationSettings)
                }
            }
            if (result != null && result.betterCandidateExists) {
                val best = result.networks.first()
                item {
                    Banner(
                        stringResource(R.string.better_candidate, networkName(best.group)),
                        stringResource(R.string.open_wifi_settings_short),
                        actions::openWifiPanel,
                        emphasis = true,
                    )
                }
            }
            if (result != null && result.networks.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.empty_list),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(result?.networks.orEmpty(), key = { it.group.key }) { network ->
                NetworkItem(
                    network = network,
                    lastMeasurement = lastMeasurementFor(network),
                    betterCandidateHint = network.group.isConnected && result?.betterCandidateExists == true,
                    onClick = { selectedKey = network.group.key },
                )
            }
        }
        val selected = result?.networks?.firstOrNull { it.group.key == selectedKey }
        if (selected != null) {
            DetailSheet(selected, onDismiss = { selectedKey = null }) { detailActions(selected) }
        }
    }
}

@Composable
private fun ScanStatusBar(state: MainUiState, onScan: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        state.scanning -> stringResource(R.string.scanning)
                        state.resultsAgeMs != null -> ageText(state.resultsAgeMs)
                        else -> stringResource(R.string.no_results_yet)
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    when {
                        state.systemThrottleEnabled == false -> stringResource(R.string.throttle_off)
                        state.cooldownMs > 0 -> stringResource(R.string.cooldown, mmss(state.cooldownMs))
                        else -> stringResource(R.string.scans_left, state.scansLeft, ScanThrottleTracker.MAX_SCANS)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.lastScanRefused) {
                    Text(
                        stringResource(R.string.scan_refused),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            FilledTonalButton(onClick = onScan, enabled = state.cooldownMs == 0L && !state.scanning) {
                Text(if (state.cooldownMs > 0) mmss(state.cooldownMs) else stringResource(R.string.scan_button))
            }
        }
    }
}

@Composable
private fun Banner(message: String, actionLabel: String, onAction: () -> Unit, emphasis: Boolean = false) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (emphasis) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(message, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onAction, modifier = Modifier.align(Alignment.End)) { Text(actionLabel) }
        }
    }
}

@Composable
private fun PermissionScreen(denied: Boolean, actions: MainActions, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.perm_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(stringResource(R.string.perm_body), style = MaterialTheme.typography.bodyMedium)
            if (denied) {
                Text(stringResource(R.string.perm_denied), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                Button(onClick = actions::openAppSettings) { Text(stringResource(R.string.open_app_settings)) }
            } else {
                Button(onClick = actions::requestPermissions) { Text(stringResource(R.string.perm_button)) }
            }
        }
    }
}
