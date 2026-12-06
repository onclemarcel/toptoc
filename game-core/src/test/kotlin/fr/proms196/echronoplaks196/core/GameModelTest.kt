package fr.proms196.echronoplaks196.core

import fr.proms196.echronoplaks196.core.Trigger.AUTO
import fr.proms196.echronoplaks196.core.Trigger.MANUAL
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class GameModelTest {

    @Test
    fun `default countdown lasts 10 seconds`() {
        assertEquals(10 * NANOS_PER_SECOND, GameRules().countdownNanos)
    }

    @Test
    fun `countdown must be positive`() {
        assertThrows<IllegalArgumentException> { GameRules(countdownNanos = 0) }
    }

    @Test
    fun `result exposes the official time in hundredths`() {
        assertEquals(842L, GameResult(8_411_000_000L, AUTO, AUTO).centiseconds)
    }

    @Test
    fun `result is manual as soon as start or stop is manual`() {
        assertFalse(GameResult(1L, AUTO, AUTO).isManual)
        assertTrue(GameResult(1L, MANUAL, AUTO).isManual)
        assertTrue(GameResult(1L, AUTO, MANUAL).isManual)
        assertTrue(GameResult(1L, MANUAL, MANUAL).isManual)
    }

    private fun finished(centis: Long, previousBest: Long?) =
        GameState.Finished(GameResult(centis * 10_000_000L, MANUAL, MANUAL), previousBest)

    @Test
    fun `first game ever is a record without improvement`() {
        val state = finished(centis = 900, previousBest = null)
        assertTrue(state.isNewRecord)
        assertNull(state.improvementCentis)
    }

    @Test
    fun `faster game beats the record and reports the gain`() {
        val state = finished(centis = 841, previousBest = 892)
        assertTrue(state.isNewRecord)
        assertEquals(51L, state.improvementCentis)
    }

    @Test
    fun `equal time is not a record`() {
        val state = finished(centis = 892, previousBest = 892)
        assertFalse(state.isNewRecord)
        assertNull(state.improvementCentis)
    }

    @Test
    fun `slower game is not a record`() {
        val state = finished(centis = 950, previousBest = 892)
        assertFalse(state.isNewRecord)
        assertNull(state.improvementCentis)
    }
}
