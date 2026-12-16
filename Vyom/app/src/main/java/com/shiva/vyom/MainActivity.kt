package com.shiva.vyom

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.OnBackPressedCallback
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.shiva.vyom.data.Prefs
import com.shiva.vyom.data.Shortcut
import com.shiva.vyom.system.InputBridge
import com.shiva.vyom.ui.DesktopApp

class MainActivity : ComponentActivity() {
    private lateinit var state: DesktopState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        state = DesktopState(applicationContext, Prefs(applicationContext), lifecycleScope)

        // A launcher never closes on Back; Back only dismisses open panels.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { state.closeOverlays() }
        })

        setContent { DesktopApp(state) }
    }

    override fun onResume() {
        super.onResume()
        state.reloadLayout()
        state.refreshApps()
        handlePending()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        state.closeOverlays()
        handlePending()
    }

    /** Actions queued by the phone remote or a physical-keyboard shortcut while another app was in front. */
    private fun handlePending() {
        val p = InputBridge.pending ?: return
        InputBridge.pending = null
        when (p) {
            "spotlight" -> { state.closeOverlays(); state.spotlightOpen = true }
            "terminal" -> state.open(Shortcut("termux", "Terminal", pkg = "com.termux", glyph = "terminal"))
        }
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.action == KeyEvent.ACTION_DOWN) {
            val spaceCombo = (e.isCtrlPressed || e.isMetaPressed) && e.keyCode == KeyEvent.KEYCODE_SPACE
            if (spaceCombo || e.keyCode == KeyEvent.KEYCODE_SEARCH) {
                state.toggleSpotlight()
                return true
            }
            if (e.keyCode == KeyEvent.KEYCODE_ESCAPE) {
                state.closeOverlays()
                return true
            }
        }
        return super.dispatchKeyEvent(e)
    }
}
