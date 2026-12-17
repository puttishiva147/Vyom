package com.shiva.vyom.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shiva.vyom.R
import com.shiva.vyom.DesktopState
import com.shiva.vyom.data.Shortcut

// ---------------------------------------------------------------- Spotlight

@Composable
fun Spotlight(state: DesktopState) {
    val fb = rememberFeedback(state)
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val results = remember(query, state.apps) {
        if (query.isBlank()) emptyList()
        else state.apps.filter { it.label.contains(query.trim(), ignoreCase = true) }.take(6)
    }
    val webTarget = remember(query) { webShortcut(query.trim()) }

    fun runTop() {
        val q = query.trim()
        if (q.isEmpty()) return
        val top = results.firstOrNull()
        if (top != null) state.open(top) else webTarget?.let { state.open(it) }
    }

    LaunchedEffect(Unit) { focus.requestFocus() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                state.spotlightOpen = false
            }
    ) {
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 120.dp)
                .fillMaxWidth(0.94f)
                .popIn(state)
                .background(Vx.Panel, RoundedCornerShape(18.dp))
                .border(1.dp, Vx.Edge, RoundedCornerShape(18.dp))
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {}
                .padding(14.dp)
        ) {
            Box(Modifier.fillMaxWidth().padding(start = 36.dp, top = 8.dp, bottom = 8.dp, end = 8.dp)) {
                Text(">", color = Vx.Ember, fontSize = 20.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.offset(x = (-28).dp))
                if (query.isEmpty()) Text("search apps, files, the web", color = Vx.Dim, fontSize = 20.sp, fontFamily = FontFamily.Monospace)
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Vx.Ivory, fontSize = 20.sp, fontFamily = FontFamily.Monospace),
                    cursorBrush = SolidColor(Vx.Ivory),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runTop() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus)
                )
            }
            results.forEach { app ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { fb.tap(); state.open(app) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShortcutIcon(app, 32.dp)
                    Text(app.label, color = Vx.Ivory, fontSize = 16.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(start = 12.dp))
                }
            }
            webTarget?.let { w ->
                Text(
                    w.label,
                    color = Vx.Ember,
                    fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth().clickable { state.open(w) }.padding(8.dp)
                )
            }
        }
    }
}

private val siteRegex = Regex("^[\\w-]+(\\.[\\w-]+)+(/\\S*)?$")

private fun webShortcut(q: String): Shortcut? {
    if (q.isEmpty()) return null
    return if (siteRegex.matches(q)) {
        Shortcut("web:site", "Open $q", url = "https://$q")
    } else {
        Shortcut("web:search", "Search the web for \"$q\"", url = "https://www.google.com/search?q=" + Uri.encode(q))
    }
}

// ---------------------------------------------------------------- Launchpad

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Launchpad(state: DesktopState) {
    val fb = rememberFeedback(state)
    var query by remember { mutableStateOf("") }
    val visibleApps = remember(query, state.apps) {
        if (query.isBlank()) state.apps else state.apps.filter { it.label.contains(query.trim(), true) || it.pkg?.contains(query.trim(), true) == true }
    }
    Box(
        Modifier.fillMaxSize().background(Vx.Graphite.copy(alpha = 0.97f))
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { state.launchpadOpen = false }
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp)
                .background(Vx.Panel, RoundedCornerShape(20.dp)).border(1.dp, Vx.Edge, RoundedCornerShape(20.dp))
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {}
                .padding(22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Explore Apps", color = Vx.Ivory, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("${state.apps.size} launchable apps found on this device", color = Vx.Dim, fontSize = 12.sp)
                }
                OutlinedButton(onClick = { state.refreshApps() }) { Text("Refresh") }
                OutlinedButton(onClick = { state.launchpadOpen = false }) { Text("Close") }
            }
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = Vx.Ivory, fontSize = 15.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = SolidColor(Vx.Ivory),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp)
                    .background(Vx.Graphite, RoundedCornerShape(10.dp)).border(1.dp, Vx.Edge, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            )
            if (visibleApps.isEmpty()) {
                Text(if (state.apps.isEmpty()) "No launchable apps found. Tap Refresh to scan again." else "No apps match ‘$query’.", color = Vx.Dim, modifier = Modifier.padding(18.dp))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(112.dp),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleApps, key = { it.id }) { app ->
                        var menu by remember { mutableStateOf(false) }
                        val appFocus = remember(app.id) { MutableInteractionSource() }
                        val appFocused by appFocus.collectIsFocusedAsState()
                        Column(
                            Modifier.fillMaxWidth()
                                .background(if (appFocused) Vx.Ghost else Color.Transparent, RoundedCornerShape(12.dp))
                                .border(if (appFocused) 2.dp else 1.dp, if (appFocused) Vx.Ember else Color.Transparent, RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    interactionSource = appFocus,
                                    indication = null,
                                    onClick = { fb.tap(); state.open(app) },
                                    onLongClick = { fb.heavy(); menu = true }
                                ).focusable(interactionSource = appFocus)
                                    .secondaryClick { menu = true }.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(Modifier.size(76.dp).background(Vx.Ghost, RoundedCornerShape(18.dp)).border(1.dp, Vx.Edge, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                                ShortcutIcon(app, 48.dp)
                            }
                            Text(app.label, color = Vx.Ivory, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 7.dp))
                            DropdownMenu(menu, { menu = false }) {
                                DropdownMenuItem(text = { Text("Open") }, onClick = { menu = false; state.open(app) })
                                DropdownMenuItem(text = { Text("Add to dock") }, onClick = { menu = false; state.addToDock(app) })
                                DropdownMenuItem(text = { Text("Add to desktop") }, onClick = { menu = false; state.addToDesktop(app) })
                                state.folders().forEach { folder -> DropdownMenuItem(text = { Text("Add to ${folder.label}") }, onClick = { menu = false; state.addToFolder(folder.id, app) }) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Settings

@Composable
fun SettingsPanel(state: DesktopState) {
    val ctx = LocalContext.current
    var section by remember { mutableStateOf("General") }
    val sections = listOf("General", "Desktop", "Appearance", "Controls", "About")
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            state.updateWallpaperUri(uri.toString())
        }
    }
    Dialog(
        onDismissRequest = { state.settingsOpen = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(0.dp),
            color = Vx.Panel,
            modifier = Modifier.fillMaxSize().popIn(state)
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Settings", color = Vx.Ivory, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("${state.activeProfile.replace("_", " ").uppercase()}  ·  Preferences are saved separately per branch", color = Vx.Dim, fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { state.settingsOpen = false }) { Text("Close") }
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.width(92.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sections.forEach { item ->
                            val selected = section == item
                            Text(
                                item,
                                color = if (selected) Vx.Ivory else Vx.Dim,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.fillMaxWidth()
                                    .background(if (selected) Vx.Ghost else Color.Transparent, RoundedCornerShape(9.dp))
                                    .clickable { section = item }
                                    .padding(horizontal = 12.dp, vertical = 13.dp)
                            )
                        }
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(Vx.Edge))
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (section) {
                            "General" -> {
                                Text("System behaviour", color = Vx.Ivory, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                if (state.safeMode) Text("Safe mode is on after repeated crashes. Animations are temporarily disabled.", color = Vx.Ember, fontSize = 12.sp)
                                state.lastCrash?.let { Text("Last problem: $it", color = Vx.Dim, fontSize = 11.sp, fontFamily = FontFamily.Monospace) }
                                SwitchRow("Performance mode (reduce animations)", state.perf) { state.updatePerf(it) }
                                SwitchRow("Open apps in floating windows (device support required)", state.freeform) { state.updateFreeform(it) }
                                SwitchRow("Open web links in VYOM Browser", state.vyomBrowser) { state.updateVyomBrowser(it) }
                                SwitchRow("24-hour clock", state.clock24) { state.updateClock24(it) }
                            }
                            "Desktop" -> {
                                Text("Desktop layout", color = Vx.Ivory, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                Text("Dock icon size: ${state.dockSize} dp", color = Vx.Dim)
                                Slider(value = state.dockSize.toFloat(), onValueChange = { state.updateDockSize(it.toInt()) }, valueRange = 40f..96f)
                                Text("Desktop icon size: ${state.desktopIconSize} dp", color = Vx.Dim)
                                Slider(value = state.desktopIconSize.toFloat(), onValueChange = { state.updateDesktopIconSize(it.toInt()) }, valueRange = 44f..104f)
                                Text("Search bar width: ${state.searchWidth}%  ·  Height: ${state.searchHeight} dp", color = Vx.Dim)
                                Slider(value = state.searchWidth.toFloat(), onValueChange = { state.updateSearchWidth(it.toInt()) }, valueRange = 30f..95f)
                                Slider(value = state.searchHeight.toFloat(), onValueChange = { state.updateSearchHeight(it.toInt()) }, valueRange = 42f..96f)
                                Text("Search bar vertical position: ${state.searchVertical}%", color = Vx.Dim)
                                Slider(value = state.searchVertical.toFloat(), onValueChange = { state.updateSearchVertical(it.toInt()) }, valueRange = 10f..90f)
                                Text("Clock size: ${state.clockSize} dp  ·  Position: ${state.clockPosition}", color = Vx.Dim)
                                Slider(value = state.clockSize.toFloat(), onValueChange = { state.updateClockSize(it.toInt()) }, valueRange = 32f..112f)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Top left", "Top right", "Bottom left", "Bottom right").forEachIndexed { i, label ->
                                        OutlinedButton(onClick = { state.updateClockPosition(i) }) { Text(if (state.clockPosition == i) "✓ $label" else label) }
                                    }
                                }
                                OutlinedButton(onClick = { state.createFolder() }, modifier = Modifier.fillMaxWidth()) { Text("Create desktop folder") }
                                OutlinedButton(onClick = { state.addDevTools() }, modifier = Modifier.fillMaxWidth()) { Text("Add AI & developer shortcuts to desktop") }
                                OutlinedButton(onClick = { state.resetLayout() }, modifier = Modifier.fillMaxWidth()) { Text("Reset this branch layout") }
                                Text("Each branch keeps its own desktop icons, folders and dock.", color = Vx.Dim, fontSize = 12.sp)
                            }
                            "Appearance" -> {
                                Text("Wallpaper", color = Vx.Ivory, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Dots", "Plain", "Lines").forEachIndexed { index, label ->
                                        OutlinedButton(onClick = { state.updateWallpaperIndex(index) }) { Text(if (state.wallpaperUri == null && state.wallpaperIndex == index) "✓ $label" else label) }
                                    }
                                }
                                Button(onClick = {
                                    try { picker.launch(arrayOf("image/*")) }
                                    catch (_: ActivityNotFoundException) { android.widget.Toast.makeText(ctx, "No file picker available", android.widget.Toast.LENGTH_SHORT).show() }
                                }, modifier = Modifier.fillMaxWidth()) { Text("Choose wallpaper image") }
                                Text("Wallpaper is stored independently for each branch.", color = Vx.Dim, fontSize = 12.sp)
                            }
                            "Controls" -> {
                                Text("Interaction", color = Vx.Ivory, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                SwitchRow("Haptic feedback", state.haptics) { state.updateHaptics(it) }
                                SwitchRow("Click sounds", state.sounds) { state.updateSounds(it) }
                                Text("Haptics require a vibration motor. Click sounds may also depend on Android touch-sound settings.", color = Vx.Dim, fontSize = 12.sp)
                            }
                            else -> {
                                Text("VYOM", color = Vx.Ivory, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text("A desktop environment for Android and TV.", color = Vx.Dim)
                                Text("From", color = Vx.Ivory, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Image(
                                    painter = painterResource(R.drawable.stg_primary_monogram),
                                    contentDescription = "STG",
                                    modifier = Modifier.size(width = 72.dp, height = 43.dp)
                                )
                                Text("Version 1.0 · Branch-based personal workspaces", color = Vx.Dim, fontSize = 11.sp)
                                Text("Installed apps are discovered through Android's launcher and package visibility APIs.", color = Vx.Dim, fontSize = 12.sp)
                                if (state.safeMode) Text("Safe mode active", color = Vx.Ember)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Vx.Ivory, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// ---------------------------------------------------------------- TV mode / default home help

@Composable
fun TvModeHelp(state: DesktopState) {
    val ctx = LocalContext.current
    Dialog(
        onDismissRequest = { state.tvHelpOpen = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = Vx.Panel, modifier = Modifier.fillMaxWidth(0.94f).popIn(state)) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Make this your home screen", color = Vx.Ivory, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Many Google TVs keep their own launcher as default. If pressing Home does not open this " +
                        "desktop, run this once from a computer with USB/Wi-Fi debugging enabled:",
                    color = Vx.Ivory
                )
                Text(
                    "adb shell cmd package set-home-activity com.shiva.vyom/.MainActivity",
                    color = Vx.Ember,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                )
                Text(
                    "To go back to the normal TV home, use \"Switch to TV mode\" in the top menu, or pick another " +
                        "launcher in the TV's Home app settings.",
                    color = Vx.Ivory
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        try {
                            ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(ctx, "Home settings not available on this TV", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("Open Home settings") }
                    Button(onClick = { state.tvHelpOpen = false }) { Text("Close") }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Folder

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderDialog(state: DesktopState) {
    val id = state.folderOpenId ?: return
    val fb = rememberFeedback(state)
    val name = state.desktop.firstOrNull { it.shortcut.id == id }?.shortcut?.label ?: "Folder"
    Dialog(
        onDismissRequest = { state.folderOpenId = null },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = Vx.Panel, modifier = Modifier.fillMaxWidth(0.94f).popIn(state)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(name.uppercase(), color = Vx.Ivory, fontSize = 16.sp, fontFamily = FontFamily.Monospace, letterSpacing = 3.sp)
                if (state.folderItems.isEmpty()) {
                    Text(
                        "Empty. Long-press an app in Launchpad or the dock and choose \"Add to folder\".",
                        color = Vx.Dim, fontSize = 13.sp, fontFamily = FontFamily.Monospace
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(100.dp),
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.folderItems, key = { it.id }) { app ->
                        var menu by remember { mutableStateOf(false) }
                        Box {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = { fb.tap(); state.open(app) },
                                        onLongClick = { fb.heavy(); menu = true }
                                    )
                                    .secondaryClick { menu = true }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ShortcutIcon(app, 56.dp)
                                Text(
                                    app.label,
                                    color = Vx.Ivory,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            DropdownMenu(menu, { menu = false }) {
                                DropdownMenuItem(text = { Text("Open") }, onClick = { menu = false; state.open(app) })
                                DropdownMenuItem(text = { Text("Remove from folder") }, onClick = { menu = false; state.removeFromFolder(id, app.id) })
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { state.deleteFolder(id) }) { Text("Delete folder") }
                    Button(onClick = { state.folderOpenId = null }) { Text("Close") }
                }
            }
        }
    }
}


@Composable
fun ProfileGate(state: DesktopState) {
    val firstBranchFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstBranchFocus.requestFocus() }
    Dialog(onDismissRequest = { }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = RoundedCornerShape(22.dp), color = Vx.Panel, modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 680.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("CHOOSE YOUR WORKSPACE", color = Vx.Ivory, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Use the remote arrows to move between branches. Press OK to select.", color = Vx.Dim, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("branch_1", "branch_2", "branch_3").forEachIndexed { index, id ->
                        val selected = state.pendingProfile == id
                        val branchInteraction = remember(id) { MutableInteractionSource() }
                        val branchFocused by branchInteraction.collectIsFocusedAsState()
                        val branchModifier = Modifier.weight(1f)
                            .then(if (index == 0) Modifier.focusRequester(firstBranchFocus) else Modifier)
                            .background(if (selected) Vx.Ghost else Vx.Graphite, RoundedCornerShape(14.dp))
                            .border(if (branchFocused || selected) 2.dp else 1.dp, if (branchFocused) Vx.Ivory else if (selected) Vx.Ember else Vx.Edge, RoundedCornerShape(14.dp))
                            .clickable(interactionSource = branchInteraction, indication = null) { state.requestProfile(id) }
                            .focusable(interactionSource = branchInteraction)
                            .padding(vertical = 14.dp, horizontal = 6.dp)
                        Column(
                            branchModifier,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(Modifier.size(48.dp).background(if (index == 0) Vx.Ember else Vx.Edge, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                                Text(state.profileDisplayName(id).take(1).uppercase(), color = Vx.Ivory, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(state.profileDisplayName(id), color = Vx.Ivory, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2)
                            Text(if (selected) "SELECTED" else "CHOOSE", color = Vx.Dim, fontSize = 9.sp)
                        }
                    }
                }
                Text("Profile name", color = Vx.Ivory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                BasicTextField(
                    value = state.profileNameDraft,
                    onValueChange = { state.profileNameDraft = it.take(24) },
                    singleLine = true,
                    textStyle = TextStyle(color = Vx.Ivory, fontSize = 15.sp, fontFamily = FontFamily.Monospace),
                    cursorBrush = SolidColor(Vx.Ivory),
                    modifier = Modifier.fillMaxWidth().background(Vx.Graphite, RoundedCornerShape(9.dp)).border(1.dp, Vx.Edge, RoundedCornerShape(9.dp)).padding(13.dp).focusable()
                )
                Text("PIN (optional, 4–12 digits)", color = Vx.Ivory, fontSize = 13.sp)
                BasicTextField(
                    value = state.profilePinDraft,
                    onValueChange = { state.profilePinDraft = it.filter { c -> c.isDigit() }.take(12) },
                    singleLine = true,
                    textStyle = TextStyle(color = Vx.Ivory, fontSize = 16.sp, fontFamily = FontFamily.Monospace),
                    cursorBrush = SolidColor(Vx.Ivory),
                    modifier = Modifier.fillMaxWidth().background(Vx.Graphite, RoundedCornerShape(9.dp)).border(1.dp, Vx.Edge, RoundedCornerShape(9.dp)).padding(13.dp).focusable()
                )
                Text("Enter existing PIN to unlock (leave new PIN empty).", color = Vx.Dim, fontSize = 11.sp)
                BasicTextField(
                    value = state.profilePinInput,
                    onValueChange = { state.profilePinInput = it.filter { c -> c.isDigit() }.take(12) },
                    singleLine = true,
                    textStyle = TextStyle(color = Vx.Ivory, fontSize = 16.sp, fontFamily = FontFamily.Monospace),
                    cursorBrush = SolidColor(Vx.Ivory),
                    modifier = Modifier.fillMaxWidth().background(Vx.Graphite, RoundedCornerShape(9.dp)).border(1.dp, Vx.Edge, RoundedCornerShape(9.dp)).padding(13.dp).focusable()
                )
                if (state.profileGateError.isNotBlank()) Text(state.profileGateError, color = Vx.Ember, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { state.saveCurrentProfileDetails() }, modifier = Modifier.weight(1f).focusable()) { Text("Save profile") }
                    Button(onClick = {
                        if (state.profilePinDraft.isNotBlank()) state.saveCurrentProfileDetails()
                        state.unlockPendingProfile()
                    }, modifier = Modifier.weight(1f).focusable()) { Text("Enter VYOM") }
                }
            }
        }
    }
}
