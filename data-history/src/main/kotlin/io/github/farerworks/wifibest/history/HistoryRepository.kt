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
    val uploadMbps: Double? = null,
    val loadedPingMs: Int? = null,
)

/** A seat the user named. */
data class SeatLabel(val id: Long, val name: String, val fingerprint: String)

/** Local measurement history and seat names. Everything stays on the device. */
class HistoryRepository(private val dao: MeasurementDao, private val labels: SeatLabelDao) {

    constructor(context: Context) : this(
        HistoryDatabase.get(context).measurements(),
        HistoryDatabase.get(context).seatLabels(),
    )

    fun seatLabels(): Flow<List<SeatLabel>> =
        labels.all().map { rows -> rows.map { SeatLabel(it.id, it.name, it.fingerprint) } }

    suspend fun addSeatLabel(name: String, fingerprint: String) {
        labels.insert(SeatLabelEntity(name = name, fingerprint = fingerprint, createdAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun renameSeatLabel(id: Long, name: String) = labels.rename(id, name)

    suspend fun deleteSeatLabel(id: Long) = labels.delete(id)

    /** Renames a seat everywhere it was saved. */
    suspend fun renameSeat(oldName: String, newName: String) = labels.renameAll(oldName, newName)

    /** Forgets a seat and all its saved fingerprints. */
    suspend fun deleteSeat(name: String) = labels.deleteAll(name)

    /** Newest speed test per SSID, keyed by SSID. */
    fun latestBySsid(): Flow<Map<String, Measurement>> =
        dao.latestSpeedPerSsid().map { rows -> rows.associate { it.ssid to it.toModel() } }

    /** Every record, newest first. */
    fun all(): Flow<List<Measurement>> = dao.all().map { rows -> rows.map { it.toModel() } }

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
                uploadMbps = measurement.uploadMbps,
                loadedPingMs = measurement.loadedPingMs,
            ),
        )
    }

    /** Deletes every record and every seat name. */
    suspend fun clear() {
        dao.clear()
        labels.clear()
    }

    private fun MeasurementEntity.toModel(): Measurement {
        val stability = if (stabilitySamples != null && stabilityWindowMs != null && lossRate != null &&
            jitterMs != null && rssiStdDb != null && drops != null
        ) {
            StabilitySummary(stabilitySamples, stabilityWindowMs, lossRate, jitterMs, rssiStdDb, drops)
        } else {
            null
        }
        return Measurement(ssid, bssid, measuredAtEpochMs, downloadMbps, pingMs, fingerprint, stability, uploadMbps, loadedPingMs)
    }
}
