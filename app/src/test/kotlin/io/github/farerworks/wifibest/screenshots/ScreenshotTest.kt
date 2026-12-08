package io.github.farerworks.wifibest.screenshots

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.ui.DetailActions
import io.github.farerworks.wifibest.ui.DetailContent
import io.github.farerworks.wifibest.ui.MainActions
import io.github.farerworks.wifibest.ui.MainScreen
import io.github.farerworks.wifibest.ui.lastMeasurementText
import io.github.farerworks.wifibest.ui.theme.WifiBestTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the main screens with [SampleScan] data. Run `./gradlew :app:recordRoborazziDebug`
 * to write the images to docs/screenshots/.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ko-w400dp-h880dp-xxhdpi")
class ScreenshotTest {

    private val noActions = object : MainActions {
        override fun requestPermissions() = Unit
        override fun openAppSettings() = Unit
        override fun openLocationSettings() = Unit
        override fun openWifiPanel() = Unit
        override fun openWifiSettings() = Unit
        override fun scan() = Unit
        override fun setNotify(on: Boolean) = Unit
        override fun openAbout() = Unit
        override fun nameSeat(name: String) = Unit
        override fun share(text: String) = Unit
        override fun openAdvanced() = Unit
    }

    private fun path(name: String) = "../docs/screenshots/$name.png"

    @Composable
    private fun Main(state: MainUiState, dark: Boolean) = WifiBestTheme(dark = dark, dynamicColor = false) {
        MainScreen(
            state = state,
            actions = noActions,
            permissionDenied = false,
            lastMeasurementFor = {
                io.github.farerworks.wifibest.ui.recallText(state.seatRecall[it.group.key])
                    ?: lastMeasurementText(state.lastMeasurements[it.group.key])
            },
        )
    }

    @Test fun list() = captureRoboImage(path("1_list")) { Main(SampleScan.state(), dark = false) }

    @Test @Config(qualifiers = "+night")
    fun listDarkThrottled() = captureRoboImage(path("2_list_dark_cooldown")) {
        Main(SampleScan.state().copy(scansLeft = 0, cooldownMs = 83_000), dark = true)
    }

    @Test fun detailBest() = captureRoboImage(path("3_detail_best")) { Detail(SampleScan.result.networks.first()) }

    @Test fun detailLookalike() = captureRoboImage(path("3b_detail_lookalike")) { Detail(SampleScan.result.networks.first { it.group.lookalike }) }

    @Test @Config(qualifiers = "ko-w400dp-h2300dp-xxhdpi")
    fun detailConnected() = captureRoboImage(path("4_detail_connected")) {
        Detail(SampleScan.result.networks.first { it.group.isConnected })
    }

    @Test @Config(qualifiers = "ko-w400dp-h1500dp-xxhdpi")
    fun seoulTip() = captureRoboImage(path("7_seoul_sign_in")) { Main(SampleScan.seoulState(), dark = false) }

    @Composable
    internal fun Tabs(tab: io.github.farerworks.wifibest.ui.AppTab, dark: Boolean = false, fontScale: Float = 1f) = WifiBestTheme(dark = dark, dynamicColor = false) {
        val state = SampleScan.state()
        val density = androidx.compose.ui.platform.LocalDensity.current
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density.density, fontScale),
        ) {
        io.github.farerworks.wifibest.ui.AppTabs(tab, onSelect = {}) { t ->
            when (t) {
                io.github.farerworks.wifibest.ui.AppTab.NOW -> MainScreen(state = state, actions = noActions, permissionDenied = false)
                io.github.farerworks.wifibest.ui.AppTab.HISTORY -> io.github.farerworks.wifibest.ui.HistoryScreen(state, onExport = {}, onMeasure = {})
                io.github.farerworks.wifibest.ui.AppTab.TOOLS -> io.github.farerworks.wifibest.advanced.ToolsScreen(state, hasMobileData = true) {}
                io.github.farerworks.wifibest.ui.AppTab.SETTINGS -> io.github.farerworks.wifibest.about.AboutScreen(state, noAbout, onBack = {}, asTab = true) {
                    io.github.farerworks.wifibest.ui.NotifyCard(false, false, {}, {})
                }
            }
        }
        }
    }

    @Test fun tabNow() = captureRoboImage(path("11_tab_now")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.NOW) }

    /** The phone is already on the best Wi-Fi: the top card says so instead of offering a switch. */
    @Test fun tabNowOnBest() = captureRoboImage(path("11b_tab_now_on_best")) {
        val first5g = SampleScan.accessPoints.first { it.ssid == "MoonCafe_5G" }
        val aps = SampleScan.accessPoints.map { it.copy(isConnected = it === first5g) }
        val onBest = SampleScan.state().copy(result = io.github.farerworks.wifibest.scoring.NetworkScorer().score(aps))
        WifiBestTheme(dark = false, dynamicColor = false) {
            io.github.farerworks.wifibest.ui.AppTabs(io.github.farerworks.wifibest.ui.AppTab.NOW, onSelect = {}) {
                MainScreen(state = onBest, actions = noActions, permissionDenied = false)
            }
        }
    }

    @Test fun tabHistory() = captureRoboImage(path("12_tab_history")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.HISTORY) }

    @Test fun tabTools() = captureRoboImage(path("13_tab_tools")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.TOOLS) }

    @Test fun tabSettings() = captureRoboImage(path("14_tab_settings")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.SETTINGS) }

    @Test @Config(qualifiers = "+night")
    fun tabNowDark() = captureRoboImage(path("11d_tab_now_dark")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.NOW, dark = true) }

    @Test @Config(qualifiers = "+night")
    fun tabHistoryDark() = captureRoboImage(path("12d_tab_history_dark")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.HISTORY, dark = true) }

    @Test @Config(qualifiers = "+night")
    fun tabToolsDark() = captureRoboImage(path("13d_tab_tools_dark")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.TOOLS, dark = true) }

    @Test @Config(qualifiers = "+night")
    fun tabSettingsDark() = captureRoboImage(path("14d_tab_settings_dark")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.SETTINGS, dark = true) }

    @Test fun tabNowLargeText() = captureRoboImage(path("15_tab_now_text130")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.NOW, fontScale = 1.3f) }

    @Test fun tabToolsLargeText() = captureRoboImage(path("16_tab_tools_text130")) { Tabs(io.github.farerworks.wifibest.ui.AppTab.TOOLS, fontScale = 1.3f) }

    @Test fun permission() = captureRoboImage(path("5_permission")) {
        Main(MainUiState(permissionsGranted = false), dark = false)
    }

    @Test @Config(qualifiers = "ko-w200dp-h200dp-xxhdpi")
    fun icon() = captureRoboImage(path("6_icon")) {
        // The launcher shows the middle 72 of the 108dp layers; AppLogo crops the same way.
        androidx.compose.foundation.layout.Box(Modifier.padding(20.dp)) { io.github.farerworks.wifibest.ui.AppLogo(160.dp) }
    }

    private val noAbout = object : io.github.farerworks.wifibest.about.AboutActions {
        override fun openUrl(url: String) = Unit
        override fun sendEmail(subject: String, body: String) = Unit
        override fun copyText(text: String) = Unit
        override fun clearHistory() = Unit
    }

    @Test @Config(qualifiers = "ko-w400dp-h1500dp-xxhdpi")
    fun about() = captureRoboImage(path("8_about")) {
        WifiBestTheme(dark = false, dynamicColor = false) {
            io.github.farerworks.wifibest.about.AboutScreen(SampleScan.state(), noAbout, onBack = {})
        }
    }

    @Test @Config(qualifiers = "ko-w400dp-h1500dp-xxhdpi")
    fun advanced() = captureRoboImage(path("9_advanced")) {
        WifiBestTheme(dark = false, dynamicColor = false) {
            io.github.farerworks.wifibest.advanced.AdvancedScreen(SampleScan.state(), onBack = {})
        }
    }

    @Test fun intro() = captureRoboImage(path("10_intro")) {
        WifiBestTheme(dark = false, dynamicColor = false) {
            io.github.farerworks.wifibest.about.OnboardingScreen(onDone = {})
        }
    }

    /** Store icon for F-Droid: 512 x 512 px, square; stores apply their own mask. */
    @Test @Config(qualifiers = "w512dp-h512dp-mdpi")
    fun storeIcon() = captureRoboImage("../fastlane/metadata/android/en-US/images/icon.png") {
        io.github.farerworks.wifibest.ui.AppLogo(512.dp, corner = 0f)
    }

    @Composable
    internal fun Detail(network: io.github.farerworks.wifibest.scoring.ScoredNetwork) {
        val state = SampleScan.state()
        WifiBestTheme(dark = false, dynamicColor = false) {
            Surface(color = io.github.farerworks.wifibest.ui.theme.LocalWbColors.current.card) {
                androidx.compose.foundation.layout.Box(Modifier.padding(top = 24.dp)) {
                    DetailContent(
                        network,
                        actions = { DetailActions(network, state, onConnect = {}, onMeasure = {}, onCompareData = {}, onOpenWifiSettings = {}) },
                        extra = { io.github.farerworks.wifibest.ui.ComparisonSection(state.result, network) },
                        more = {
                            io.github.farerworks.wifibest.ui.StabilitySection(state)
                            io.github.farerworks.wifibest.ui.HomeSection(state.result, network)
                        },
                    )
                }
            }
        }
    }
}
