package com.shiva.vyom

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.shiva.vyom.data.Prefs
import com.shiva.vyom.data.Shortcut
import com.shiva.vyom.system.Launcher
import com.shiva.vyom.ui.BrowserScreen
import com.shiva.vyom.ui.BrowserState

/**
 * Vyom Browser: Chromium (WebView) in a Vyom-designed shell. Always loads sites as desktop Chrome.
 * The subclass AppWindowActivity runs the same engine as a chromeless app window (Claude Code, Codex, ...).
 */
open class BrowserActivity : ComponentActivity() {
    companion object {
        const val EXTRA_URL = "url"
        const val EXTRA_TITLE = "title"
    }

    /** True for cloud apps: no address bar or tab strip, just a slim title bar. */
    protected open val appMode: Boolean = false

    private lateinit var browser: BrowserState
    private var pendingFileCallback: ValueCallback<Array<Uri>>? = null

    private val fileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val cb = pendingFileCallback
        pendingFileCallback = null
        cb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data))
    }

    /** Offers to install an .apk the moment it has finished downloading (for example Termux from F-Droid). */
    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            if (id < 0) return
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            var isApk = dm.getMimeTypeForDownloadedFile(id) == "application/vnd.android.package-archive"
            if (!isApk) {
                dm.query(DownloadManager.Query().setFilterById(id))?.use { c ->
                    if (c.moveToFirst()) {
                        val title = c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: ""
                        isApk = title.endsWith(".apk", ignoreCase = true)
                    }
                }
            }
            if (!isApk) return
            val uri = dm.getUriForDownloadedFile(id) ?: return
            try {
                startActivity(
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (e: Exception) {
                Toast.makeText(this@BrowserActivity, "Downloaded. Open it from Downloads to install.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun urlFrom(i: Intent?): String? =
        (i?.dataString ?: i?.getStringExtra(EXTRA_URL))?.takeIf { it != Launcher.START_URL }

    private fun chooseFile(cb: ValueCallback<Array<Uri>>, params: WebChromeClient.FileChooserParams): Boolean {
        pendingFileCallback?.onReceiveValue(null)
        pendingFileCallback = cb
        return try {
            fileLauncher.launch(params.createIntent())
            true
        } catch (e: Exception) {
            pendingFileCallback = null
            cb.onReceiveValue(null)
            Toast.makeText(this, "No file picker available on this TV", Toast.LENGTH_LONG).show()
            false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        browser = BrowserState(this, { cb, params -> chooseFile(cb, params) }) { finish() }
        browser.newTab(urlFrom(intent))

        ContextCompat.registerReceiver(
            this, downloadReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (browser.hideCustomView()) return
                if (!browser.back()) finish()
            }
        })

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "APP"
        setContent {
            BrowserScreen(
                b = browser,
                appMode = appMode,
                title = title,
                onHome = { goHome() },
                onPin = { pinCurrent() },
                onClose = { finish() }
            )
        }
    }

    /** Adds the open page to the Vyom desktop. It will always reopen in Vyom Browser (desktop mode). */
    private fun pinCurrent() {
        val tab = browser.current ?: return
        val url = tab.url
        if (BrowserState.displayUrl(url).isEmpty()) {
            Toast.makeText(this, "Open a page first, then pin it", Toast.LENGTH_SHORT).show()
            return
        }
        val label = tab.title.ifBlank { Uri.parse(url).host ?: url }.take(24)
        Prefs(applicationContext).pinToDesktop(Shortcut(id = "web:$url", label = label, url = url))
        Toast.makeText(this, "Pinned to Vyom desktop: $label", Toast.LENGTH_SHORT).show()
    }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        urlFrom(intent)?.let { browser.newTab(it) }
    }

    override fun dispatchKeyEvent(e: KeyEvent): Boolean {
        if (e.action == KeyEvent.ACTION_DOWN) {
            if (e.isCtrlPressed) {
                when (e.keyCode) {
                    KeyEvent.KEYCODE_L -> { browser.focusAddress(); return true }
                    KeyEvent.KEYCODE_T -> { browser.newTab(null); return true }
                    KeyEvent.KEYCODE_W -> { browser.closeTab(browser.active); return true }
                    KeyEvent.KEYCODE_R -> { browser.reload(); return true }
                    KeyEvent.KEYCODE_D -> { pinCurrent(); return true }
                    KeyEvent.KEYCODE_TAB -> { browser.nextTab(); return true }
                }
            }
            if (e.isAltPressed && e.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { browser.back(); return true }
            if (e.isAltPressed && e.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { browser.forward(); return true }
            if (e.keyCode == KeyEvent.KEYCODE_F5) { browser.reload(); return true }
        }
        return super.dispatchKeyEvent(e)
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(downloadReceiver)
        } catch (e: Exception) {
            // not registered
        }
        browser.destroy()
        super.onDestroy()
    }
}

/** A cloud app (Claude Code, Codex, VS Code...) in its own window, without browser chrome. */
class AppWindowActivity : BrowserActivity() {
    override val appMode: Boolean = true
}
