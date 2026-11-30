package io.github.farerworks.wifibest.screenshots

import io.github.farerworks.wifibest.MainUiState
import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.DataVerdict
import io.github.farerworks.wifibest.measure.MonitorState
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.scoring.AccessPoint
import io.github.farerworks.wifibest.scoring.ChannelMath
import io.github.farerworks.wifibest.scoring.NetworkScorer
import io.github.farerworks.wifibest.scoring.ProbeSample
import io.github.farerworks.wifibest.scoring.StabilityCalculator
import io.github.farerworks.wifibest.scoring.Security

/**
 * A made-up busy café for screenshots: the café's own networks plus neighbours crowding
 * 2.4 GHz channels 1 and 6. The phone is on the café's 2.4 GHz network, so the app suggests a
 * better one. All names are fictional.
 */
object SampleScan {
    /** The sample seat name; English store screenshots set it to "Window". */
    var seatName = "창가"

    private var n = 0

    private fun ap(ssid: String?, rssi: Int, freq: Int, sec: Security, connected: Boolean = false) = AccessPoint(
        ssid = ssid,
        bssid = "a4:2b:b0:%02x:%02x:%02x".format(0x10 + n, 0x20 + n, 0x30 + n++),
        rssiDbm = rssi,
        frequencyMhz = freq,
        channel = ChannelMath.channelOf(freq)!!,
        band = ChannelMath.bandOf(freq)!!,
        security = sec,
        isConnected = connected,
    )

    val accessPoints: List<AccessPoint> = listOf(
        // The café: a dual-band mesh on 5 GHz plus a separate 2.4 GHz name and a guest network.
        ap("MoonCafe_5G", -52, 5180, Security.WPA2_WPA3),
        ap("MoonCafe_5G", -63, 5745, Security.WPA2_WPA3),
        ap("MoonCafe_5G", -71, 5180, Security.WPA2_WPA3),
        ap("MoonCafe", -44, 2437, Security.WPA2, connected = true),
        ap("MoonCafe_Guest", -58, 2412, Security.OPEN),
        // Neighbours.
        ap("Office-6E", -67, 6135, Security.WPA3),
        ap("BookStore_WiFi", -61, 5200, Security.WPA2),
        // An open copy of a locked name: shown apart as a possible fake.
        ap("BookStore_WiFi", -55, 2412, Security.OPEN),
        ap("Studio_302", -73, 2437, Security.WPA2),
        ap("Studio_302_5G", -78, 5180, Security.WPA2),
        ap("DIRECT-Printer", -70, 2437, Security.WPA2),
        ap("Home_8F21", -76, 2442, Security.WPA2),
        ap("Home_8F21", -82, 2412, Security.WPA2),
        ap("Free_Public_WiFi", -81, 2412, Security.OPEN),
        ap("OldRouter", -79, 2417, Security.WEP),
        ap(null, -69, 2412, Security.WPA2),
        ap("Lab-Enterprise", -75, 5260, Security.WPA2_ENTERPRISE),
    )

    /**
     * Five minutes on the connected "MoonCafe": fast most of the time, but it drops twice, with a
     * few unanswered checks and the signal sagging around each drop. This is the case the stability
     * score exists for.
     */
    private const val NOW = 10_000_000L
    private val dropTimes = listOf(NOW - 200_000L, NOW - 64_000L)

    val monitor: MonitorState = run {
        val rnd = java.util.Random(7)
        val samples = (0 until 150).map { i ->
            val t = NOW - (149 - i) * 2_000L
            val nearDrop = dropTimes.any { kotlin.math.abs(t - it) <= 4_000 }
            val sag = dropTimes.any { kotlin.math.abs(t - it) <= 12_000 }
            when {
                nearDrop -> ProbeSample(t, null, null)
                else -> ProbeSample(
                    timeMs = t,
                    rttMs = if (rnd.nextInt(25) == 0) 60 + rnd.nextInt(80) else 3 + rnd.nextInt(8),
                    rssiDbm = if (sag) -68 - rnd.nextInt(8) else -44 - rnd.nextInt(5),
                )
            }
        }
        MonitorState(key = "MoonCafe", samples = samples, dropTimesMs = dropTimes, internet = io.github.farerworks.wifibest.scoring.InternetStatus.OK)
    }

    val stability = StabilityCalculator.calculate(monitor.samples, monitor.dropTimesMs.size, NOW)

    val result = NetworkScorer().score(accessPoints, mapOf("MoonCafe" to stability))

    private const val DAY = 24 * 60 * 60 * 1000L

    fun state(now: Long = System.currentTimeMillis()) = MainUiState(
        permissionsGranted = true,
        result = result,
        resultsAgeMs = 3_000,
        systemThrottleEnabled = true,
        scansLeft = 3,
        lastMeasurements = mapOf(
            "MoonCafe_5G" to Measurement("MoonCafe_5G", "a4:2b:b0:10:20:30", now - 3 * DAY, 85.3, 18),
            "MoonCafe" to Measurement("MoonCafe", "a4:2b:b0:13:23:33", now - 2 * 60 * 60 * 1000, 21.4, 34),
        ),
        sessionResult = "MoonCafe" to SpeedResult(downloadMbps = 22.8, pingMs = 31, uploadMbps = 9.4, loadedPingMs = 186),
        monitor = monitor,
        stability = stability,
        seatRecall = seatRecall(now),
        currentSeat = io.github.farerworks.wifibest.history.SeatLabel(1, seatName, io.github.farerworks.wifibest.scoring.Fingerprint.of(accessPoints).encode()),
        canNameSeat = true,
        placeHistory = seatRecall(now).values.toList(),
        records = sampleRecords(now),
        seatLabels = listOf(
            io.github.farerworks.wifibest.history.SeatLabel(1, seatName, io.github.farerworks.wifibest.scoring.Fingerprint.of(accessPoints).encode()),
        ),
        dataComparison = "MoonCafe" to DataComparison(
            wifi = SpeedResult(downloadMbps = 3.1, pingMs = 48),
            data = SpeedResult(downloadMbps = 41.5, pingMs = 32),
            verdict = DataVerdict.DATA_BETTER,
        ),
    )

    /** A few days of records: most at the named window seat, a couple at a seat without a name. */
    private fun sampleRecords(now: Long): List<Measurement> {
        val here = io.github.farerworks.wifibest.scoring.Fingerprint.of(accessPoints).encode()
        val elsewhere = io.github.farerworks.wifibest.scoring.Fingerprint(mapOf("zz:00:00:00:00:01" to -50, "zz:00:00:00:00:02" to -62)).encode()
        val steady = io.github.farerworks.wifibest.history.StabilitySummary(150, 300_000, 0.0, 6.0, 2.5, 0)
        val flaky = io.github.farerworks.wifibest.history.StabilitySummary(150, 300_000, 0.07, 30.0, 6.0, 2)
        return listOf(
            Measurement("MoonCafe_5G", "a4:2b:b0:10:20:30", now - 20 * 60 * 1000, 92.4, 17, here, steady, uploadMbps = 31.0, loadedPingMs = 40),
            Measurement("MoonCafe", "a4:2b:b0:13:23:33", now - 2 * 60 * 60 * 1000, 21.4, 34, here, flaky, uploadMbps = 6.2, loadedPingMs = 210),
            Measurement("MoonCafe_5G", "a4:2b:b0:10:20:30", now - 3 * DAY, 85.3, 18, here, steady),
            Measurement("Office-6E", "b0:00:00:00:00:01", now - 4 * DAY, 140.0, 12, elsewhere, steady, uploadMbps = 60.0),
            Measurement("Office-6E", "b0:00:00:00:00:01", now - 4 * DAY - 3 * 60 * 60 * 1000, null, null, elsewhere, steady),
        ).sortedByDescending { it.measuredAtEpochMs }
    }

    /** Earlier visits to this café: the 5G network was fast and steady at this seat three days ago. */
    private fun seatRecall(now: Long): Map<String, io.github.farerworks.wifibest.measure.SeatRecall> {
        val fp = io.github.farerworks.wifibest.scoring.Fingerprint.of(accessPoints).encode()
        return mapOf(
            "MoonCafe_5G" to io.github.farerworks.wifibest.measure.SeatRecall(
                Measurement(
                    "MoonCafe_5G", "a4:2b:b0:10:20:30", now - 3 * DAY, 85.3, 18, fp,
                    io.github.farerworks.wifibest.history.StabilitySummary(150, 300_000, 0.0, 6.0, 2.5, 0),
                ),
                similarSeat = true,
                seatName = seatName,
            ),
        )
    }

    /** A Seoul street: the city's open network and its secure twin, plus a shop. */
    fun seoulState(): MainUiState {
        val aps = listOf(
            ap("SEOUL", -58, 5180, Security.OPEN, connected = true),
            ap("SEOUL_Secure", -59, 5180, Security.WPA2_ENTERPRISE),
            ap("Bakery_WiFi", -70, 2437, Security.WPA2),
        )
        return MainUiState(
            permissionsGranted = true,
            result = NetworkScorer().score(aps, internet = mapOf("SEOUL" to io.github.farerworks.wifibest.scoring.InternetStatus.SIGN_IN_REQUIRED)),
            resultsAgeMs = 5_000,
            systemThrottleEnabled = true,
            scansLeft = 4,
            monitor = MonitorState(key = "SEOUL", internet = io.github.farerworks.wifibest.scoring.InternetStatus.SIGN_IN_REQUIRED),
        )
    }
}
