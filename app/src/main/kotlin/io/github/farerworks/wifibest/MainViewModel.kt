package io.github.farerworks.wifibest

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.farerworks.wifibest.history.HistoryRepository
import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.measure.SpeedResult
import io.github.farerworks.wifibest.measure.SpeedTester
import io.github.farerworks.wifibest.scan.Permissions
import io.github.farerworks.wifibest.scoring.ScoredNetwork
import io.github.farerworks.wifibest.scan.ScanThrottleTracker
import io.github.farerworks.wifibest.scan.WifiScanner
import io.github.farerworks.wifibest.scoring.NetworkScorer
import io.github.farerworks.wifibest.scoring.ScoringResult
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
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val scanner = WifiScanner(app)
    private val scorer = NetworkScorer()
    private val throttle = ScanThrottleTracker(clock = SystemClock::elapsedRealtime)
    private val history = HistoryRepository(app)
    private val speedTester = SpeedTester(app)

    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private var newestSeenElapsedMs: Long? = null
    private var listenJob: Job? = null

    init {
        viewModelScope.launch {
            history.latestBySsid().collect { latest -> _state.update { it.copy(lastMeasurements = latest) } }
        }
        viewModelScope.launch {
            while (isActive) {
                tick()
                delay(1_000)
            }
        }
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
        if (granted) {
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
        _state.update { it.copy(measuring = true, sessionResult = null) }
        viewModelScope.launch {
            val result = speedTester.run()
            if (result.downloadMbps != null || result.pingMs != null) {
                history.record(
                    Measurement(
                        ssid = network.group.key,
                        bssid = connectedAp.bssid,
                        measuredAtEpochMs = System.currentTimeMillis(),
                        downloadMbps = result.downloadMbps,
                        pingMs = result.pingMs,
                    ),
                )
            }
            _state.update { it.copy(measuring = false, sessionResult = network.group.key to result) }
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
        _state.update { it.copy(result = scorer.score(snapshot.accessPoints)) }
        tick()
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

    private fun ScoringResult?.isNullOrEmpty() = this == null || networks.isEmpty()
}
