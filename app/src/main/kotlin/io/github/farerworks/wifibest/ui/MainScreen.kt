package io.github.farerworks.wifibest.ui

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scoring.ScoringResult
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** Callbacks from the main screen to the activity, which owns intents and permission requests. */
interface MainActions {
    fun requestPermissions()
    fun openAppSettings()
    fun openLocationSettings()
    fun openWifiPanel()
    fun openWifiSettings()
    fun scan()
    fun setNotify(on: Boolean)
    fun openAbout()
    fun nameSeat(name: String)
    fun share(text: String)
    fun openAdvanced()
}

@Composable
fun MainScreen(
    state: MainUiState,
    actions: MainActions,
    permissionDenied: Boolean,
    lastMeasurementFor: @Composable (ScoredNetwork) -> String? = { null },
    detailActions: @Composable (ScoredNetwork) -> Unit = {},
    /** Shown in the detail sheet after the score breakdown, e.g. the stability section. */
    detailExtra: @Composable (ScoredNetwork) -> Unit = {},
) {
    val c = LocalWbColors.current
    var selectedKey by remember { mutableStateOf<String?>(null) }

    Box(
        Modifier
            .fillMaxSize()
            .background(if (state.permissionsGranted) c.page else c.card)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        if (!state.permissionsGranted) {
            PermissionScreen(permissionDenied, actions)
            return@Box
        }
        val result = state.result
        val best = result?.networks?.firstOrNull()
        val others = result?.networks?.drop(1).orEmpty()
        val connected = result?.connected
        val badReason = badConnectionReason(state)

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { Header(state, onScan = actions::scan) }
            if (state.canNameSeat) {
                item { SeatChip(state.currentSeat?.name, onSave = actions::nameSeat) }
            }
            if (!state.wifiEnabled) {
                item { Notice(stringResource(R.string.wifi_off), stringResource(R.string.open_wifi_settings), actions::openWifiPanel) }
            }
            if (!state.locationEnabled) {
                item {
                    Notice(stringResource(R.string.location_off), stringResource(R.string.open_location_settings), actions::openLocationSettings)
                }
            }
            if (connected != null && badReason != null) {
                item {
                    BadConnectionNotice(
                        reason = badReason,
                        connectedName = networkName(connected.group),
                        hasBetter = result.betterCandidateExists,
                        onCompare = { selectedKey = connected.group.key },
                        onSwitch = actions::openWifiPanel,
                    )
                }
                item {
                    val text = shareText(result, state.currentSeat?.name)
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        BlueTextButton("↗ " + stringResource(R.string.share_button), { actions.share(text) })
                    }
                }
            }
            if (result != null && result.showSeoulTip()) {
                item { SeoulTip() }
            }
            if (result != null && result.networks.isEmpty()) {
                item {
                    WbCard {
                        Text(
                            stringResource(R.string.empty_list),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        )
                    }
                }
            }
            if (best != null && result != null) {
                item {
                    BestCard(
                        best = best,
                        result = result,
                        lastMeasurement = lastMeasurementFor(best),
                        stability = stabilityNote(best, state),
                        onOpen = { selectedKey = best.group.key },
                        onSwitch = actions::openWifiPanel,
                    )
                }
            }
            if (others.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.others_title, others.size)) }
                item {
                    Column(Modifier.fillMaxWidth().background(c.card, MaterialTheme.shapes.large).padding(vertical = 6.dp)) {
                        others.forEach { network ->
                            NetworkRow(
                                network = network,
                                lastMeasurement = lastMeasurementFor(network),
                                betterCandidateHint = network.group.isConnected && result?.betterCandidateExists == true,
                                onClick = { selectedKey = network.group.key },
                                stability = stabilityNote(network, state),
                            )
                        }
                    }
                }
            }
            item { SecondaryButton(stringResource(R.string.advanced_entry), actions::openAdvanced) }
            item { NotifyCard(state.notifyEnabled, state.notifyDenied, actions::setNotify, actions::openAppSettings) }
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BlueTextButton(stringResource(R.string.about_entry), actions::openAbout)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }

        val selected = result?.networks?.firstOrNull { it.group.key == selectedKey }
        if (selected != null) {
            DetailSheet(selected, onDismiss = { selectedKey = null }, extra = { detailExtra(selected) }) { detailActions(selected) }
        }
    }
}

@Composable
private fun Header(state: MainUiState, onScan: () -> Unit) {
    val c = LocalWbColors.current
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
            val age = when {
                state.scanning -> stringResource(R.string.scanning)
                state.resultsAgeMs != null -> ageText(state.resultsAgeMs)
                else -> stringResource(R.string.no_results_yet)
            }
            val limit = when {
                state.systemThrottleEnabled == false -> stringResource(R.string.throttle_off_short)
                state.cooldownMs > 0 -> stringResource(R.string.cooldown_short, mmss(state.cooldownMs))
                else -> stringResource(R.string.scans_left_short, state.scansLeft)
            }
            Text("$age · $limit", style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
            if (state.lastScanRefused) {
                Text(stringResource(R.string.scan_refused), style = MaterialTheme.typography.bodySmall, color = c.poor)
            }
        }
        BlueTextButton(
            text = if (state.cooldownMs > 0) mmss(state.cooldownMs) else stringResource(R.string.scan_button),
            onClick = onScan,
            enabled = state.cooldownMs == 0L && !state.scanning,
        )
    }
}

/** The recommendation: the top network, big, with the one thing to do about it. */
@Composable
private fun BestCard(
    best: ScoredNetwork,
    result: ScoringResult,
    lastMeasurement: String?,
    stability: Note?,
    onOpen: () -> Unit,
    onSwitch: () -> Unit,
) {
    val c = LocalWbColors.current
    val connected = result.connected
    WbCard(Modifier.clickable(onClick = onOpen), padding = 24.dp) {
        Text(stringResource(R.string.hero_label), style = MaterialTheme.typography.titleSmall, color = c.accent)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        networkName(best.group),
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (best.group.isConnected) {
                        Spacer(Modifier.width(8.dp))
                        Pill(stringResource(R.string.connected), strong = true)
                    }
                }
                Text(networkSubtitle(best), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            }
            ScoreText(best.score, big = true)
        }
        if (stability != null) {
            Text(stability.text, style = MaterialTheme.typography.bodySmall, color = stability.color, modifier = Modifier.padding(top = 4.dp))
        }
        val note = lastMeasurement ?: best.penalties.firstOrNull()?.let { penaltyText().describe(it) }
        if (note != null) {
            Text(note, style = MaterialTheme.typography.bodySmall, color = c.textTertiary, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(20.dp))
        when {
            best.group.isConnected -> Text(
                "✓  " + stringResource(R.string.hero_connected_best),
                style = MaterialTheme.typography.titleSmall,
                color = c.good,
            )
            connected != null -> {
                Text(
                    stringResource(R.string.hero_gap, networkName(connected.group), best.score - connected.score),
                    style = MaterialTheme.typography.titleSmall,
                    color = c.textPrimary,
                )
                result.comparison()?.let {
                    Spacer(Modifier.height(8.dp))
                    ComparisonLines(it)
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(stringResource(R.string.hero_switch), onSwitch)
            }
            else -> PrimaryButton(stringResource(R.string.hero_connect), onSwitch)
        }
    }
}

@Composable
private fun Notice(message: String, actionLabel: String, onAction: () -> Unit) {
    val c = LocalWbColors.current
    WbCard(padding = 16.dp) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { BlueTextButton(actionLabel, onAction) }
    }
}

@Composable
private fun PermissionScreen(denied: Boolean, actions: MainActions) {
    val c = LocalWbColors.current
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Spacer(Modifier.height(48.dp))
        Text(stringResource(R.string.perm_title), style = MaterialTheme.typography.headlineMedium, color = c.textPrimary)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.perm_body), style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
        if (denied) {
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.perm_denied), style = MaterialTheme.typography.bodyMedium, color = c.poor)
        }
        Spacer(Modifier.weight(1f))
        if (denied) {
            PrimaryButton(stringResource(R.string.open_app_settings), actions::openAppSettings)
        } else {
            PrimaryButton(stringResource(R.string.perm_button), actions::requestPermissions)
        }
    }
}

/** Opt-in switch for alerts while the app is closed. */
@Composable
private fun NotifyCard(enabled: Boolean, denied: Boolean, onToggle: (Boolean) -> Unit, onOpenSettings: () -> Unit) {
    val c = LocalWbColors.current
    WbCard(padding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.notify_card_title),
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
                modifier = Modifier.weight(1f),
            )
            androidx.compose.material3.Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = androidx.compose.material3.SwitchDefaults.colors(checkedTrackColor = c.accent),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.notify_card_body), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        Text(
            stringResource(R.string.notify_card_permission),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(top = 6.dp),
        )
        if (denied) {
            Text(
                stringResource(R.string.notify_denied),
                style = MaterialTheme.typography.bodySmall,
                color = c.poor,
                modifier = Modifier.padding(top = 6.dp),
            )
            BlueTextButton(stringResource(R.string.open_app_settings), onOpenSettings)
        }
    }
}

/** "📍 창가" for a named seat, or a button to name the current one; opens a small dialog. */
@Composable
private fun SeatChip(name: String?, onSave: (String) -> Unit) {
    val c = LocalWbColors.current
    var editing by remember { mutableStateOf(false) }
    Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (name != null) {
            Text(
                "📍 " + stringResource(R.string.seat_here, name),
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary,
                modifier = Modifier.weight(1f),
            )
            BlueTextButton(stringResource(R.string.seat_rename), { editing = true })
        } else {
            BlueTextButton("📍 " + stringResource(R.string.seat_name_this), { editing = true })
        }
    }
    if (editing) {
        var text by remember { mutableStateOf(name ?: "") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.seat_dialog_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.seat_dialog_body), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(30) },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.seat_placeholder)) },
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    editing = false
                    onSave(text)
                }) { Text(stringResource(R.string.seat_save)) }
            },
            dismissButton = {
                Row {
                    if (name != null) {
                        androidx.compose.material3.TextButton(onClick = {
                            editing = false
                            onSave("")
                        }) { Text(stringResource(R.string.seat_delete), color = c.poor) }
                    }
                    androidx.compose.material3.TextButton(onClick = { editing = false }) {
                        Text(stringResource(R.string.notify_explain_cancel))
                    }
                }
            },
        )
    }
}

/**
 * Text for sharing the ranking, e.g. to a chat: the top three with scores and a download link.
 * Includes network names, which the user chooses to share; nothing else about the phone.
 */
@Composable
fun shareText(result: ScoringResult, seatName: String?): String {
    val lines = mutableListOf(
        if (seatName != null) stringResource(R.string.share_title_seat, seatName) else stringResource(R.string.share_title),
    )
    result.networks.take(3).forEach { n ->
        lines += stringResource(R.string.share_line, n.rank, networkName(n.group), n.score)
    }
    lines += ""
    lines += stringResource(R.string.share_footer, io.github.farerworks.wifibest.about.AppInfo.DOWNLOAD_URL)
    return lines.joinToString("\n")
}
