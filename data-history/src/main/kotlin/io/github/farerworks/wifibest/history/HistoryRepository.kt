package io.github.farerworks.wifibest.history

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** A past speed test, as the rest of the app sees it. */
data class Measurement(
    val ssid: String,
    val bssid: String,
    val measuredAtEpochMs: Long,
    val downloadMbps: Double?,
    val pingMs: Int?,
)

/** Local measurement history. Everything stays on the device. */
class HistoryRepository(private val dao: MeasurementDao) {

    constructor(context: Context) : this(HistoryDatabase.get(context).measurements())

    /** Newest measurement per SSID, keyed by SSID. */
    fun latestBySsid(): Flow<Map<String, Measurement>> =
        dao.latestPerSsid().map { rows -> rows.associate { it.ssid to it.toModel() } }

    suspend fun record(measurement: Measurement) {
        dao.insert(
            MeasurementEntity(
                ssid = measurement.ssid,
                bssid = measurement.bssid,
                measuredAtEpochMs = measurement.measuredAtEpochMs,
                downloadMbps = measurement.downloadMbps,
                pingMs = measurement.pingMs,
            ),
        )
    }

    suspend fun clear() = dao.clear()

    private fun MeasurementEntity.toModel() = Measurement(ssid, bssid, measuredAtEpochMs, downloadMbps, pingMs)
}
