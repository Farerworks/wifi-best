package io.github.farerworks.wifibest.measure

import io.github.farerworks.wifibest.history.Measurement
import io.github.farerworks.wifibest.history.SeatLabel
import io.github.farerworks.wifibest.scoring.Fingerprint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryGroupsTest {
    private val bed = Fingerprint(mapOf("own" to -40, "n1" to -80))
    private val labels = listOf(SeatLabel(1, "안방", bed.encode()))
    private val elsewhere = Fingerprint(mapOf("x" to -50, "y" to -60))

    private fun rec(ssid: String, at: Long, mbps: Double?, fp: Fingerprint?) =
        Measurement(ssid, "bb", at, mbps, null, fp?.encode())

    @Test fun `groups named seats first and keeps the rest as unnamed`() {
        val seated = HistoryGroups.seated(
            listOf(rec("Home", 3, 200.0, bed), rec("Home", 2, 180.0, bed), rec("Cafe", 1, 50.0, elsewhere), rec("Old", 0, 10.0, null)),
            labels,
        )
        val seats = HistoryGroups.bySeat(seated)
        assertEquals(listOf("안방", null), seats.map { it.name })
        assertEquals("Home", seats[0].bestSsid)
        assertEquals(190.0, seats[0].bestMbps!!, 1e-9)
        assertEquals(2, seats[1].records.size)
    }

    @Test fun `csv quotes commas and starts with a BOM`() {
        val seated = listOf(SeatedRecord(rec("Cafe, 2F", 0, 12.34, null), "창가"))
        val csv = HistoryGroups.csv(seated) { "t$it" }
        assertTrue(csv.startsWith("﻿time,seat,wifi"))
        assertTrue(csv.contains("t0,창가,\"Cafe, 2F\",12.3,"))
        assertNull(seated[0].record.uploadMbps)
    }
}
