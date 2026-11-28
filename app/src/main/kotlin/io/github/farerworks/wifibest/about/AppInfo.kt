package io.github.farerworks.wifibest.about

import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.scoring.Band

/** Who makes the app and where to reach them. */
object AppInfo {
    const val MAKER = "Farerworks Studio"
    const val EMAIL = "farerworks@gmail.com"
    const val SOURCE_URL = "https://github.com/Farerworks/wifi-best"
    const val ISSUES_URL = "$SOURCE_URL/issues"

    /** The studio's page, listing its other apps. */
    const val STUDIO_URL = "https://github.com/Farerworks"

    /** Where people get the app; shared results link here. Change to the F-Droid page once listed. */
    const val DOWNLOAD_URL = "$SOURCE_URL/releases"

    /** Donation page. Null hides the donation row until a page exists. */
    val DONATE_URL: String? = null
}

/** One third-party component and its licence, for the open-source licences list. */
data class LicenseEntry(val name: String, val license: String, val url: String)

object Licenses {
    val ENTRIES = listOf(
        LicenseEntry("Wi-Fi Best (this app)", "Apache License 2.0", AppInfo.SOURCE_URL),
        LicenseEntry("Pretendard", "SIL Open Font License 1.1", "https://github.com/orioncactus/pretendard"),
        LicenseEntry("Kotlin, kotlinx.coroutines", "Apache License 2.0", "https://github.com/JetBrains/kotlin"),
        LicenseEntry("AndroidX (Core, Activity, Lifecycle)", "Apache License 2.0", "https://developer.android.com/jetpack/androidx"),
        LicenseEntry("Jetpack Compose, Material 3", "Apache License 2.0", "https://developer.android.com/jetpack/compose"),
        LicenseEntry("Room", "Apache License 2.0", "https://developer.android.com/jetpack/androidx/releases/room"),
        LicenseEntry("WorkManager", "Apache License 2.0", "https://developer.android.com/jetpack/androidx/releases/work"),
    )
}

/**
 * Text a user can paste into a bug report. Leaves out anything personal: no network names, no
 * BSSIDs, no history; only counts, bands, scores and settings.
 */
object Diagnostics {
    fun build(state: MainUiState, appVersion: String, androidVersion: String, sdkInt: Int, device: String, crash: String? = null): String {
        val result = state.result
        val connected = result?.connected
        val lines = mutableListOf(
            "Wi-Fi Best $appVersion",
            "Android $androidVersion (API $sdkInt), $device",
            "permissions=${state.permissionsGranted} location=${state.locationEnabled} wifi=${state.wifiEnabled}",
            "throttle=${state.systemThrottleEnabled} scansLeft=${state.scansLeft} resultsAgeMs=${state.resultsAgeMs}",
            "networks=${result?.networks?.size ?: 0} aps=${result?.networks?.sumOf { it.group.apCount } ?: 0}",
            "bands=" + (result?.networks?.groupingBy { it.bestAccessPoint.band }?.eachCount()
                ?.entries?.joinToString(",") { "${label(it.key)}:${it.value}" } ?: "-"),
            "top=" + (result?.networks?.take(3)?.joinToString(",") { it.score.toString() } ?: "-"),
            "connected=" + (connected?.let { "rank ${it.rank}, score ${it.score}, ${label(it.bestAccessPoint.band)}" } ?: "no"),
            "internet=${state.monitor.internet} routerCheck=${state.monitor.responseCheckAvailable} samples=${state.monitor.samples.size}",
            "stability=" + (state.stability?.let { "score ${it.score.toInt()}, drops ${it.drops}, loss ${(it.lossRate * 100).toInt()}%, reliable ${it.isReliable}" } ?: "-"),
            "alerts=${state.notifyEnabled} placeRecords=${state.placeHistory.size}",
        )
        if (crash != null) lines += "--- last crash ---\n$crash"
        return lines.joinToString("\n")
    }

    private fun label(b: Band) = b.label
}
