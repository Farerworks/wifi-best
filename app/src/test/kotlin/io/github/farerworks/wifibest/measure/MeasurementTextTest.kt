package io.github.farerworks.wifibest.measure

import io.github.farerworks.wifibest.measure.MeasurementText.AgeUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class MeasurementTextTest {
    private val min = 60_000L
    private val now = 1_000_000_000_000L

    @Test fun `under a minute is just now`() = assertEquals(AgeUnit.JUST_NOW, MeasurementText.age(now, now - 30_000).unit)

    @Test fun minutes() = assertEquals(MeasurementText.Age(AgeUnit.MINUTES, 45), MeasurementText.age(now, now - 45 * min))

    @Test fun hours() = assertEquals(MeasurementText.Age(AgeUnit.HOURS, 5), MeasurementText.age(now, now - 5 * 60 * min - 10 * min))

    @Test fun `three days`() = assertEquals(MeasurementText.Age(AgeUnit.DAYS, 3), MeasurementText.age(now, now - 3 * 24 * 60 * min))

    @Test fun `future timestamp counts as just now`() = assertEquals(AgeUnit.JUST_NOW, MeasurementText.age(now, now + min).unit)

    @Test fun `mbps formatting`() {
        assertEquals("85", MeasurementText.mbps(85.4))
        assertEquals("4.2", MeasurementText.mbps(4.23))
        assertEquals("10", MeasurementText.mbps(9.97))
    }
}
