package io.github.farerworks.wifibest.ui

import io.github.farerworks.wifibest.measure.DataComparison
import io.github.farerworks.wifibest.measure.DataVerdictRule
import io.github.farerworks.wifibest.measure.SpeedResult
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class CompareOutcomeTest {
    private fun r(mbps: Double?) = SpeedResult(mbps, 30)
    private fun outcome(w: Double?, d: Double?, noData: Boolean = false): CompareOutcome {
        val data = if (noData) null else r(d)
        return DataComparison(r(w), data, DataVerdictRule.decide(r(w), data)).outcome()
    }

    @Test fun `data wins`() = assertEquals(CompareOutcome.DATA_WINS, outcome(5.0, 40.0))

    @Test fun `wifi without internet is its own case`() = assertEquals(CompareOutcome.WIFI_NO_INTERNET, outcome(null, 3.0))

    @Test fun `failed wifi test is not called no internet when android says it works`() {
        val w = SpeedResult(null, null, failure = io.github.farerworks.wifibest.measure.MeasureFailure.TIMEOUT)
        val d = r(40.0)
        assertEquals(CompareOutcome.WIFI_NOT_MEASURED, DataComparison(w, d, DataVerdictRule.decide(w, d), wifiValidated = true).outcome())
    }

    @Test fun `wifi wins`() = assertEquals(CompareOutcome.WIFI_WINS, outcome(80.0, 20.0))

    @Test fun `data failed is its own case`() = assertEquals(CompareOutcome.DATA_FAILED, outcome(3.0, null))

    @Test fun similar() = assertEquals(CompareOutcome.SIMILAR, outcome(30.0, 40.0))

    @Test fun `no data`() = assertEquals(CompareOutcome.NO_DATA, outcome(30.0, null, noData = true))

    @Test fun `both failed`() = assertEquals(CompareOutcome.BOTH_FAILED, outcome(null, null))

    @Test fun `times keep one decimal below ten`() = assertEquals("2.3", formatTimes(2.34, Locale.US))

    @Test fun `times are whole from ten up`() = assertEquals("12", formatTimes(12.4, Locale.US))

    @Test fun `times use the local decimal mark`() = assertEquals("2,3", formatTimes(2.34, Locale.GERMANY))
}
