package io.github.farerworks.wifibest.measure

import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.history.SeatLabel
import io.github.farerworks.wifibest.scoring.Fingerprint

/** A record with the seat it was made at, if that seat has a name. */
data class SeatedRecord(val record: Measurement, val seatName: String?)

/** One named seat on the history tab. */
data class SeatSummary(
    /** Null for the bucket of records made at seats without a name. */
    val name: String?,
    val records: List<SeatedRecord>,
    /** The network with the best average download here, with that average. */
    val bestSsid: String?,
    val bestMbps: Double?,
    val drops: Int,
) {
    val lastAtMs: Long get() = records.maxOf { it.record.measuredAtEpochMs }
}

/**
 * Groups the history for the history tab and the CSV export. Plain Kotlin, so it is tested
 * without a device.
 */
object HistoryGroups {

    fun seated(records: List<Measurement>, labels: List<SeatLabel>): List<SeatedRecord> = records.map { r ->
        val fp = Fingerprint.decode(r.fingerprint)
        SeatedRecord(r, fp?.let { SeatMemory.labelFor(it, labels)?.name })
    }

    /** Named seats, most recently used first, then one bucket for everything unnamed. */
    fun bySeat(seated: List<SeatedRecord>): List<SeatSummary> {
        val groups = seated.groupBy { it.seatName }
        val named = groups.filterKeys { it != null }.map { (name, list) -> summary(name, list) }.sortedByDescending { it.lastAtMs }
        val unnamed = groups[null]?.let { summary(null, it) }
        return named + listOfNotNull(unnamed)
    }

    private fun summary(name: String?, list: List<SeatedRecord>): SeatSummary {
        val best = list.filter { it.record.downloadMbps != null }
            .groupBy { it.record.ssid }
            .mapValues { (_, rs) -> rs.mapNotNull { it.record.downloadMbps }.average() }
            .maxByOrNull { it.value }
        return SeatSummary(
            name = name,
            records = list.sortedByDescending { it.record.measuredAtEpochMs },
            bestSsid = best?.key,
            bestMbps = best?.value,
            drops = list.sumOf { it.record.stability?.drops ?: 0 },
        )
    }

    /** Spreadsheet text, one row per record. Starts with a BOM so Excel reads Korean correctly. */
    fun csv(seated: List<SeatedRecord>, formatTime: (Long) -> String): String {
        val header = listOf("time", "seat", "wifi", "download_mbps", "upload_mbps", "ping_ms", "busy_ping_ms", "drops", "no_answer_percent")
        val rows = seated.sortedBy { it.record.measuredAtEpochMs }.map { s ->
            val r = s.record
            listOf(
                formatTime(r.measuredAtEpochMs),
                s.seatName ?: "",
                r.ssid,
                r.downloadMbps?.let { "%.1f".format(java.util.Locale.ROOT, it) } ?: "",
                r.uploadMbps?.let { "%.1f".format(java.util.Locale.ROOT, it) } ?: "",
                r.pingMs?.toString() ?: "",
                r.loadedPingMs?.toString() ?: "",
                r.stability?.drops?.toString() ?: "",
                r.stability?.lossRate?.let { "%.0f".format(java.util.Locale.ROOT, it * 100) } ?: "",
            )
        }
        return "﻿" + (listOf(header) + rows).joinToString("\r\n") { row -> row.joinToString(",") { cell(it) } } + "\r\n"
    }

    private fun cell(v: String) = if (v.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + v.replace("\"", "\"\"") + "\"" else v
}
