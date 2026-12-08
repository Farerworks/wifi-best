package io.github.farerworks.wifibest

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import android.Manifest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.farerworks.wifibest.about.AboutActions
import io.github.farerworks.wifibest.about.AboutScreen
import io.github.farerworks.wifibest.about.AppInfo
import io.github.farerworks.wifibest.about.CrashRecorder
import io.github.farerworks.wifibest.about.OnboardingScreen
import io.github.farerworks.wifibest.about.OnboardingState
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import io.github.farerworks.wifibest.advanced.ToolsScreen
import io.github.farerworks.wifibest.ui.AppTab
import io.github.farerworks.wifibest.ui.AppTabs
import io.github.farerworks.wifibest.ui.HistoryScreen
import io.github.farerworks.wifibest.ui.NotifyCard
import io.github.farerworks.wifibest.notify.AppVisibility
import io.github.farerworks.wifibest.notify.BackgroundPermissions
import io.github.farerworks.wifibest.notify.NotifyScheduler
import io.github.farerworks.wifibest.scan.Permissions
import io.github.farerworks.wifibest.ui.ComparisonSection
import io.github.farerworks.wifibest.ui.DetailActions
import io.github.farerworks.wifibest.ui.HomeSection
import io.github.farerworks.wifibest.ui.MainActions
import io.github.farerworks.wifibest.ui.lastMeasurementText
import io.github.farerworks.wifibest.ui.recallText
import io.github.farerworks.wifibest.ui.MainScreen
import io.github.farerworks.wifibest.ui.StabilitySection
import io.github.farerworks.wifibest.ui.theme.WifiBestTheme

class MainActivity : ComponentActivity(), MainActions, AboutActions {
    private val tab = mutableStateOf(AppTab.NOW)
    private val showIntro = mutableStateOf(false)

    private val viewModel: MainViewModel by viewModels()
    private val permissionDenied = mutableStateOf(false)

    /** Shows the "choose Allow all the time" explanation before Android's own screen. */
    private val showBackgroundExplain = mutableStateOf(false)
    private var askedNotifications = false
    private var askedBackground = false

    private val notificationLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { continueEnablingAlerts() }

    private val backgroundLocationLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { continueEnablingAlerts() }

    /** Spreadsheet export: Android's own "save as" screen, so no storage permission is needed. */
    private val exportLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            if (uri != null) viewModel.exportCsv(contentResolver, uri)
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            permissionDenied.value = !Permissions.allGranted(this)
            viewModel.refreshEnvironment()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashRecorder.install(this)
        showIntro.value = !OnboardingState.done(this)
        enableEdgeToEdge()
        setContent {
            WifiBestTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                val denied by permissionDenied
                if (showIntro.value) {
                    OnboardingScreen(onDone = {
                        OnboardingState.markDone(this@MainActivity)
                        showIntro.value = false
                    })
                    return@WifiBestTheme
                }
                val main: @Composable () -> Unit = {
                    MainScreen(
                        state = state,
                        actions = this@MainActivity,
                        permissionDenied = denied,
                        lastMeasurementFor = {
                            recallText(state.seatRecall[it.group.key]) ?: lastMeasurementText(state.lastMeasurements[it.group.key])
                        },
                        detailActions = { network ->
                            DetailActions(
                                network,
                                state,
                                onConnect = ::openWifiPanel,
                                onMeasure = viewModel::measure,
                                onCompareData = viewModel::compareWithData,
                                onOpenWifiSettings = ::openWifiSettings,
                            )
                        },
                        detailExtra = { network -> ComparisonSection(state.result, network) },
                        detailMore = {
                            StabilitySection(state)
                            HomeSection(state.result, it)
                        },
                    )
                }
                // Before the permission is granted there is nothing to put in the other tabs.
                if (!state.permissionsGranted) {
                    main()
                } else {
                    var current by tab
                    if (current != AppTab.NOW) BackHandler { current = AppTab.NOW }
                    AppTabs(current, onSelect = { current = it }) { t ->
                        when (t) {
                            AppTab.NOW -> main()
                            AppTab.HISTORY -> HistoryScreen(
                                state,
                                onExport = { exportLauncher.launch("bestifi-records.csv") },
                                onMeasure = { current = AppTab.TOOLS },
                            )
                            AppTab.TOOLS -> ToolsScreen(
                                state,
                                compare = {
                                    io.github.farerworks.wifibest.ui.DataComparePage(
                                        state.result?.connected,
                                        state,
                                        carrier = carrierName(),
                                        actions = compareActions,
                                    )
                                },
                                onSpotCheck = viewModel::spotCheck,
                                onNameSpot = viewModel::nameSpot,
                            ) {
                                val connected = state.result?.connected
                                if (connected == null) {
                                    io.github.farerworks.wifibest.ui.WbCard { Text(stringResource(R.string.tools_not_connected)) }
                                } else {
                                    io.github.farerworks.wifibest.ui.SpeedTestPage(
                                        state,
                                        connected,
                                        onStart = { viewModel.measure(connected) },
                                        onStop = viewModel::stopMeasure,
                                    )
                                }
                            }
                            AppTab.SETTINGS -> AboutScreen(state, this@MainActivity, onBack = {}, asTab = true) {
                                NotifyCard(state.notifyEnabled, state.notifyDenied, ::setNotify, ::openAppSettings)
                            }
                        }
                    }
                }
                if (showBackgroundExplain.value) {
                    AlertDialog(
                        onDismissRequest = { showBackgroundExplain.value = false },
                        title = { Text(stringResource(R.string.notify_explain_title)) },
                        text = { Text(stringResource(R.string.notify_explain_body)) },
                        confirmButton = {
                            TextButton(onClick = {
                                showBackgroundExplain.value = false
                                askedBackground = true
                                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                            }) { Text(stringResource(R.string.notify_explain_continue)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showBackgroundExplain.value = false }) {
                                Text(stringResource(R.string.notify_explain_later))
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AppVisibility.foreground = true
        viewModel.refreshEnvironment()
    }

    override fun onStop() {
        super.onStop()
        AppVisibility.foreground = false
        viewModel.setForeground(false)
    }

    override fun setNotify(on: Boolean) {
        if (!on) {
            NotifyScheduler.disable(this)
            viewModel.setNotifyDenied(false)
            viewModel.refreshNotify()
            return
        }
        askedNotifications = false
        askedBackground = false
        continueEnablingAlerts()
    }

    /**
     * Walks through the permissions alerts need, one at a time: notifications (Android 13+),
     * then location "Allow all the time" (Android 10+, after an explanation). Turns alerts on
     * only when everything is granted; otherwise shows why they are still off.
     */
    private fun continueEnablingAlerts() {
        if (!Permissions.allGranted(this)) {
            viewModel.setNotifyDenied(true)
            return
        }
        if (!BackgroundPermissions.notificationsGranted(this) && !askedNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askedNotifications = true
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        if (!BackgroundPermissions.backgroundLocationGranted(this) && !askedBackground) {
            showBackgroundExplain.value = true
            return
        }
        if (BackgroundPermissions.allGranted(this)) {
            NotifyScheduler.enable(this)
            viewModel.setNotifyDenied(false)
        } else {
            viewModel.setNotifyDenied(true)
        }
        viewModel.refreshNotify()
    }

    override fun requestPermissions() = permissionLauncher.launch(Permissions.required)

    override fun openAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
    }

    override fun openLocationSettings() = startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))

    /**
     * Opens the system Wi-Fi picker. Apps cannot switch networks for the user, so the user picks
     * the network there. Android 10+ shows a panel over the app; older versions open Wi-Fi settings.
     */
    override fun openWifiPanel() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        startActivity(intent)
    }

    override fun openWifiSettings() = startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))

    /** Android's internet panel (Wi-Fi and mobile data switches together), or [fallback] before Android 10. */
    private fun openInternetPanel(fallback: String) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY) else Intent(fallback)
        runCatching { startActivity(intent) }.onFailure { startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
    }

    /** The mobile network's name as the phone reports it ("SKT"), or null when unknown. */
    private fun carrierName(): String? =
        runCatching { getSystemService(android.telephony.TelephonyManager::class.java)?.networkOperatorName }.getOrNull()?.takeIf { it.isNotBlank() }

    private val compareActions = object : io.github.farerworks.wifibest.ui.CompareActions {
        override fun compare(network: io.github.farerworks.wifibest.scoring.ScoredNetwork) = viewModel.compareWithData(network)
        override fun stop() = viewModel.stopCompare()
        override fun recheck() = viewModel.checkDataAvailability()
        override fun useData() = openInternetPanel(Settings.ACTION_WIFI_SETTINGS)
        override fun turnOnData() = openInternetPanel(Settings.ACTION_DATA_ROAMING_SETTINGS)
        override fun openAirplaneSettings() = startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
        override fun connectWifi() = openWifiPanel()
        override fun openWifiSettings() = this@MainActivity.openWifiSettings()
    }

    override fun scan() = viewModel.requestScan()

    override fun nameSeat(name: String) = viewModel.nameCurrentSeat(name)

    override fun nameNewSeat(name: String) = viewModel.nameNewSeat(name)

    override fun confirmSeat() = viewModel.confirmSeat()

    override fun openAdvanced() {
        tab.value = AppTab.TOOLS
    }

    override fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching { startActivity(Intent.createChooser(send, null)) }
    }

    override fun openAbout() {
        tab.value = AppTab.SETTINGS
    }

    override fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    override fun sendEmail(subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(AppInfo.EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        runCatching { startActivity(intent) }.onFailure { copyText(body) }
    }

    override fun copyText(text: String) {
        val clipboard = getSystemService(android.content.ClipboardManager::class.java)
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("BestiFi", text))
        android.widget.Toast.makeText(this, R.string.copied, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun clearHistory() = viewModel.clearHistory()
}
