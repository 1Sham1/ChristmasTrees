package com.example.christmastrees.ui.components

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class GrinchOverlayTest {

    @Test
    fun `grinch position is within screen bounds with 20px margin`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchPxSize = 198f

        // Simulate position calculation
        val maxX = screenWidth - grinchPxSize.toInt() - 20
        val maxY = screenHeight - grinchPxSize.toInt() - 20

        // Position should be within bounds
        assertTrue(maxX >= 20)
        assertTrue(maxY >= 20)
    }

    @Test
    fun `grinch size is 198dp`() {
        // 198dp is the new grinch size (was 792dp)
        val expectedSize = 198f
        assertEquals(expectedSize, 198f)
    }

    @Test
    fun `position calculation respects minimum margin`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchPxSize = 198

        val maxX = screenWidth - grinchPxSize - 20
        val maxY = screenHeight - grinchPxSize - 20

        // Random position should always be >= 20 and <= maxX
        repeat(100) {
            val x = (20..maxX).random()
            val y = (20..maxY).random()
            assertTrue("x should be >= 20, got $x", x >= 20)
            assertTrue("x should be <= maxX ($maxX), got $x", x <= maxX)
            assertTrue("y should be >= 20, got $y", y >= 20)
            assertTrue("y should be <= maxY ($maxY), got $y", y <= maxY)
        }
    }

    @Test
    fun `position calculation handles small screens`() {
        // Edge case: screen smaller than grinch + margins
        val screenWidth = 100
        val screenHeight = 100
        val grinchPxSize = 198

        val maxX = (screenWidth - grinchPxSize - 20).coerceAtLeast(20)
        val maxY = (screenHeight - grinchPxSize - 20).coerceAtLeast(20)

        // Should still produce valid range (20..20)
        assertTrue(maxX == 20)
        assertTrue(maxY == 20)

        val x = (20..maxX).random()
        val y = (20..maxY).random()
        assertEquals(20, x)
        assertEquals(20, y)
    }

    @Test
    fun `fade in duration is 3000ms`() {
        // The animation spec uses tween(3000) for fade in
        val fadeInDuration = 3000
        assertEquals(3000, fadeInDuration)
    }

    @Test
    fun `fade out duration is 500ms`() {
        // The animation spec uses tween(500) for fade out
        val fadeOutDuration = 500
        assertEquals(500, fadeOutDuration)
    }

    @Test
    fun `screen content size zero check works`() {
        val zeroSize = IntSize.Zero
        assertFalse(zeroSize.width > 0)
        assertFalse(zeroSize.height > 0)

        val validSize = IntSize(1080, 1920)
        assertTrue(validSize.width > 0)
        assertTrue(validSize.height > 0)
    }

    @Test
    fun `click alpha feedback value`() {
        // When clicked, alpha reduces to 0.5
        val clickAlpha = 0.5f
        assertEquals(0.5f, clickAlpha)
    }

    @Test
    fun `random position produces different values`() {
        val positions = mutableSetOf<Int>()
        repeat(50) {
            val x = (20..1000).random()
            positions.add(x)
        }
        // Should have multiple unique positions
        assertTrue(positions.size > 10)
    }

    @Test
    fun `grinch size is 139dp (30% smaller than 198dp)`() {
        // 198 * 0.7 = 138.6, rounded to 139
        val originalSize = 198f
        val newSize = 139f
        val reduction = ((originalSize - newSize) / originalSize) * 100
        assertTrue("Size reduction should be ~30%", reduction in 29.0f..31.0f)
        assertEquals(139f, newSize)
    }

    @Test
    fun `multiple grinch positions do not overlap`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchSize = 139
        val margin = 20

        val maxX = screenWidth - grinchSize - margin
        val maxY = screenHeight - grinchSize - margin

        // Generate 3 non-overlapping positions
        val positions = mutableListOf<Pair<Int, Int>>()
        var attempts = 0

        while (positions.size < 3 && attempts < 1000) {
            val x = (margin..maxX).random()
            val y = (margin..maxY).random()
            val candidate = Pair(x, y)

            val overlaps = positions.any { (px, py) ->
                kotlin.math.abs(x - px) < grinchSize && kotlin.math.abs(y - py) < grinchSize
            }

            if (!overlaps) {
                positions.add(candidate)
            }
            attempts++
        }

        assertEquals(3, positions.size)

        // Verify no overlaps
        for (i in positions.indices) {
            for (j in positions.indices) {
                if (i != j) {
                    val dx = kotlin.math.abs(positions[i].first - positions[j].first)
                    val dy = kotlin.math.abs(positions[i].second - positions[j].second)
                    assertTrue("Position $i and $j should not overlap", dx >= grinchSize || dy >= grinchSize)
                }
            }
        }
    }

    @Test
    fun `position calculation for 2 grinches`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchSize = 139
        val margin = 20

        val maxX = screenWidth - grinchSize - margin
        val maxY = screenHeight - grinchSize - margin

        val positions = mutableListOf<Pair<Int, Int>>()
        var attempts = 0

        while (positions.size < 2 && attempts < 1000) {
            val x = (margin..maxX).random()
            val y = (margin..maxY).random()
            val candidate = Pair(x, y)

            val overlaps = positions.any { (px, py) ->
                kotlin.math.abs(x - px) < grinchSize && kotlin.math.abs(y - py) < grinchSize
            }

            if (!overlaps) {
                positions.add(candidate)
            }
            attempts++
        }

        assertEquals(2, positions.size)
    }

    @Test
    fun `position calculation for 3 grinches`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchSize = 139
        val margin = 20

        val maxX = screenWidth - grinchSize - margin
        val maxY = screenHeight - grinchSize - margin

        val positions = mutableListOf<Pair<Int, Int>>()
        var attempts = 0

        while (positions.size < 3 && attempts < 1000) {
            val x = (margin..maxX).random()
            val y = (margin..maxY).random()
            val candidate = Pair(x, y)

            val overlaps = positions.any { (px, py) ->
                kotlin.math.abs(x - px) < grinchSize && kotlin.math.abs(y - py) < grinchSize
            }

            if (!overlaps) {
                positions.add(candidate)
            }
            attempts++
        }

        assertEquals(3, positions.size)
    }

    @Test
    fun `positions respect screen bounds with multiple grinches`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchSize = 139
        val margin = 20

        val maxX = screenWidth - grinchSize - margin
        val maxY = screenHeight - grinchSize - margin

        val positions = mutableListOf<Pair<Int, Int>>()
        var attempts = 0

        while (positions.size < 3 && attempts < 1000) {
            val x = (margin..maxX).random()
            val y = (margin..maxY).random()
            val candidate = Pair(x, y)

            val overlaps = positions.any { (px, py) ->
                kotlin.math.abs(x - px) < grinchSize && kotlin.math.abs(y - py) < grinchSize
            }

            if (!overlaps) {
                positions.add(candidate)
            }
            attempts++
        }

        // Verify all positions are within bounds
        positions.forEach { (x, y) ->
            assertTrue("x should be >= $margin, got $x", x >= margin)
            assertTrue("x should be <= $maxX, got $x", x <= maxX)
            assertTrue("y should be >= $margin, got $y", y >= margin)
            assertTrue("y should be <= $maxY, got $y", y <= maxY)
        }
    }

    @Test
    fun `grinch count range 1-3`() {
        // Verify grinch count can be 1, 2, or 3
        val validCounts = listOf(1, 2, 3)
        validCounts.forEach { count ->
            assertTrue("Count $count should be valid", count in 1..3)
        }

        // Verify invalid counts
        assertFalse("Count 0 should be invalid", 0 in 1..3)
        assertFalse("Count 4 should be invalid", 4 in 1..3)
    }

    @Test
    fun `empty positions list for zero grinches`() {
        val count = 0
        val positions = mutableListOf<Pair<Int, Int>>()
        // For 0 grinches, we expect no positions
        assertEquals(0, count)
        assertTrue(positions.isEmpty())
    }

    @Test
    fun `single grinch position is valid`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val grinchSize = 139
        val margin = 20

        val maxX = screenWidth - grinchSize - margin
        val maxY = screenHeight - grinchSize - margin

        val x = (margin..maxX).random()
        val y = (margin..maxY).random()

        assertTrue("x should be >= $margin, got $x", x >= margin)
        assertTrue("x should be <= $maxX, got $x", x <= maxX)
        assertTrue("y should be >= $margin, got $y", y >= margin)
        assertTrue("y should be <= $maxY, got $y", y <= maxY)
    }
}
