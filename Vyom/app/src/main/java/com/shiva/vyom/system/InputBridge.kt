package com.shiva.vyom.system

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.shiva.vyom.VyomInputService
import org.json.JSONObject

/** Connects the phone's web page (RemoteServer) to the accessibility service and to Vyom itself. */
object InputBridge {
    @Volatile var service: VyomInputService? = null
    @Volatile var appContext: Context? = null

    /** Something to do the next time the Vyom home screen is in front ("spotlight", "terminal"). */
    @Volatile var pending: String? = null

    private val main = Handler(Looper.getMainLooper())

    fun status(): String =
        JSONObject().put("ok", true).put("service", service != null).put("api", Build.VERSION.SDK_INT).put("voice", 1).toString()

    fun handle(body: String): String {
        return try {
            val o = JSONObject(body)
            val type = o.optString("t")
            val svc = service
            when (type) {
                "open", "search", "media" -> {
                    val ctx = service ?: appContext
                    val problem = if (ctx == null) "The TV app is not ready" else VoiceActions.run(ctx, type, o)
                    if (problem == null) ok() else fail(problem)
                }
                "vol" -> {
                    volume(o.optString("d"))
                    ok()
                }
                "vyom" -> {
                    if (svc == null) {
                        fail("TV input is off. Enable Vyom Input on the TV.")
                    } else {
                        pending = o.optString("a")
                        main.post { svc.goHome() }
                        ok()
                    }
                }
                else -> {
                    if (svc == null) {
                        fail("TV input is off. Enable Vyom Input on the TV.")
                    } else {
                        main.post { svc.handle(o) }
                        ok()
                    }
                }
            }
        } catch (e: Exception) {
            fail("Bad request")
        }
    }

    private fun ok() = JSONObject().put("ok", true).toString()

    private fun fail(msg: String) = JSONObject().put("ok", false).put("msg", msg).toString()

    private fun volume(dir: String) {
        val ctx = appContext ?: return
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val d = when (dir) {
            "up" -> AudioManager.ADJUST_RAISE
            "down" -> AudioManager.ADJUST_LOWER
            else -> AudioManager.ADJUST_TOGGLE_MUTE
        }
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, d, AudioManager.FLAG_SHOW_UI)
    }
}
