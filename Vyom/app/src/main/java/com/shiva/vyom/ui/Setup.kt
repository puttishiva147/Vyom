package com.shiva.vyom.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.shiva.vyom.DesktopState
import com.shiva.vyom.data.Shortcut
import com.shiva.vyom.system.RemoteServer
import kotlinx.coroutines.delay

/** Live checks for the setup screens. */
object SetupStatus {
    fun isDefaultHome(ctx: Context): Boolean {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val ri = ctx.packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
        return ri?.activityInfo?.packageName == ctx.packageName
    }

    fun isServiceOn(ctx: Context): Boolean {
        val enabled: String = (try {
            Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        } catch (e: Exception) {
            null
        }) ?: return false
        return enabled.split(':').any { it.startsWith(ctx.packageName + "/") }
    }

    fun isInstalled(ctx: Context, pkg: String): Boolean = ctx.packageManager.getLaunchIntentForPackage(pkg) != null
}

private fun openSystem(ctx: Context, action: String, failMsg: String) {
    try {
        ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(ctx, failMsg, Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun Mono(text: String, color: Color = Vx.Dim, size: Int = 13) {
    Text(text, color = color, fontSize = size.sp, fontFamily = FontFamily.Monospace)
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Vx.Dim, fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 3.sp)
}

@Composable
private fun StepRow(
    n: String,
    title: String,
    detail: String,
    done: Boolean,
    button: String,
    extra: String? = null,
    onClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(28.dp)
                .border(1.5.dp, if (done) Vx.Ember else Vx.Edge, CircleShape)
                .background(if (done) Vx.Ember else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(n, color = if (done) Vx.Graphite else Vx.Dim, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row {
                Text(title, color = Vx.Ivory, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (done) {
                    Spacer(Modifier.width(10.dp))
                    Text("DONE", color = Vx.Ember, fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
                }
            }
            Text(detail, color = Vx.Dim, fontSize = 13.sp)
            if (extra != null) Mono(extra, Vx.Ivory.copy(alpha = 0.75f), 11)
        }
        Spacer(Modifier.width(16.dp))
        OutlinedButton(onClick = onClick) { Text(button) }
    }
}

// ---------------------------------------------------------------- first-run setup

@Composable
fun SetupGuide(state: DesktopState) {
    val ctx = LocalContext.current
    val tick by produceState(0) {
        while (true) {
            delay(1000)
            value = value + 1
        }
    }
    val home = remember(tick) { SetupStatus.isDefaultHome(ctx) }
    val svc = remember(tick) { SetupStatus.isServiceOn(ctx) }
    val termux = remember(tick) { SetupStatus.isInstalled(ctx, "com.termux") }

    Dialog(
        onDismissRequest = { state.finishSetup() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(shape = RoundedCornerShape(24.dp), color = Vx.Panel, modifier = Modifier.width(720.dp).popIn(state)) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VyomMark(34.dp)
                    Spacer(Modifier.width(16.dp))
                    DotText("SETUP", pitch = 5.dp)
                }
                Text("A few steps and your TV works like a real PC.", color = Vx.Dim, fontSize = 14.sp)

                StepRow(
                    "1", "Make Vyom your home screen",
                    "So the Home button opens Vyom and shortcuts from Chrome can be added.",
                    home, "Open Home settings",
                    extra = "adb shell cmd package set-home-activity com.shiva.vyom/.MainActivity"
                ) { openSystem(ctx, Settings.ACTION_HOME_SETTINGS, "Not available on this TV. Use the adb command.") }

                StepRow(
                    "2", "Turn on Vyom Input",
                    "Lets your phone or a keyboard control the whole TV, and adds PC shortcuts everywhere (Ctrl+Space, Alt+Tab).",
                    svc, "Open Accessibility",
                    extra = "adb shell settings put secure enabled_accessibility_services com.shiva.vyom/com.shiva.vyom.VyomInputService"
                ) { openSystem(ctx, Settings.ACTION_ACCESSIBILITY_SETTINGS, "Open Settings > Accessibility on the TV.") }

                StepRow(
                    "3", "Pair your phone",
                    "Scan a QR code and your phone becomes the TV's touchpad and keyboard.",
                    RemoteServer.phoneConnected(), "Show QR code"
                ) { state.openPair() }

                StepRow(
                    "4", "Open the Dev Kit",
                    "Cloud apps are already on your dock. Install Termux and set up Android builds here.",
                    termux, "Open Dev Kit"
                ) { state.openDevKit() }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { state.finishSetup() }) { Text("Done") }
                }
                Mono("You can reopen this any time from the VYOM menu at the top left.", Vx.Dim, 11)
            }
        }
    }
}

// ---------------------------------------------------------------- phone pairing

@Composable
fun QrCode(text: String, size: Dp) {
    val matrix = remember(text) {
        try {
            QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0)
        } catch (e: Exception) {
            null
        }
    }
    Canvas(Modifier.size(size).background(Vx.Ivory, RoundedCornerShape(12.dp))) {
        val m = matrix ?: return@Canvas
        val cell = this.size.minDimension / m.width
        for (y in 0 until m.height) {
            for (x in 0 until m.width) {
                if (m.get(x, y)) {
                    drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.6f, cell + 0.6f))
                }
            }
        }
    }
}

@Composable
fun PairPhone(state: DesktopState) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { RemoteServer.start(ctx) }
    val tick by produceState(0) {
        while (true) {
            delay(1000)
            value = value + 1
        }
    }
    val url = remember(tick) { RemoteServer.url() }
    val phone = remember(tick) { RemoteServer.phoneConnected() }
    val svc = remember(tick) { SetupStatus.isServiceOn(ctx) }

    Dialog(
        onDismissRequest = { state.pairOpen = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(shape = RoundedCornerShape(24.dp), color = Vx.Panel, modifier = Modifier.fillMaxWidth(0.96f).widthIn(max = 820.dp).popIn(state)) {
            Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (url != null) {
                        QrCode(url, 280.dp)
                        Mono("CODE  " + RemoteServer.token.uppercase(), Vx.Ivory, 14)
                    } else {
                        Box(Modifier.size(280.dp).border(1.dp, Vx.Edge, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Mono("Connect the TV to Wi-Fi", Vx.Dim, 13)
                        }
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    DotText("PAIR", pitch = 5.dp)
                    Text("Your phone becomes the touchpad and keyboard for this TV.", color = Vx.Dim, fontSize = 14.sp)
                    Mono("1  Connect the phone and TV to the same Wi-Fi", Vx.Ivory)
                    Mono("2  Scan this QR code once to pair your phone", Vx.Ivory)
                    Mono("3  In Chrome, use ⋮  →  Add to Home screen", Vx.Ivory)
                    Text("Your pairing code is saved on this TV. Open the home-screen shortcut later to reconnect without scanning again. Keep the TV on the same Wi-Fi address; use New code to revoke old access.", color = Vx.Dim, fontSize = 12.sp)
                    if (url != null) Mono(url, Vx.Dim, 11)
                    Spacer(Modifier.height(4.dp))
                    SectionLabel("STATUS")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(if (phone) Vx.Ember else Vx.Edge, CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Mono(if (phone) "Phone connected" else "Waiting for the phone", Vx.Ivory)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(if (svc) Vx.Ember else Vx.Edge, CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Mono(if (svc) "Vyom Input is on (full TV control)" else "Vyom Input is OFF (turn it on to control the TV)", Vx.Ivory)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!svc) {
                            Button(onClick = {
                                openSystem(ctx, Settings.ACTION_ACCESSIBILITY_SETTINGS, "Open Settings > Accessibility on the TV.")
                            }) { Text("Turn on") }
                        }
                        OutlinedButton(onClick = { RemoteServer.newToken() }) { Text("New code") }
                        OutlinedButton(onClick = { state.pairOpen = false }) { Text("Close") }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- dev kit

@Composable
fun DevKit(state: DesktopState) {
    val ctx = LocalContext.current
    val tick by produceState(0) {
        while (true) {
            delay(1500)
            value = value + 1
        }
    }
    val termux = remember(tick) { SetupStatus.isInstalled(ctx, "com.termux") }
    val ip = remember(tick) { RemoteServer.localIp() ?: "TV_IP" }
    val cloud = remember {
        listOf(
            Shortcut("claude-code", "Claude Code", url = "https://claude.ai/code", glyph = "spark", webApp = true),
            Shortcut("codex", "Codex", url = "https://chatgpt.com/codex", glyph = "bolt", webApp = true),
            Shortcut("vscode", "VS Code", url = "https://vscode.dev", glyph = "code", webApp = true),
            Shortcut("codespaces", "Codespaces", url = "https://github.com/codespaces", glyph = "code", webApp = true)
        )
    }

    Dialog(
        onDismissRequest = { state.devKitOpen = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(shape = RoundedCornerShape(24.dp), color = Vx.Panel, modifier = Modifier.width(760.dp).popIn(state)) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                DotText("DEV KIT", pitch = 5.dp)

                SectionLabel("CLOUD APPS  (ALREADY ON YOUR DOCK)")
                Text("They run on servers, so the TV stays cool. Each opens in its own app window.", color = Vx.Dim, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cloud.forEach { c -> OutlinedButton(onClick = { state.open(c) }) { Text(c.label) } }
                }

                SectionLabel("TERMINAL")
                Text(
                    if (termux) "Termux is installed." else "Termux is not installed yet. Download it from F-Droid; Vyom offers to install the file when the download finishes.",
                    color = Vx.Dim, fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (termux) {
                        Button(onClick = { state.open(Shortcut("termux", "Terminal", pkg = "com.termux", glyph = "terminal")) }) { Text("Open Termux") }
                    } else {
                        Button(onClick = {
                            state.open(Shortcut("fdroid-termux", "Termux download", url = "https://f-droid.org/packages/com.termux/"))
                        }) { Text("Get Termux (F-Droid)") }
                    }
                }
                Mono("pkg update && pkg upgrade", Vx.Ivory, 12)
                Mono("pkg install git nodejs openssh", Vx.Ivory, 12)

                SectionLabel("ANDROID APPS")
                Text(
                    "The Android SDK and Android Studio need a PC; they do not run on a TV. Build on your PC, then install on this TV over Wi-Fi:",
                    color = Vx.Dim, fontSize = 13.sp
                )
                Mono("adb connect $ip:5555", Vx.Ivory, 12)
                Mono("adb install -r app-debug.apk", Vx.Ivory, 12)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        openSystem(ctx, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, "Developer options are off. Tap Build number 7 times in Settings > System > About.")
                    }) { Text("Developer options") }
                    Button(onClick = { state.devKitOpen = false }) { Text("Close") }
                }
            }
        }
    }
}
