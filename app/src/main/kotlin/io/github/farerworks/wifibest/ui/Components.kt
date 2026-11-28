package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/** White rounded card on the grey page. */
@Composable
fun WbCard(modifier: Modifier = Modifier, padding: Dp = 20.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(LocalWbColors.current.card, MaterialTheme.shapes.large)
            .padding(padding),
        content = content,
    )
}

/** The one main action on a screen: full width, tall, blue. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val c = LocalWbColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.accent,
            contentColor = c.onAccent,
            disabledContainerColor = c.track,
            disabledContentColor = c.textTertiary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** A lighter secondary action, pale blue. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val c = LocalWbColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.accentSoft,
            contentColor = c.accent,
            disabledContainerColor = c.track,
            disabledContentColor = c.textTertiary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun BlueTextButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    val c = LocalWbColors.current
    TextButton(onClick = onClick, enabled = enabled) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (enabled) c.accent else c.textTertiary)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = LocalWbColors.current.textSecondary,
        modifier = modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp),
    )
}

/** Label on the left, value on the right. */
@Composable
fun InfoRow(label: String, value: String, sub: String? = null, valueColor: androidx.compose.ui.graphics.Color? = null) {
    val c = LocalWbColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
        }
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor ?: c.textPrimary)
    }
}

/** Four rising bars, filled by signal strength (0-100). */
@Composable
fun SignalBars(score: Double, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    val c = LocalWbColors.current
    val filled = when {
        score >= 75 -> 4
        score >= 50 -> 3
        score >= 25 -> 2
        else -> 1
    }
    Box(modifier.size(size).semantics { contentDescription = "$filled/4" }) {
        Canvas(Modifier.size(size)) {
            val gap = this.size.width * 0.08f
            val barW = (this.size.width - gap * 3) / 4
            for (i in 0 until 4) {
                val h = this.size.height * (0.3f + 0.7f * (i + 1) / 4f)
                drawRoundRect(
                    color = if (i < filled) c.accent else c.track,
                    topLeft = Offset(i * (barW + gap), this.size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 3),
                )
            }
        }
    }
}

/** Small rounded label, e.g. "연결됨". */
@Composable
fun Pill(text: String, strong: Boolean = false) {
    val c = LocalWbColors.current
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = if (strong) c.accent else c.textSecondary,
        modifier = Modifier
            .background(if (strong) c.accentSoft else c.page, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
fun VerticalGap(height: Dp) = androidx.compose.foundation.layout.Spacer(Modifier.height(height))

val CardSpacing = Arrangement.spacedBy(12.dp)
