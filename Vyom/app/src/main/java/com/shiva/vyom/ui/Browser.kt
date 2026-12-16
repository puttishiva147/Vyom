package com.shiva.vyom.ui

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.shiva.vyom.system.InputBridge

@Composable
fun BrowserScreen(
    b: BrowserState,
    appMode: Boolean,
    title: String,
    onHome: () -> Unit,
    onPin: () -> Unit,
    onClose: () -> Unit
) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Vx.Ember, onPrimary = Vx.Graphite, background = Vx.Graphite,
            onBackground = Vx.Ivory, surface = Vx.Panel, onSurface = Vx.Ivory
        )
    ) {
        var pointerMode by remember { mutableStateOf(false) }
        var keyboardOpen by remember { mutableStateOf(false) }
        Box(Modifier.fillMaxSize().background(Vx.Graphite)) {
        Column(Modifier.fillMaxSize()) {
            if (appMode) {
                AppBar(b, title, onHome, onClose)
                if (b.tabs.size > 1) TabStrip(b)
            } else {
                TabStrip(b)
                Toolbar(b, onHome, onPin, pointerMode, { enabled -> pointerMode = enabled; InputBridge.service?.setRemotePointerMode(enabled) }, { keyboardOpen = !keyboardOpen })
            }
            val progress = b.current?.progress ?: 0f
            Box(Modifier.fillMaxWidth().height(2.dp)) {
                if (progress > 0.01f && progress < 0.99f) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Vx.Ember))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) { WebHost(b) }
        }
        if (keyboardOpen) BrowserRemoteKeyboard({ b.typeText(it) }, { b.pressBackspace() }, { b.pressEnter() }, { keyboardOpen = false })
        val cv = b.customView
        if (cv != null) {
            AndroidView(modifier = Modifier.fillMaxSize().background(Color.Black), factory = { cv })
        }
        }
    }
}

@Composable
private fun WebHost(b: BrowserState) {
    val tab = b.current
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx -> FrameLayout(ctx) },
        update = { frame ->
            val web = tab?.web
            b.tabs.forEach { if (it === tab) it.web.onResume() else it.web.onPause() }
            if (frame.childCount != 1 || frame.getChildAt(0) !== web) {
                frame.removeAllViews()
                if (web != null) {
                    (web.parent as? ViewGroup)?.removeView(web)
                    frame.addView(
                        web,
                        FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    )
                    web.requestFocus()
                }
            }
        }
    )
}

@Composable
private fun TabStrip(b: BrowserState) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        b.tabs.forEachIndexed { i, t ->
            val sel = i == b.active
            val shape = RoundedCornerShape(8.dp)
            Row(
                Modifier
                    .padding(end = 6.dp)
                    .height(32.dp)
                    .background(if (sel) Vx.Panel else Color.Transparent, shape)
                    .border(1.dp, if (sel) Vx.Edge else Color.Transparent, shape)
                    .clickable { b.active = i }
                    .focusable()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(6.dp).background(if (sel) Vx.Ember else Vx.Edge, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    t.title.uppercase(),
                    color = if (sel) Vx.Ivory else Vx.Dim,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(150.dp)
                )
                Spacer(Modifier.width(8.dp))
                DotIconButton("close", 14.dp) { b.closeTab(i) }
            }
        }
        DotIconButton("plus", 20.dp) { b.newTab(null) }
    }
}

@Composable
private fun Toolbar(b: BrowserState, onHome: () -> Unit, onPin: () -> Unit, pointerMode: Boolean, onPointerMode: (Boolean) -> Unit, onKeyboard: () -> Unit) {
    val tab = b.current
    Row(
        Modifier.fillMaxWidth().height(60.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DotIconButton("back", 24.dp, enabled = tab?.canBack == true) { b.back() }
        Spacer(Modifier.width(10.dp))
        DotIconButton("forward", 24.dp, enabled = tab?.canForward == true) { b.forward() }
        Spacer(Modifier.width(10.dp))
        DotIconButton("reload", 24.dp) { b.reload() }
        Spacer(Modifier.width(16.dp))
        Address(b, Modifier.width(320.dp))
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier.background(Vx.Panel, RoundedCornerShape(10.dp))
                .border(1.dp, Vx.Edge, RoundedCornerShape(10.dp))
                .clickable { onPin() }
                .focusable()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DotIconButton("pin", 16.dp) { onPin() }
            Spacer(Modifier.width(5.dp))
            Text("ADD TO HOME", color = Vx.Ivory, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
        }
        Spacer(Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).background(Vx.Ember, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text("DESKTOP", color = Vx.Dim, fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
        }
        Spacer(Modifier.width(16.dp))
        DotIconButton("home", 24.dp) { onHome() }
        Text(if (pointerMode) "POINTER ON" else "POINTER", color = if (pointerMode) Vx.Ember else Vx.Dim, fontSize = 9.sp,
            modifier = Modifier.clickable { onPointerMode(!pointerMode) }.focusable().padding(horizontal = 6.dp, vertical = 10.dp))
        Text("KEYS", color = Vx.Ivory, fontSize = 9.sp, modifier = Modifier.clickable { onKeyboard() }.focusable().padding(horizontal = 6.dp, vertical = 10.dp))
    }
}

@Composable
private fun Address(b: BrowserState, modifier: Modifier) {
    val tab = b.current
    var text by remember(tab, tab?.url) { mutableStateOf(BrowserState.displayUrl(tab?.url ?: "")) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(b.addressTick) { if (b.addressTick > 0) focus.requestFocus() }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .height(42.dp)
            .background(Vx.Panel, shape)
            .border(1.dp, Vx.Edge, shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(">", color = Vx.Ember, fontSize = 15.sp, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (text.isEmpty()) {
                Text("search or type a url", color = Vx.Dim, fontSize = 15.sp, fontFamily = FontFamily.Monospace)
            }
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(color = Vx.Ivory, fontSize = 15.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = SolidColor(Vx.Ivory),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go, keyboardType = KeyboardType.Uri),
                keyboardActions = KeyboardActions(onGo = { b.go(text) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus).focusable()
            )
        }
    }
}

@Composable
private fun DotIconButton(name: String, size: Dp, enabled: Boolean = true, onClick: () -> Unit) {
    val rows = remember(name) { DotIcons.get(name) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val color = if (enabled) Vx.Ivory else Color(0xFF3A3A40)
    Box(
        Modifier
            .size((size + 18.dp).coerceAtLeast(44.dp))
            .background(if (focused) Vx.Ghost else Color.Transparent, RoundedCornerShape(9.dp))
            .border(if (focused) 2.dp else 1.dp, if (focused) Vx.Ember else Color.Transparent, RoundedCornerShape(9.dp))
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .focusable(interactionSource = interaction, enabled = enabled),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(size)) {
            val pitch = this.size.minDimension / 9f
            drawMatrix(rows, Offset.Zero, pitch, pitch * 0.30f, on = color, ghost = null)
        }
    }
}

/** Slim title bar for cloud apps: it should feel like an app, not like a browser tab. */
@Composable
private fun AppBar(b: BrowserState, title: String, onHome: () -> Unit, onClose: () -> Unit) {
    val tab = b.current
    Row(
        Modifier.fillMaxWidth().height(44.dp).background(Vx.Graphite).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).background(Vx.Ember, CircleShape))
        Spacer(Modifier.width(12.dp))
        Text(
            title.uppercase(),
            color = Vx.Ivory,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.weight(1f))
        DotIconButton("back", 22.dp, enabled = tab?.canBack == true) { b.back() }
        Spacer(Modifier.width(12.dp))
        DotIconButton("reload", 22.dp) { b.reload() }
        Spacer(Modifier.width(12.dp))
        DotIconButton("home", 22.dp) { onHome() }
        Spacer(Modifier.width(12.dp))
        DotIconButton("close", 18.dp) { onClose() }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Vx.Edge))
}


@Composable
private fun BrowserRemoteKeyboard(onText: (String) -> Unit, onBackspace: () -> Unit, onEnter: () -> Unit, onClose: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Vx.Panel).border(1.dp, Vx.Edge, RoundedCornerShape(12.dp)).padding(8.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("ON-SCREEN KEYBOARD", color = Vx.Ivory, fontSize = 10.sp, modifier = Modifier.weight(1f))
            Text("CLOSE", color = Vx.Ember, fontSize = 10.sp, modifier = Modifier.clickable { onClose() }.focusable().padding(8.dp))
        }
        listOf("1234567890", "qwertyuiop", "asdfghjkl", "zxcvbnm").forEach { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                line.forEach { ch ->
                    Box(Modifier.weight(1f).background(Vx.Graphite, RoundedCornerShape(6.dp)).clickable { onText(ch.toString()) }.focusable().padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Text(ch.toString(), color = Vx.Ivory, fontSize = 13.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
            Text("SPACE", color = Vx.Ivory, modifier = Modifier.weight(1f).background(Vx.Graphite, RoundedCornerShape(6.dp)).clickable { onText(" ") }.focusable().padding(10.dp))
            Text("⌫", color = Vx.Ivory, modifier = Modifier.background(Vx.Graphite, RoundedCornerShape(6.dp)).clickable { onBackspace() }.focusable().padding(10.dp))
            Text("ENTER", color = Vx.Ember, modifier = Modifier.background(Vx.Graphite, RoundedCornerShape(6.dp)).clickable { onEnter() }.focusable().padding(10.dp))
        }
    }
}
