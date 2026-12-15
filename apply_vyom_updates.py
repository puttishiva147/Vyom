from pathlib import Path
import base64, io, zipfile

root = Path("Vyom")
def patch(rel, old, new):
    p = root / rel
    s = p.read_text()
    if old not in s:
        if new in s:
            return
        raise SystemExit("Patch context missing: " + rel + " :: " + old[:80])
    p.write_text(s.replace(old, new, 1))

patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()
""", """    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()

    var activeBranch: String
        get() = sp.getString("active_branch", "branch-1") ?: "branch-1"
        set(v) = sp.edit().putString("active_branch", v).apply()

    private fun branchKey(base: String, branch: String) =
        if (branch == "branch-1") base else "$base:$branch"
""")
patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """    fun loadDock(): List<Shortcut> =
        sp.getString("dock", null)
""", """    fun loadDock(branch: String = activeBranch): List<Shortcut> =
        sp.getString(branchKey("dock", branch), null)
""")
patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """    fun saveDock(list: List<Shortcut>) {
        val arr = JSONArray()
        list.forEach { arr.put(toJson(it)) }
        sp.edit().putString("dock", arr.toString()).apply()
    }
""", """    fun saveDock(list: List<Shortcut>, branch: String = activeBranch) {
        val arr = JSONArray()
        list.forEach { arr.put(toJson(it)) }
        sp.edit().putString(branchKey("dock", branch), arr.toString()).apply()
    }
""")
patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """    fun loadDesktop(): List<DesktopItem> =
        sp.getString("desktop", null)
""", """    fun loadDesktop(branch: String = activeBranch): List<DesktopItem> =
        sp.getString(branchKey("desktop", branch), null)
""")
patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """    fun saveDesktop(list: List<DesktopItem>) {
""", """    fun saveDesktop(list: List<DesktopItem>, branch: String = activeBranch) {
""")
patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """        sp.edit().putString("desktop", arr.toString()).apply()
""", """        sp.edit().putString(branchKey("desktop", branch), arr.toString()).apply()
""")
patch("app/src/main/java/com/shiva/vyom/data/Prefs.kt", """        list.forEach { arr.put(toJson(it)) }
        list.forEach { arr.put(toJson(it)) }
        sp.edit().putString("f:$id", arr.toString()).apply()
""", """        list.forEach { arr.put(toJson(it)) }
        sp.edit().putString("f:$id", arr.toString()).apply()
""")

patch("app/src/main/java/com/shiva/vyom/DesktopState.kt", """    var apps by mutableStateOf<List<Shortcut>>(emptyList())
    var dock by mutableStateOf(prefs.loadDock())
    var desktop by mutableStateOf(prefs.loadDesktop())
""", """    var apps by mutableStateOf<List<Shortcut>>(emptyList())
    val branches = listOf("branch-1", "branch-2", "branch-3")
    var activeBranch by mutableStateOf(prefs.activeBranch)
    var dock by mutableStateOf(prefs.loadDock(activeBranch))
    var desktop by mutableStateOf(prefs.loadDesktop(activeBranch))

    fun switchBranch(branch: String) {
        if (branch !in branches || branch == activeBranch) return
        prefs.saveDock(dock, activeBranch)
        prefs.saveDesktop(desktop, activeBranch)
        activeBranch = branch
        prefs.activeBranch = branch
        dock = prefs.loadDock(branch)
        desktop = prefs.loadDesktop(branch)
        closeOverlays()
    }
""")
patch("app/src/main/java/com/shiva/vyom/DesktopState.kt", """        dock = prefs.loadDock()
        desktop = prefs.loadDesktop()
""", """        dock = prefs.loadDock(activeBranch)
        desktop = prefs.loadDesktop(activeBranch)
""")
patch("app/src/main/java/com/shiva/vyom/DesktopState.kt", """            Shortcut("claude-code", "Claude Code", url = "https://claude.ai/code", glyph = "spark"),
            Shortcut("codex", "Codex", url = "https://chatgpt.com/codex", glyph = "bolt"),
            Shortcut("vscode", "VS Code", url = "https://vscode.dev", glyph = "code"),
            Shortcut("codespaces", "Codespaces", url = "https://github.com/codespaces", glyph = "code"),
            Shortcut("github", "GitHub", url = "https://github.com", glyph = "globe")
""", """            Shortcut("android-studio", "Android Studio (PC)", url = "https://developer.android.com/studio", glyph = "code", webApp = true),
            Shortcut("claude-code", "Claude Code", url = "https://claude.ai/code", glyph = "spark", webApp = true),
            Shortcut("codex", "Codex", url = "https://chatgpt.com/codex", glyph = "bolt", webApp = true),
            Shortcut("vscode", "VS Code", url = "https://vscode.dev", glyph = "code", webApp = true),
            Shortcut("codespaces", "GitHub Codespaces", url = "https://github.com/codespaces", glyph = "code", webApp = true),
            Shortcut("github", "GitHub", url = "https://github.com", glyph = "globe", webApp = true),
            Shortcut("replit", "Replit", url = "https://replit.com", glyph = "terminal", webApp = true)
""")

patch("app/src/main/java/com/shiva/vyom/VyomInputService.kt", """    private fun enter() {
        val node = focusedInput()
        if (node != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)) return
        }
        if (Build.VERSION.SDK_INT >= 33) performGlobalAction(GLOBAL_ACTION_DPAD_CENTER)
    }

    private fun key(k: String) {
        when (k) {
            "backspace" -> backspace()
            "enter" -> enter()
            "up", "down", "left", "right", "ok" -> {
                if (Build.VERSION.SDK_INT >= 33) {
                    val action = when (k) {
                        "up" -> GLOBAL_ACTION_DPAD_UP
                        "down" -> GLOBAL_ACTION_DPAD_DOWN
                        "left" -> GLOBAL_ACTION_DPAD_LEFT
                        "right" -> GLOBAL_ACTION_DPAD_RIGHT
                        else -> GLOBAL_ACTION_DPAD_CENTER
                    }
                    performGlobalAction(action)
                } else {
                    Toast.makeText(this, "Arrow keys need Android 13+", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
""", """    private fun enter() {
        val node = focusedInput()
        if (node != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)) return
        }
        key("ok")
    }

    private fun focusedNode(): AccessibilityNodeInfo? {
        val root = rootInActiveWindow ?: return null
        return root.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
            ?: root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
    }

    private fun key(k: String) {
        when (k) {
            "backspace" -> backspace()
            "enter" -> enter()
            "ok" -> {
                val node = focusedNode()
                if (node?.isClickable == true && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                if (Build.VERSION.SDK_INT >= 33 && performGlobalAction(GLOBAL_ACTION_DPAD_CENTER)) return
                tap(45)
            }
            "up", "down", "left", "right" -> {
                if (Build.VERSION.SDK_INT >= 33) {
                    val action = when (k) {
                        "up" -> GLOBAL_ACTION_DPAD_UP
                        "down" -> GLOBAL_ACTION_DPAD_DOWN
                        "left" -> GLOBAL_ACTION_DPAD_LEFT
                        else -> GLOBAL_ACTION_DPAD_RIGHT
                    }
                    if (performGlobalAction(action)) return
                }
                val root = rootInActiveWindow
                val current = focusedNode() ?: root
                val direction = when (k) {
                    "up" -> View.FOCUS_UP
                    "down" -> View.FOCUS_DOWN
                    "left" -> View.FOCUS_LEFT
                    else -> View.FOCUS_RIGHT
                }
                val next = current?.focusSearch(direction)
                if (next != null) {
                    if (!next.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS))
                        next.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                } else {
                    val step = 48f * resources.displayMetrics.density
                    moveCursor(if (k == "left") -step else if (k == "right") step else 0f,
                        if (k == "up") -step else if (k == "down") step else 0f)
                }
            }
        }
    }
""")
patch("app/src/main/java/com/shiva/vyom/system/RemotePage.kt", """  if(['up','down','left','right','ok'].indexOf(k)>=0&&api&&api<33){toast('Arrow keys need Android 13+ on the TV');return;}
""", "")

patch("app/src/main/java/com/shiva/vyom/system/Launcher.kt", """        val pm = ctx.packageManager
        var intent: Intent? = s.pkg?.let { pm.getLaunchIntentForPackage(it) }
""", """        val pm = ctx.packageManager
        var intent: Intent? = s.pkg?.let { packageName ->
            pm.getLaunchIntentForPackage(packageName) ?: run {
                listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
                    .firstNotNullOfOrNull { category ->
                        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category), 0)
                            .firstOrNull { it.activityInfo.packageName == packageName }
                            ?.activityInfo?.let { Intent(Intent.ACTION_MAIN).addCategory(category).setClassName(packageName, it.name) }
                    }
            }
        }
""")

# Slightly denser app glyphs; retain the existing dotted VYOM identity.
p = root / "app/src/main/java/com/shiva/vyom/ui/DotMatrix.kt"
s = p.read_text().replace("pitch * 0.30f, ghost = Color(0xFF19191C)", "pitch * 0.40f, ghost = Color(0xFF19191C)")
p.write_text(s)

# Compact search bar and dock on narrow displays.
p = root / "app/src/main/java/com/shiva/vyom/ui/Desktop.kt"
s = p.read_text()
s = s.replace("import androidx.compose.foundation.layout.width\n", "import androidx.compose.foundation.layout.width\nimport androidx.compose.foundation.layout.widthIn\n")
s = s.replace(".width(560.dp)\n            .height(58.dp)", ".widthIn(max = 560.dp)\n            .fillMaxWidth(0.72f)\n            .height(58.dp)")
s = s.replace("HeroClock(state, Modifier.padding(start = 56.dp, top = 96.dp))", "HeroClock(state, Modifier.padding(start = 32.dp, top = 64.dp))")
p.write_text(s)
p = root / "app/src/main/java/com/shiva/vyom/ui/Dock.kt"
s = p.read_text()
s = s.replace("import androidx.compose.foundation.layout.width\n", "import androidx.compose.foundation.layout.width\nimport androidx.compose.foundation.horizontalScroll\nimport androidx.compose.foundation.rememberScrollState\n")
s = s.replace(".background(Vx.Panel, shape)\n                .border(1.dp, Vx.Edge, shape)", ".horizontalScroll(rememberScrollState())\n                .background(Vx.Panel, shape)\n                .border(1.dp, Vx.Edge, shape)", 1)
p.write_text(s)

# Developer destinations are web shortcuts; Android Studio is explicitly labelled as a PC IDE.
p = root / "app/src/main/java/com/shiva/vyom/ui/StartPage.kt"
s = p.read_text().replace('<a href="https://github.com/codespaces">Codespaces</a>\n<a href="https://github.com">GitHub</a>',
    '<a href="https://github.com/codespaces">Codespaces</a>\n<a href="https://developer.android.com/studio">Android Studio (PC)</a>\n<a href="https://replit.com">Replit</a>\n<a href="https://github.com">GitHub</a>')
p.write_text(s)

# Branch switcher in the existing top bar.
patch("app/src/main/java/com/shiva/vyom/ui/MenuBar.kt", """    var menu by remember { mutableStateOf(false) }
""", """    var menu by remember { mutableStateOf(false) }
    var branchMenu by remember { mutableStateOf(false) }
""")
patch("app/src/main/java/com/shiva/vyom/ui/MenuBar.kt", """        Spacer(Modifier.weight(1f))
        val parts = buildList {
""", """        Box {
            Text(
                state.activeBranch.replace("-", " ").uppercase(),
                color = Vx.Ivory, fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier.clickable { branchMenu = true }.padding(horizontal = 12.dp, vertical = 6.dp)
            )
            DropdownMenu(branchMenu, { branchMenu = false }) {
                state.branches.forEachIndexed { index, branch ->
                    DropdownMenuItem(
                        text = { Text("Branch ${index + 1}${if (branch == state.activeBranch) "  • Active" else ""}") },
                        onClick = { branchMenu = false; state.switchBranch(branch) }
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        val parts = buildList {
""")

# Accessibility is a protected Android setting: explain it and ask before opening Settings.
patch("app/src/main/java/com/shiva/vyom/ui/Setup.kt", """import android.content.Context
""", """import android.app.AlertDialog
import android.content.Context
""")
patch("app/src/main/java/com/shiva/vyom/ui/Setup.kt", """private fun openSystem(ctx: Context, action: String, failMsg: String) {
""", """private fun requestVyomInput(ctx: Context) {
    AlertDialog.Builder(ctx)
        .setTitle("Allow Vyom Input")
        .setMessage("Android requires you to enable Vyom Input in Accessibility settings. This lets the remote send taps, navigation and text to this device. Nothing is enabled without your approval.")
        .setNegativeButton("Not now", null)
        .setPositiveButton("Open settings") { _, _ ->
            openSystem(ctx, Settings.ACTION_ACCESSIBILITY_SETTINGS, "Open Settings > Accessibility and enable Vyom Input.")
        }
        .show()
}

private fun openSystem(ctx: Context, action: String, failMsg: String) {
""")
patch("app/src/main/java/com/shiva/vyom/ui/Setup.kt", """                ) { openSystem(ctx, Settings.ACTION_ACCESSIBILITY_SETTINGS, "Open Settings > Accessibility on the TV.") }
""", """                ) { requestVyomInput(ctx) }
""")
patch("app/src/main/java/com/shiva/vyom/ui/Setup.kt", """                            Button(onClick = {
                                openSystem(ctx, Settings.ACTION_ACCESSIBILITY_SETTINGS, "Open Settings > Accessibility on the TV.")
                            }) { Text("Turn on") }
""", """                            Button(onClick = { requestVyomInput(ctx) }) { Text("Turn on") }
""")
patch("app/src/main/java/com/shiva/vyom/ui/Setup.kt", """import androidx.compose.foundation.layout.width
""", """import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
""")
for oldw,neww in [("Modifier.width(720.dp).popIn(state)","Modifier.fillMaxWidth(0.94f).widthIn(max = 720.dp).popIn(state)"),("Modifier.width(820.dp).popIn(state)","Modifier.fillMaxWidth(0.94f).widthIn(max = 820.dp).popIn(state)"),("Modifier.width(760.dp).popIn(state)","Modifier.fillMaxWidth(0.94f).widthIn(max = 760.dp).popIn(state)")]:
    p = root / "app/src/main/java/com/shiva/vyom/ui/Setup.kt"
    t = p.read_text()
    if oldw in t: p.write_text(t.replace(oldw,neww,1))
# Smaller QR and setup content on compact screens.
p = root / "app/src/main/java/com/shiva/vyom/ui/Setup.kt"
t = p.read_text().replace("QrCode(url, 280.dp)", "QrCode(url, 160.dp)").replace("QrCode(url, 240.dp)", "QrCode(url, 180.dp)").replace("Modifier.size(240.dp)", "Modifier.size(180.dp)")
p.write_text(t)

# Persist all patched source back into the base64 ZIP consumed by the build workflow.
bundle = Path("Vyom-final.zip")
with zipfile.ZipFile(bundle, "r") as src:
    entries = [(info, src.read(info.filename) if not info.is_dir() else b"") for info in src.infolist()]
out = io.BytesIO()
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as dst:
    for info, data in entries:
        rel = info.filename.removeprefix("Vyom/")
        if rel and (root / rel).is_file():
            data = (root / rel).read_bytes()
        dst.writestr(info, data)
Path("vyom-bundle.txt").write_text(base64.b64encode(out.getvalue()).decode("ascii") + "\n")
print("Applied VYOM branch workspaces, TV app launch fallback, remote OK/D-pad fallback, compact layout, denser icons and developer shortcuts.")
