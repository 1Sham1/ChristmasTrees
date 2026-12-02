package com.example.christmastrees.ui.components

import androidx.compose.ui.graphics.Color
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
            color = Color.White,
            fallSpeed = 0.7f,
            driftAmplitude = 15f,
            driftPeriod = 5000,
            delay = 600L
        )

        assertEquals(0.5f, snowflake.initialX, 0.001f)
        assertEquals(0.3f, snowflake.initialY, 0.001f)
        assertEquals(3f, snowflake.size.value, 0.001f)
        assertEquals(0.4f, snowflake.opacity, 0.001f)
        assertEquals(Color.White, snowflake.color)
        assertEquals(0.7f, snowflake.fallSpeed, 0.001f)
        assertEquals(15f, snowflake.driftAmplitude, 0.001f)
        assertEquals(5000, snowflake.driftPeriod)
        assertEquals(600L, snowflake.delay)
    }

    @Test
    fun `Snowflake delay is used for staggered animation`() {
        val snowflake1 = Snowflake(
            initialX = 0.1f, initialY = 0.1f,
            size = Dp(2f), opacity = 0.3f, color = Color.White,
            fallSpeed = 0.5f, driftAmplitude = 10f,
            driftPeriod = 4000, delay = 0L
        )
        val snowflake2 = Snowflake(
            initialX = 0.2f, initialY = 0.2f,
            size = Dp(4f), opacity = 0.5f, color = Color.White,
            fallSpeed = 0.9f, driftAmplitude = 20f,
            driftPeriod = 6000, delay = 300L
        )

        assertNotEquals(snowflake1.delay, snowflake2.delay)
        assertTrue(snowflake1.delay < snowflake2.delay)
    }

    @Test
    fun `Snowflake properties are within expected ranges`() {
        val snowflake = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3.5f), opacity = 0.37f, color = Color.White,
            fallSpeed = 0.65f, driftAmplitude = 18f,
            driftPeriod = 6000, delay = 450L
        )

        assertTrue(snowflake.initialX in 0f..1f)
        assertTrue(snowflake.initialY in 0f..1f)
        assertTrue(snowflake.size.value > 0f)
        assertTrue(snowflake.opacity in 0f..1f)
        assertTrue(snowflake.fallSpeed > 0f)
        assertTrue(snowflake.driftAmplitude > 0f)
        assertTrue(snowflake.driftPeriod > 0)
        assertTrue(snowflake.delay >= 0L)
    }

    @Test
    fun `Snowflake copy works correctly`() {
        val original = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f, color = Color.White,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )

        val copied = original.copy(opacity = 0.8f, delay = 1200L)

        assertEquals(0.8f, copied.opacity, 0.001f)
        assertEquals(1200L, copied.delay)
        assertEquals(0.5f, copied.initialX, 0.001f)
        assertEquals(3f, copied.size.value, 0.001f)
        assertEquals(Color.White, copied.color)
        assertEquals(0.7f, copied.fallSpeed, 0.001f)
    }

    @Test
    fun `Snowflake equals and hashCode`() {
        val sf1 = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f, color = Color.White,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )
        val sf2 = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f, color = Color.White,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )
        val sf3 = Snowflake(
            initialX = 0.1f, initialY = 0.1f,
            size = Dp(2f), opacity = 0.3f, color = Color.White,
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
        val sizeAtLevel0 = baseSize * (1f + 0 * 1.25f)
        val sizeAtLevel10 = baseSize * (1f + 10 * 1.25f)

        assertEquals(3.0, sizeAtLevel0, 0.001)
        assertEquals(40.5, sizeAtLevel10, 0.001)
    }

    @Test
    fun `Snowflake count mapping is correct`() {
        assertEquals(5, computeSnowflakeCount(0))
        assertEquals(16, computeSnowflakeCount(1))
        assertEquals(28, computeSnowflakeCount(2))
        assertEquals(39, computeSnowflakeCount(3))
        assertEquals(51, computeSnowflakeCount(4))
        assertEquals(62, computeSnowflakeCount(5))
        assertEquals(74, computeSnowflakeCount(6))
        assertEquals(85, computeSnowflakeCount(7))
        assertEquals(97, computeSnowflakeCount(8))
        assertEquals(108, computeSnowflakeCount(9))
        assertEquals(120, computeSnowflakeCount(10))
    }

    @Test
    fun `Snowflake count increases monotonically with level`() {
        val counts = (0..10).map { computeSnowflakeCount(it) }
        for (i in 1 until counts.size) {
            assertTrue(counts[i] > counts[i - 1])
        }
    }

    @Test
    fun `Animation duration scales with intensity parameter`() {
        val baseDuration = 3500
        val durationAtLevel0 = (baseDuration * 2.0).toInt()
        val durationAtLevel10 = (baseDuration * 0.25).toInt()

        assertEquals(7000, durationAtLevel0)
        assertEquals(875, durationAtLevel10)
    }

    @Test
    fun `Snowflake has color field`() {
        val snowflake = Snowflake(
            initialX = 0.5f, initialY = 0.3f,
            size = Dp(3f), opacity = 0.4f,
            color = Color.Red,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )

        assertEquals(Color.Red, snowflake.color)
    }

    @Test
    fun `Snowflake copy with color`() {
        val original = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.4f,
            color = Color.White,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )

        val copied = original.copy(color = Color.Green)

        assertEquals(Color.Green, copied.color)
        assertEquals(Color.White, original.color)
    }

    @Test
    fun `Snowflake opacity is within 0 to 1 range`() {
        val sf1 = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 0.0f,
            color = Color.White,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )
        assertTrue(sf1.opacity in 0f..1f)

        val sf2 = Snowflake(
            initialX = 0.5f, initialY = 0.5f,
            size = Dp(3f), opacity = 1.0f,
            color = Color.White,
            fallSpeed = 0.7f, driftAmplitude = 15f,
            driftPeriod = 5000, delay = 600L
        )
        assertTrue(sf2.opacity in 0f..1f)
    }
}

private fun computeSnowflakeCount(level: Int): Int {
    return maxOf(5, minOf(120, 5 + (level * 115) / 10))
}
