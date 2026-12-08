package io.github.farerworks.wifibest.measure

import org.junit.Assert.assertEquals
import org.junit.Test

class DataVerdictRuleTest {
    private fun r(mbps: Double?) = SpeedResult(mbps, 30)
    private fun decide(w: Double?, d: Double?) = DataVerdictRule.decide(r(w), r(d))

    @Test fun `data much faster`() = assertEquals(DataVerdict.DATA_BETTER, decide(5.0, 40.0))

    @Test fun `wifi much faster`() = assertEquals(DataVerdict.WIFI_BETTER, decide(80.0, 20.0))

    @Test fun `within 1_5x is similar`() = assertEquals(DataVerdict.SIMILAR, decide(30.0, 40.0))

    @Test fun `exactly 1_5x counts as better`() = assertEquals(DataVerdict.DATA_BETTER, decide(20.0, 30.0))

    @Test fun `wifi failed, data worked`() = assertEquals(DataVerdict.DATA_BETTER, decide(null, 3.0))

    @Test fun `data failed, wifi worked`() = assertEquals(DataVerdict.WIFI_BETTER, decide(3.0, null))

    @Test fun `both failed`() = assertEquals(DataVerdict.BOTH_FAILED, decide(null, null))

    @Test fun `no mobile data`() = assertEquals(DataVerdict.NO_DATA, DataVerdictRule.decide(r(10.0), null))

    private fun cmp(w: Double?, d: Double?) = DataComparison(r(w), r(d), DataVerdictRule.decide(r(w), r(d)))

    @Test fun `times faster when data wins`() = assertEquals(8.0, cmp(5.0, 40.0).timesFaster!!, 0.001)

    @Test fun `times faster when wifi wins`() = assertEquals(4.0, cmp(80.0, 20.0).timesFaster!!, 0.001)

    @Test fun `no times when similar or one failed`() {
        assertEquals(null, cmp(30.0, 40.0).timesFaster)
        assertEquals(null, cmp(null, 3.0).timesFaster)
    }
}
