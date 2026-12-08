package io.github.farerworks.wifibest.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.farerworks.wifibest.ui.AppLogo
import io.github.farerworks.wifibest.ui.AppTab
import io.github.farerworks.wifibest.ui.theme.Pretendard
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Store images (fastlane/metadata): six 9:16 phone screenshots (1080x1920) with a caption on
 * top, and the 1024x500 feature graphic, in Korean and English.
 * Run `./gradlew :app:recordRoborazziDebug`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class StoreScreenshotTest {

    private val shots = ScreenshotTest()
    private val cobalt = Color(0xFF2150D8)

    @After fun reset() {
        SampleScan.seatName = "창가"
    }

    private fun out(locale: String, name: String) = "../fastlane/metadata/android/$locale/images/$name.png"

    /** Cobalt page, caption on top, the app screen below at 80% with rounded corners. */
    @Composable
    private fun Frame(caption: String, screen: @Composable () -> Unit) {
        Column(
            Modifier.fillMaxSize().background(cobalt).padding(top = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                caption,
                color = Color.White,
                fontFamily = Pretendard,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier.size(288.dp, 512.dp).clip(RoundedCornerShape(24.dp)).background(Color.White),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    Modifier
                        .requiredSize(360.dp, 640.dp)
                        .graphicsLayer(scaleX = 0.8f, scaleY = 0.8f, transformOrigin = TransformOrigin.Center),
                ) { screen() }
            }
        }
    }

    private val captions = mapOf(
        "ko-KR" to listOf(
            "지금 이 자리에서\n가장 좋은 와이파이",
            "점수와 이유를\n쉬운 말로",
            "가짜 와이파이는\n미리 경고해요",
            "자리마다\n기록이 남아요",
            "속도 재기, 채널,\n좋은 자리 찾기",
            "광고 없음 · 로그인 없음\n오픈소스",
        ),
        "en-US" to listOf(
            "The best Wi-Fi\nfor the spot you are in",
            "Scores and reasons\nin plain words",
            "Warns you about\nfake Wi-Fi",
            "A record\nfor every spot",
            "Speed test, channels,\nbest-spot finder",
            "No ads · No login\nOpen source",
        ),
    )

    private fun all(locale: String) {
        val c = captions.getValue(locale)
        val result = SampleScan.result
        captureRoboImage(out(locale, "phoneScreenshots/1")) { Frame(c[0]) { shots.Tabs(AppTab.NOW) } }
        captureRoboImage(out(locale, "phoneScreenshots/2")) { Frame(c[1]) { shots.Detail(result.networks.first()) } }
        captureRoboImage(out(locale, "phoneScreenshots/3")) { Frame(c[2]) { shots.Detail(result.networks.first { it.group.lookalike }) } }
        captureRoboImage(out(locale, "phoneScreenshots/4")) { Frame(c[3]) { shots.Tabs(AppTab.HISTORY) } }
        captureRoboImage(out(locale, "phoneScreenshots/5")) { Frame(c[4]) { shots.Tabs(AppTab.TOOLS) } }
        captureRoboImage(out(locale, "phoneScreenshots/6")) { Frame(c[5]) { shots.Tabs(AppTab.NOW, dark = true) } }
    }

    @Test fun korean() = all("ko-KR")

    @Test @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english() {
        SampleScan.seatName = "Window"
        all("en-US")
    }

    @Composable
    private fun Feature(name: String, tagline: String) {
        Row(
            Modifier.fillMaxSize().background(cobalt).padding(horizontal = 72.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(200.dp).clip(RoundedCornerShape(48.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                AppLogo(176.dp)
            }
            Spacer(Modifier.width(56.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(name, color = Color.White, fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 72.sp, lineHeight = 80.sp)
                Spacer(Modifier.height(12.dp))
                Text(tagline, color = Color.White.copy(alpha = 0.9f), fontFamily = Pretendard, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 44.sp)
            }
        }
    }

    @Test @Config(qualifiers = "ko-w1024dp-h500dp-mdpi")
    fun featureKorean() = captureRoboImage(out("ko-KR", "featureGraphic")) {
        Feature("베스티파이", "지금 이 자리,\n가장 좋은 와이파이")
    }

    @Test @Config(qualifiers = "en-w1024dp-h500dp-mdpi")
    fun featureEnglish() = captureRoboImage(out("en-US", "featureGraphic")) {
        Feature("BestiFi", "The best Wi-Fi\nfor where you are")
    }
}
