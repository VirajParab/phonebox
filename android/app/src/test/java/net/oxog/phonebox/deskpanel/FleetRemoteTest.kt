package net.oxog.phonebox.deskpanel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FleetRemoteTest {
    @Test
    fun remoteAllowlistIsReadOnlyStateAndProcs() {
        assertTrue(FleetRemote.allowedRemote("GET", "/api/state"))
        assertTrue(FleetRemote.allowedRemote("GET", "/api/state?ev=1"))
        assertTrue(FleetRemote.allowedRemote("HEAD", "/api/config"))
        assertTrue(FleetRemote.allowedRemote("GET", "/api/procs"))
        assertTrue(FleetRemote.allowedRemote("GET", "/api/procs/detail"))
        assertTrue(FleetRemote.allowedRemote("GET", "/api/quotas"))
        assertFalse(FleetRemote.allowedRemote("POST", "/api/state"))
        assertFalse(FleetRemote.allowedRemote("GET", "/api/run/shortcut-1"))
        assertFalse(FleetRemote.allowedRemote("POST", "/api/run/x"))
        assertFalse(FleetRemote.allowedRemote("GET", "/api/settings"))
        assertFalse(FleetRemote.allowedRemote("GET", "/api/bridge/clipboard"))
        assertFalse(FleetRemote.allowedRemote("POST", "/api/pair/claim"))
    }

    @Test
    fun normalizeDefaultsToAllPairedUpToCap() {
        val paired = listOf("a", "b", "c", "d", "e")
        assertEquals(listOf("a", "b", "c", "d"), FleetRemote.normalizeDashboard(paired, null))
        assertEquals(emptyList<String>(), FleetRemote.normalizeDashboard(emptyList(), null))
    }

    @Test
    fun normalizeKeepsPairedOrderAndDropsUnknown() {
        val paired = listOf("mac", "linux", "win")
        // Membership follows stored ids; order follows the paired list.
        assertEquals(listOf("mac", "linux"), FleetRemote.normalizeDashboard(paired, listOf("linux", "ghost", "mac")))
    }

    @Test
    fun toggleAddsAndRemovesWithinCap() {
        val paired = listOf("a", "b", "c", "d", "e")
        val three = listOf("a", "b", "c")
        assertEquals(listOf("a", "b", "c", "d"), FleetRemote.toggleDashboard(paired, three, "d", true))
        // already at cap: adding e keeps first four of paired that are wanted — e is added but cap drops last
        val atCap = listOf("a", "b", "c", "d")
        assertEquals(listOf("a", "b", "c", "d"), FleetRemote.toggleDashboard(paired, atCap, "e", true))
        assertEquals(listOf("a", "b", "c"), FleetRemote.toggleDashboard(paired, atCap, "d", false))
        assertEquals(three, FleetRemote.toggleDashboard(paired, three, "ghost", true))
    }
}
