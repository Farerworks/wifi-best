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
import io.github.farerworks.wifibest.measure.ConnectionDetails
import io.github.farerworks.wifibest.measure.LineSample
import io.github.farerworks.wifibest.scoring.Security
import io.github.farerworks.wifibest.ui.ConnectionInfoContent
import io.github.farerworks.wifibest.ui.LineCheckContent
import io.github.farerworks.wifibest.ui.LineCheckUi
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.WifiBestTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The steadiness check and connection info pages, in docs/screenshots/tools/. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ko-w400dp-h1100dp-xxhdpi")
class ToolPagesScreenshotTest {
    private fun path(name: String) = "../docs/screenshots/tools/$name.png"

    @Composable
    private fun Page(dark: Boolean = false, content: @Composable () -> Unit) = WifiBestTheme(dark = dark, dynamicColor = false) {
        Column(
            Modifier.fillMaxSize().background(LocalWbColors.current.page).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }

    private val rnd = java.util.Random(7)
    private val steady = List(60) { LineSample(it * 500L, 18 + rnd.nextInt(8)) }
    private val wobbly = List(60) { i -> LineSample(i * 500L, if (i == 23 || i == 41) null else 35 + rnd.nextInt(90)) }

    @Test fun lineBefore() = captureRoboImage(path("1_line_before")) { Page { LineCheckContent(true, LineCheckUi(), {}, {}) } }

    @Test fun lineRunning() = captureRoboImage(path("2_line_running")) {
        Page { LineCheckContent(true, LineCheckUi(running = true, samples = wobbly.take(26)), {}, {}) }
    }

    @Test fun lineGood() = captureRoboImage(path("3_line_good")) { Page { LineCheckContent(true, LineCheckUi(samples = steady, done = true), {}, {}) } }

    @Test fun lineWobbly() = captureRoboImage(path("4_line_wobbly")) { Page { LineCheckContent(true, LineCheckUi(samples = wobbly, done = true), {}, {}) } }

    @Test fun lineWobblyDark() = captureRoboImage(path("4d_line_wobbly_dark")) {
        Page(dark = true) { LineCheckContent(true, LineCheckUi(samples = wobbly, done = true), {}, {}) }
    }

    private val details = ConnectionDetails(
        generation = 6, frequencyMhz = 5220, rssiDbm = -52, linkDownMbps = 1201, linkUpMbps = 960,
        myAddress = "192.168.219.104", routerAddress = "192.168.219.1", dns = listOf("192.168.219.1"),
    )

    @Test fun info() = captureRoboImage(path("5_info")) {
        val ap = SampleScan.state().result!!.connected!!.bestAccessPoint
        Page { ConnectionInfoContent("U+Net1660_5G", ap, details, {}) }
    }

    @Test fun infoOldOpen() = captureRoboImage(path("6_info_old_open")) {
        val ap = SampleScan.state().result!!.connected!!.bestAccessPoint.copy(security = Security.OPEN)
        Page { ConnectionInfoContent("Cafe_Free", ap, details.copy(generation = 4, linkDownMbps = 72, linkUpMbps = 65), {}) }
    }
}
