package io.github.farerworks.wifibest.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.MeasurementText
import io.github.farerworks.wifibest.ui.theme.LocalWbColors
import java.io.File
import kotlin.math.roundToInt

/**
 * The comparison result as a 1080 x 1350 picture to send to friends (docs/design/COMPARE.md 7).
 * Drawn on the phone and handed to Android's share sheet; nothing is uploaded. Always light, so it
 * reads well wherever it is posted. The Wi-Fi name is left out unless the user turns it on, since
 * a name can give away a home or office.
 */
object CompareShareImage {
    const val WIDTH = 1080
    const val HEIGHT = 1350

    private const val PAGE = 0xFFF3F4F6.toInt()
    private const val CARD = 0xFFFFFFFF.toInt()
    private const val TEXT = 0xFF141C2E.toInt()
    private const val TEXT2 = 0xFF5B6470.toInt()
    private const val TEXT3 = 0xFF6E7681.toInt()
    private const val ACCENT = 0xFF2150D8.toInt()
    private const val TRACK = 0xFFE3E6EA.toInt()
    private const val LOSER = 0xFFA3ABB5.toInt()

    fun render(context: Context, r: DataComparison, wifiName: String?, measuredAt: Long): Bitmap {
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val regular = font(context, R.font.pretendard_regular, Typeface.DEFAULT)
        val semi = font(context, R.font.pretendard_semibold, Typeface.DEFAULT_BOLD)
        val bold = font(context, R.font.pretendard_bold, Typeface.DEFAULT_BOLD)
        fun paint(tf: Typeface, size: Float, color: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = size
            this.color = color
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)

        canvas.drawColor(PAGE)
        fill.color = CARD
        canvas.drawRoundRect(RectF(48f, 48f, WIDTH - 48f, HEIGHT - 48f), 56f, 56f, fill)
        val left = 120f
        val right = WIDTH - 120f
        val width = (right - left).toInt()

        canvas.drawText(context.getString(R.string.share_title), left, 200f, paint(semi, 40f, TEXT2))

        // The verdict, up to two lines, with the multiple in blue.
        val verdict = verdictText(context, r)
        val verdictLayout = StaticLayout.Builder.obtain(verdict, 0, verdict.length, paint(bold, 84f, TEXT), width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.1f)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(left, 250f)
        verdictLayout.draw(canvas)
        canvas.restore()

        // Two bars on one scale.
        val winner = r.outcome().let {
            when (it) {
                CompareOutcome.DATA_WINS, CompareOutcome.WIFI_NO_INTERNET -> Winner.DATA
                CompareOutcome.WIFI_WINS, CompareOutcome.DATA_FAILED -> Winner.WIFI
                else -> Winner.NONE
            }
        }
        val w = r.wifi.downloadMbps
        val d = r.data?.downloadMbps
        val scale = listOfNotNull(w, d).maxOrNull()?.takeIf { it > 0 }
        var y = 250f + verdictLayout.height + 110f
        listOf(
            Triple(wifiName ?: context.getString(R.string.side_wifi), w, winner == Winner.WIFI),
            Triple(context.getString(R.string.side_data), d, winner == Winner.DATA),
        ).forEach { (label, mbps, won) ->
            val labelPaint = paint(regular, 40f, TEXT2)
            canvas.drawText(ellipsize(label, labelPaint, width * 0.55f), left, y, labelPaint)
            val value = mbps?.let { MeasurementText.mbps(it) + " Mbps" + if (won) "  ✓" else "" } ?: context.getString(R.string.compare_failed)
            val valuePaint = paint(bold, 52f, if (won) ACCENT else TEXT).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(value, right, y, valuePaint)
            fill.color = TRACK
            canvas.drawRoundRect(RectF(left, y + 28f, right, y + 56f), 14f, 14f, fill)
            if (mbps != null && scale != null) {
                fill.color = if (won || winner == Winner.NONE) ACCENT else LOSER
                val end = left + ((right - left) * (mbps / scale)).toFloat().coerceAtLeast(28f)
                canvas.drawRoundRect(RectF(left, y + 28f, end, y + 56f), 14f, 14f, fill)
            }
            y += 150f
        }

        // Upload and response time, small.
        fun pair(a: String?, b: String?) = "${a ?: "-"} · ${b ?: "-"}"
        val small = context.getString(R.string.compare_row_up) + " " +
            pair(r.wifi.uploadMbps?.let { MeasurementText.mbps(it) }, r.data?.uploadMbps?.let { MeasurementText.mbps(it) }) + " Mbps     " +
            context.getString(R.string.compare_row_ping) + " " +
            pair(r.wifi.pingMs?.toString(), r.data?.pingMs?.toString()) + " ms"
        canvas.drawText(small, left, y + 10f, paint(regular, 34f, TEXT2))
        val date = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT).format(java.util.Date(measuredAt))
        canvas.drawText(date, left, y + 70f, paint(regular, 32f, TEXT3))

        // Footer: app icon, name, and what it is.
        val footerTop = HEIGHT - 48f - 200f
        fill.color = TRACK
        canvas.drawRect(left, footerTop, right, footerTop + 2f, fill)
        runCatching {
            val icon = context.packageManager.getApplicationIcon(context.applicationInfo).toBitmap(112, 112)
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(RectF(left, footerTop + 40f, left + 112f, footerTop + 152f), 28f, 28f, Path.Direction.CW) })
            canvas.drawBitmap(icon, left, footerTop + 40f, null)
            canvas.restore()
        }
        canvas.drawText(context.getString(R.string.share_footer_name), left + 140f, footerTop + 90f, paint(bold, 44f, TEXT))
        canvas.drawText(context.getString(R.string.share_footer_sub), left + 140f, footerTop + 140f, paint(regular, 34f, TEXT2))
        return bmp
    }

    private fun verdictText(context: Context, r: DataComparison): CharSequence {
        val times = r.timesFaster?.let { formatTimes(it) }
        val id = when (r.outcome()) {
            CompareOutcome.DATA_WINS -> R.string.verdict_data_times
            CompareOutcome.WIFI_WINS -> R.string.verdict_wifi_times
            CompareOutcome.SIMILAR -> return context.getString(R.string.verdict_similar)
            CompareOutcome.WIFI_NO_INTERNET -> return context.getString(R.string.compare_wifi_failed)
            CompareOutcome.WIFI_NOT_MEASURED -> return context.getString(R.string.compare_wifi_not_measured)
            CompareOutcome.DATA_FAILED -> return context.getString(R.string.compare_data_failed)
            CompareOutcome.NO_DATA -> return context.getString(R.string.verdict_no_data)
            CompareOutcome.BOTH_FAILED -> return context.getString(R.string.verdict_both_failed)
        }
        if (times == null) return context.getString(R.string.verdict_similar)
        val raw = context.getString(id, "\u0000")
        val i = raw.indexOf('\u0000')
        return SpannableStringBuilder(raw.substring(0, i)).apply {
            val start = length
            append(times)
            setSpan(ForegroundColorSpan(ACCENT), start, length, 0)
            append(raw.substring(i + 1))
        }
    }

    private fun ellipsize(text: String, paint: TextPaint, max: Float): String =
        android.text.TextUtils.ellipsize(text, paint, max, android.text.TextUtils.TruncateAt.END).toString()

    private fun font(context: Context, id: Int, fallback: Typeface): Typeface =
        runCatching { ResourcesCompat.getFont(context, id) }.getOrNull() ?: fallback

    /** Saves [bmp] in the app's cache and opens the share sheet for it. */
    fun share(context: Context, bmp: Bitmap) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "bestifi-compare.png")
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.share", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, null))
    }
}

/** Preview of the picture with a switch for the Wi-Fi name (off by default), then the share sheet. */
@Composable
fun ShareDialog(r: DataComparison, wifiName: String?, measuredAt: Long, onClose: () -> Unit) {
    val c = LocalWbColors.current
    val context = LocalContext.current
    var withName by rememberSaveable { mutableStateOf(false) }
    val bmp = remember(r, withName) { CompareShareImage.render(context, r, wifiName.takeIf { withName }, measuredAt) }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = c.card,
        text = {
            Column {
                Image(bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth().aspectRatio(CompareShareImage.WIDTH / CompareShareImage.HEIGHT.toFloat()))
                if (wifiName != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.share_name_switch), style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text(stringResource(R.string.share_name_note), style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = withName,
                            onCheckedChange = { withName = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = c.onAccent),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                CompareShareImage.share(context, bmp)
                onClose()
            }) { Text(stringResource(R.string.share_send), color = c.accentText, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.share_close), color = c.textSecondary, style = MaterialTheme.typography.labelLarge) }
        },
    )
}
