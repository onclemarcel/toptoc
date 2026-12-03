package fr.proms196.echronoplaks196

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditionConfigTest {
    @Test
    fun promsIsAdultEdition() {
        assertTrue(BuildConfig.ADULT_EDITION)
    }

    @Test
    fun promsUsesPrivateApplicationId() {
        assertEquals("fr.proms196.echronoplaks196", BuildConfig.APPLICATION_ID)
    }
}
