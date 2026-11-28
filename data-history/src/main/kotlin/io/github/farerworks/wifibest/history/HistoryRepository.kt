package io.github.farerworks.wifibest.history

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Stability numbers of one visit, as stored. */
data class StabilitySummary(
    val samples: Int,
    val windowMs: Long,
    val lossRate: Double,
    val jitterMs: Double,
    val rssiStdDb: Double,
    val drops: Int,
)

/** A past record of a network, as the rest of the app sees it. */
data class Measurement(
    val ssid: String,
    val bssid: String,
    val measuredAtEpochMs: Long,
    val downloadMbps: Double?,
    val pingMs: Int?,
    /** Encoded nearby access points (see Fingerprint in core-scoring), or null for old records. */
    val fingerprint: String? = null,
    val stability: StabilitySummary? = null,
)

/** Local measurement history. Everything stays on the device. */
class HistoryRepository(private val dao: MeasurementDao) {

    constructor(context: Context) : this(HistoryDatabase.get(context).measurements())

    /** Newest speed test per SSID, keyed by SSID. */
    fun latestBySsid(): Flow<Map<String, Measurement>> =
        dao.latestSpeedPerSsid().map { rows -> rows.associate { it.ssid to it.toModel() } }

    /** Every record with a fingerprint since [sinceEpochMs], newest first. */
    fun withFingerprintSince(sinceEpochMs: Long): Flow<List<Measurement>> =
        dao.withFingerprintSince(sinceEpochMs).map { rows -> rows.map { it.toModel() } }

    suspend fun record(measurement: Measurement) {
        val s = measurement.stability
        dao.insert(
            MeasurementEntity(
                ssid = measurement.ssid,
                bssid = measurement.bssid,
                measuredAtEpochMs = measurement.measuredAtEpochMs,
                downloadMbps = measurement.downloadMbps,
                pingMs = measurement.pingMs,
                fingerprint = measurement.fingerprint,
                stabilitySamples = s?.samples,
                stabilityWindowMs = s?.windowMs,
                lossRate = s?.lossRate,
                jitterMs = s?.jitterMs,
                rssiStdDb = s?.rssiStdDb,
                drops = s?.drops,
            ),
        )
    }

    suspend fun clear() = dao.clear()

    private fun MeasurementEntity.toModel(): Measurement {
        val stability = if (stabilitySamples != null && stabilityWindowMs != null && lossRate != null &&
            jitterMs != null && rssiStdDb != null && drops != null
        ) {
            StabilitySummary(stabilitySamples, stabilityWindowMs, lossRate, jitterMs, rssiStdDb, drops)
        } else {
            null
        }
        return Measurement(ssid, bssid, measuredAtEpochMs, downloadMbps, pingMs, fingerprint, stability)
    }
}
