package com.shiva.vyom

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.shiva.vyom.data.AppRepository
import com.shiva.vyom.data.DesktopItem
import com.shiva.vyom.data.Prefs
import com.shiva.vyom.data.Shortcut
import com.shiva.vyom.system.InputBridge
import com.shiva.vyom.system.Launcher
import com.shiva.vyom.ui.IconCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DesktopState(
    val ctx: Context,
    private val prefs: Prefs,
    private val scope: CoroutineScope
) {
    var apps by mutableStateOf<List<Shortcut>>(emptyList())
    var activeProfile by mutableStateOf(prefs.activeProfile)
    var profileGateOpen by mutableStateOf(false)
    var pendingProfile by mutableStateOf(prefs.activeProfile)
    var profilePinInput by mutableStateOf("")
    var profileGateError by mutableStateOf("")
    var profileNameDraft by mutableStateOf(prefs.profileName(prefs.activeProfile))
    var profilePinDraft by mutableStateOf("")
    var dock by mutableStateOf(prefs.loadDock())
    var desktop by mutableStateOf(prefs.loadDesktop())

    var spotlightOpen by mutableStateOf(false)
    var launchpadOpen by mutableStateOf(false)
    var settingsOpen by mutableStateOf(false)
    var tvHelpOpen by mutableStateOf(false)
    var setupOpen by mutableStateOf(!prefs.onboarded)
    var pairOpen by mutableStateOf(false)
    var devKitOpen by mutableStateOf(false)
    var quickSettingsOpen by mutableStateOf(false)
    var hoverLabel by mutableStateOf<String?>(null)
    var folderOpenId by mutableStateOf<String?>(null)
    var folderItems by mutableStateOf<List<Shortcut>>(emptyList())

    var perf by mutableStateOf(prefs.performanceMode || prefs.safeMode)
    val safeMode: Boolean = prefs.safeMode
    val lastCrash: String? = prefs.lastCrash
    val lastCrashTrace: String? = prefs.lastCrashTrace
    var freeform by mutableStateOf(prefs.freeform)
    var clock24 by mutableStateOf(prefs.clock24)
    var vyomBrowser by mutableStateOf(prefs.vyomBrowser)
    var haptics by mutableStateOf(prefs.haptics)
    var sounds by mutableStateOf(prefs.sounds)
    var dockSize by mutableStateOf(prefs.dockSize)
    var desktopIconSize by mutableStateOf(prefs.desktopIconSize)
    var searchWidth by mutableStateOf(prefs.searchWidth)
    var searchHeight by mutableStateOf(prefs.searchHeight)
    var searchVertical by mutableStateOf(prefs.searchVertical)
    var clockSize by mutableStateOf(prefs.clockSize)
    var clockPosition by mutableStateOf(prefs.clockPosition)
    var wallpaperIndex by mutableStateOf(prefs.wallpaperIndex)
    var wallpaperUri by mutableStateOf(prefs.wallpaperUri)

    fun requestProfile(profileId: String) {
        if (profileId !in Prefs.PROFILE_IDS) return
        pendingProfile = profileId
        profilePinInput = ""
        profilePinDraft = ""
        profileGateError = ""
        profileNameDraft = prefs.profileName(profileId)
    }

    fun unlockPendingProfile() {
        if (prefs.hasProfilePin(pendingProfile) && !prefs.verifyProfilePin(pendingProfile, profilePinInput)) {
            profileGateError = "Incorrect PIN. Try again."
            profilePinInput = ""
            return
        }
        switchProfile(pendingProfile)
        profileGateOpen = false
        profileGateError = ""
        profilePinInput = ""
    }

    fun lockCurrentProfile() {
        pendingProfile = activeProfile
        profilePinInput = ""
        profilePinDraft = ""
        profileNameDraft = prefs.profileName(activeProfile)
        profileGateError = ""
        profileGateOpen = true
    }

    fun profileDisplayName(id: String): String = prefs.profileName(id)

    fun saveCurrentProfileDetails() {
        prefs.setProfileName(pendingProfile, profileNameDraft)
        if (profilePinDraft.isNotBlank()) {
            if (profilePinDraft.length < 4 || profilePinDraft.any { !it.isDigit() }) {
                profileGateError = "Use a numeric PIN with at least 4 digits."
                return
            }
            prefs.setProfilePin(pendingProfile, profilePinDraft)
            profilePinInput = profilePinDraft
            profilePinDraft = ""
        }
        profileGateError = "Profile details saved."
    }

    fun switchProfile(profileId: String) {
        if (profileId !in Prefs.PROFILE_IDS || profileId == activeProfile) return
        closeOverlays()
        prefs.activeProfile = profileId
        activeProfile = profileId
        dock = prefs.loadDock()
        desktop = prefs.loadDesktop()
        perf = prefs.performanceMode || prefs.safeMode
        freeform = prefs.freeform
        clock24 = prefs.clock24
        vyomBrowser = prefs.vyomBrowser
        haptics = prefs.haptics
        sounds = prefs.sounds
        dockSize = prefs.dockSize
        desktopIconSize = prefs.desktopIconSize
        searchWidth = prefs.searchWidth
        searchHeight = prefs.searchHeight
        searchVertical = prefs.searchVertical
        clockSize = prefs.clockSize
        clockPosition = prefs.clockPosition
        wallpaperIndex = prefs.wallpaperIndex
        wallpaperUri = prefs.wallpaperUri
        IconCache.clear()
    }

    fun refreshApps() {
        IconCache.clear()
        scope.launch { apps = withContext(Dispatchers.IO) { AppRepository.load(ctx) } }
    }

    fun open(s: Shortcut) {
        closeOverlays()
        when (s.id) {
            "setup:pair" -> { pairOpen = true; return }
            "setup:devkit" -> { devKitOpen = true; return }
            "setup:guide" -> { setupOpen = true; return }
        }
        if (s.pkg != null && s.url == null && s.action == null && s.shortcutId == null &&
            ctx.packageManager.getLaunchIntentForPackage(s.pkg) == null
        ) {
            devKitOpen = true   // for example Terminal when Termux is not installed yet
            return
        }
        if (s.id.startsWith("folder:")) {
            folderOpenId = s.id
            folderItems = prefs.loadFolder(s.id)
            return
        }
        Launcher.open(ctx, s, freeform, vyomBrowser)
    }

    fun closeOverlays() {
        quickSettingsOpen = false
        spotlightOpen = false
        launchpadOpen = false
        settingsOpen = false
        tvHelpOpen = false
        folderOpenId = null
        if (setupOpen) prefs.onboarded = true
        setupOpen = false
        pairOpen = false
        devKitOpen = false
    }

    fun openSetup() { closeOverlays(); setupOpen = true }
    fun openPair() { closeOverlays(); pairOpen = true }
    fun openDevKit() { closeOverlays(); devKitOpen = true }
    fun finishSetup() { prefs.onboarded = true; setupOpen = false }

    /** Opens the system power menu (restart / power off) through the Vyom Input service. */
    fun powerMenu() {
        val svc = InputBridge.service
        if (svc == null) {
            android.widget.Toast.makeText(ctx, "Turn on Vyom Input first (VYOM menu > Setup)", android.widget.Toast.LENGTH_LONG).show()
        } else {
            svc.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_POWER_DIALOG)
        }
    }

    fun toggleSpotlight() {
        val next = !spotlightOpen
        closeOverlays()
        spotlightOpen = next
    }

    fun openLaunchpad() { closeOverlays(); launchpadOpen = true }
    fun openSettings() { closeOverlays(); settingsOpen = true }

    // --- dock / desktop editing ---
    fun addToDock(s: Shortcut) {
        if (dock.none { it.id == s.id }) {
            dock = dock + s
            prefs.saveDock(dock)
        }
    }

    fun removeFromDock(id: String) {
        dock = dock.filterNot { it.id == id }
        prefs.saveDock(dock)
    }

    fun addToDesktop(s: Shortcut) {
        if (desktop.none { it.shortcut.id == s.id }) {
            val x = 120 + (desktop.size % 6) * 180
            val y = 560 + (desktop.size / 6) * 170
            desktop = desktop + DesktopItem(s, x, y)
            prefs.saveDesktop(desktop)
        }
    }

    fun removeFromDesktop(id: String) {
        if (id.startsWith("folder:")) prefs.removeFolder(id)
        desktop = desktop.filterNot { it.shortcut.id == id }
        prefs.saveDesktop(desktop)
    }

    // --- folders ---
    fun folders(): List<Shortcut> = desktop.map { it.shortcut }.filter { it.id.startsWith("folder:") }

    fun createFolder() {
        val n = folders().size + 1
        addToDesktop(Shortcut("folder:" + System.currentTimeMillis(), "Folder $n", glyph = "folder"))
    }

    fun addToFolder(folderId: String, s: Shortcut) {
        val list = prefs.loadFolder(folderId)
        if (list.none { it.id == s.id }) prefs.saveFolder(folderId, list + s)
        android.widget.Toast.makeText(ctx, "Added to folder", android.widget.Toast.LENGTH_SHORT).show()
    }

    fun removeFromFolder(folderId: String, id: String) {
        val list = prefs.loadFolder(folderId).filterNot { it.id == id }
        prefs.saveFolder(folderId, list)
        folderItems = list
    }

    fun deleteFolder(id: String) {
        removeFromDesktop(id)
        folderOpenId = null
    }

    fun moveDesktop(id: String, x: Int, y: Int) {
        desktop = desktop.map { if (it.shortcut.id == id) it.copy(x = x, y = y) else it }
        prefs.saveDesktop(desktop)
    }

    /** Picks up shortcuts pinned from other apps (e.g. Chrome "Add to Home screen"). */
    fun reloadLayout() {
        dock = prefs.loadDock()
        desktop = prefs.loadDesktop()
    }

    fun addDevTools() {
        val tools = listOf(
            Shortcut("gemini", "Gemini", url = "https://gemini.google.com", glyph = "spark", webApp = true),
            Shortcut("google-flow", "Google Flow", url = "https://labs.google/fx/tools/flow", glyph = "spark", webApp = true),
            Shortcut("google-ai-studio", "Google AI Studio", url = "https://aistudio.google.com", glyph = "spark", webApp = true),
            Shortcut("grok", "Grok", url = "https://grok.com", glyph = "chat", webApp = true),
            Shortcut("claude", "Claude", url = "https://claude.ai", glyph = "chat", webApp = true),
            Shortcut("chatgpt", "ChatGPT", url = "https://chatgpt.com", glyph = "chat", webApp = true),
            Shortcut("claude-code", "Claude Code", url = "https://claude.ai/code", glyph = "spark", webApp = true),
            Shortcut("codex", "Codex", url = "https://chatgpt.com/codex", glyph = "bolt", webApp = true),
            Shortcut("vercel", "Vercel", url = "https://vercel.com/dashboard", glyph = "code", webApp = true),
            Shortcut("netlify", "Netlify", url = "https://app.netlify.com", glyph = "code", webApp = true),
            Shortcut("replit", "Replit", url = "https://replit.com", glyph = "code", webApp = true),
            Shortcut("firebase", "Firebase", url = "https://firebase.google.com", glyph = "database", webApp = true),
            Shortcut("github", "GitHub", url = "https://github.com", glyph = "globe", webApp = true),
            Shortcut("vscode", "VS Code", url = "https://vscode.dev", glyph = "code", webApp = true),
            Shortcut("codespaces", "Codespaces", url = "https://github.com/codespaces", glyph = "code", webApp = true),
            Shortcut("notion", "Notion", url = "https://www.notion.so", glyph = "file", webApp = true),
            Shortcut("canva", "Canva", url = "https://www.canva.com", glyph = "image", webApp = true)
        )
        tools.forEach { addToDesktop(it) }
        android.widget.Toast.makeText(ctx, "AI and developer shortcuts added to this branch desktop", android.widget.Toast.LENGTH_SHORT).show()
    }
    fun resetLayout() {
        prefs.resetLayout()
        dock = prefs.loadDock()
        desktop = prefs.loadDesktop()
    }

    // --- settings ---
    fun updatePerf(v: Boolean) { perf = v; prefs.performanceMode = v }
    fun updateFreeform(v: Boolean) { freeform = v; prefs.freeform = v }
    fun updateClock24(v: Boolean) { clock24 = v; prefs.clock24 = v }
    fun updateVyomBrowser(v: Boolean) { vyomBrowser = v; prefs.vyomBrowser = v }
    fun updateHaptics(v: Boolean) { haptics = v; prefs.haptics = v }
    fun updateSounds(v: Boolean) { sounds = v; prefs.sounds = v }
    fun updateDockSize(v: Int) { dockSize = v; prefs.dockSize = v }
    fun updateDesktopIconSize(v: Int) { desktopIconSize = v.coerceIn(44,104); prefs.desktopIconSize = desktopIconSize }
    fun updateSearchWidth(v: Int) { searchWidth = v.coerceIn(30,95); prefs.searchWidth = searchWidth }
    fun updateSearchHeight(v: Int) { searchHeight = v.coerceIn(42,96); prefs.searchHeight = searchHeight }
    fun updateSearchVertical(v: Int) { searchVertical = v.coerceIn(10,90); prefs.searchVertical = searchVertical }
    fun updateClockSize(v: Int) { clockSize = v.coerceIn(32,112); prefs.clockSize = clockSize }
    fun updateClockPosition(v: Int) { clockPosition = v.coerceIn(0,3); prefs.clockPosition = clockPosition }
    fun updateWallpaperIndex(i: Int) {
        wallpaperIndex = i; wallpaperUri = null
        prefs.wallpaperIndex = i; prefs.wallpaperUri = null
    }
    fun updateWallpaperUri(u: String) { wallpaperUri = u; prefs.wallpaperUri = u }

    // --- TV mode: open the original TV home without changing the default home app ---
    fun switchToTvMode() {
        closeOverlays()
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val other = ctx.packageManager.queryIntentActivities(home, 0)
            .firstOrNull { it.activityInfo.packageName != ctx.packageName }
        if (other == null) {
            tvHelpOpen = true
            return
        }
        try {
            ctx.startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_HOME)
                    .setClassName(other.activityInfo.packageName, other.activityInfo.name)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            tvHelpOpen = true
        }
    }
}
