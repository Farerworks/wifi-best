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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import io.github.farerworks.wifibest.ui.theme.ScoreBig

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
            .height(io.github.farerworks.wifibest.ui.theme.Sizes.button),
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
            contentColor = c.accentText,
            disabledContainerColor = c.track,
            disabledContentColor = c.textTertiary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(io.github.farerworks.wifibest.ui.theme.Sizes.buttonSecondary),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun BlueTextButton(text: String, onClick: () -> Unit, enabled: Boolean = true, icon: ImageVector? = null) {
    val c = LocalWbColors.current
    val color = if (enabled) c.accentText else c.textTertiary
    TextButton(onClick = onClick, enabled = enabled) {
        if (icon != null) {
            LineIcon(icon, tint = color, size = 18.dp)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

/**
 * The score as a ring filled to the score, in the score colour, with the number inside.
 * Fills from 0 over 600 ms when first shown and when the score changes; with system animations
 * off, Compose skips straight to the end.
 */
@Composable
fun ScoreRing(score: Int, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val c = LocalWbColors.current
    val color = scoreColor(score)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(score) { progress.animateTo(score / 100f, tween(600, easing = FastOutSlowInEasing)) }
    Box(modifier.size(size).semantics(mergeDescendants = true) {}, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = this.size.minDimension * 0.1f
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(c.track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            drawArc(color, -90f, 360f * progress.value, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        val factor = if (score >= 100) 0.38f else 0.48f
        Text("$score", style = ScoreBig.copy(fontSize = (size.value * factor).sp, lineHeight = (size.value * factor * 1.1f).sp), color = color)
    }
}

/** Small summary tag on a list row, e.g. "빠름". */
@Composable
fun Chip(text: String, color: androidx.compose.ui.graphics.Color? = null) {
    val c = LocalWbColors.current
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = color ?: c.textSecondary,
        modifier = Modifier
            .background(c.page, androidx.compose.foundation.shape.CircleShape)
            .height(io.github.farerworks.wifibest.ui.theme.Sizes.chip)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** Empty and error states share one frame: icon, one line of reason, one button. */
@Composable
fun EmptyState(icon: ImageVector, message: String, actionLabel: String?, onAction: () -> Unit = {}, extra: String? = null) {
    val c = LocalWbColors.current
    WbCard {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            LineIcon(icon, tint = c.textTertiary, size = 48.dp)
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, textAlign = TextAlign.Center)
            if (extra != null) {
                Spacer(Modifier.height(4.dp))
                Text(extra, style = MaterialTheme.typography.bodySmall, color = c.textTertiary, textAlign = TextAlign.Center)
            }
            if (actionLabel != null) {
                Spacer(Modifier.height(16.dp))
                SecondaryButton(actionLabel, onAction)
            }
        }
    }
}

/** "자세히" row that unfolds its content: the honest numbers stay, folded away. */
@Composable
fun Collapsible(title: String, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalWbColors.current
    var open by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.accentText, modifier = Modifier.weight(1f))
            LineIcon(if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, tint = c.accentText)
        }
        AnimatedVisibility(open, enter = expandVertically(tween(200)) + fadeIn(tween(200)), exit = shrinkVertically(tween(200)) + fadeOut(tween(200))) {
            Column(content = content)
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, top: Dp = 12.dp) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = LocalWbColors.current.textPrimary,
        modifier = modifier.padding(start = 4.dp, top = top, bottom = 0.dp),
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
                    color = if (i < filled) c.accentText else c.track,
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
        color = if (strong) c.accentText else c.textSecondary,
        modifier = Modifier
            .background(if (strong) c.accentSoft else c.page, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
fun VerticalGap(height: Dp) = androidx.compose.foundation.layout.Spacer(Modifier.height(height))

val CardSpacing = Arrangement.spacedBy(12.dp)

/**
 * The one top bar every tab uses (docs/design/POLISH.md 3): 56dp, page-coloured, a 22sp title,
 * actions on the right, and a hairline underneath once the content has scrolled.
 */
@Composable
fun WbTopBar(
    title: String,
    scrolled: Boolean,
    onBack: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingTitle: (@Composable () -> Unit)? = null,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    val c = LocalWbColors.current
    Column(Modifier.fillMaxWidth().background(c.page)) {
        Row(
            Modifier.fillMaxWidth().height(io.github.farerworks.wifibest.ui.theme.Sizes.topBar).padding(start = if (onBack != null) 4.dp else 20.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                androidx.compose.material3.IconButton(onClick = onBack) {
                    LineIcon(Icons.AutoMirrored.Rounded.ArrowBack, tint = c.textPrimary, size = 24.dp)
                }
            }
            if (leading != null) {
                leading()
                Spacer(Modifier.width(10.dp))
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, maxLines = 1)
            if (trailingTitle != null) {
                Spacer(Modifier.width(8.dp))
                trailingTitle()
            }
            Spacer(Modifier.weight(1f))
            actions()
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(if (scrolled) c.track else c.page))
    }
}

/** A 48dp icon button with a small count badge, e.g. scans left on the refresh button. */
@Composable
fun BadgedIconButton(icon: ImageVector, badge: String?, enabled: Boolean, onClick: () -> Unit, busy: Boolean = false) {
    val c = LocalWbColors.current
    // A plain 48dp box rather than IconButton: IconButton clips to a circle and cut the badge off.
    Box(
        Modifier.size(io.github.farerworks.wifibest.ui.theme.Sizes.touch).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box {
            if (busy) {
                androidx.compose.material3.CircularProgressIndicator(Modifier.size(22.dp), color = c.accentText, strokeWidth = 2.5.dp)
            } else {
                LineIcon(icon, tint = if (enabled) c.accentText else c.textTertiary, size = 24.dp)
            }
            if (badge != null) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                    color = c.onAccent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-4).dp)
                        .background(if (enabled) c.accent else c.textTertiary, androidx.compose.foundation.shape.CircleShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
    }
}
