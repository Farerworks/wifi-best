package io.github.farerworks.wifibest.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.farerworks.wifibest.MainActivity
import io.github.farerworks.wifibest.R
import io.github.farerworks.wifibest.scan.Permissions
import io.github.farerworks.wifibest.scan.WifiScanner
import io.github.farerworks.wifibest.scoring.DifferenceText
import io.github.farerworks.wifibest.scoring.InternetStatus
import io.github.farerworks.wifibest.scoring.NetworkScorer
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.concurrent.TimeUnit

/** The user's opt-in, and what was announced last. Plain SharedPreferences; nothing leaves the phone. */
class NotifySettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("notify", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) = prefs.edit().putBoolean("enabled", value).apply()

    val lastKey: String? get() = prefs.getString("lastKey", null)
    val lastAtMs: Long get() = prefs.getLong("lastAt", 0)

    fun remember(key: String, atMs: Long) = prefs.edit().putString("lastKey", key).putLong("lastAt", atMs).apply()
}

/** Set by the activity; no notification is posted while the app is on screen. */
object AppVisibility {
    @Volatile var foreground: Boolean = false
}

/** Permissions the background check needs on top of the scan permissions. */
object BackgroundPermissions {
    /** Android 10+ keeps Wi-Fi details from apps in the background without "Allow all the time". */
    fun backgroundLocationGranted(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun notificationsGranted(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun allGranted(context: Context) =
        Permissions.allGranted(context) && backgroundLocationGranted(context) && notificationsGranted(context)
}

/**
 * Turns the background check on and off.
 *
 * Two triggers: a check every 15 minutes (the shortest WorkManager allows), and a check shortly
 * after the phone joins any Wi-Fi, through a network callback that wakes the app even when it is
 * closed. The callback does not survive a reboot, so [BootReceiver] registers it again.
 */
object NotifyScheduler {
    private const val PERIODIC = "better-wifi-periodic"
    private const val ON_CONNECT = "better-wifi-on-connect"

    fun enable(context: Context) {
        NotifySettings(context).enabled = true
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<BetterWifiWorker>(15, TimeUnit.MINUTES).build(),
        )
        registerConnectTrigger(context)
    }

    fun disable(context: Context) {
        NotifySettings(context).enabled = false
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC)
        WorkManager.getInstance(context).cancelUniqueWork(ON_CONNECT)
        runCatching { connectivity(context).unregisterNetworkCallback(connectIntent(context)) }
    }

    fun registerConnectTrigger(context: Context) {
        val request = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build()
        runCatching { connectivity(context).registerNetworkCallback(request, connectIntent(context)) }
    }

    /** Check soon after a Wi-Fi comes up, once Android has had time to validate it and scan. */
    fun checkSoon(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            ON_CONNECT,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<BetterWifiWorker>().setInitialDelay(20, TimeUnit.SECONDS).build(),
        )
    }

    private fun connectivity(context: Context) = context.getSystemService(ConnectivityManager::class.java)

    private fun connectIntent(context: Context): PendingIntent {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
        return PendingIntent.getBroadcast(context, 0, Intent(context, NetworkEventReceiver::class.java), flags)
    }
}

/** Woken by Android when a Wi-Fi network comes up. */
class NetworkEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (NotifySettings(context).enabled) NotifyScheduler.checkSoon(context)
    }
}

/** The network trigger is lost on reboot; the periodic work is kept by WorkManager. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && NotifySettings(context).enabled) {
            NotifyScheduler.registerConnectTrigger(context)
        }
    }
}

class BetterWifiWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        runCatching { BackgroundCheck(applicationContext).run() }
        return Result.success()
    }
}

/**
 * One background check: read the Wi-Fi list the phone already has (scanning again only if it is
 * stale, which Android allows about once per 30 minutes in the background), score it, and notify
 * if [NotifyRules] says so. No stability data in the background; that needs the app open.
 */
class BackgroundCheck(private val context: Context) {
    private val settings = NotifySettings(context)

    suspend fun run() {
        if (!settings.enabled || AppVisibility.foreground || !BackgroundPermissions.allGranted(context)) return
        val scanner = WifiScanner(context)
        if (!scanner.isWifiEnabled) return

        var snapshot = scanner.snapshot()
        val age = snapshot.newestSeenElapsedMs?.let { SystemClock.elapsedRealtime() - it } ?: Long.MAX_VALUE
        if (age > STALE_MS && scanner.startScan()) {
            delay(SCAN_WAIT_MS)
            snapshot = scanner.snapshot()
        }
        if (snapshot.accessPoints.isEmpty()) return

        val internet = connectedInternet()
        val connectedKey = snapshot.accessPoints.firstOrNull { it.isConnected }?.let { it.ssid ?: it.bssid }
        val result = NetworkScorer().score(
            snapshot.accessPoints,
            internet = if (internet != null && connectedKey != null) mapOf(connectedKey to internet) else emptyMap(),
        )
        io.github.farerworks.wifibest.tile.TileSummary.save(context, result)
        val now = System.currentTimeMillis()
        val decision = NotifyRules.decide(result, internet, settings.lastKey, settings.lastAtMs, now) ?: return
        Notifier.post(context, decision)
        settings.remember(decision.dedupeKey, now)
    }

    @Suppress("DEPRECATION") // allNetworks: simplest way to find the Wi-Fi network down to API 26.
    private fun connectedInternet(): InternetStatus? {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val caps = cm.allNetworks.mapNotNull { cm.getNetworkCapabilities(it) }
            .firstOrNull { it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) } ?: return null
        return when {
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) -> InternetStatus.SIGN_IN_REQUIRED
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> InternetStatus.OK
            else -> InternetStatus.NO_INTERNET
        }
    }

    companion object {
        private const val STALE_MS = 10 * 60_000L
        private const val SCAN_WAIT_MS = 15_000L
    }
}

/** Builds and posts the notification. Tapping it opens the app. */
object Notifier {
    private const val CHANNEL = "better-wifi"
    private const val ID = 1

    fun post(context: Context, d: NotifyDecision) {
        ensureChannel(context)
        val (title, text) = when (d) {
            is NotifyDecision.Better -> {
                val c = d.comparison
                val lang = Locale.getDefault().language
                val reasons = if (lang == "en") DifferenceText.ENGLISH else DifferenceText.KOREAN
                val why = c.bestIsBetter.firstOrNull()?.let { reasons.describe(it, context.getString(R.string.compare_other_now)) }
                context.getString(R.string.notif_better_title, c.best.group.ssid ?: context.getString(R.string.hidden_network)) to
                    context.getString(R.string.notif_better_text, c.best.score, c.current.score) + (why?.let { "\n$it" } ?: "")
            }
            is NotifyDecision.BadInternet -> {
                val name = d.connectedName ?: context.getString(R.string.hidden_network)
                val title = context.getString(
                    if (d.status == InternetStatus.NO_INTERNET) R.string.notif_no_internet_title else R.string.notif_sign_in_title,
                    name,
                )
                val text = d.betterName?.let { context.getString(R.string.notif_bad_text_switch, it) }
                    ?: context.getString(R.string.notif_bad_text_data)
                title to text
            }
        }
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        if (BackgroundPermissions.notificationsGranted(context)) {
            @Suppress("MissingPermission") // Checked just above.
            NotificationManagerCompat.from(context).notify(ID, n)
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }
}
