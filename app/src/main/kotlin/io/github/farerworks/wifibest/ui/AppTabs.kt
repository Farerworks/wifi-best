package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** The four tabs (docs/design/NAVIGATION.md 1). */
enum class AppTab(val label: Int, val icon: ImageVector) {
    NOW(R.string.tab_now, WifiIcon),
    HISTORY(R.string.tab_history, ClockIcon),
    TOOLS(R.string.tab_tools, TilesIcon),
    SETTINGS(R.string.tab_settings, SlidersIcon),
}

/** Bottom tab bar around the current tab's screen. */
@Composable
fun AppTabs(selected: AppTab, onSelect: (AppTab) -> Unit, content: @Composable (AppTab) -> Unit) {
    val c = LocalWbColors.current
    Scaffold(
        containerColor = c.page,
        // Screens pad for the status bar themselves; the scaffold only makes room for the tab bar.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { TabBar(selected, onSelect) },
    ) { padding ->
        // The tab bar already covers the navigation bar inset, so the screens must not add it again.
        val bottom = padding.calculateBottomPadding()
        Box(Modifier.fillMaxSize().padding(bottom = bottom).consumeWindowInsets(PaddingValues(bottom = bottom))) {
            content(selected)
        }
    }
}

/**
 * A 56dp bar (Material's is 64-80dp) tinted with a little cobalt so it does not look like one
 * more white card. The chosen tab gets a solid cobalt pill with a white icon.
 */
@Composable
private fun TabBar(selected: AppTab, onSelect: (AppTab) -> Unit) {
    val c = LocalWbColors.current
    val dark = c.page.luminance() < 0.5f
    val barColor = lerp(c.card, c.accent, if (dark) 0.14f else 0.07f)
    // Light mode lifts the bar with a soft shadow; dark mode shows no shadow, so it keeps a hairline.
    Surface(color = barColor, shadowElevation = if (dark) 0.dp else 8.dp) {
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            if (dark) Box(Modifier.fillMaxWidth().height(1.dp).background(c.track))
            Row(Modifier.fillMaxWidth().height(56.dp)) {
                AppTab.entries.forEach { tab ->
                    val on = tab == selected
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(selected = on, role = Role.Tab, onClick = { onSelect(tab) }),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            Modifier.size(width = 52.dp, height = 28.dp).background(if (on) c.accent else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(tab.icon, contentDescription = null, tint = if (on) c.onAccent else c.textSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            stringResource(tab.label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium),
                            color = if (on) c.accentText else c.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
