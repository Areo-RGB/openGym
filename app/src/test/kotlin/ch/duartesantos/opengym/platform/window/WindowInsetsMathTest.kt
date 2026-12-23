package ch.duartesantos.opengym.platform.window

import org.junit.Assert.assertEquals
import org.junit.Test

class WindowInsetsMathTest {
    @Test
    fun edgeToEdgeIncludesWholeBars() {
        assertEquals(84, WindowInsetsMath.overlapTop(84, 0))
        assertEquals(63, WindowInsetsMath.overlapBottom(63, 2400, 2400))
    }

    @Test
    fun windowEndingAtBarsHasNoOverlap() {
        assertEquals(0, WindowInsetsMath.overlapTop(84, 84))
        assertEquals(0, WindowInsetsMath.overlapBottom(63, 2337, 2400))
    }

    @Test
    fun partialOverlapReturnsOnlyTheCoveredPart() {
        assertEquals(24, WindowInsetsMath.overlapTop(84, 60))
        assertEquals(13, WindowInsetsMath.overlapBottom(63, 2350, 2400))
        assertEquals(0, WindowInsetsMath.overlapTop(0, 0))
    }
}
