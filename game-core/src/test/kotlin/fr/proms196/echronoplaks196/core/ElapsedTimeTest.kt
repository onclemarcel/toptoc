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
}
