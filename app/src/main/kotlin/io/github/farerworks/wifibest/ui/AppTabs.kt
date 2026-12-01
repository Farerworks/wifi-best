package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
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
@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTabs(selected: AppTab, onSelect: (AppTab) -> Unit, content: @Composable (AppTab) -> Unit) {
    val c = LocalWbColors.current
    Scaffold(
        containerColor = c.page,
        // Screens pad for the status bar themselves; the scaffold only makes room for the tab bar.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // A soft shadow lifts the bar off the cards in light mode; dark mode has no visible
            // shadow, so it keeps a hairline instead.
            val dark = c.page.luminance() < 0.5f
            androidx.compose.material3.Surface(color = c.card, shadowElevation = if (dark) 0.dp else 8.dp) {
            Column {
                if (dark) Box(Modifier.fillMaxWidth().height(1.dp).background(c.track))
                // The shorter 64dp bar of Material 3 Expressive (the old one was 80dp).
                ShortNavigationBar(containerColor = c.card) {
                AppTab.entries.forEach { tab ->
                    ShortNavigationBarItem(
                        selected = tab == selected,
                        onClick = { onSelect(tab) },
                        icon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(24.dp)) },
                        label = {
                            Text(
                                stringResource(tab.label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (tab == selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (tab == selected) c.accentText else c.textSecondary,
                            )
                        },
                        colors = ShortNavigationBarItemDefaults.colors(
                            selectedIconColor = c.accentText,
                            selectedIndicatorColor = c.accentSoft,
                            unselectedIconColor = c.textSecondary,
                        ),
                    )
                }
                }
            }
            }
        },
    ) { padding ->
        // The tab bar already covers the navigation bar inset, so the screens must not add it again.
        val bottom = padding.calculateBottomPadding()
        Box(Modifier.fillMaxSize().padding(bottom = bottom).consumeWindowInsets(PaddingValues(bottom = bottom))) {
            content(selected)
        }
    }
}
