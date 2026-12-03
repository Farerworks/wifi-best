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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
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

    /** Saves a new seat here, leaving the matched one alone ("아니에요"). */
    fun nameNewSeat(name: String) {}

    /** The matched seat is right ("맞아요"). */
    fun confirmSeat() {}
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
    /** Folded under "자세히" in the detail sheet, e.g. stability charts and router tips. */
    detailMore: @Composable (ScoredNetwork) -> Unit = {},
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
        // Hidden networks nobody can join are folded away at the end of the list.
        var showHidden by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
        val rest = result?.networks?.drop(1).orEmpty()
        val hiddenCount = rest.count { it.group.isHidden && !it.group.isConnected }
        val others = if (showHidden) rest else rest.filterNot { it.group.isHidden && !it.group.isConnected }
        val connected = result?.connected
        val badReason = badConnectionReason(state)

        val listState = rememberLazyListState()
        Column(Modifier.fillMaxSize()) {
        val c2 = c
        WbTopBar(
            title = stringResource(R.string.app_name),
            scrolled = listState.canScrollBackward,
            leading = { AppLogo(28.dp) },
            trailingTitle = {
                val latin = stringResource(R.string.app_name_latin)
                if (latin != stringResource(R.string.app_name)) {
                    Text(latin, style = MaterialTheme.typography.titleSmall, color = c2.textTertiary, modifier = Modifier.padding(top = 3.dp))
                }
            },
        ) {
            // The scans left and the wait show in the status line just below, so no badge here.
            SoftIconButton(
                RefreshIcon,
                enabled = state.cooldownMs == 0L && !state.scanning,
                busy = state.scanning,
                onClick = actions::scan,
            )
            Spacer(Modifier.width(8.dp))
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            modifier = Modifier.weight(1f),
        ) {
            gapItem { ScanStatus(state) }
            if (state.canNameSeat) {
                gapItem { SeatChip(
                        state.currentSeat?.name,
                        confirmed = state.currentSeat != null && state.currentSeat.name == state.confirmedSeatName,
                        onSave = actions::nameSeat,
                        onSaveNew = actions::nameNewSeat,
                        onConfirm = actions::confirmSeat,
                    ) }
            }
            if (!state.wifiEnabled) {
                gapItem { EmptyState(WifiIcon, stringResource(R.string.wifi_off), stringResource(R.string.open_wifi_settings), actions::openWifiPanel) }
            }
            if (!state.locationEnabled) {
                gapItem {
                    EmptyState(
                        Icons.Outlined.LocationOn,
                        stringResource(R.string.location_off),
                        stringResource(R.string.open_location_settings),
                        actions::openLocationSettings,
                        extra = stringResource(R.string.privacy_line),
                    )
                }
            }
            if (result != null && result.showSeoulTip()) {
                gapItem { SeoulTip() }
            }
            if (result != null && result.networks.isEmpty() && state.wifiEnabled && state.locationEnabled) {
                gapItem {
                    EmptyState(
                        WifiIcon,
                        stringResource(R.string.empty_list),
                        stringResource(R.string.scan_button),
                        actions::scan,
                    )
                }
            }
            if (best != null && result != null) {
                gapItem(key = "best") {
                    BestCard(
                        best = best,
                        result = result,
                        lastMeasurement = lastMeasurementFor(best),
                        stability = stabilityNote(best, state),
                        badReason = if (connected != null) badReason else null,
                        onOpen = { selectedKey = best.group.key },
                        onCompare = { connected?.let { selectedKey = it.group.key } },
                        onSwitch = actions::openWifiPanel,
                    )
                }
            }
            if (others.isNotEmpty() && result != null) {
                gapItem {
                    val text = shareText(result, state.currentSeat?.name)
                    // The title's own top padding would push it below the share button's centre line.
                    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle(stringResource(R.string.others_title, others.size), Modifier.weight(1f), top = 0.dp)
                        BlueTextButton(stringResource(R.string.share_button), { actions.share(text) }, icon = Icons.Outlined.Share)
                    }
                }
                others.forEachIndexed { i, network ->
                    item(key = network.group.key) {
                        val shape = MaterialTheme.shapes.large
                        val rowShape = when {
                            others.size == 1 -> shape
                            i == 0 -> shape.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp))
                            i == others.lastIndex -> shape.copy(topStart = CornerSize(0.dp), topEnd = CornerSize(0.dp))
                            else -> RectangleShape
                        }
                        NetworkRow(
                            network = network,
                            lastMeasurement = lastMeasurementFor(network),
                            betterCandidateHint = network.group.isConnected && result.betterCandidateExists,
                            onClick = { selectedKey = network.group.key },
                            stability = stabilityNote(network, state),
                            modifier = Modifier
                                .animateItem()
                                .clip(rowShape)
                                .background(c.card),
                        )
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
            if (hiddenCount > 0) {
                gapItem {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        BlueTextButton(
                            stringResource(if (showHidden) R.string.hidden_fold else R.string.hidden_show, hiddenCount),
                            { showHidden = !showHidden },
                        )
                    }
                }
            }
            gapItem {
                // The detailed tools moved to their own tab; point there from the end of the list.
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BlueTextButton(stringResource(R.string.now_more_in_tools), actions::openAdvanced)
                }
            }
            gapItem { Spacer(Modifier.height(if (best != null) 72.dp else 24.dp)) }
        }
        }

        // When the top card has scrolled away, keep its switch button within thumb reach.
        val bestVisible by remember {
            derivedStateOf { listState.layoutInfo.visibleItemsInfo.any { it.key == "best" } || listState.firstVisibleItemIndex == 0 }
        }
        val showSwitchBar = best != null && !best.group.isConnected && !bestVisible
        androidx.compose.animation.AnimatedVisibility(
            visible = showSwitchBar,
            enter = androidx.compose.animation.slideInVertically { it } + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.slideOutVertically { it } + androidx.compose.animation.fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            if (best != null) SwitchBar(networkName(best.group), best.score, actions::openWifiPanel)
        }

        val selected = result?.networks?.firstOrNull { it.group.key == selectedKey }
        if (selected != null) {
            DetailSheet(selected, onDismiss = { selectedKey = null }, extra = { detailExtra(selected) }, more = { detailMore(selected) }) {
                detailActions(selected)
            }
        }
    }
}

/** A list item with the usual 12dp gap below it; list rows sit flush to form one card. */
private fun LazyListScope.gapItem(key: Any? = null, content: @Composable () -> Unit) = item(key = key) {
    Box(Modifier.padding(bottom = 12.dp)) { content() }
}

/**
 * "3초 전 기준 · 다시 찾기 3번 남음", under the top bar. Tap it for the reason behind the limit;
 * it also shows by itself while waiting for the next search.
 */
@Composable
private fun ScanStatus(state: MainUiState) {
    val c = LocalWbColors.current
    var explain by remember { mutableStateOf(false) }
    Column(Modifier.padding(start = 4.dp)) {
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
        Row(Modifier.clickable { explain = !explain }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("$age · $limit", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            Spacer(Modifier.width(4.dp))
            LineIcon(Icons.Outlined.Info, tint = c.textTertiary, size = 14.dp)
        }
        if (state.lastScanRefused) {
            Text(stringResource(R.string.scan_refused), style = MaterialTheme.typography.bodySmall, color = c.poor)
        }
        if (explain || state.cooldownMs > 0) {
            Text(stringResource(R.string.scan_limit_explain), style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.padding(top = 4.dp, end = 4.dp))
        }
    }
}

/**
 * The recommendation: the top network, big, with the one thing to do about it. A warning about
 * the connected Wi-Fi sits inside as one line instead of a separate card above.
 */
@Composable
private fun BestCard(
    best: ScoredNetwork,
    result: ScoringResult,
    lastMeasurement: String?,
    stability: Note?,
    badReason: String?,
    onOpen: () -> Unit,
    onCompare: () -> Unit,
    onSwitch: () -> Unit,
) {
    val c = LocalWbColors.current
    val connected = result.connected
    val grade = scoreGrade(best.score)
    WbCard(Modifier.clickable(onClick = onOpen), padding = 24.dp) {
        Text(stringResource(R.string.hero_label), style = MaterialTheme.typography.titleSmall, color = c.accentText)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        networkName(best.group),
                        style = MaterialTheme.typography.headlineSmall,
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
                Text(
                    stringResource(R.string.grade_line, grade.word, grade.use),
                    style = MaterialTheme.typography.titleSmall,
                    color = scoreColor(best.score),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            ScoreRing(best.score)
        }
        if (stability != null) {
            Text(stability.text, style = MaterialTheme.typography.bodySmall, color = stability.color, modifier = Modifier.padding(top = 6.dp))
        } else if (lastMeasurement != null) {
            Text(lastMeasurement, style = MaterialTheme.typography.bodySmall, color = c.textTertiary, modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(16.dp))
        when {
            // Already on the best: a calm green answer where the switch button would be.
            best.group.isConnected -> Row(
                Modifier
                    .fillMaxWidth()
                    .height(io.github.farerworks.wifibest.ui.theme.Sizes.button)
                    .clip(MaterialTheme.shapes.medium)
                    .background(c.good.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                LineIcon(Icons.Outlined.CheckCircle, tint = c.good, size = 22.dp)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.hero_connected_best), style = MaterialTheme.typography.titleMedium, color = c.good)
            }
            connected != null -> {
                Text(
                    stringResource(R.string.hero_gap, best.score - connected.score, networkName(connected.group)),
                    style = MaterialTheme.typography.titleSmall,
                    color = c.textPrimary,
                )
                // Only the biggest reason here; the full list is in the detail sheet.
                result.comparison()?.bestIsBetter?.firstOrNull()?.let { d ->
                    Text(
                        stringResource(R.string.hero_main_reason, differenceText().describe(d, stringResource(R.string.compare_other_now))),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        if (badReason != null && connected != null) {
            // One 48dp strip: what is wrong, and the comparison one tap away. Details are in the sheet.
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .background(c.page)
                    .clickable(onClick = onCompare)
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LineIcon(Icons.Outlined.Warning, tint = c.poor, size = 18.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.bad_short),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.poor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                BlueTextButton(stringResource(R.string.compare_short), onCompare)
            }
        }
        when {
            best.group.isConnected && badReason != null -> {
                Spacer(Modifier.height(12.dp))
                PrimaryButton(stringResource(R.string.open_wifi_settings_full), onSwitch)
            }
            best.group.isConnected -> Unit
            connected != null -> {
                Spacer(Modifier.height(16.dp))
                PrimaryButton(stringResource(R.string.hero_switch), onSwitch)
            }
            else -> {
                Spacer(Modifier.height(4.dp))
                PrimaryButton(stringResource(R.string.hero_connect), onSwitch)
            }
        }
    }
}

@Composable
private fun Notice(message: String, actionLabel: String, onAction: () -> Unit) {
    val c = LocalWbColors.current
    WbCard {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { BlueTextButton(actionLabel, onAction) }
    }
}

@Composable
private fun PermissionScreen(denied: Boolean, actions: MainActions) {
    val c = LocalWbColors.current
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Spacer(Modifier.height(48.dp))
        LineIcon(WifiIcon, tint = c.accentText, size = 48.dp)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.perm_title), style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.perm_body), style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
        // The promise gets its own box so it is not lost at the end of the explanation.
        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(c.accentSoft).padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            LineIcon(Icons.Outlined.CheckCircle, tint = c.accentText, size = 20.dp, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.perm_privacy), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
        }
        if (denied) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                LineIcon(Icons.Outlined.Warning, tint = c.poor, size = 18.dp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.perm_denied), style = MaterialTheme.typography.bodyMedium, color = c.poor)
            }
        }
        Spacer(Modifier.weight(1f))
        if (denied) {
            PrimaryButton(stringResource(R.string.open_app_settings), actions::openAppSettings)
        } else {
            PrimaryButton(stringResource(R.string.perm_button), actions::requestPermissions)
        }
    }
}

/**
 * The app icon, drawn from its two launcher layers in a rounded square. Like a launcher, it
 * shows only the middle 72 of the 108dp layers, so the pin is not shrunk by the outer margin.
 */
@Composable
fun AppLogo(size: androidx.compose.ui.unit.Dp, corner: Float = 0.28f) {
    Box(
        Modifier.size(size).clip(androidx.compose.foundation.shape.RoundedCornerShape(size * corner)),
        contentAlignment = Alignment.Center,
    ) {
        val layer = Modifier.requiredSize(size * 1.5f)
        androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.ic_launcher_background), null, layer)
        androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.ic_launcher_foreground), null, layer)
    }
}

/** A small pale-blue pill button, 36dp tall with a 48dp touch area. */
@Composable
private fun SecondaryChipButton(text: String, onClick: () -> Unit) {
    val c = LocalWbColors.current
    Box(Modifier.height(48.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            color = c.accentText,
            modifier = Modifier
                .background(c.accentSoft, androidx.compose.foundation.shape.CircleShape)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

/** Thin bar above the tab bar: the top network and its switch button, once the card is off screen. */
@Composable
private fun SwitchBar(name: String, score: Int, onSwitch: () -> Unit) {
    val c = LocalWbColors.current
    Row(
        Modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
            .background(c.card, MaterialTheme.shapes.large)
            .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.switch_bar, name, score),
            style = MaterialTheme.typography.titleSmall,
            color = c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        androidx.compose.material3.Button(
            onClick = onSwitch,
            shape = MaterialTheme.shapes.medium,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent),
        ) { Text(stringResource(R.string.switch_bar_button), style = MaterialTheme.typography.labelLarge) }
    }
}

/** Opt-in switch for alerts while the app is closed. */
@Composable
fun NotifyCard(enabled: Boolean, denied: Boolean, onToggle: (Boolean) -> Unit, onOpenSettings: () -> Unit) {
    val c = LocalWbColors.current
    WbCard {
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
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedTrackColor = c.accent,
                    checkedThumbColor = c.onAccent,
                    uncheckedTrackColor = c.track,
                    uncheckedThumbColor = c.card,
                    uncheckedBorderColor = c.track,
                ),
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

/** "지금 자리: 창가" with the pin icon for a named seat, or a button to name the current one; opens a small dialog. */
@Composable
private fun SeatChip(
    name: String?,
    confirmed: Boolean,
    onSave: (String) -> Unit,
    onSaveNew: (String) -> Unit,
    onConfirm: () -> Unit,
) {
    val c = LocalWbColors.current
    var editing by remember { mutableStateOf(false) }
    // True when the user says the matched seat is wrong: save a new seat instead of renaming.
    var asNew by remember { mutableStateOf(false) }
    Column {
    Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (name != null) {
            LineIcon(PinIcon, tint = c.accentText)
            Spacer(Modifier.width(6.dp))
            // Tapping the name opens rename / delete; the question asks only until answered.
            Row(
                Modifier.weight(1f).clickable { asNew = false; editing = true },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(if (confirmed) R.string.seat_here else R.string.seat_here_ask, name),
                    style = MaterialTheme.typography.titleSmall,
                    color = c.textPrimary,
                )
                if (confirmed) {
                    Spacer(Modifier.width(6.dp))
                    LineIcon(Icons.Outlined.CheckCircle, tint = c.good, size = 16.dp)
                }
            }
            if (confirmed) BlueTextButton(stringResource(R.string.seat_rename), { asNew = false; editing = true })
        } else {
            BlueTextButton(stringResource(R.string.seat_name_this), { asNew = false; editing = true }, icon = PinIcon)
        }
    }
    // The question's answers on their own line, so both are easy to hit.
    if (name != null && !confirmed) {
        Row(Modifier.padding(start = 26.dp)) {
            SecondaryChipButton(stringResource(R.string.seat_yes), onConfirm)
            Spacer(Modifier.width(8.dp))
            SecondaryChipButton(stringResource(R.string.seat_no)) { asNew = true; editing = true }
        }
    }
    }
    if (editing) {
        var text by remember { mutableStateOf(if (asNew) "" else name ?: "") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(if (asNew) R.string.seat_new_title else R.string.seat_dialog_title)) },
            text = {
                Column {
                    Text(
                        if (asNew) stringResource(R.string.seat_new_body, name ?: "") else stringResource(R.string.seat_dialog_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(30) },
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.seat_placeholder)) },
                    )
                    Spacer(Modifier.height(10.dp))
                    // Common names, one tap each; typing stays possible for anything else.
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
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
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    editing = false
                    if (asNew) onSaveNew(text) else onSave(text)
                }) { Text(stringResource(R.string.seat_save)) }
            },
            dismissButton = {
                Row {
                    if (name != null && !asNew) {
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
