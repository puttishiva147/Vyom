package com.shiva.vyom.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("vyom", Context.MODE_PRIVATE)

    private fun bool(key: String, fallback: Boolean) = runCatching { sp.getBoolean(key, fallback) }.getOrDefault(fallback)
    private fun int(key: String, fallback: Int) = runCatching { sp.getInt(key, fallback) }.getOrDefault(fallback)
    private fun string(key: String, fallback: String): String = runCatching { sp.getString(key, fallback) ?: fallback }.getOrDefault(fallback)
    private fun nullableString(key: String): String? = runCatching { sp.getString(key, null) }.getOrNull()

    var activeProfile: String
        get() = string("active_profile", "branch_1").takeIf { it in PROFILE_IDS } ?: "branch_1"
        set(v) { if (v in PROFILE_IDS) sp.edit().putString("active_profile", v).apply() }

    private fun scoped(key: String): String = if (activeProfile == "branch_1") key else "$key@$activeProfile"

    companion object {
        val PROFILE_IDS = listOf("branch_1", "branch_2", "branch_3")
        val PROFILE_NAMES = listOf("Branch 1", "Branch 2", "Branch 3")
    }

    fun profileName(id: String): String {
        if (id !in PROFILE_IDS) return "Branch"
        return string("profile_name_$id", PROFILE_NAMES[PROFILE_IDS.indexOf(id)])
    }

    fun setProfileName(id: String, name: String) {
        if (id in PROFILE_IDS) sp.edit().putString("profile_name_$id", name.trim().take(24)).apply()
    }

    private fun pinDigest(pin: String): String = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray()).joinToString("") { "%02x".format(it) }

    fun hasProfilePin(id: String): Boolean = id in PROFILE_IDS && !string("profile_pin_$id", "").isBlank()

    fun setProfilePin(id: String, pin: String) {
        if (id !in PROFILE_IDS) return
        val e = sp.edit()
        if (pin.isBlank()) e.remove("profile_pin_$id") else e.putString("profile_pin_$id", pinDigest(pin))
        e.apply()
    }

    fun verifyProfilePin(id: String, pin: String): Boolean = id in PROFILE_IDS && hasProfilePin(id) && string("profile_pin_$id", "") == pinDigest(pin)

    var performanceMode: Boolean
        get() = bool(scoped("perf"), false)
        set(v) = sp.edit().putBoolean(scoped("perf"), v).apply()

    var freeform: Boolean
        get() = bool(scoped("freeform"), false)
        set(v) = sp.edit().putBoolean(scoped("freeform"), v).apply()

    var clock24: Boolean
        get() = bool(scoped("clock24"), false)
        set(v) = sp.edit().putBoolean(scoped("clock24"), v).apply()

    var vyomBrowser: Boolean
        get() = bool(scoped("vyom_browser"), true)
        set(v) = sp.edit().putBoolean(scoped("vyom_browser"), v).apply()

    var onboarded: Boolean
        get() = bool(scoped("onboarded"), false)
        set(v) = sp.edit().putBoolean(scoped("onboarded"), v).apply()

    // --- crash guard ---
    private fun crashTimes(): List<Long> =
        sp.getString("crashes", "")?.split(',')?.mapNotNull { it.toLongOrNull() } ?: emptyList()

    fun noteCrash(e: Throwable) {
        val now = System.currentTimeMillis()
        val times = crashTimes().filter { now - it < 600_000L } + now
        sp.edit()
            .putString("crashes", times.joinToString(","))
            .putString("last_crash", (e.javaClass.name + ": " + (e.message ?: "")).take(500))
            .putString("last_crash_trace", e.stackTraceToString().take(12000))
            .commit()
    }

    val safeMode: Boolean
        get() {
            val now = System.currentTimeMillis()
            return crashTimes().count { now - it < 120_000L } >= 2
        }

    val lastCrash: String?
        get() = nullableString("last_crash")

    val lastCrashTrace: String?
        get() = nullableString("last_crash_trace")

    var haptics: Boolean
        get() = bool(scoped("haptics"), true)
        set(v) = sp.edit().putBoolean(scoped("haptics"), v).apply()

    var sounds: Boolean
        get() = bool(scoped("sounds"), true)
        set(v) = sp.edit().putBoolean(scoped("sounds"), v).apply()

    var dockSize: Int
        get() = int(scoped("dock_size"), 64).coerceIn(40, 100)
        set(v) = sp.edit().putInt(scoped("dock_size"), v).apply()

    var desktopIconSize: Int
        get() = int(scoped("desktop_icon_size"), 64).coerceIn(44, 104)
        set(v) = sp.edit().putInt(scoped("desktop_icon_size"), v.coerceIn(44, 104)).apply()
    var searchWidth: Int
        get() = int(scoped("search_width"), 70).coerceIn(30, 95)
        set(v) = sp.edit().putInt(scoped("search_width"), v.coerceIn(30, 95)).apply()
    var searchHeight: Int
        get() = int(scoped("search_height"), 58).coerceIn(42, 96)
        set(v) = sp.edit().putInt(scoped("search_height"), v.coerceIn(42, 96)).apply()
    var searchVertical: Int
        get() = int(scoped("search_vertical"), 50).coerceIn(10, 90)
        set(v) = sp.edit().putInt(scoped("search_vertical"), v.coerceIn(10, 90)).apply()
    var clockSize: Int
        get() = int(scoped("clock_size"), 64).coerceIn(32, 112)
        set(v) = sp.edit().putInt(scoped("clock_size"), v.coerceIn(32, 112)).apply()
    var clockPosition: Int
        get() = int(scoped("clock_position"), 0).coerceIn(0, 3)
        set(v) = sp.edit().putInt(scoped("clock_position"), v.coerceIn(0, 3)).apply()

    var wallpaperIndex: Int
        get() = int(scoped("wp_index"), 0).coerceAtLeast(0)
        set(v) = sp.edit().putInt(scoped("wp_index"), v).apply()

    var wallpaperUri: String?
        get() = nullableString(scoped("wp_uri"))
        set(v) = sp.edit().putString(scoped("wp_uri"), v).apply()

    fun loadDock(): List<Shortcut> =
        sp.getString(scoped("dock"), null)
            ?.let { runCatching { readShortcuts(JSONArray(it)) }.getOrNull() }
            ?: Defaults.dock

    fun saveDock(list: List<Shortcut>) {
        val arr = JSONArray()
        list.forEach { arr.put(toJson(it)) }
        sp.edit().putString(scoped("dock"), arr.toString()).apply()
    }

    fun loadDesktop(): List<DesktopItem> =
        sp.getString(scoped("desktop"), null)
            ?.let {
                runCatching {
                    val arr = JSONArray(it)
                    (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        DesktopItem(fromJson(o.getJSONObject("s")), o.getInt("x"), o.getInt("y"))
                    }
                }.getOrNull()
            }
            ?: Defaults.desktop

    fun saveDesktop(list: List<DesktopItem>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("s", toJson(it.shortcut)).put("x", it.x).put("y", it.y))
        }
        sp.edit().putString(scoped("desktop"), arr.toString()).apply()
    }

    /** Used by the pin-shortcut screen, which runs outside the main UI. */
    fun pinToDesktop(s: Shortcut) {
        val list = loadDesktop()
        if (list.any { it.shortcut.id == s.id }) return
        val n = list.size
        saveDesktop(list + DesktopItem(s, 120 + (n % 6) * 180, 560 + (n / 6) * 170))
    }

    // --- desktop folders: each folder keeps its apps under its own key ---
    fun loadFolder(id: String): List<Shortcut> =
        sp.getString(scoped("f:$id"), null)
            ?.let { runCatching { readShortcuts(JSONArray(it)) }.getOrNull() }
            ?: emptyList()

    fun saveFolder(id: String, list: List<Shortcut>) {
        val arr = JSONArray()
        list.forEach { arr.put(toJson(it)) }
        sp.edit().putString(scoped("f:$id"), arr.toString()).apply()
    }

    fun removeFolder(id: String) {
        sp.edit().remove(scoped("f:$id")).apply()
    }

    fun resetLayout() {
        val e = sp.edit().remove(scoped("dock")).remove(scoped("desktop"))
        sp.all.keys.filter { key -> key.startsWith("f:") && (activeProfile == "branch_1" || key.endsWith("@$activeProfile")) }.forEach { e.remove(it) }
        e.apply()
    }

    private fun readShortcuts(arr: JSONArray): List<Shortcut> =
        (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }

    private fun toJson(s: Shortcut): JSONObject {
        val o = JSONObject()
        o.put("id", s.id)
        o.put("label", s.label)
        if (s.pkg != null) o.put("pkg", s.pkg)
        if (s.url != null) o.put("url", s.url)
        if (s.action != null) o.put("action", s.action)
        if (s.glyph != null) o.put("glyph", s.glyph)
        if (s.shortcutId != null) o.put("sid", s.shortcutId)
        if (s.shortcutPkg != null) o.put("spkg", s.shortcutPkg)
        if (s.webApp) o.put("wa", true)
        return o
    }

    private fun fromJson(o: JSONObject) = Shortcut(
        id = o.getString("id"),
        label = o.getString("label"),
        pkg = o.optString("pkg").ifEmpty { null },
        url = o.optString("url").ifEmpty { null },
        action = o.optString("action").ifEmpty { null },
        glyph = o.optString("glyph").ifEmpty { null },
        shortcutId = o.optString("sid").ifEmpty { null },
        shortcutPkg = o.optString("spkg").ifEmpty { null },
        webApp = o.optBoolean("wa", false)
    )
}
