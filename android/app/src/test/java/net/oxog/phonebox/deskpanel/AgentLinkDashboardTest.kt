package net.oxog.phonebox.deskpanel

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AgentLinkDashboardTest {
    private fun contextWithPcs(vararg ids: String, active: String = ids.first(), dashboard: List<String>? = null): Context {
        val context = RuntimeEnvironment.getApplication()
        val computers = JSONArray()
        ids.forEach { id -> computers.put(AgentLink.Pc(id, id.uppercase(), listOf("192.168.1.10"), 8766, "token-$id").json()) }
        val edit = context.getSharedPreferences(AgentLink.PAIRING_PREFS, Context.MODE_PRIVATE).edit()
            .putString("pcs", computers.toString()).putString("active", active)
        if (dashboard != null) edit.putString(FleetRemote.DASHBOARD_PREFS_KEY, JSONArray(dashboard).toString())
        edit.apply()
        return context
    }

    @Test
    fun pcsJsonMarksActiveAndDashboardAndDefaultsAllPaired() {
        val link = AgentLink(contextWithPcs("mac", "linux"))
        val rows = JSONArray(link.pcsJson())
        assertEquals(2, rows.length())
        val mac = (0 until rows.length()).map { rows.getJSONObject(it) }.first { it.getString("id") == "mac" }
        val linux = (0 until rows.length()).map { rows.getJSONObject(it) }.first { it.getString("id") == "linux" }
        assertTrue(mac.getBoolean("active"))
        assertTrue(mac.getBoolean("dashboard"))
        assertFalse(linux.getBoolean("active"))
        assertTrue(linux.getBoolean("dashboard"))
    }

    @Test
    fun setDashboardPersistsMembership() {
        val link = AgentLink(contextWithPcs("mac", "linux", "win", dashboard = listOf("mac", "linux", "win")))
        assertTrue(link.setDashboard("linux", false))
        val again = AgentLink(RuntimeEnvironment.getApplication())
        val ids = JSONArray(again.pcsJson()).let { a ->
            (0 until a.length()).map { a.getJSONObject(it) }.filter { it.getBoolean("dashboard") }.map { it.getString("id") }
        }
        assertEquals(listOf("mac", "win"), ids)
    }

    @Test
    fun forgetRemovesFromDashboard() {
        val link = AgentLink(contextWithPcs("mac", "linux"))
        link.forget("linux")
        val rows = JSONArray(link.pcsJson())
        assertEquals(1, rows.length())
        assertEquals("mac", rows.getJSONObject(0).getString("id"))
        assertTrue(link.dashboardIds().none { it == "linux" })
    }

    @Test
    fun requestToUnknownComputerIs404() {
        val link = AgentLink(contextWithPcs("mac"))
        val reply = link.requestTo("missing", "GET", "/api/state")
        assertEquals(404, reply.code)
        reply.body.close()
    }

    @Test
    fun requestToSecondaryRejectsWrites() {
        val link = AgentLink(contextWithPcs("mac", "linux", active = "mac"))
        val reply = link.requestTo("linux", "POST", "/api/run/test")
        assertEquals(403, reply.code)
        reply.body.close()
    }

    @Test
    fun fleetJsonIsEmptyBeforeHealthPoll() {
        val link = AgentLink(contextWithPcs("mac", "linux"))
        assertEquals(0, JSONObject(link.fleetJson()).length())
    }
}
