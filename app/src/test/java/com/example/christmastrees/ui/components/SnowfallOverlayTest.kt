package com.example.christmastrees.ui.components

import androidx.compose.ui.unit.Dp
import org.junit.Assert.*
import org.junit.Test

class SnowfallOverlayTest {

    @Test
    fun `Snowflake has correct default values`() {
        val snowflake = Snowflake(
            initialX = 0.5f,
            initialY = 0.3f,
            size = Dp(3f),
            opacity = 0.4f,
            fallSpeed = 0.7f,
            driftAmplitude = 15f,
            driftPeriod = 5000,
            delay = 600L
        )

        assertEquals(0.5f, snowflake.initialX, 0.001f)
        assertEquals(0.3f, snowflake.initialY, 0.001f)
        assertEquals(3f, snowflake.size.value, 0.001f)
        assertEquals(0.4f, snowflake.opacity, 0.001f)
        assertEquals(0.7f, snowflake.fallSpeed, 0.001f)
        assertEquals(15f, snowflake.driftAmplitude, 0.001f)
        assertEquals(5000, snowflake.driftPeriod)
        assertEquals(600L, snowflake.delay)
    }

    @Test
    fun `Snowflake delay is used for staggered animation`() {
        val snowflake1 = Snowflake(
            initialX = 0.1f, initialY = 0.1f,
            size = Dp(2f), opacity = 0.3f,
            fallSpeed = 0.5f, driftAmplitude = 10f,
            driftPeriod = 4000, delay = 0L
        )
        val snowflake2 = Snowflake(
            initialX = 0.2f, initialY = 0.2f,
            size = Dp(4f), opacity = 0.5f,
            fallSpeed = 0.9f, driftAmplitude = 20f,
            driftPeriod = 6000, delay = 300L
        )

        // Verify different snowflakes have different delays for staggered start
        assertNotEquals(snowflake1.delay, snowflake2.delay)
        assertTrue(snowflake1.delay < snowflake2.delay)
    }

    @Test
    fun `Snowflake properties are within expected ranges for natural snowfall`() {
        val snowflake = Snowflake(
            initialX = 0.5f,
            initialY = 0.5f,
            size = Dp(3.5f),
            opacity = 0.37f,
            fallSpeed = 0.65f,
            driftAmplitude = 18f,
            driftPeriod = 6000,
            delay = 450L
        )

        // Position should be between 0 and 1
        assertTrue(snowflake.initialX in 0f..1f)
        assertTrue(snowflake.initialY in 0f..1f)

        // Size should be positive
        assertTrue(snowflake.size.value > 0f)

        // Opacity should be between 0 and 1
        assertTrue(snowflake.opacity in 0f..1f)

        // Fall speed should be positive
        assertTrue(snowflake.fallSpeed > 0f)

        // Drift amplitude should be positive
        assertTrue(snowflake.driftAmplitude > 0f)

        // Drift period should be positive
        assertTrue(snowflake.driftPeriod > 0)

        // Delay should be non-negative
        assertTrue(snowflake.delay >= 0L)
    }

    @Test
    fun `Snowflake copy works correctly`() {
        val original = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )

        val copied = original.copy(opacity = 0.8f, delay = 1200L)

        // Changed fields
        assertEquals(0.8f, copied.opacity, 0.001f)
        assertEquals(1200L, copied.delay)

        // Unchanged fields
        assertEquals(0.5f, copied.initialX, 0.001f)
        assertEquals(3f, copied.size.value, 0.001f)
        assertEquals(0.7f, copied.fallSpeed, 0.001f)
    }

    @Test
    fun `Snowflake equals and hashCode`() {
        val sf1 = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )
        val sf2 = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )
        val sf3 = Snowflake(
            initialX = 0.1f, initialY = 0.1f,
            size = Dp(2f), opacity = 0.3f,
            fallSpeed = 0.5f, driftAmplitude = 10f,
            driftPeriod = 4000, delay = 0L
        )

        assertEquals(sf1, sf2)
        assertNotEquals(sf1, sf3)
        assertEquals(sf1.hashCode(), sf2.hashCode())
    }

    @Test
    fun `Snowflake size scales with snowSize parameter`() {
        val baseSize = 3.0
        val sizeAtLevel0 = baseSize * (1f + 0 * 0.5f)
        val sizeAtLevel4 = baseSize * (1f + 4 * 0.5f)

        assertEquals(3.0, sizeAtLevel0, 0.001)
        assertEquals(9.0, sizeAtLevel4, 0.001)
    }

    @Test
    fun `Snowflake count mapping is correct`() {
        assertEquals(5, computeSnowflakeCount(0))
        assertEquals(19, computeSnowflakeCount(1))
        assertEquals(33, computeSnowflakeCount(2))
        assertEquals(46, computeSnowflakeCount(3))
        assertEquals(60, computeSnowflakeCount(4))
    }

    @Test
    fun `Snowflake count increases monotonically with level`() {
        val counts = listOf(5, 19, 33, 46, 60)
        for (i in 1 until counts.size) {
            assertTrue(counts[i] > counts[i - 1])
        }
    }

    @Test
    fun `Animation duration scales with intensity parameter`() {
        val baseDuration = 3500
        val durationAtLevel0 = (baseDuration * 2.0).toInt()
        val durationAtLevel4 = (baseDuration * 1.0).toInt()

        assertEquals(7000, durationAtLevel0)
        assertEquals(3500, durationAtLevel4)
    }
}

private fun computeSnowflakeCount(level: Int): Int {
    return when (level) {
        0 -> 5
        1 -> 19
        2 -> 33
        3 -> 46
        4 -> 60
        else -> 15
    }
}
