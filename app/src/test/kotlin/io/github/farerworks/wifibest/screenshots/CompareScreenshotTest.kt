package io.github.farerworks.wifibest.screenshots

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.measure.CompareProgress
import io.github.farerworks.wifibest.measure.CompareStep
import io.github.farerworks.wifibest.measure.DataAvailability
import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.DataVerdictRule
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.ui.CompareActions
import io.github.farerworks.wifibest.ui.CompareShareImage
import io.github.farerworks.wifibest.ui.DataComparePage
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.WifiBestTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** The Wi-Fi vs mobile data page in each state (docs/design/COMPARE.md 9), and the share picture. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ko-w400dp-h1100dp-xxhdpi")
class CompareScreenshotTest {
    private val noActions = object : CompareActions {
        override fun compare(network: ScoredNetwork) = Unit
        override fun stop() = Unit
        override fun recheck() = Unit
        override fun useData() = Unit
        override fun turnOnData() = Unit
        override fun openAirplaneSettings() = Unit
        override fun connectWifi() = Unit
        override fun openWifiSettings() = Unit
    }

    private fun path(name: String) = "../docs/screenshots/compare/$name.png"
    private val base = SampleScan.state()
    private val connected = base.result!!.connected!!
    private val now = 1_764_650_000_000L

    private fun result(w: SpeedResult, d: SpeedResult?) =
        base.copy(dataComparison = connected.group.key to DataComparison(w, d, DataVerdictRule.decide(w, d)), dataComparedAt = now - 60_000 * 3)

    private val dataWins = result(SpeedResult(18.2, 120, 4.1), SpeedResult(42.6, 38, 11.3))
    private val wifiWins = result(SpeedResult(212.0, 9, 88.0), SpeedResult(61.0, 41, 14.0))

    @Composable
    private fun Page(state: MainUiState, dark: Boolean = false, network: ScoredNetwork? = connected) = WifiBestTheme(dark = dark, dynamicColor = false) {
        Column(Modifier.fillMaxSize().background(LocalWbColors.current.page).padding(16.dp)) {
            DataComparePage(network, state, carrier = "SKT", actions = noActions, now = now)
        }
    }

    @Test fun before() = captureRoboImage(path("1_before")) { Page(base.copy(dataAvailability = DataAvailability.AVAILABLE)) }

    @Test fun running() = captureRoboImage(path("2_running")) {
        Page(
            base.copy(
                comparingWithData = true,
                compareProgress = CompareProgress(CompareStep.DATA, SpeedResult(18.2, 120, 4.1), 27.5),
                compareStartedAt = android.os.SystemClock.elapsedRealtime() - 11_000,
            ),
        )
    }

    @Test fun wifiNotMeasured() = captureRoboImage(path("5b_wifi_not_measured")) {
        val w = SpeedResult(null, null, failure = io.github.farerworks.wifibest.measure.MeasureFailure.TIMEOUT)
        val d = SpeedResult(61.0, 69, 32.0)
        Page(base.copy(dataComparison = connected.group.key to DataComparison(w, d, DataVerdictRule.decide(w, d), wifiValidated = true), dataComparedAt = now - 60_000))
    }

    @Test fun dataWins() = captureRoboImage(path("3_data_wins")) { Page(dataWins) }

    @Test fun wifiWins() = captureRoboImage(path("4_wifi_wins")) { Page(wifiWins) }

    @Test fun wifiNoInternet() = captureRoboImage(path("5_wifi_no_internet")) { Page(result(SpeedResult(null, null), SpeedResult(35.0, 40, 9.0))) }

    @Test fun dataOff() = captureRoboImage(path("6_data_off")) { Page(base.copy(dataAvailability = DataAvailability.OFF)) }

    @Test fun noWifi() = captureRoboImage(path("7_no_wifi")) { Page(base, network = null) }

    @Test @Config(qualifiers = "+night")
    fun dataWinsDark() = captureRoboImage(path("3d_data_wins_dark")) { Page(dataWins, dark = true) }

    @Test @Config(qualifiers = "en-w400dp-h1100dp-xxhdpi")
    fun dataWinsEnglish() = captureRoboImage(path("3e_data_wins_en")) { Page(dataWins) }

    @Test fun shareImage() = sharePicture("8_share", null)

    @Test fun shareImageWithName() = sharePicture("8b_share_with_name", "MoonCafe")

    @Test @Config(qualifiers = "en-w400dp-h1100dp-xxhdpi")
    fun shareImageEnglish() = sharePicture("8e_share_en", null)

    private fun sharePicture(name: String, wifiName: String?) {
        val r = dataWins.dataComparison!!.second
        val bmp = CompareShareImage.render(ApplicationProvider.getApplicationContext(), r, wifiName, now)
        val file = File(path(name)).apply { parentFile?.mkdirs() }
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
