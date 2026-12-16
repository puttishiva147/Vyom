package com.shiva.vyom.ui

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import android.bluetooth.BluetoothManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiva.vyom.DesktopState
import com.shiva.vyom.system.SystemStatus
import kotlinx.coroutines.delay

private data class QuickStatus(val network: String, val wifi: Boolean, val bluetooth: Boolean?, val battery: Int?, val charging: Boolean, val volume: Int)

private fun readQuickStatus(ctx: Context): QuickStatus {
    val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
    val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val network = when {
        caps == null -> "Offline"
        wifi -> "Wi-Fi connected"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet connected"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile network"
        else -> "Connected"
    }
    val bluetooth = try { (ctx.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter?.isEnabled }
        catch (_: SecurityException) { null } catch (_: Exception) { null }
    val batteryIntent = ctx.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryIntent?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100) ?: 100
    val battery = if (level >= 0 && scale > 0) level * 100 / scale else null
    val charging = batteryIntent?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) in listOf(android.os.BatteryManager.BATTERY_STATUS_CHARGING, android.os.BatteryManager.BATTERY_STATUS_FULL)
    val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val volume = audio.getStreamVolume(AudioManager.STREAM_MUSIC) * 100 / max
    return QuickStatus(network, wifi, bluetooth, battery, charging, volume)
}

private fun openSystemPage(ctx: Context, action: String) {
    try { ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: Exception) { try { ctx.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { } }
}

@Composable
fun QuickSettingsPanel(state: DesktopState, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val status by produceState(readQuickStatus(ctx)) { while (true) { value = readQuickStatus(ctx); delay(3000) } }
    var volume by remember(status.volume) { mutableIntStateOf(status.volume) }
    val firstTileFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstTileFocus.requestFocus() }
    Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable { onClose() }, contentAlignment = Alignment.TopEnd) {
        Column(
            Modifier.fillMaxHeight().fillMaxWidth(0.92f).widthIn(max = 390.dp).padding(top = 44.dp, end = 18.dp, bottom = 18.dp)
                .background(Color(0xFF15151B), RoundedCornerShape(24.dp))
                .clickable { /* Consume panel taps so they do not dismiss the scrim. */ }
                .border(1.dp, Color(0xFF34343D), RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState()).focusGroup().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("QUICK SETTINGS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text(SystemStatus.clock(state.clock24), color = Color(0xFFAAAAAF), fontSize = 12.sp)
                }
                QuickAction("CLOSE", "×", onClose)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Wi-Fi", if (status.wifi) "Connected" else "Not connected", "◔", status.wifi, Modifier.focusRequester(firstTileFocus)) { openSystemPage(ctx, Settings.ACTION_WIFI_SETTINGS) }
                QuickTile("Bluetooth", when(status.bluetooth) { true -> "On"; false -> "Off"; null -> "Unavailable" }, "ᛒ", status.bluetooth == true) { openSystemPage(ctx, Settings.ACTION_BLUETOOTH_SETTINGS) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Network", status.network, "⌁", status.network != "Offline") { openSystemPage(ctx, Settings.ACTION_WIRELESS_SETTINGS) }
                QuickTile("Do Not Disturb", "System control", "◌", false) { openSystemPage(ctx, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) }
            }
            Column(Modifier.fillMaxWidth().background(Color(0xFF202027), RoundedCornerShape(16.dp)).padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◖))", color = Color.White, fontSize = 18.sp)
                    Spacer(Modifier.width(12.dp))
                    Text("Volume", color = Color.White, fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text("$volume%", color = Color(0xFFB9B9C2), fontSize = 13.sp)
                }
                Slider(value = volume.toFloat(), onValueChange = { volume = it.toInt() }, onValueChangeFinished = {
                    val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, (volume * max / 100).coerceIn(0, max), 0)
                }, valueRange = 0f..100f)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Display", "Brightness & screen", "☼", false) { openSystemPage(ctx, Settings.ACTION_DISPLAY_SETTINGS) }
                QuickTile("Battery", status.battery?.let { it.toString() + "%" + (if (status.charging) " · Charging" else "") } ?: "Power status", "▰", false) { openSystemPage(ctx, Settings.ACTION_BATTERY_SAVER_SETTINGS) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("All settings", "Android settings", "⚙", false) { openSystemPage(ctx, Settings.ACTION_SETTINGS) }
                QuickTile("Sound", "Audio settings", "♫", false) { openSystemPage(ctx, Settings.ACTION_SOUND_SETTINGS) }
            }
            Text("Some controls open Android settings when direct system control is restricted.", color = Color(0xFF85858F), fontSize = 10.sp)
        }
    }
}

@Composable
private fun RowScope.QuickTile(title: String, subtitle: String, glyph: String, active: Boolean, extraModifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val tileShape = RoundedCornerShape(16.dp)
    Column(Modifier.weight(1f).then(extraModifier)
        .background(if (active) Color(0xFF3A3028) else Color(0xFF202027), tileShape)
        .border(if (focused) 2.dp else 1.dp, if (focused) Color(0xFFFFB36B) else if (active) Color(0xFFB47A45) else Color(0xFF303039), tileShape)
        .clickable(interactionSource = interactions, indication = null) { onClick() }
        .focusable(interactionSource = interactions).padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(glyph, color = if (active) Color(0xFFFFB36B) else Color.White, fontSize = 22.sp)
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Color(0xFFAAAAAF), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun QuickAction(title: String, glyph: String, onClick: () -> Unit) {
    Row(Modifier.background(Color(0xFF292930), RoundedCornerShape(12.dp)).clickable { onClick() }.focusable().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(glyph, color = Color.White, fontSize = 18.sp)
        Spacer(Modifier.width(5.dp))
        Text(title, color = Color.White, fontSize = 10.sp)
    }
}
