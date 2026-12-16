package com.shiva.vyom.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiva.vyom.DesktopState
import com.shiva.vyom.system.Status
import com.shiva.vyom.system.SystemStatus
import kotlinx.coroutines.delay

@Composable
fun MenuBar(state: DesktopState) {
    val ctx = LocalContext.current
    val fb = rememberFeedback(state)
    val status by produceState(Status("...", null, 0)) {
        while (true) {
            value = SystemStatus.read(ctx)
            delay(5000)
        }
    }
    val clock by produceState("", state.clock24) {
        while (true) {
            value = SystemStatus.clock(state.clock24)
            delay(15000)
        }
    }
    var menu by remember { mutableStateOf(false) }
    var profilesMenu by remember { mutableStateOf(false) }
    val menuFocus = remember { MutableInteractionSource() }
    val menuFocused by menuFocus.collectIsFocusedAsState()
    val profileFocus = remember { MutableInteractionSource() }
    val profileFocused by profileFocus.collectIsFocusedAsState()
    val statusFocus = remember { MutableInteractionSource() }
    val statusFocused by statusFocus.collectIsFocusedAsState()

    Row(
        Modifier
            .fillMaxWidth()
            .height(36.dp)
            .focusGroup()
            .background(Vx.Graphite.copy(alpha = 0.9f))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Row(
                Modifier
                    .background(if (menuFocused) Vx.Ghost else androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    .clickable(interactionSource = menuFocus, indication = null) { fb.tap(); menu = true }
                    .focusable(interactionSource = menuFocus)
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VyomMark(22.dp)
                Spacer(Modifier.width(12.dp))
                DotText("VYOM", pitch = 3.dp)
            }
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(text = { Text("Launchpad") }, onClick = { menu = false; state.openLaunchpad() })
                DropdownMenuItem(text = { Text("Spotlight search") }, onClick = { menu = false; state.toggleSpotlight() })
                DropdownMenuItem(text = { Text("Setup and tutorial") }, onClick = { menu = false; state.openSetup() })
                DropdownMenuItem(text = { Text("Pair phone") }, onClick = { menu = false; state.openPair() })
                DropdownMenuItem(text = { Text("Dev kit") }, onClick = { menu = false; state.openDevKit() })
                DropdownMenuItem(text = { Text("Settings") }, onClick = { menu = false; state.openSettings() })
                DropdownMenuItem(text = { Text("Power menu") }, onClick = { menu = false; state.powerMenu() })
                DropdownMenuItem(text = { Text("Switch to TV mode") }, onClick = { menu = false; state.switchToTvMode() })
            }
        }
        Box {
            Text(
                state.profileDisplayName(state.activeProfile).uppercase(),
                color = Vx.Ivory,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier.background(if (profileFocused) Vx.Ghost else androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                    .clickable(interactionSource = profileFocus, indication = null) { profilesMenu = true }
                    .focusable(interactionSource = profileFocus).padding(horizontal = 10.dp, vertical = 6.dp)
            )
            DropdownMenu(profilesMenu, { profilesMenu = false }) {
                listOf("branch_1" to "Branch 1", "branch_2" to "Branch 2", "branch_3" to "Branch 3").forEach { (id, label) ->
                    DropdownMenuItem(text = { Text(if (state.activeProfile == id) "✓  $label" else label) }, onClick = { profilesMenu = false; state.requestProfile(id) })
                }
                DropdownMenuItem(text = { Text("Manage / lock profiles") }, onClick = { profilesMenu = false; state.lockCurrentProfile() })
            }
        }
        Spacer(Modifier.weight(1f))
        val parts = buildList {
            add(status.net.uppercase())
            add("VOL ${status.volume}")
            status.battery?.let { add("BAT $it%") }
            add(clock.uppercase())
        }
        Text(
            "⌁  ◔  ᛒ",
            color = Vx.Ivory,
            fontSize = 15.sp,
            modifier = Modifier.background(if (statusFocused) Vx.Ghost else androidx.compose.ui.graphics.Color.Transparent, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                .clickable(interactionSource = statusFocus, indication = null) { state.quickSettingsOpen = true }
                .focusable(interactionSource = statusFocus).padding(horizontal = 10.dp)
        )
        Text(
            parts.joinToString("    "),
            color = Vx.Dim,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
    }
}
