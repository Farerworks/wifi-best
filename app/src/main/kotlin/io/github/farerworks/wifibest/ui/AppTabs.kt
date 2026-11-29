package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** The four tabs (docs/design/NAVIGATION.md 1). */
enum class AppTab(val label: Int, val icon: ImageVector) {
    NOW(R.string.tab_now, WifiIcon),
    HISTORY(R.string.tab_history, Icons.Rounded.DateRange),
    TOOLS(R.string.tab_tools, Icons.Rounded.Build),
    SETTINGS(R.string.tab_settings, Icons.Rounded.Settings),
}

/** Bottom tab bar around the current tab's screen. */
@Composable
fun AppTabs(selected: AppTab, onSelect: (AppTab) -> Unit, content: @Composable (AppTab) -> Unit) {
    val c = LocalWbColors.current
    Scaffold(
        containerColor = c.page,
        bottomBar = {
            NavigationBar(containerColor = c.card) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selected,
                        onClick = { onSelect(tab) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = c.accentText,
                            selectedTextColor = c.accentText,
                            indicatorColor = c.accentSoft,
                            unselectedIconColor = c.textSecondary,
                            unselectedTextColor = c.textSecondary,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        // The screens pad for system bars themselves; the bar already took the bottom one.
        Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding()).consumeWindowInsets(padding)) {
            content(selected)
        }
    }
}
