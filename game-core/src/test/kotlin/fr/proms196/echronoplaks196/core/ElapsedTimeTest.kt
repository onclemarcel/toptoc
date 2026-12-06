package fr.proms196.echronoplaks196.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ElapsedTimeTest {

    @Test
    fun `duration is stop minus start`() {
        assertEquals(1_234_000_000L, ElapsedTime.nanosBetween(5_000_000_000L, 6_234_000_000L))
    }

    @Test
    fun `simultaneous start and stop give zero`() {
        assertEquals(0L, ElapsedTime.nanosBetween(42L, 42L))
    }

    @Test
    fun `stop before start is rejected`() {
        assertThrows<IllegalArgumentException> { ElapsedTime.nanosBetween(100L, 99L) }
    }

    @Test
    fun `timestamps taken from the injected clock are used as is`() {
        val ticks = ArrayDeque(listOf(1_000L, 1_500_000_000L))
        val clock = MonotonicClock { ticks.removeFirst() }

        val start = clock.nowNanos()
        val stop = clock.nowNanos()

        assertEquals(1_499_999_000L, ElapsedTime.nanosBetween(start, stop))
    }

    @Test
    fun `official time is rounded up to the next hundredth`() {
        assertEquals(0L, ElapsedTime.centisRoundedUp(0L))
        assertEquals(1L, ElapsedTime.centisRoundedUp(1L))
        assertEquals(1L, ElapsedTime.centisRoundedUp(10_000_000L))
        assertEquals(2L, ElapsedTime.centisRoundedUp(10_000_001L))
        assertEquals(841L, ElapsedTime.centisRoundedUp(8_410_000_000L))
        assertEquals(842L, ElapsedTime.centisRoundedUp(8_410_000_001L))
    }

    @Test
    fun `live time is truncated`() {
        assertEquals(0L, ElapsedTime.centisTruncated(9_999_999L))
        assertEquals(1L, ElapsedTime.centisTruncated(19_999_999L))
        assertEquals(841L, ElapsedTime.centisTruncated(8_419_999_999L))
    }

    @Test
    fun `negative durations are rejected`() {
        assertThrows<IllegalArgumentException> { ElapsedTime.centisRoundedUp(-1L) }
        assertThrows<IllegalArgumentException> { ElapsedTime.centisTruncated(-1L) }
    }
}
