package com.osintgram.chronos.wellness

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the phone can work out from its own step count. Both numbers are
 * estimates, so the tests pin the method, not a promise of accuracy.
 */
class DerivedMetricsTest {

    @Test
    fun `no steps means no distance and no energy`() {
        assertEquals(0.0, DerivedMetrics.distanceMetres(0), 0.0001)
        assertEquals(0.0, DerivedMetrics.activeKcal(0), 0.0001)
        assertEquals("—", DerivedMetrics.formatDistance(0.0))
        assertEquals("—", DerivedMetrics.formatKcal(0.0))
    }

    @Test
    fun `distance uses a stride from height when a height is known`() {
        // 170 cm × 0.415 = 0.7055 m per step; 10,000 steps ≈ 7,055 m.
        assertEquals(7055.0, DerivedMetrics.distanceMetres(10_000, 170.0), 1.0)
        // Without a height the default stride is used.
        assertEquals(7620.0, DerivedMetrics.distanceMetres(10_000), 1.0)
    }

    @Test
    fun `energy scales with weight and counts walking only`() {
        // 0.04 kcal per step at 70 kg, scaled by weight.
        assertEquals(400.0, DerivedMetrics.activeKcal(10_000), 0.5)
        assertEquals(500.0, DerivedMetrics.activeKcal(10_000, 87.5), 0.5)
    }

    @Test
    fun `distance reads in metres under a kilometre and in kilometres above it`() {
        assertEquals("840 m", DerivedMetrics.formatDistance(840.0))
        assertEquals("5.2 km", DerivedMetrics.formatDistance(5200.0))
    }

    @Test
    fun `energy reads in whole kilocalories`() {
        assertEquals("312 kcal", DerivedMetrics.formatKcal(311.7))
    }

    @Test
    fun `more steps never means less distance`() {
        var previous = 0.0
        listOf(100, 1_000, 5_000, 20_000).forEach { steps ->
            val now = DerivedMetrics.distanceMetres(steps, 165.0)
            assertTrue("$steps steps should not be shorter", now > previous)
            previous = now
        }
    }
}
