package com.shiva.vyom.system

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.webkit.WebView
import android.widget.Toast
import com.shiva.vyom.AppWindowActivity
import com.shiva.vyom.BrowserActivity
import com.shiva.vyom.data.Shortcut

object BrowserSupport {
    /** True when the Android System WebView (Chromium) is installed. */
    fun available(): Boolean = try {
        WebView.getCurrentWebViewPackage() != null
    } catch (e: Exception) {
        false
    }
}

object Launcher {
    const val START_URL = "vyom://start"

    fun open(ctx: Context, s: Shortcut, freeform: Boolean, webInVyom: Boolean) {
        val options: Bundle? = if (freeform) {
            val dm = ctx.resources.displayMetrics
            ActivityOptions.makeBasic().setLaunchBounds(
                Rect(
                    (dm.widthPixels * 0.08f).toInt(), (dm.heightPixels * 0.09f).toInt(),
                    (dm.widthPixels * 0.92f).toInt(), (dm.heightPixels * 0.86f).toInt()
                )
            ).toBundle()
        } else null

        // Shortcut pinned from another app (Chrome "Add to Home screen" etc.)
        if (s.shortcutId != null && s.shortcutPkg != null) {
            try {
                val la = ctx.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
                la.startShortcut(s.shortcutPkg, s.shortcutId, null, options, Process.myUserHandle())
            } catch (e: Exception) {
                toast(ctx, "Can't open ${s.label}. Is Vyom the default home app?")
            }
            return
        }

        val pm = ctx.packageManager
        var intent: Intent? = s.pkg?.let { pm.getLaunchIntentForPackage(it) }

        if (intent == null && s.url != null) {
            val useVyom = webInVyom && BrowserSupport.available()
            intent = when {
                useVyom && s.webApp -> Intent(ctx, AppWindowActivity::class.java)
                    .setData(Uri.parse(s.url))
                    .putExtra(BrowserActivity.EXTRA_TITLE, s.label)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
                useVyom -> Intent(ctx, BrowserActivity::class.java).putExtra(BrowserActivity.EXTRA_URL, s.url)
                s.url == START_URL -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                else -> Intent(Intent.ACTION_VIEW, Uri.parse(s.url))
            }
        }
        if (intent == null && s.action != null) intent = Intent(s.action)
        if (intent == null) {
            toast(ctx, "Can't open ${s.label}")
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(intent, options)
        } catch (e: Exception) {
            toast(ctx, "Can't open ${s.label}")
        }
    }

    private fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
}
