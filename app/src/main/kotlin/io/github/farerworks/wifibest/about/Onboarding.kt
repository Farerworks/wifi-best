package io.github.farerworks.wifibest.about

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.ui.BlueTextButton
import io.github.farerworks.wifibest.ui.PrimaryButton
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.farerworks.wifibest.ui.LineIcon
import io.github.farerworks.wifibest.ui.ScoreRing
import io.github.farerworks.wifibest.ui.WifiIcon
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** Whether the first-run intro has been shown. */
object OnboardingState {
    private const val KEY = "onboarding_done_v1"

    fun done(context: Context) = context.getSharedPreferences("app", Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun markDone(context: Context) = context.getSharedPreferences("app", Context.MODE_PRIVATE).edit().putBoolean(KEY, true).apply()
}

private data class Page(val icon: ImageVector, val title: Int, val body: Int)

private val PAGES = listOf(
    Page(WifiIcon, R.string.intro1_title, R.string.intro1_body),
    Page(Icons.Outlined.Refresh, R.string.intro2_title, R.string.intro2_body),
    Page(Icons.Outlined.Lock, R.string.intro3_title, R.string.intro3_body),
)

/** Three short pages shown once: what the score means, what the app watches, and privacy. */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val c = LocalWbColors.current
    var page by remember { mutableIntStateOf(0) }
    BackHandler(enabled = page > 0) { page-- }
    val p = PAGES[page]
    Box(
        Modifier
            .fillMaxSize()
            .background(c.card)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Row {
                Spacer(Modifier.weight(1f))
                BlueTextButton(stringResource(R.string.intro_skip), onDone)
            }
            Spacer(Modifier.height(48.dp))
            LineIcon(p.icon, tint = c.accentText, size = 40.dp)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(p.title), style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(p.body), style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            Spacer(Modifier.weight(1f))
            SampleCard(page)
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 20.dp)) {
                PAGES.indices.forEach { i ->
                    Box(Modifier.size(8.dp).background(if (i == page) c.accentText else c.track, CircleShape))
                }
            }
            PrimaryButton(
                stringResource(if (page == PAGES.lastIndex) R.string.intro_start else R.string.intro_next),
                onClick = { if (page == PAGES.lastIndex) onDone() else page++ },
            )
        }
    }
}

/** A sample of the top card, so the intro shows what the app will look like. */
@Composable
private fun SampleCard(page: Int) {
    val c = LocalWbColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.page, MaterialTheme.shapes.large)
            .padding(20.dp),
    ) {
        Text(stringResource(R.string.intro_card_label), style = MaterialTheme.typography.labelMedium, color = c.accentText)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MoonCafe_5G", style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                Text("5GHz · " + stringResource(R.string.signal_great), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                val line = when (page) {
                    0 -> stringResource(R.string.grade_line, stringResource(R.string.grade_good), stringResource(R.string.use_good))
                    1 -> stringResource(R.string.stability_conclusion_ok, 5)
                    else -> stringResource(R.string.privacy_line)
                }
                Text(line, style = MaterialTheme.typography.titleSmall, color = if (page == 2) c.textPrimary else c.good, modifier = Modifier.padding(top = 2.dp))
            }
            ScoreRing(81, size = 56.dp)
        }
    }
}
