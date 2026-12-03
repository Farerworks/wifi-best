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

/** Steadiness: a pulse line, flat with one beat. */
val PulseIcon: ImageVector = lineIcon("Pulse") {
    val stroke = SolidColor(Color.Black)
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(10f, 54f); lineTo(32f, 54f); lineTo(42f, 30f); lineTo(56f, 76f); lineTo(66f, 54f); lineTo(90f, 54f)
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

private fun androidx.compose.ui.graphics.vector.PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx, cy - r)
    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx, y1 = cy + r)
    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx, y1 = cy - r)
    close()
}

/** History tab: a clock face. */
val ClockIcon: ImageVector = lineIcon("Clock") {
    val stroke = SolidColor(Color.Black)
    path(stroke = stroke, strokeLineWidth = 8f) { circle(50f, 50f, 36f) }
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        moveTo(50f, 28f); lineTo(50f, 50f); lineTo(65f, 60f)
    }
}

/** Tools tab: four tiles, like the four tool cards. */
val TilesIcon: ImageVector = lineIcon("Tiles") {
    val stroke = SolidColor(Color.Black)
    listOf(16f to 16f, 56f to 16f, 16f to 56f, 56f to 56f).forEach { (x, y) ->
        path(stroke = stroke, strokeLineWidth = 8f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(x + 6f, y); lineTo(x + 22f, y)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + 28f, y1 = y + 6f)
            lineTo(x + 28f, y + 22f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + 22f, y1 = y + 28f)
            lineTo(x + 6f, y + 28f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x, y1 = y + 22f)
            lineTo(x, y + 6f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + 6f, y1 = y)
            close()
        }
    }
}

/** Settings tab: three sliders. */
val SlidersIcon: ImageVector = lineIcon("Sliders") {
    val stroke = SolidColor(Color.Black)
    listOf(26f to 34f, 50f to 66f, 74f to 42f).forEach { (y, knob) ->
        path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round) {
            moveTo(14f, y); lineTo(knob - 9f, y)
            moveTo(knob + 9f, y); lineTo(86f, y)
        }
        path(stroke = stroke, strokeLineWidth = 8f) { circle(knob, y, 9f) }
    }
}

/** Refresh: an open circle with an arrow head. */
val RefreshIcon: ImageVector = lineIcon("Refresh") {
    val stroke = SolidColor(Color.Black)
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round) {
        // A circle open at the top right: from the right, clockwise most of the way round.
        moveTo(80f, 50f)
        arcTo(30f, 30f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 65f, y1 = 24f)
    }
    path(stroke = stroke, strokeLineWidth = 8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
        // Arrowhead at the open end, pointing on round the circle.
        moveTo(62f, 9f); lineTo(66f, 25f); lineTo(50f, 29f)
    }
}

/** A 20dp line icon in the secondary text colour unless told otherwise. */
@Composable
fun LineIcon(icon: ImageVector, modifier: Modifier = Modifier, tint: Color? = null, size: Dp = 20.dp) {
    Icon(icon, contentDescription = null, tint = tint ?: LocalWbColors.current.textSecondary, modifier = modifier.size(size))
}
