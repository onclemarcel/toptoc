package fr.proms196.echronoplaks196

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class EditionConfigTest {
    @Test
    fun grandPublicIsNotAdultEdition() {
        assertFalse(BuildConfig.ADULT_EDITION)
    }

    @Test
    fun grandPublicUsesPlayStoreApplicationId() {
        assertEquals("fr.onclemarcel.toptoc", BuildConfig.APPLICATION_ID)
    }
}
