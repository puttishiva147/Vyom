package com.shiva.vyom.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiva.vyom.DesktopState
import com.shiva.vyom.data.DesktopItem
import com.shiva.vyom.system.SystemStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

const val wallpaperCount = 3

@Composable
fun DesktopApp(state: DesktopState) {
    var showSplash by remember { mutableStateOf(!state.safeMode) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Vx.Ember,
            onPrimary = Vx.Graphite,
            secondary = Vx.Ivory,
            background = Vx.Graphite,
            onBackground = Vx.Ivory,
            surface = Vx.Panel,
            onSurface = Vx.Ivory
        )
    ) {
        if (state.safeMode) {
            CrashRecoveryScreen(state)
        } else {
        Box(Modifier.fillMaxSize().focusGroup()) {
            Wallpaper(state)
            Column(Modifier.fillMaxSize()) {
                MenuBar(state)
                Box(Modifier.fillMaxWidth().height(1.dp).background(Vx.Edge))
                // The desktop owns only the space between the menu bar and dock.
                // Icons are clipped and clamped inside this area, so they cannot sit behind the dock.
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val clockAlign = when (state.clockPosition) {
                        1 -> Alignment.TopEnd
                        2 -> Alignment.BottomStart
                        3 -> Alignment.BottomEnd
                        else -> Alignment.TopStart
                    }
                    HeroClock(state, Modifier.align(clockAlign).padding(56.dp))
                    SearchHint(
                        state,
                        Modifier.align(Alignment.Center)
                            .offset(y = ((state.searchVertical - 50) * maxHeight.value / 100f).dp)
                    )
                    DesktopIcons(state, maxWidth, maxHeight)
                }
                Dock(state)
            }
            if (state.launchpadOpen) Launchpad(state)
            if (state.spotlightOpen) Spotlight(state)
            if (state.settingsOpen) SettingsPanel(state)
            if (state.tvHelpOpen) TvModeHelp(state)
            if (state.folderOpenId != null) FolderDialog(state)
            if (state.setupOpen) SetupGuide(state)
            if (state.pairOpen) PairPhone(state)
            if (state.devKitOpen) DevKit(state)
            if (state.quickSettingsOpen) QuickSettingsPanel(state) { state.quickSettingsOpen = false }
            if (showSplash) Splash { showSplash = false }
            if (state.profileGateOpen && !showSplash) ProfileGate(state)
        }
        }
    }
}

@Composable
private fun CrashRecoveryScreen(state: DesktopState) {
    val clipboard = LocalClipboardManager.current
    val trace = state.lastCrashTrace ?: state.lastCrash ?: "No crash trace was saved. Launch the app again after a crash to capture it."
    Column(
        Modifier.fillMaxSize().background(Vx.Graphite).padding(28.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
    ) {
        Text("VYOM SAFE MODE", color = Vx.Ember, fontSize = 22.sp, fontFamily = FontFamily.Monospace)
        Text("VYOM detected repeated startup crashes. Your phone remote and pairing code have not been removed. This screen is collecting the crash details so the failing component can be fixed.", color = Vx.Ivory, fontSize = 16.sp)
        Button(onClick = { clipboard.setText(AnnotatedString(trace)) }) { Text("COPY CRASH TRACE") }
        Text(trace, color = Vx.Dim, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()))
    }
}

// ------------------------------------------------------------------ wallpaper

@Composable
private fun Wallpaper(state: DesktopState) {
    val ctx = LocalContext.current
    val image by produceState<ImageBitmap?>(null, state.wallpaperUri) {
        val uri = state.wallpaperUri
        value = if (uri == null) null else withContext(Dispatchers.IO) {
            val dm = ctx.resources.displayMetrics
            decode(ctx, Uri.parse(uri), dm.widthPixels, dm.heightPixels)
        }
    }
    val img = image
    if (img != null) {
        Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    } else {
        Box(Modifier.fillMaxSize().background(Vx.Graphite)) {
            when (state.wallpaperIndex) {
                0 -> DotField()
                2 -> LineGrid()
                else -> Unit
            }
        }
    }
}

private fun decode(ctx: Context, uri: Uri, maxW: Int, maxH: Int): ImageBitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxW && bounds.outHeight / (sample * 2) >= maxH) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }?.asImageBitmap()
} catch (e: Exception) {
    null
}

/** A faint field of dots, the same grid the whole interface is built on. */
@Composable
private fun DotField() {
    Canvas(Modifier.fillMaxSize()) {
        val step = 24.dp.toPx()
        val pts = ArrayList<Offset>()
        var y = step / 2f
        while (y < size.height) {
            var x = step / 2f
            while (x < size.width) {
                pts.add(Offset(x, y))
                x += step
            }
            y += step
        }
        drawPoints(pts, PointMode.Points, Color(0xFF1B1B1F), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun LineGrid() {
    Canvas(Modifier.fillMaxSize()) {
        val step = 64.dp.toPx()
        val c = Color(0xFF16161A)
        var x = step
        while (x < size.width) {
            drawLine(c, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(c, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            y += step
        }
    }
}

// ------------------------------------------------------------------ hero clock + search hint

@Composable
private fun HeroClock(state: DesktopState, modifier: Modifier = Modifier) {
    val time by produceState("", state.clock24) {
        while (true) {
            value = SystemStatus.hero(state.clock24)
            delay(10_000)
        }
    }
    val date by produceState("") {
        while (true) {
            value = SystemStatus.dateLine()
            delay(60_000)
        }
    }
    if (time.isEmpty()) return
    Column(modifier) {
        DotText(time, pitch = (state.clockSize / 4).dp, ghost = true)
        Spacer(Modifier.height(22.dp))
        Text(
            date,
            color = Vx.Dim,
            fontSize = 15.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 3.sp
        )
    }
}

@Composable
private fun SearchHint(state: DesktopState, modifier: Modifier = Modifier) {
    val fb = rememberFeedback(state)
    val focusSource = remember { MutableInteractionSource() }
    val focused by focusSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .fillMaxWidth(state.searchWidth / 100f)
            .height(state.searchHeight.dp)
            .background(if (focused) Vx.Ghost else Vx.Panel, shape)
            .border(if (focused) 2.dp else 1.dp, if (focused) Vx.Ember else Vx.Edge, shape)
            .clickable(interactionSource = focusSource, indication = null) { fb.tap(); state.toggleSpotlight() }
            .focusable(interactionSource = focusSource)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(">", color = Vx.Ember, fontSize = 17.sp, fontFamily = FontFamily.Monospace)
        Text(
            "   search apps, files, the web",
            color = Vx.Dim,
            fontSize = 17.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f)
        )
        Text("CTRL + SPACE", color = Color(0xFF5A5A60), fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
    }
}

// ------------------------------------------------------------------ desktop icons

@Composable
private fun DesktopIcons(state: DesktopState, areaWidth: androidx.compose.ui.unit.Dp, areaHeight: androidx.compose.ui.unit.Dp) {
    val density = LocalDensity.current
    val maxX = with(density) { (areaWidth - 116.dp).toPx().toInt().coerceAtLeast(0) }
    val maxY = with(density) { (areaHeight - 132.dp).toPx().toInt().coerceAtLeast(0) }
    Box(Modifier.fillMaxSize()) {
        state.desktop.forEach { item ->
            key(item.shortcut.id) { DesktopIcon(state, item, maxX, maxY) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopIcon(state: DesktopState, item: DesktopItem, maxX: Int, maxY: Int) {
    var off by remember(item.x, item.y, maxX, maxY) {
        mutableStateOf(IntOffset(item.x.coerceIn(0, maxX), item.y.coerceIn(0, maxY)))
    }
    var menu by remember { mutableStateOf(false) }
    val fb = rememberFeedback(state)
    val focusSource = remember { MutableInteractionSource() }
    val focused by focusSource.collectIsFocusedAsState()
    val iconShape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .offset { IntOffset(off.x.coerceIn(0, maxX), off.y.coerceIn(0, maxY)) }
            .background(if (focused) Vx.Ghost.copy(alpha = 0.88f) else Color.Transparent, iconShape)
            .border(if (focused) 2.dp else 1.dp, if (focused) Vx.Ember else Color.Transparent, iconShape)
            .width(110.dp)
            .pointerInput(item.shortcut.id) {
                detectDragGestures(
                    onDragEnd = { state.moveDesktop(item.shortcut.id, off.x.coerceIn(0, maxX), off.y.coerceIn(0, maxY)) }
                ) { change, drag ->
                    change.consume()
                    off = IntOffset((off.x + drag.x.roundToInt()).coerceIn(0, maxX), (off.y + drag.y.roundToInt()).coerceIn(0, maxY))
                }
            }
            .combinedClickable(
                interactionSource = focusSource,
                indication = null,
                onClick = { fb.tap(); state.open(item.shortcut) },
                onLongClick = { fb.heavy(); menu = true }
            )
            .focusable(interactionSource = focusSource)
            .secondaryClick { menu = true }
    ) {
        Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ShortcutIcon(item.shortcut, state.desktopIconSize.dp)
            Text(
                item.shortcut.label.uppercase(),
                color = Vx.Dim,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        DropdownMenu(menu, { menu = false }) {
            DropdownMenuItem(text = { Text("Open") }, onClick = { menu = false; state.open(item.shortcut) })
            DropdownMenuItem(text = { Text("Remove from desktop") }, onClick = {
                menu = false; state.removeFromDesktop(item.shortcut.id)
            })
        }
    }
}
