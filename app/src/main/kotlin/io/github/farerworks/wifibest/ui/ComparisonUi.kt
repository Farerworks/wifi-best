package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.Comparison
import io.github.farerworks.wifibest.scoring.DifferenceText
import io.github.farerworks.wifibest.scoring.NetworkComparer
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scoring.ScoringResult
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.rounded.Check
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import kotlin.math.roundToInt

@Composable
fun differenceText(): DifferenceText {
    val lang = LocalConfiguration.current.locales[0].language
    return if (lang == "en") DifferenceText.ENGLISH else DifferenceText.KOREAN
}

/** The comparison between the top network and the connected one, or null when there is nothing to compare. */
fun ScoringResult.comparison(): Comparison? {
    val best = networks.firstOrNull() ?: return null
    val current = connected ?: return null
    if (best == current) return null
    return NetworkComparer.compare(best, current)
}

/**
 * Up to [max] reasons the top network beats the current one, then the one thing the current
 * network does better, if any.
 */
@Composable
fun ComparisonLines(comparison: Comparison, max: Int = 3) {
    val c = LocalWbColors.current
    val text = differenceText()
    val now = stringResource(R.string.compare_other_now)
    Column {
        comparison.bestIsBetter.take(max).forEach { d ->
            Row(Modifier.padding(vertical = 3.dp)) {
                LineIcon(Icons.Rounded.Check, tint = c.accentText, size = 18.dp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.width(8.dp))
                Text(text.describe(d, now), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            }
        }
        comparison.currentIsBetter.firstOrNull()?.let { d ->
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.compare_current_better_inline, text.describe(d, stringResource(R.string.compare_other_best))),
                style = MaterialTheme.typography.bodySmall,
                color = c.textTertiary,
            )
        }
    }
}

/** Detail-sheet section for the connected network: why #1 is better, point by point. */
@Composable
fun ComparisonSection(result: ScoringResult?, network: ScoredNetwork) {
    val comparison = result?.comparison()?.takeIf { it.current.group.key == network.group.key } ?: return
    val c = LocalWbColors.current
    val text = differenceText()
    Column(Modifier.padding(bottom = 20.dp)) {
        Text(
            stringResource(R.string.compare_title, networkName(comparison.best.group), comparison.gap),
            style = MaterialTheme.typography.titleMedium,
            color = c.textPrimary,
        )
        Spacer(Modifier.height(8.dp))
        comparison.bestIsBetter.forEach { d ->
            InfoRow(
                label = text.describe(d, stringResource(R.string.compare_other_now)),
                value = stringResource(R.string.points_gained, d.impact.roundToInt().coerceAtLeast(1)),
                valueColor = c.accentText,
            )
        }
        if (comparison.currentIsBetter.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.compare_current_better), style = MaterialTheme.typography.titleSmall, color = c.textSecondary)
            comparison.currentIsBetter.forEach { d ->
                InfoRow(
                    label = text.describe(d, stringResource(R.string.compare_other_best)),
                    value = stringResource(R.string.points_gained, d.impact.roundToInt().coerceAtLeast(1)),
                    valueColor = c.good,
                )
            }
        }
        Text(
            stringResource(R.string.compare_note),
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Detail-sheet section for the connected network: advice for whoever owns its router. */
@Composable
fun HomeSection(result: ScoringResult?, network: ScoredNetwork) {
    if (result == null || !network.group.isConnected) return
    val connectedAp = network.group.accessPoints.firstOrNull { it.isConnected } ?: return
    val all = result.networks.flatMap { it.group.accessPoints }
    val tips = io.github.farerworks.wifibest.scoring.HomeAdvisor.advise(connectedAp, all)
    if (tips.isEmpty()) return
    val c = LocalWbColors.current
    val lang = LocalConfiguration.current.locales[0].language
    val text = if (lang == "en") io.github.farerworks.wifibest.scoring.HomeTipText.ENGLISH else io.github.farerworks.wifibest.scoring.HomeTipText.KOREAN
    Column(Modifier.padding(bottom = 20.dp)) {
        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
        Text(stringResource(R.string.home_sub), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
        Spacer(Modifier.height(8.dp))
        tips.forEach { tip ->
            Row(Modifier.padding(vertical = 4.dp)) {
                LineIcon(Icons.Outlined.Build, tint = c.textSecondary, size = 18.dp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.width(8.dp))
                Text(text.describe(tip), style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            }
        }
    }
}
