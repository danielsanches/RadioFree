package com.radiofree.wave.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class StationInitialsTest {
    @Test
    fun `computes initials for null blank single and multi word names`() {
        assertEquals("?", computeStationInitials(null))
        assertEquals("?", computeStationInitials("   "))
        assertEquals("?", computeStationInitials("---"))
        assertEquals("J", computeStationInitials("J"))
        assertEquals("JA", computeStationInitials("Jazz"))
        assertEquals("RF", computeStationInitials("Radio Free Wave"))
        assertEquals("R9", computeStationInitials("  Rádio   98 FM "))
        assertEquals("?B", computeStationInitials("*** Brasil"))
    }
}
