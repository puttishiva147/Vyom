package com.shiva.vyom.system

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.view.KeyEvent
import com.shiva.vyom.VyomInputService
import org.json.JSONObject

/** Spoken requests from the phone that are more than a button press: open an app, search, control playback. */
object VoiceActions {
    /** Returns null when done, otherwise what to tell the person. */
    fun run(ctx: Context, type: String, o: JSONObject): String? = try {
        when (type) {
            "open" -> open(ctx, o.optString("q"))
            "search" -> search(ctx, o.optString("q"), o.optString("site"))
            "off" -> off(ctx)
            "url" -> url(ctx, o.optString("u"))
            else -> media(ctx, o.optString("a"))
        }
    } catch (e: Exception) { "The TV could not do that" }

    private fun off(ctx: Context): String? {
        val service = ctx as? VyomInputService ?: return "TV input is off. Enable Vyom Input on the TV."
        return if (service.sleep()) null else "This TV does not let an app switch it off"
    }

    private fun plain(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    private fun open(ctx: Context, said: String): String? {
        val wanted = plain(said)
        if (wanted.isEmpty()) return "Say the name of an app"
        if (wanted == "settings" || wanted == "setting") {
            ctx.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return null
        }
        val pm = ctx.packageManager
        val apps = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
            .flatMap { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it), 0) }
            .distinctBy { it.activityInfo.packageName }
            .map { it.activityInfo.packageName to plain(it.loadLabel(pm).toString()) }
        // An exact name first, then a name that starts with it, then one that contains it.
        val found = apps.firstOrNull { it.second == wanted }
            ?: apps.firstOrNull { it.second.startsWith(wanted) }
            ?: apps.firstOrNull { it.second.contains(wanted) || it.first.contains(wanted) }
            ?: apps.firstOrNull { it.second.length > 2 && wanted.contains(it.second) }
            ?: return "No app called $said on the TV"
        val intent = pm.getLeanbackLaunchIntentForPackage(found.first) ?: pm.getLaunchIntentForPackage(found.first)
            ?: return "That app cannot be opened"
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return null
    }

    private fun search(ctx: Context, query: String, site: String): String? {
        if (query.isBlank()) return "Say what to search for"
        val url = (if (site == "youtube") "https://www.youtube.com/results?search_query=" else "https://www.google.com/search?q=") + Uri.encode(query)
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return null
    }

    /** A video the phone picked. Only YouTube addresses are opened. */
    private fun url(ctx: Context, address: String): String? {
        val uri = Uri.parse(address)
        if (uri.scheme != "https" || uri.host != "www.youtube.com") return "The TV only opens YouTube links"
        ctx.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return null
    }

    private fun media(ctx: Context, action: String): String? {
        val code = when (action) {
            "play" -> KeyEvent.KEYCODE_MEDIA_PLAY
            "pause" -> KeyEvent.KEYCODE_MEDIA_PAUSE
            "next" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "previous" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
        }
        val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        return null
    }
}
