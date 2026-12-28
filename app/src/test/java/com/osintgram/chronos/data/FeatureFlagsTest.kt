package com.osintgram.chronos.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The feature switches: a fresh install is a clock, and the rest is a choice.
 * (These read the Setting defaults, which is what a new install sees.)
 */
class FeatureFlagsTest {

    @Test
    fun `alarms and the timer are always on`() {
        assertTrue(FeatureFlags.isEnabled(Feature.Alarm))
        assertTrue(FeatureFlags.isEnabled(Feature.Timer))
    }

    @Test
    fun `every other feature starts off`() {
        FeatureFlags.optional().forEach { feature ->
            assertFalse("${feature.id} should default to off", FeatureFlags.isEnabled(feature))
        }
    }

    @Test
    fun `the Life hub exists only when one of its areas is on`() {
        assertFalse(FeatureFlags.hasLifeHub())
    }

    @Test
    fun `every optional feature has a title and a subtitle to show`() {
        FeatureFlags.optional().forEach { feature ->
            assertTrue(feature.title.isNotBlank())
            assertTrue(feature.subtitle.isNotBlank())
        }
    }

    @Test
    fun `core features are not offered as switches`() {
        val optional = FeatureFlags.optional().map { it.id }
        assertFalse(optional.contains("alarm"))
        assertFalse(optional.contains("timer"))
        assertTrue(optional.contains("world_clock"))
        assertTrue(optional.contains("wellness"))
        assertTrue(optional.contains("screen_time"))
    }
}
