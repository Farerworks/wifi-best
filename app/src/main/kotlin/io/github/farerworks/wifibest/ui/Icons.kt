package io.github.farerworks.wifibest.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.farerworks.wifibest.ui.theme.LocalWbColors

/*
 * Line icons drawn for this app (docs/design/DIRECTION.md 6-7): the seat pin from the app icon,
 * a Wi-Fi fan, and the tool icons (gauge, up/down arrows, bars). Everything else comes from Material Icons (Rounded, Apache-2.0).
 */

private fun lineIcon(name: String, block: ImageVector.Builder.() -> Unit) =
    ImageVector.Builder(name, 24.dp, 24.dp, 100f, 100f).apply(block).build()

/** The app icon's map pin, as an outline, for "지금 자리". */
val PinIcon: ImageVector = lineIcon("Pin") {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 8f, strokeLineJoin = StrokeJoin.Round, strokeLineCap = StrokeCap.Round) {
        moveTo(50f, 88f)
        curveTo(40f, 76f, 22f, 62f, 22f, 42f)
        arcTo(28f, 28f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 78f, y1 = 42f)
        curveTo(78f, 62f, 60f, 76f, 50f, 88f)
        close()
    }
    path(fill = SolidColor(Color.Black)) {
        moveTo(50f, 32f)
        arcTo(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 50f, y1 = 52f)
        arcTo(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 50f, y1 = 32f)
        close()
    }
}

/** Three arcs and a dot. */
val WifiIcon: ImageVector = lineIcon("Wifi") {
    val stroke = SolidColor(Color.Black)
    // Arcs around (50, 78), opening upward at +-45 degrees.
    listOf(16f, 32f, 48f).forEach { r ->
        val d = r * 0.7071f
        path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round) {
            moveTo(50f - d, 78f - d)
            arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 50f + d, y1 = 78f - d)
        }
    }
    path(fill = SolidColor(Color.Black)) {
        moveTo(50f, 72f)
        arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 50f, y1 = 84f)
        arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 50f, y1 = 72f)
        close()
    }
}

/** Speed: a half-dial with a needle. */
val GaugeIcon: ImageVector = lineIcon("Gauge") {
    val stroke = SolidColor(Color.Black)
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round) {
        moveTo(14f, 70f)
        arcTo(36f, 36f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 86f, y1 = 70f)
    }
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round) {
        moveTo(50f, 70f)
        lineTo(68f, 46f)
    }
    path(fill = stroke) {
        moveTo(50f, 62f)
        arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 50f, y1 = 78f)
        arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 50f, y1 = 62f)
        close()
    }
}

/** Wi-Fi vs mobile data: one arrow up, one arrow down. */
val UpDownIcon: ImageVector = lineIcon("UpDown") {
    val stroke = SolidColor(Color.Black)
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(34f, 84f); lineTo(34f, 18f)
        moveTo(18f, 34f); lineTo(34f, 18f); lineTo(50f, 34f)
    }
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(66f, 16f); lineTo(66f, 82f)
        moveTo(50f, 66f); lineTo(66f, 82f); lineTo(82f, 66f)
    }
}

/** Channels: three bars of different heights on a base line. */
val BarsIcon: ImageVector = lineIcon("Bars") {
    val stroke = SolidColor(Color.Black)
    path(stroke = stroke, strokeLineWidth = 10f, strokeLineCap = StrokeCap.Round) {
        moveTo(26f, 76f); lineTo(26f, 52f)
        moveTo(50f, 76f); lineTo(50f, 22f)
        moveTo(74f, 76f); lineTo(74f, 40f)
    }
    path(stroke = stroke, strokeLineWidth = 6f, strokeLineCap = StrokeCap.Round) {
        moveTo(14f, 88f); lineTo(86f, 88f)
    }
}

/** A 20dp line icon in the secondary text colour unless told otherwise. */
@Composable
fun LineIcon(icon: ImageVector, modifier: Modifier = Modifier, tint: Color? = null, size: Dp = 20.dp) {
    Icon(icon, contentDescription = null, tint = tint ?: LocalWbColors.current.textSecondary, modifier = modifier.size(size))
}
