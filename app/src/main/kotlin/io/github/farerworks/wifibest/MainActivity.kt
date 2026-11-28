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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.farerworks.wifibest.scan.Permissions
import io.github.farerworks.wifibest.ui.ComparisonSection
import io.github.farerworks.wifibest.ui.DetailActions
import io.github.farerworks.wifibest.ui.MainActions
import io.github.farerworks.wifibest.ui.lastMeasurementText
import io.github.farerworks.wifibest.ui.MainScreen
import io.github.farerworks.wifibest.ui.StabilitySection
import io.github.farerworks.wifibest.ui.theme.WifiBestTheme

class MainActivity : ComponentActivity(), MainActions {
    private val viewModel: MainViewModel by viewModels()
    private val permissionDenied = mutableStateOf(false)

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            permissionDenied.value = !Permissions.allGranted(this)
            viewModel.refreshEnvironment()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WifiBestTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                val denied by permissionDenied
                MainScreen(
                    state = state,
                    actions = this,
                    permissionDenied = denied,
                    lastMeasurementFor = { lastMeasurementText(state.lastMeasurements[it.group.key]) },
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
                    detailExtra = { network ->
                        ComparisonSection(state.result, network)
                        StabilitySection(state)
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshEnvironment()
    }

    override fun onStop() {
        super.onStop()
        viewModel.setForeground(false)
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

    override fun scan() = viewModel.requestScan()
}
