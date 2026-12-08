package io.github.farerworks.wifibest.tile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import io.github.farerworks.wifibest.MainActivity
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scoring.ScoringResult

/**
 * The last result in a few words, kept for the Quick Settings tile. Saved whenever the app (or
 * the background check) scores a scan; the tile only reads it, so opening the panel costs nothing.
 */
object TileSummary {
    private const val PREFS = "tile"

    fun save(context: Context, result: ScoringResult) {
        val best = result.networks.firstOrNull() ?: return
        val connected = result.connected
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("bestName", best.group.ssid ?: "")
            .putInt("bestScore", best.score)
            .putInt("currentScore", connected?.score ?: -1)
            .putBoolean("onBest", connected != null && connected.group.key == best.group.key)
            .putLong("at", System.currentTimeMillis())
            .apply()
        runCatching {
            TileService.requestListeningState(context, ComponentName(context, BestWifiTile::class.java))
        }
    }

    data class Summary(val bestName: String, val bestScore: Int, val currentScore: Int?, val onBest: Boolean, val atMs: Long)

    fun load(context: Context): Summary? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.contains("bestScore")) return null
        return Summary(
            bestName = p.getString("bestName", "") ?: "",
            bestScore = p.getInt("bestScore", 0),
            currentScore = p.getInt("currentScore", -1).takeIf { it >= 0 },
            onBest = p.getBoolean("onBest", false),
            atMs = p.getLong("at", 0),
        )
    }

    /** Subtitle text: "지금 68점 · 1위 81점", or "가장 좋은 와이파이 (81점)" when already on it. */
    fun subtitle(context: Context, s: Summary): String = when {
        s.onBest -> context.getString(R.string.tile_on_best, s.bestScore)
        s.currentScore != null -> context.getString(R.string.tile_now_vs_best, s.currentScore, s.bestScore)
        else -> context.getString(R.string.tile_best_only, s.bestScore)
    }
}

/**
 * Quick Settings tile. Shows the last known comparison between the connected Wi-Fi and the best
 * one; tapping opens the app, which scans and shows the full list. Active (highlighted) when a
 * better network than the current one is around.
 */
class BestWifiTile : TileService() {

    override fun onStartListening() {
        val tile = qsTile ?: return
        val s = TileSummary.load(this)
        tile.label = getString(R.string.app_name)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = s?.let { TileSummary.subtitle(this, it) } ?: getString(R.string.tile_open)
        }
        tile.state = if (s != null && !s.onBest && s.currentScore != null) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
