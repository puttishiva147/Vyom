package com.shiva.vyom.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiva.vyom.DesktopState
import com.shiva.vyom.data.Shortcut
import kotlinx.coroutines.launch

private val launchpadShortcut = Shortcut("launchpad", "Launchpad", glyph = "grid")
private val vyomSettingsShortcut = Shortcut("vyom-settings", "VYOM Settings", glyph = "gear")

@Composable
fun Dock(state: DesktopState) {
    Column(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.height(40.dp), contentAlignment = Alignment.BottomCenter) {
            state.hoverLabel?.let {
                Text(
                    it.uppercase(),
                    color = Vx.Ivory,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp,
                    modifier = Modifier
                        .background(Vx.Graphite, RoundedCornerShape(4.dp))
                        .border(1.dp, Vx.Edge, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        val shape = RoundedCornerShape(30.dp)
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .focusGroup()
                .background(Vx.Panel, shape)
                .border(1.dp, Vx.Edge, shape)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            state.dock.filterNot { it.id == "vyom-settings" }.forEach { s -> DockIcon(state, s, isLaunchpad = false) }
            DockIcon(state, vyomSettingsShortcut, isLaunchpad = false)
            Box(Modifier.width(1.dp).height(state.dockSize.dp).background(Vx.Edge))
            DockIcon(state, launchpadShortcut, isLaunchpad = true)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockIcon(state: DesktopState, s: Shortcut, isLaunchpad: Boolean) {
    val fb = rememberFeedback(state)
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val focused by src.collectIsFocusedAsState()
    val active = hovered || focused
    val scale by animateFloatAsState(
        targetValue = if (active) 1.08f else 1f,
        animationSpec = if (state.perf) snap() else spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "dock-scale"
    )
    val bounce = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var menu by remember { mutableStateOf(false) }

    LaunchedEffect(active) {
        if (active) {
            state.hoverLabel = s.label
            fb.tick()
        } else if (state.hoverLabel == s.label) {
            state.hoverLabel = null
        }
    }

    fun activate() {
        fb.tap()
        if (isLaunchpad) {
            state.openLaunchpad()
            return
        }
        if (s.id == "vyom-settings") {
            state.openSettings()
            return
        }
        state.open(s)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            ShortcutIcon(
                s, state.dockSize.dp,
                Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationY = bounce.value
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .hoverable(src)
                    .combinedClickable(
                        interactionSource = src,
                        indication = null,
                        onClick = { activate() },
                        onLongClick = { if (!isLaunchpad) { fb.heavy(); menu = true } }
                    )
                    .focusable(interactionSource = src)
                    .secondaryClick { if (!isLaunchpad) menu = true }
            )
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(text = { Text("Open") }, onClick = { menu = false; state.open(s) })
                DropdownMenuItem(text = { Text("Add to desktop") }, onClick = { menu = false; state.addToDesktop(s) })
                state.folders().forEach { f ->
                    DropdownMenuItem(text = { Text("Add to folder: ${f.label}") }, onClick = { menu = false; state.addToFolder(f.id, s) })
                }
                DropdownMenuItem(text = { Text("Remove from dock") }, onClick = { menu = false; state.removeFromDock(s.id) })
            }
        }
        // ember dot marks the hovered / focused icon
        Box(
            Modifier
                .padding(top = 5.dp)
                .size(4.dp)
                .background(if (active) Vx.Ember else androidx.compose.ui.graphics.Color.Transparent, CircleShape)
        )
    }
}
