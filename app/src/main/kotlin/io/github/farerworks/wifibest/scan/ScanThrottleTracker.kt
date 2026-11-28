package io.github.farerworks.wifibest.scan

/**
 * Tracks our own scan requests against Android's foreground limit.
 *
 * Since Android 9, a foreground app may call WifiManager.startScan() at most 4 times in any
 * 2-minute window; calls beyond that return false and no new scan runs. (Background apps get one
 * scan per 30 minutes.) The limit can be turned off under Developer options, "Wi-Fi scan
 * throttling". See docs/SCAN_THROTTLING.md.
 *
 * This class only counts; it does not know whether the system limit is on. Pass [enabled] = false
 * when the system reports throttling is off.
 */
class ScanThrottleTracker(
    private val maxScans: Int = MAX_SCANS,
    private val windowMs: Long = WINDOW_MS,
    private val clock: () -> Long,
) {
    private val history = ArrayDeque<Long>()

    var enabled: Boolean = true

    private fun prune(now: Long) {
        while (history.isNotEmpty() && now - history.first() >= windowMs) history.removeFirst()
    }

    fun scansLeft(): Int {
        if (!enabled) return maxScans
        prune(clock())
        return (maxScans - history.size).coerceAtLeast(0)
    }

    fun canScanNow(): Boolean = scansLeft() > 0

    /** Milliseconds until the next scan is allowed; 0 when one is allowed now. */
    fun cooldownRemainingMs(): Long {
        if (!enabled) return 0
        val now = clock()
        prune(now)
        if (history.size < maxScans) return 0
        return (history.first() + windowMs - now).coerceAtLeast(0)
    }

    fun recordScan() {
        val now = clock()
        prune(now)
        history.addLast(now)
    }

    /**
     * The system refused a scan we thought was allowed: another part of the app or an earlier
     * process used up the budget. Treat the window as full from now.
     */
    fun recordRejected() {
        val now = clock()
        while (history.size < maxScans) history.addLast(now)
    }

    companion object {
        const val MAX_SCANS = 4
        const val WINDOW_MS = 120_000L
    }
}
