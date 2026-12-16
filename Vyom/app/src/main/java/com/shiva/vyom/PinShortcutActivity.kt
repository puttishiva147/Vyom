package com.shiva.vyom

import android.app.Activity
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Bundle
import android.widget.Toast
import com.shiva.vyom.data.Prefs
import com.shiva.vyom.data.Shortcut

/**
 * Receives "Add to Home screen" requests from other apps (Chrome and others).
 * Android only delivers these to the default home app, so Vyom must be set as home.
 */
class PinShortcutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handle()
        finish()
    }

    private fun handle() {
        try {
            val la = getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            val req = la.getPinItemRequest(intent)
            if (req == null || !req.isValid || req.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT) return
            val info = req.shortcutInfo ?: return
            if (!req.accept()) {
                Toast.makeText(this, "Could not add the shortcut", Toast.LENGTH_SHORT).show()
                return
            }
            val label = (info.longLabel ?: info.shortLabel ?: "Shortcut").toString()
            val pkg = info.getPackage()
            Prefs(applicationContext).pinToDesktop(
                Shortcut(id = "pin:$pkg/${info.id}", label = label, shortcutId = info.id, shortcutPkg = pkg)
            )
            Toast.makeText(this, "Added to Vyom desktop: $label", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Set Vyom as the default home app to add shortcuts", Toast.LENGTH_LONG).show()
        }
    }
}
