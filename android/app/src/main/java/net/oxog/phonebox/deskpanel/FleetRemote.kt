package net.oxog.phonebox.deskpanel

/**
 * Multi-PC live dashboard: which paired computers contribute live reads, and which agent paths a non-primary
 * computer may receive through the panel proxy. Writes and settings stay on the primary PC only.
 */
object FleetRemote {
    /** At most this many paired computers are polled for the fleet dashboard at once. */
    const val MAX_DASHBOARD = 4

    /** Preference key for the JSON array of computer ids on the dashboard. */
    const val DASHBOARD_PREFS_KEY = "dashboard"

    /** Panel header that names a non-primary computer for a proxied request. */
    const val COMPUTER_HEADER = "X-PhoneBox-Computer"

    /**
     * GET paths a secondary (non-primary) computer may answer. Anything else is refused so a fleet widget cannot
     * run shortcuts, change settings or touch the bridge on another machine.
     */
    private val REMOTE_GET_PREFIXES = listOf(
        "/api/state",
        "/api/config",
        "/api/procs",
        "/api/quotas",
    )

    /** True when [method] + [path] (query stripped) may be proxied to a non-primary paired computer. */
    fun allowedRemote(method: String, path: String): Boolean {
        if (!method.equals("GET", ignoreCase = true) && !method.equals("HEAD", ignoreCase = true)) return false
        val p = path.substringBefore('?')
        return REMOTE_GET_PREFIXES.any { p == it || p.startsWith("$it/") }
    }

    /**
     * Normalizes a stored or requested dashboard set: only [paired] ids, stable order of [paired], at most
     * [MAX_DASHBOARD]. When [stored] is null (never saved), every paired id up to the cap is included.
     */
    fun normalizeDashboard(paired: List<String>, stored: Collection<String>?): List<String> {
        if (paired.isEmpty()) return emptyList()
        val want = if (stored == null) paired.toSet() else stored.toSet()
        return paired.filter { it in want }.take(MAX_DASHBOARD)
    }

    /** Toggle [id] in [current] for the paired list; returns the new normalized list. */
    fun toggleDashboard(paired: List<String>, current: Collection<String>, id: String, on: Boolean): List<String> {
        if (id !in paired) return normalizeDashboard(paired, current)
        val next = current.toMutableSet()
        if (on) next.add(id) else next.remove(id)
        return normalizeDashboard(paired, next)
    }
}
