package io.github.farerworks.wifibest.about

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.ui.BlueTextButton
import io.github.farerworks.wifibest.ui.SecondaryButton
import io.github.farerworks.wifibest.ui.SectionTitle
import io.github.farerworks.wifibest.ui.WbCard
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import io.github.farerworks.wifibest.ui.LineIcon
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** What the about screen asks the activity to do. */
interface AboutActions {
    fun openUrl(url: String)
    fun sendEmail(subject: String, body: String)
    fun copyText(text: String)
    fun clearHistory()
}

@Composable
fun AboutScreen(
    state: MainUiState,
    actions: AboutActions,
    onBack: () -> Unit,
    /** As the settings tab: no back button, a title, and [top] (the alert switch) first. */
    asTab: Boolean = false,
    top: @Composable () -> Unit = {},
) {
    if (!asTab) BackHandler(onBack = onBack)
    val c = LocalWbColors.current
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
    }
    var showChangelog by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    var licenseText by remember { mutableStateOf<Int?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }

    val scroll = rememberScrollState()
    Column(
        Modifier
            .fillMaxSize()
            .background(c.page)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        io.github.farerworks.wifibest.ui.WbTopBar(
            stringResource(if (asTab) R.string.tab_settings else R.string.about_entry),
            scrolled = scroll.value > 0,
            onBack = if (asTab) null else onBack,
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (asTab) top()

            // Who made it
            WbCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon()
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                        Text(stringResource(R.string.about_version, version), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.about_made_by, AppInfo.MAKER), style = MaterialTheme.typography.bodyLarge, color = c.textPrimary)
                Text(stringResource(R.string.about_open_source), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                Spacer(Modifier.height(8.dp))
                LinkRow(stringResource(R.string.about_contact), AppInfo.EMAIL) {
                    actions.sendEmail(context.getString(R.string.about_contact_subject), "")
                }
                LinkRow(stringResource(R.string.about_source), "GitHub") { actions.openUrl(AppInfo.SOURCE_URL) }
                LinkRow(stringResource(R.string.about_other_apps), AppInfo.MAKER) { actions.openUrl(AppInfo.STUDIO_URL) }
                AppInfo.DONATE_URL?.let { url ->
                    LinkRow(stringResource(R.string.about_donate), stringResource(R.string.about_donate_value)) { actions.openUrl(url) }
                }
            }

            // Privacy
            SectionTitle(stringResource(R.string.about_privacy_title))
            WbCard {
                listOf(
                    R.string.privacy_1, R.string.privacy_2, R.string.privacy_3, R.string.privacy_4, R.string.privacy_5,
                ).forEach {
                    Text("• " + stringResource(it), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, modifier = Modifier.padding(vertical = 3.dp))
                }
                Spacer(Modifier.height(8.dp))
                if (cleared) {
                    Text(stringResource(R.string.history_cleared), style = MaterialTheme.typography.bodySmall, color = c.good)
                } else {
                    BlueTextButton(stringResource(R.string.clear_history), { confirmClear = true })
                }
            }

            // Help
            SectionTitle(stringResource(R.string.about_help_title))
            WbCard {
                Text(stringResource(R.string.report_body), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                Spacer(Modifier.height(12.dp))
                val diagnostics = Diagnostics.build(state, version, Build.VERSION.RELEASE ?: "?", Build.VERSION.SDK_INT, "${Build.MANUFACTURER} ${Build.MODEL}", CrashRecorder.last(context))
                SecondaryButton(stringResource(R.string.report_button), {
                    actions.sendEmail(
                        context.getString(R.string.report_subject, version),
                        context.getString(R.string.report_template) + "\n\n---\n" + diagnostics,
                    )
                })
                BlueTextButton(stringResource(R.string.copy_diagnostics), { actions.copyText(diagnostics) })
            }

            // More
            WbCard(padding = 8.dp) {
                MenuRow(stringResource(R.string.changelog_title)) { showChangelog = !showChangelog }
                if (showChangelog) {
                    Text(
                        rawText(R.raw.changelog),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                MenuRow(stringResource(R.string.licenses_title)) { showLicenses = !showLicenses }
                if (showLicenses) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Licenses.ENTRIES.forEach { e ->
                            Column(Modifier.fillMaxWidth().clickable { actions.openUrl(e.url) }.padding(vertical = 6.dp)) {
                                Text(e.name, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                                Text(e.license, style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                            }
                        }
                        BlueTextButton(stringResource(R.string.license_full_gpl), { licenseText = R.raw.license_gpl })
                        BlueTextButton(stringResource(R.string.license_full_apache), { licenseText = R.raw.license_apache })
                        BlueTextButton(stringResource(R.string.license_full_ofl), { licenseText = R.raw.license_pretendard })
                    }
                }
            }
            // Who made it: the studio logo (keeps its own colours; drawable-night holds the dark one) over the copyright line.
            // The whole block is one link, so the tap area is well over 48dp instead of the 20dp logo alone.
            // 12dp list gap + 4dp + 8dp inner padding = 24dp from the last card, the design system's section gap.
            Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp), contentAlignment = Alignment.Center) {
                Column(
                    Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                        .clickable(role = androidx.compose.ui.semantics.Role.Button) { actions.openUrl(AppInfo.STUDIO_URL) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.farerworks_logo),
                        contentDescription = AppInfo.MAKER,
                        modifier = Modifier.height(20.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.about_footer, AppInfo.MAKER),
                        style = MaterialTheme.typography.bodySmall,
                        // 13sp text uses textSecondary: textTertiary is under 4.5:1 on the page colour in both themes.
                        color = c.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }

    licenseText?.let { res ->
        AlertDialog(
            onDismissRequest = { licenseText = null },
            confirmButton = { TextButton(onClick = { licenseText = null }) { Text(stringResource(R.string.close)) } },
            text = {
                Text(
                    rawText(res),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
        )
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.clear_history_title)) },
            text = { Text(stringResource(R.string.clear_history_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    actions.clearHistory()
                    cleared = true
                }) { Text(stringResource(R.string.clear_history_confirm), color = c.poor) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.notify_explain_cancel)) } },
        )
    }
}

@Composable
private fun AppIcon() {
    io.github.farerworks.wifibest.ui.AppLogo(56.dp)
}

@Composable
private fun LinkRow(label: String, value: String, onClick: () -> Unit) {
    val c = LocalWbColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = c.accentText)
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    val c = LocalWbColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, modifier = Modifier.weight(1f))
        LineIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, tint = c.textTertiary)
    }
}

@Composable
private fun rawText(res: Int): String {
    val context = LocalContext.current
    return remember(res) { context.resources.openRawResource(res).bufferedReader().use { it.readText() } }
}
