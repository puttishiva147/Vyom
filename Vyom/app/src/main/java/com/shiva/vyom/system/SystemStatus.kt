package com.shiva.vyom.system

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Status(val net: String, val battery: Int?, val volume: Int)

object SystemStatus {
    fun read(ctx: Context): Status {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val net = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Online"
        }
        val bat: Intent? = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val battery = if (bat != null && bat.getBooleanExtra(BatteryManager.EXTRA_PRESENT, false)) {
            val level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0 && scale > 0) level * 100 / scale else null
        } else null
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val vol = am.getStreamVolume(AudioManager.STREAM_MUSIC) * 100 / max
        return Status(net, battery, vol)
    }

    fun clock(is24: Boolean): String {
        val pattern = if (is24) "EEE d MMM  HH:mm" else "EEE d MMM  h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
    }

    /** Always ASCII digits so the dot font can draw them. Padded to 5 chars, e.g. " 9:41". */
    fun hero(is24: Boolean): String =
        SimpleDateFormat(if (is24) "HH:mm" else "h:mm", Locale.US).format(Date()).padStart(5, ' ')

    fun dateLine(): String {
        val now = Date()
        val day = SimpleDateFormat("EEEE", Locale.getDefault()).format(now)
        val rest = SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(now)
        return "$day  \u00B7  $rest".uppercase()
    }
}
