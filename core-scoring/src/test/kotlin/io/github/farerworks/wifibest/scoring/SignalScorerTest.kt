package io.github.farerworks.wifibest.scoring

import org.junit.Assert.assertEquals
import org.junit.Test

class SignalScorerTest {

    @Test fun `-40 dBm scores 100`() = assertEquals(100.0, SignalScorer.score(-40), 1e-9)

    @Test fun `-85 dBm scores 0`() = assertEquals(0.0, SignalScorer.score(-85), 1e-9)

    @Test fun `stronger than -40 is clamped to 100`() = assertEquals(100.0, SignalScorer.score(-20), 1e-9)

    @Test fun `weaker than -85 is clamped to 0`() = assertEquals(0.0, SignalScorer.score(-95), 1e-9)

    @Test fun `midpoint is linear`() {
        // -62.5 dBm is halfway; -62 is 22.5/45 = 50% plus one step of 100/45.
        assertEquals(51.111, SignalScorer.score(-62), 1e-3)
        assertEquals(50.0, SignalScorer.score(-85 + 45 / 2) + 100.0 / 45 * 0.5, 1e-9)
    }

    @Test fun `one dBm below best is just under 100`() =
        assertEquals(100.0 - 100.0 / 45, SignalScorer.score(-41), 1e-9)
}
