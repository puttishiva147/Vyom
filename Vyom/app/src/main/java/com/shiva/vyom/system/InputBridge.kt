package com.shiva.vyom.system

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import com.shiva.vyom.VyomInputService
import org.json.JSONObject

/** Connects the phone's web page (RemoteServer) to the accessibility service and to Vyom itself. */
object InputBridge {
    @Volatile var service: VyomInputService? = null
    @Volatile var appContext: Context? = null
    /** The Vyom screen that is showing, if any. */
    @Volatile var front: android.app.Activity? = null

    private fun ownKey(o: JSONObject): Int? = when (o.optString("t")) {
        "key" -> when (o.optString("k")) {
            "up" -> KeyEvent.KEYCODE_DPAD_UP
            "down" -> KeyEvent.KEYCODE_DPAD_DOWN
            "left" -> KeyEvent.KEYCODE_DPAD_LEFT
            "right" -> KeyEvent.KEYCODE_DPAD_RIGHT
            "ok" -> KeyEvent.KEYCODE_DPAD_CENTER
            else -> null
        }
        "global" -> if (o.optString("a") == "back") KeyEvent.KEYCODE_BACK else null
        else -> null
    }

    /** Something to do the next time the Vyom home screen is in front ("spotlight", "terminal"). */
    @Volatile var pending: String? = null

    private val main = Handler(Looper.getMainLooper())

    fun status(): String =
        JSONObject().put("ok", true).put("service", service != null).put("api", Build.VERSION.SDK_INT).put("voice", 2).toString()

    fun handle(body: String): String {
        return try {
            val o = JSONObject(body)
            val type = o.optString("t")
            val svc = service
            when (type) {
                "open", "search", "media", "off", "url" -> {
                    val ctx = service ?: appContext
                    val problem = if (ctx == null) "The TV app is not ready" else VoiceActions.run(ctx, type, o)
                    if (problem == null) ok() else fail(problem)
                }
                "vol" -> {
                    volume(o.optString("d"), o.optInt("n", 1))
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
                    val screen = front
                    val code = ownKey(o)
                    if (screen != null && code != null) {
                        // A real key press, so Vyom's own screens behave exactly as with the TV remote.
                        main.post {
                            screen.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
                            screen.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
                        }
                        ok()
                    } else if (svc == null) {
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

    /** [n] is how many steps for up and down, or the percentage for "set". */
    private fun volume(dir: String, n: Int) {
        val ctx = appContext ?: return
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (dir == "set") {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * n.coerceIn(0, 100) + 50) / 100, AudioManager.FLAG_SHOW_UI)
            return
        }
        val d = when (dir) {
            "up" -> AudioManager.ADJUST_RAISE
            "down" -> AudioManager.ADJUST_LOWER
            else -> AudioManager.ADJUST_TOGGLE_MUTE
        }
        repeat(if (d == AudioManager.ADJUST_TOGGLE_MUTE) 1 else n.coerceIn(1, 30)) {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, d, AudioManager.FLAG_SHOW_UI)
        }
    }
}
