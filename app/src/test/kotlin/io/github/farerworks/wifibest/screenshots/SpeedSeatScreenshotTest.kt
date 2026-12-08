package io.github.farerworks.wifibest.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.farerworks.wifibest.SpotCheck
import io.github.farerworks.wifibest.measure.MeasureFailure
import io.github.farerworks.wifibest.measure.SpeedPhase
import io.github.farerworks.wifibest.measure.SpeedProgress
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.ui.SeatFinderContent
import io.github.farerworks.wifibest.ui.SpeedPast
import io.github.farerworks.wifibest.ui.SpeedTestContent
import io.github.farerworks.wifibest.ui.SpeedUi
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.WifiBestTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The ring meter speed test and the seat finder, in docs/screenshots/speed/. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ko-w400dp-h1100dp-xxhdpi")
class SpeedSeatScreenshotTest {
    private fun path(name: String) = "../docs/screenshots/speed/$name.png"

    @Composable
    private fun Page(dark: Boolean = false, content: @Composable () -> Unit) = WifiBestTheme(dark = dark, dynamicColor = false) {
        Column(
            Modifier.fillMaxSize().background(LocalWbColors.current.page).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }

    private val now = 1_765_000_000_000L
    private val past = SpeedPast(previousMbps = 77.0, previousAtMs = now - 20 * 3_600_000L, allMbps = listOf(77.0, 60.0, 52.0, 70.0, 66.0, 89.0))
    private val wave = listOf(5f, 18f, 33f, 45f, 52f, 58f, 61f, 63f, 64f, 64f, 63f, 64f)
    private val result = SpeedResult(downloadMbps = 89.0, pingMs = 23, uploadMbps = 31.0, loadedPingMs = 48)

    @Composable
    private fun Speed(ui: SpeedUi, p: SpeedPast = past) = SpeedTestContent("MoonCafe_5G", "5GHz", ui, p, {}, {}, now)

    @Test fun before() = captureRoboImage(path("1_speed_before")) { Page { Speed(SpeedUi()) } }

    @Test fun latency() = captureRoboImage(path("2_speed_latency")) {
        Page { Speed(SpeedUi(running = true, progress = SpeedProgress(SpeedPhase.LATENCY), elapsedMs = 600)) }
    }

    @Test fun download() = captureRoboImage(path("3_speed_download")) {
        Page { Speed(SpeedUi(running = true, progress = SpeedProgress(SpeedPhase.DOWNLOAD, 64.0, 23), wave = wave, elapsedMs = 6_000)) }
    }

    @Test fun upload() = captureRoboImage(path("4_speed_upload")) {
        Page {
            Speed(SpeedUi(running = true, progress = SpeedProgress(SpeedPhase.UPLOAD, 27.0, 23, 89.0), wave = wave.map { it * 0.45f }, elapsedMs = 12_000))
        }
    }

    @Test fun done() = captureRoboImage(path("5_speed_result")) { Page { Speed(SpeedUi(result = result)) } }

    @Test fun doneDark() = captureRoboImage(path("5d_speed_result_dark")) { Page(dark = true) { Speed(SpeedUi(result = result)) } }

    @Test fun slowFirst() = captureRoboImage(path("6_speed_slow_first")) {
        Page { Speed(SpeedUi(result = SpeedResult(downloadMbps = 6.2, pingMs = 85, uploadMbps = 1.4, loadedPingMs = 420)), SpeedPast()) }
    }

    @Test fun failed() = captureRoboImage(path("7_speed_failed")) {
        Page { Speed(SpeedUi(result = SpeedResult(null, null, failure = MeasureFailure.TIMEOUT))) }
    }

    private val rising = listOf(-74, -73, -74, -72, -70, -69, -66, -64, -62, -60, -60, -59)
    private val falling = listOf(-58, -57, -57, -58, -60, -63, -66, -70, -73, -75, -76, -76)
    private val spots = listOf(
        SpotCheck(1, "창가", -54, 89.0, 23, null),
        SpotCheck(2, "안쪽 소파", -63, 41.0, 30, null),
        SpotCheck(3, null, -74, 12.0, 61, null),
    )

    @Test fun seatRising() = captureRoboImage(path("8_seat_rising")) {
        Page { SeatFinderContent("MoonCafe_5G", listOf(-60, -59, -60, -61, -70, -74, -73, -71, -69, -66, -65, -64), emptyList(), false, {}, { _, _ -> }) }
    }

    @Test fun seatBest() = captureRoboImage(path("9_seat_best")) { Page { SeatFinderContent("MoonCafe_5G", rising, emptyList(), false, {}, { _, _ -> }) } }

    @Test fun seatFalling() = captureRoboImage(path("10_seat_falling")) { Page { SeatFinderContent("MoonCafe_5G", falling, emptyList(), false, {}, { _, _ -> }) } }

    @Test fun seatFallingDark() = captureRoboImage(path("10d_seat_falling_dark")) {
        Page(dark = true) { SeatFinderContent("MoonCafe_5G", falling, emptyList(), false, {}, { _, _ -> }) }
    }

    @Test fun seatSpots() = captureRoboImage(path("11_seat_spots")) { Page { SeatFinderContent("MoonCafe_5G", rising, spots, false, {}, { _, _ -> }) } }

    @Test fun seatNoWifi() = captureRoboImage(path("12_seat_no_wifi")) { Page { SeatFinderContent(null, emptyList(), emptyList(), false, {}, { _, _ -> }) } }
}
