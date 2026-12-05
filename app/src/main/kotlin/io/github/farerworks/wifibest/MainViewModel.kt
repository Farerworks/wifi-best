package io.github.farerworks.wifibest

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.farerworks.wifibest.history.HistoryRepository
import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.measure.ConnectionMonitor
import io.github.farerworks.wifibest.measure.DataComparer
import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.MonitorState
import io.github.farerworks.wifibest.measure.SeatMemory
import io.github.farerworks.wifibest.measure.SeatRecall
import io.github.farerworks.wifibest.history.StabilitySummary
import io.github.farerworks.wifibest.scoring.Fingerprint
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.measure.SpeedTester
import io.github.farerworks.wifibest.notify.BackgroundPermissions
import io.github.farerworks.wifibest.notify.NotifyScheduler
import io.github.farerworks.wifibest.notify.NotifySettings
import io.github.farerworks.wifibest.scan.Permissions
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scan.ScanThrottleTracker
import io.github.farerworks.wifibest.scan.WifiScanner
import io.github.farerworks.wifibest.scoring.NetworkScorer
import io.github.farerworks.wifibest.scoring.AccessPoint
import io.github.farerworks.wifibest.scoring.ScoringResult
import io.github.farerworks.wifibest.scoring.StabilityCalculator
import io.github.farerworks.wifibest.scoring.StabilityStats
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MainUiState(
    val permissionsGranted: Boolean = false,
    val locationEnabled: Boolean = true,
    val wifiEnabled: Boolean = true,
    val result: ScoringResult? = null,
    /** How old the shown results are; null before any results. */
    val resultsAgeMs: Long? = null,
    /** Null when Android does not tell (below Android 11). */
    val systemThrottleEnabled: Boolean? = null,
    val scansLeft: Int = ScanThrottleTracker.MAX_SCANS,
    val cooldownMs: Long = 0,
    val scanning: Boolean = false,
    /** The last scan request was refused by the system. */
    val lastScanRefused: Boolean = false,
    /** Newest stored speed test per network key (SSID, or BSSID for hidden networks). */
    val lastMeasurements: Map<String, Measurement> = emptyMap(),
    val measuring: Boolean = false,
    /** Result of the speed test run in this session, keyed like [lastMeasurements]. */
    val sessionResult: Pair<String, SpeedResult>? = null,
    /** Download speed stored for that network before this session's test, to say faster or slower. */
    val previousMbps: Double? = null,
    /** Which part of the running speed test is in progress, or null when none is. */
    val measurePhase: io.github.farerworks.wifibest.measure.SpeedPhase? = null,
    /** The running test's live numbers, and the speeds of its current part so far (for the wave). */
    val measureProgress: io.github.farerworks.wifibest.measure.SpeedProgress? = null,
    val measureWave: List<Float> = emptyList(),
    /** elapsedRealtime when the running test started, for "about 9 s left". */
    val measureStartedAt: Long? = null,
    /** When the stored speed in [previousMbps] was measured. */
    val previousAtMs: Long? = null,
    /** Seat finder "test here" results of this visit, newest last. */
    val spotChecks: List<SpotCheck> = emptyList(),
    val spotChecking: Boolean = false,
    /** Live record of the connected Wi-Fi. */
    val monitor: MonitorState = MonitorState(),
    /** Stability of the connected Wi-Fi so far; [StabilityStats.isReliable] is false for the first 30 s. */
    val stability: StabilityStats? = null,
    val comparingWithData: Boolean = false,
    /** Where the running comparison is (network, Wi-Fi result so far, live speed), while [comparingWithData]. */
    val compareProgress: io.github.farerworks.wifibest.measure.CompareProgress? = null,
    /** When the running comparison started (elapsed realtime), for the time left. */
    val compareStartedAt: Long? = null,
    /** Wi-Fi vs mobile data result for the network with this key. */
    val dataComparison: Pair<String, DataComparison>? = null,
    /** When [dataComparison] was measured (wall clock). */
    val dataComparedAt: Long? = null,
    /** Whether mobile data can be compared right now; null while checking. */
    val dataAvailability: io.github.farerworks.wifibest.measure.DataAvailability? = null,
    /** Background alerts are on and have every permission they need. */
    val notifyEnabled: Boolean = false,
    /** The user tried to turn alerts on but a permission was refused. */
    val notifyDenied: Boolean = false,
    /** What was recorded before at this place, per network key. */
    val seatRecall: Map<String, SeatRecall> = emptyMap(),
    /** All records at this place (any network), newest first, for the detail sheet. */
    val placeHistory: List<SeatRecall> = emptyList(),
    /** The named seat the phone is at now, if any. */
    val currentSeat: io.github.farerworks.wifibest.history.SeatLabel? = null,
    /** A scan exists, so the current seat can be named. */
    val canNameSeat: Boolean = false,
    /** The seat name the user confirmed (or just gave) this session; no need to ask again. */
    val confirmedSeatName: String? = null,
    /** Every stored record, newest first, for the history tab. */
    val records: List<io.github.farerworks.wifibest.history.Measurement> = emptyList(),
    /** Every saved seat name with its fingerprints (one row per saved reading). */
    val seatLabels: List<io.github.farerworks.wifibest.history.SeatLabel> = emptyList(),
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val scanner = WifiScanner(app)
    private val scorer = NetworkScorer()
    private val throttle = ScanThrottleTracker(clock = SystemClock::elapsedRealtime)
    private val history = HistoryRepository(app)
    private val speedTester = SpeedTester(app)
    private val monitor = ConnectionMonitor(app)
    private val dataComparer = DataComparer(app, speedTester)
    private var compareJob: kotlinx.coroutines.Job? = null

    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private var newestSeenElapsedMs: Long? = null
    private var listenJob: Job? = null
    private var lastAccessPoints: List<AccessPoint> = emptyList()
    private var currentFingerprint: Fingerprint? = null
    private var pastRecords: List<Measurement> = emptyList()
    private var seatLabels: List<io.github.farerworks.wifibest.history.SeatLabel> = emptyList()
    private val lastVisitRecordedAt = mutableMapOf<String, Long>()

    init {
        viewModelScope.launch {
            history.latestBySsid().collect { latest -> _state.update { it.copy(lastMeasurements = latest) } }
        }
        viewModelScope.launch {
            history.all().collect { all -> _state.update { it.copy(records = all) } }
        }
        viewModelScope.launch {
            history.seatLabels().collect { labels ->
                seatLabels = labels
                _state.update { it.copy(seatLabels = labels) }
                recallSeat()
            }
        }
        viewModelScope.launch {
            history.withFingerprintSince(System.currentTimeMillis() - SeatMemory.MAX_AGE_MS).collect { records ->
                pastRecords = records
                recallSeat()
                rescore()
            }
        }
        viewModelScope.launch {
            monitor.state.collect { m ->
                val previous = _state.value
                // Leaving a network: keep what was learned about it at this seat.
                if (previous.monitor.key != null && previous.monitor.key != m.key) recordVisit(previous)
                val stats = m.key?.let {
                    StabilityCalculator.calculate(m.samples, m.dropTimesMs.size, SystemClock.elapsedRealtime())
                }
                _state.update { it.copy(monitor = m, stability = stats) }
                rescore()
            }
        }
        viewModelScope.launch {
            while (isActive) {
                tick()
                delay(1_000)
            }
        }
    }

    /** The connection monitor runs only while the app is on screen, to save battery. */
    fun setForeground(foreground: Boolean) {
        if (foreground && _state.value.permissionsGranted) {
            monitor.start(viewModelScope)
        } else {
            recordVisit(_state.value)
            monitor.stop()
        }
    }

    /**
     * Saves the stability of the connected network at this seat, so a later visit can use it.
     * Only once there is enough data, and at most every 10 minutes per network.
     */
    private fun recordVisit(s: MainUiState) {
        val key = s.monitor.key ?: return
        val stats = s.stability?.takeIf { it.isReliable && !it.fromHistory } ?: return
        val fingerprint = currentFingerprint ?: return
        val now = System.currentTimeMillis()
        if (now - (lastVisitRecordedAt[key] ?: 0) < VISIT_RECORD_GAP_MS) return
        lastVisitRecordedAt[key] = now
        val bssid = lastAccessPoints.firstOrNull { it.isConnected }?.bssid ?: ""
        viewModelScope.launch {
            history.record(
                Measurement(
                    ssid = key,
                    bssid = bssid,
                    measuredAtEpochMs = now,
                    downloadMbps = null,
                    pingMs = null,
                    fingerprint = fingerprint.encode(),
                    stability = stats.toSummary(),
                ),
            )
        }
    }

    private fun io.github.farerworks.wifibest.scoring.StabilityStats.toSummary() =
        StabilitySummary(sampleCount, windowMs, lossRate, jitterMs, rssiStdDb, drops)

    /** Matches the current scan against earlier records at this place. */
    private fun recallSeat() {
        val fp = currentFingerprint ?: return
        val now = System.currentTimeMillis()
        val recall = SeatMemory.recall(fp, pastRecords, now)
            .mapValues { (_, r) -> SeatMemory.withNames(listOf(r), seatLabels).single() }
        val placeHistory = SeatMemory.withNames(SeatMemory.placeHistory(fp, pastRecords, now), seatLabels)
        val seat = SeatMemory.labelFor(fp, seatLabels)
        _state.update {
            it.copy(
                seatRecall = recall,
                placeHistory = placeHistory,
                currentSeat = seat,
                canNameSeat = true,
            )
        }
    }

    override fun onCleared() {
        monitor.stop()
    }

    /** Call from onResume: permissions or location may have changed in Settings. */
    fun refreshEnvironment() {
        val app = getApplication<Application>()
        val granted = Permissions.allGranted(app)
        _state.update {
            it.copy(
                permissionsGranted = granted,
                locationEnabled = WifiScanner.isLocationEnabled(app),
                wifiEnabled = scanner.isWifiEnabled,
                systemThrottleEnabled = scanner.isSystemThrottleEnabled,
            )
        }
        throttle.enabled = scanner.isSystemThrottleEnabled != false
        refreshNotify()
        if (granted) {
            monitor.start(viewModelScope)
            startListening()
            loadSnapshot()
            if (_state.value.result.isNullOrEmpty() && throttle.canScanNow()) requestScan()
        }
    }

    fun requestScan() {
        if (!_state.value.permissionsGranted || !throttle.canScanNow()) return
        val accepted = scanner.startScan()
        if (accepted) throttle.recordScan() else throttle.recordRejected()
        _state.update { it.copy(scanning = accepted, lastScanRefused = !accepted) }
        tick()
    }

    /**
     * Runs a speed test on [network], which must be the connected one, and stores the result.
     * Runs only when the user asks, because it uses mobile-plan-sized amounts of data.
     */
    fun measure(network: ScoredNetwork) {
        val connectedAp = network.group.accessPoints.firstOrNull { it.isConnected } ?: return
        if (_state.value.measuring) return
        val last = _state.value.lastMeasurements[network.group.key]
        _state.update {
            it.copy(
                measuring = true, sessionResult = null, previousMbps = last?.downloadMbps, previousAtMs = last?.measuredAtEpochMs,
                measureProgress = null, measureWave = emptyList(), measureStartedAt = android.os.SystemClock.elapsedRealtime(),
            )
        }
        measureJob = viewModelScope.launch {
            val result = speedTester.run { p ->
                _state.update {
                    val samePart = it.measureProgress?.phase == p.phase
                    val wave = if (samePart) it.measureWave else emptyList()
                    it.copy(
                        measurePhase = p.phase,
                        measureProgress = p,
                        measureWave = if (p.liveMbps != null) (wave + p.liveMbps.toFloat()).takeLast(60) else wave,
                    )
                }
            }
            if (result.downloadMbps != null || result.pingMs != null) {
                history.record(
                    Measurement(
                        ssid = network.group.key,
                        bssid = connectedAp.bssid,
                        measuredAtEpochMs = System.currentTimeMillis(),
                        downloadMbps = result.downloadMbps,
                        pingMs = result.pingMs,
                        fingerprint = currentFingerprint?.encode(),
                        stability = _state.value.stability?.takeIf { it.isReliable && !it.fromHistory }?.toSummary(),
                        uploadMbps = result.uploadMbps,
                        loadedPingMs = result.loadedPingMs,
                    ),
                )
            }
            _state.update { it.copy(measuring = false, measurePhase = null, measureProgress = null, sessionResult = network.group.key to result) }
        }
    }

    private var measureJob: kotlinx.coroutines.Job? = null

    /** "그만두기": stops the running speed test; nothing is stored. */
    fun stopMeasure() {
        measureJob?.cancel()
        measureJob = null
        _state.update { it.copy(measuring = false, measurePhase = null, measureProgress = null, measureWave = emptyList()) }
    }

    /**
     * Seat finder "test here": a short test (response time, then at most 3 s or 5 MB of download)
     * at the spot the user is standing on, kept in a list for this visit and stored like any test.
     */
    fun spotCheck() {
        val st = _state.value
        if (st.spotChecking || st.measuring) return
        val key = st.monitor.key ?: return
        val rssi = io.github.farerworks.wifibest.measure.SeatSignal.smoothed(st.monitor.samples.mapNotNull { it.rssiDbm })
        val fp = currentFingerprint
        val seatName = st.currentSeat?.name
        _state.update { it.copy(spotChecking = true) }
        viewModelScope.launch {
            val network = speedTester.wifiNetwork()
            val result = if (network == null) null else speedTester.measure(network, io.github.farerworks.wifibest.measure.SpeedTestConfig.COMPARE_DOWNLOAD_URL, 3_000L)
            if (result?.downloadMbps != null) {
                val bssid = _state.value.result?.connected?.group?.accessPoints?.firstOrNull { it.isConnected }?.bssid
                if (bssid != null) {
                    history.record(
                        Measurement(
                            ssid = key, bssid = bssid, measuredAtEpochMs = System.currentTimeMillis(),
                            downloadMbps = result.downloadMbps, pingMs = result.pingMs, fingerprint = fp?.encode(),
                        ),
                    )
                }
            }
            _state.update {
                val n = (it.spotChecks.maxOfOrNull { s -> s.number } ?: 0) + 1
                it.copy(
                    spotChecking = false,
                    spotChecks = it.spotChecks + SpotCheck(n, seatName, rssi, result?.downloadMbps, result?.pingMs, fp?.encode()),
                )
            }
        }
    }

    /** Names a "test here" spot; the name is also saved as a seat, so the app knows the spot next time. */
    fun nameSpot(number: Int, name: String) {
        val trimmed = name.trim().take(30)
        if (trimmed.isEmpty()) return
        val spot = _state.value.spotChecks.firstOrNull { it.number == number } ?: return
        _state.update { st -> st.copy(spotChecks = st.spotChecks.map { if (it.number == number) it.copy(name = trimmed) else it }) }
        spot.fingerprint?.let { fp -> viewModelScope.launch { history.addSeatLabel(trimmed, fp) } }
    }

    /** Re-reads whether background alerts are on; re-arms the Wi-Fi trigger if they are. */
    fun refreshNotify() {
        val app = getApplication<Application>()
        val on = NotifySettings(app).enabled && BackgroundPermissions.allGranted(app)
        if (on) NotifyScheduler.registerConnectTrigger(app)
        _state.update { it.copy(notifyEnabled = on, notifyDenied = if (on) false else it.notifyDenied) }
    }

    fun setNotifyDenied(denied: Boolean) = _state.update { it.copy(notifyDenied = denied) }

    /** Names the seat the phone is at now, or renames it if it already has a name. Blank removes it. */
    fun nameCurrentSeat(name: String) {
        val fp = currentFingerprint ?: return
        val trimmed = name.trim().take(30)
        val existing = _state.value.currentSeat
        _state.update { it.copy(confirmedSeatName = trimmed.ifEmpty { null }) }
        viewModelScope.launch {
            when {
                existing != null && trimmed.isEmpty() -> history.deleteSeat(existing.name)
                existing != null -> history.renameSeat(existing.name, trimmed)
                trimmed.isNotEmpty() -> history.addSeatLabel(trimmed, fp.encode())
            }
        }
    }

    /**
     * "맞아요": the matched seat is right. Saves this spot's signals under the same name too, so
     * the seat is recognised from more readings next time.
     */
    fun confirmSeat() {
        val fp = currentFingerprint ?: return
        val seat = _state.value.currentSeat ?: return
        _state.update { it.copy(confirmedSeatName = seat.name) }
        viewModelScope.launch { history.addSeatLabel(seat.name, fp.encode()) }
    }

    /**
     * Saves a new seat here even though the phone matched a named one: the user says this is
     * somewhere else. The named seat stays; from now on the closer of the two wins.
     */
    fun nameNewSeat(name: String) {
        val fp = currentFingerprint ?: return
        val trimmed = name.trim().take(30)
        if (trimmed.isEmpty()) return
        _state.update { it.copy(confirmedSeatName = trimmed) }
        viewModelScope.launch { history.addSeatLabel(trimmed, fp.encode()) }
    }

    /** Writes every record to [uri] (picked by the user in Android's save screen) as a CSV file. */
    fun exportCsv(resolver: android.content.ContentResolver, uri: android.net.Uri) {
        val st = _state.value
        val text = io.github.farerworks.wifibest.measure.HistoryGroups.csv(
            io.github.farerworks.wifibest.measure.HistoryGroups.seated(st.records, st.seatLabels),
            { io.github.farerworks.wifibest.ui.csvTime(it) },
        )
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { resolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) } }
        }
    }

    /** Deletes every stored record (speed tests, seats, stability). */
    fun clearHistory() {
        lastVisitRecordedAt.clear()
        NotifySettings(getApplication()).remember("", 0)
        viewModelScope.launch { history.clear() }
        _state.update { it.copy(seatRecall = emptyMap(), placeHistory = emptyList(), currentSeat = null) }
    }

    /** Tests the connected Wi-Fi against mobile data. Only on the user's request: it uses mobile data. */
    fun compareWithData(network: ScoredNetwork) {
        if (!network.group.isConnected || _state.value.comparingWithData) return
        _state.update {
            it.copy(
                comparingWithData = true,
                dataComparison = null,
                compareProgress = null,
                compareStartedAt = android.os.SystemClock.elapsedRealtime(),
            )
        }
        compareJob = viewModelScope.launch {
            try {
                val result = dataComparer.run { p -> _state.update { it.copy(compareProgress = p) } }
                _state.update {
                    it.copy(dataComparison = network.group.key to result, dataComparedAt = System.currentTimeMillis())
                }
            } finally {
                _state.update { it.copy(comparingWithData = false, compareProgress = null, compareStartedAt = null) }
            }
        }
    }

    /** Stops a running comparison; nothing is kept. */
    fun stopCompare() {
        compareJob?.cancel()
        compareJob = null
    }

    /** Checks, without downloading anything, whether mobile data can be compared right now. */
    fun checkDataAvailability() {
        if (_state.value.comparingWithData) return
        viewModelScope.launch {
            val a = dataComparer.availability()
            _state.update { it.copy(dataAvailability = a) }
        }
    }

    private fun startListening() {
        if (listenJob != null) return
        listenJob = viewModelScope.launch {
            scanner.scanCompletions().collect {
                _state.update { s -> s.copy(scanning = false) }
                loadSnapshot()
            }
        }
    }

    private fun loadSnapshot() {
        val snapshot = scanner.snapshot()
        newestSeenElapsedMs = snapshot.newestSeenElapsedMs
        lastAccessPoints = snapshot.accessPoints
        if (snapshot.accessPoints.isNotEmpty()) currentFingerprint = Fingerprint.of(snapshot.accessPoints)
        recallSeat()
        rescore()
        tick()
    }

    /** Scores the last scan again, with the connected network's stability as it stands now. */
    private fun rescore() {
        if (lastAccessPoints.isEmpty() && _state.value.result == null) return
        val s = _state.value
        val key = s.monitor.key
        // Past visits at a similar seat first; live data for the connected network wins once reliable.
        val stability = SeatMemory.stability(s.seatRecall).toMutableMap()
        val live = s.stability?.takeIf { it.isReliable }
        if (key != null && live != null) stability[key] = live
        val internet = s.monitor.internet?.let { status -> key?.let { mapOf(it to status) } }.orEmpty()
        val result = scorer.score(lastAccessPoints, stability, internet)
        _state.update { it.copy(result = result) }
        if (result.networks.isNotEmpty()) io.github.farerworks.wifibest.tile.TileSummary.save(getApplication(), result)
    }

    private fun tick() {
        val now = SystemClock.elapsedRealtime()
        _state.update {
            it.copy(
                resultsAgeMs = newestSeenElapsedMs?.let { seen -> (now - seen).coerceAtLeast(0) },
                scansLeft = throttle.scansLeft(),
                cooldownMs = throttle.cooldownRemainingMs(),
            )
        }
    }

    companion object {
        private const val VISIT_RECORD_GAP_MS = 10 * 60_000L
    }

    private fun ScoringResult?.isNullOrEmpty() = this == null || networks.isEmpty()
}

/** One "test here" result in the seat finder: the spot's number, name, signal and speed. */
data class SpotCheck(
    val number: Int,
    val name: String?,
    val rssiDbm: Int?,
    val downloadMbps: Double?,
    val pingMs: Int?,
    /** The spot's nearby signals, so naming it can save it as a seat. */
    val fingerprint: String?,
)
