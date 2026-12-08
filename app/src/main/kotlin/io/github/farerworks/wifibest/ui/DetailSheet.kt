package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.ScoreSmall
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(
    network: ScoredNetwork,
    onDismiss: () -> Unit,
    extra: @Composable () -> Unit = {},
    more: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
) {
    @Suppress("DEPRECATION") // The replacement is not in every Material 3 version this builds with.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LocalWbColors.current.card,
        // Rounded on top only; the default drag handle (32x4dp) stays.
        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        DetailContent(network, actions, extra, more)
    }
}

/** The sheet's body; internal so screenshot tests can render it without the sheet animation. */
@Composable
internal fun DetailContent(
    network: ScoredNetwork,
    actions: @Composable () -> Unit,
    extra: @Composable () -> Unit = {},
    more: @Composable () -> Unit = {},
) {
    val c = LocalWbColors.current
    val b = network.breakdown
    val w = b.weights
    val group = network.group
    val grade = scoreGrade(network.score)
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
    ) {
        Text(stringResource(R.string.rank, network.rank), style = MaterialTheme.typography.titleSmall, color = c.accentText)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(networkName(group), style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(networkSubtitle(network), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                    if (group.isConnected) {
                        Spacer(Modifier.width(8.dp))
                        Pill(stringResource(R.string.connected), strong = true)
                    }
                }
                Text(
                    if (group.lookalike) stringResource(R.string.lookalike_grade) else stringResource(R.string.grade_line, grade.word, grade.use),
                    style = MaterialTheme.typography.titleSmall,
                    color = scoreColor(network.score),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            ScoreRing(network.score)
        }
        if (group.lookalike) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .background(c.page)
                    .padding(12.dp),
            ) {
                LineIcon(androidx.compose.material.icons.Icons.Outlined.Warning, tint = c.poor, size = 18.dp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(stringResource(R.string.lookalike_title), style = MaterialTheme.typography.titleSmall, color = c.poor)
                    Text(stringResource(R.string.lookalike_body), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        // No "switch to this Wi-Fi" button for a possible fake.
        if (!group.lookalike) actions()

        // Strengths and weak spots: each part as a short bar, with its weight in words.
        val stabilityLabel = stringResource(R.string.stability_title) +
            if (b.stability?.fromHistory == true) " " + stringResource(R.string.history_stability_suffix) else ""
        val parts = buildList {
            add(Part(stringResource(R.string.detail_signal), b.rssiScore, w.rssi))
            add(Part(stringResource(R.string.detail_band), b.bandScore, w.band))
            add(Part(stringResource(R.string.detail_congestion), b.congestionScore, w.congestion))
            add(Part(stringResource(R.string.detail_security), b.securityScore, w.security))
            b.stabilityScore?.let { add(Part(stabilityLabel, it, w.stability)) }
        }
        val (good, weak) = parts.partition { it.score >= 75 }
        if (good.isNotEmpty()) {
            Divider()
            Heading(stringResource(R.string.detail_strengths))
            good.sortedByDescending { it.weight }.forEach { PartRow(it) }
        }
        if (weak.isNotEmpty()) {
            Divider()
            Heading(stringResource(R.string.detail_weaknesses))
            weak.sortedByDescending { it.weight }.forEach { PartRow(it) }
        }

        if (network.group.isConnected) {
            Divider()
            extra()
        }

        Divider(bottom = 0.dp)
        Collapsible(stringResource(R.string.detail_more)) {
            Spacer(Modifier.height(8.dp))
            Heading(stringResource(R.string.detail_reasons))
            if (network.penalties.isEmpty()) {
                Text(stringResource(R.string.detail_no_reasons), style = MaterialTheme.typography.bodyMedium, color = c.good)
            } else {
                val text = penaltyText()
                network.penalties.forEach {
                    InfoRow(
                        label = text.describe(it),
                        value = stringResource(R.string.points_lost, "%.1f".format(it.pointsLost)),
                        valueColor = c.poor,
                    )
                }
            }

            Divider()
            Heading(stringResource(R.string.detail_congestion))
            val load = "%.2f".format(b.congestion.load).trimEnd('0').trimEnd('.')
            Text(
                stringResource(
                    R.string.detail_congestion_basis,
                    b.congestion.sameChannelCount,
                    b.congestion.adjacentChannelCount,
                    load,
                    b.congestionScore.roundToInt(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = c.textPrimary,
            )
            Text(
                stringResource(R.string.detail_congestion_basis_note),
                style = MaterialTheme.typography.bodySmall,
                color = c.textTertiary,
                modifier = Modifier.padding(top = 6.dp),
            )

            Divider()
            Heading(stringResource(R.string.detail_access_points_count, group.apCount))
            group.accessPoints.sortedByDescending { it.rssiDbm }.forEach { ap ->
                val tags = buildList {
                    if (ap.bssid == network.bestAccessPoint.bssid && group.apCount > 1) add(stringResource(R.string.detail_best_ap))
                    if (ap.isConnected) add(stringResource(R.string.connected))
                }
                InfoRow(
                    label = stringResource(R.string.detail_ap_label, ap.band.label, ap.channel) +
                        tags.joinToString("") { " · $it" },
                    sub = "${ap.bssid} · ${ap.security.name}",
                    value = "${ap.rssiDbm}dBm",
                )
            }

            if (network.group.isConnected) {
                Divider()
                more()
            }
        }
    }
}

private data class Part(val label: String, val score: Double, val weight: Double)

/** Name and weight on the left, a 0-100 bar and the points on the right. */
@Composable
private fun PartRow(p: Part) {
    val c = LocalWbColors.current
    val score = p.score.roundToInt()
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(96.dp)) {
            Text(p.label, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            Text(impactWord(p.weight), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
        }
        Box(
            Modifier
                .weight(1f)
                .padding(start = 8.dp)
                .height(6.dp)
                .clip(CircleShape)
                .background(c.track),
        ) {
            Box(
                Modifier
                    .fillMaxWidth((score / 100f).coerceIn(0.02f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(scoreColor(score)),
            )
        }
        Text(
            "$score",
            style = ScoreSmall.copy(fontSize = 17.sp, lineHeight = 22.sp),
            color = scoreColor(score),
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp),
        )
    }
}

@Composable
private fun Divider(bottom: androidx.compose.ui.unit.Dp = 20.dp) {
    Spacer(
        Modifier
            .padding(top = 20.dp, bottom = bottom)
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalWbColors.current.track),
    )
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = LocalWbColors.current.textPrimary,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}
