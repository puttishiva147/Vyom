package com.shiva.vyom.ui

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class BrowserTab(val web: WebView) {
    var title by mutableStateOf("NEW TAB")
    var url by mutableStateOf("")
    var progress by mutableStateOf(0f)
    var canBack by mutableStateOf(false)
    var canForward by mutableStateOf(false)
}

/**
 * Tabs and navigation for Vyom Browser. Pages run in the Android System WebView, which is the
 * Chromium engine, and always identify as desktop Chrome.
 */
class BrowserState(
    private val activity: ComponentActivity,
    private val chooseFile: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Boolean,
    private val onEmpty: () -> Unit
) {
    val tabs = mutableStateListOf<BrowserTab>()
    var active by mutableStateOf(0)
    var addressTick by mutableStateOf(0)

    /** Full-screen video view handed over by the page, shown above the browser UI. */
    var customView by mutableStateOf<View?>(null)
    private var customCallback: WebChromeClient.CustomViewCallback? = null

    val current: BrowserTab? get() = tabs.getOrNull(active)

    private fun addTab(): BrowserTab {
        val web = WebView(activity)
        val tab = BrowserTab(web)
        configure(web, tab)
        tabs.add(tab)
        active = tabs.lastIndex
        return tab
    }

    fun newTab(url: String?) {
        val tab = addTab()
        if (url == null) {
            tab.web.loadDataWithBaseURL(StartPage.BASE, StartPage.HTML, "text/html", "utf-8", null)
        } else {
            tab.web.loadUrl(url)
        }
    }

    fun closeTab(i: Int) {
        if (i !in tabs.indices) return
        val t = tabs.removeAt(i)
        (t.web.parent as? ViewGroup)?.removeView(t.web)
        t.web.destroy()
        if (tabs.isEmpty()) {
            onEmpty()
            return
        }
        active = if (i < active) active - 1 else active.coerceAtMost(tabs.lastIndex)
    }

    fun nextTab() {
        if (tabs.isNotEmpty()) active = (active + 1) % tabs.size
    }

    fun back(): Boolean {
        val t = current ?: return false
        return if (t.web.canGoBack()) { t.web.goBack(); true } else false
    }

    fun forward() {
        current?.web?.let { if (it.canGoForward()) it.goForward() }
    }

    fun reload() {
        current?.web?.reload()
    }

    fun go(input: String) {
        val u = normalize(input)
        if (u.isNotEmpty()) current?.web?.loadUrl(u)
    }

    fun typeText(value: String) {
        val encoded = org.json.JSONObject.quote(value)
        current?.web?.evaluateJavascript("(function(){var e=document.activeElement;if(!e)return;var s=e.selectionStart,t=e.selectionEnd,v=e.value;if(typeof s==='number'&&typeof t==='number'){e.value=v.slice(0,s)+$encoded+v.slice(t);e.setSelectionRange(s+$encoded.length,s+$encoded.length);}else{document.execCommand('insertText',false,$encoded);}e.dispatchEvent(new Event('input',{bubbles:true}));})()", null)
    }

    fun pressBackspace() {
        current?.web?.evaluateJavascript("(function(){var e=document.activeElement;if(!e)return;document.execCommand('delete',false,null);e.dispatchEvent(new Event('input',{bubbles:true}));})()", null)
    }

    fun pressEnter() {
        current?.web?.evaluateJavascript("(function(){var e=document.activeElement;if(!e)return;e.dispatchEvent(new KeyboardEvent('keydown',{key:'Enter',bubbles:true}));if(e.form)e.form.requestSubmit();})()", null)
    }

    fun focusAddress() {
        addressTick++
    }

    /** Leaves full-screen video. Returns true if something was closed. */
    fun hideCustomView(): Boolean {
        if (customView == null) return false
        customView = null
        customCallback?.onCustomViewHidden()
        customCallback = null
        return true
    }

    fun destroy() {
        tabs.forEach {
            (it.web.parent as? ViewGroup)?.removeView(it.web)
            it.web.destroy()
        }
        tabs.clear()
    }

    private fun toast(msg: String) = Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()

    private fun download(url: String, userAgent: String?, disposition: String?, mime: String?) {
        if (url.startsWith("blob:") || url.startsWith("data:")) {
            Toast.makeText(activity, "This kind of download is not supported yet", Toast.LENGTH_LONG).show()
            return
        }
        try {
            val name = URLUtil.guessFileName(url, disposition, mime)
            val req = DownloadManager.Request(Uri.parse(url))
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
            if (!mime.isNullOrBlank()) req.setMimeType(mime)
            if (!userAgent.isNullOrBlank()) req.addRequestHeader("User-Agent", userAgent)
            CookieManager.getInstance().getCookie(url)?.let { req.addRequestHeader("Cookie", it) }
            (activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
            toast("Downloading $name")
        } catch (e: Exception) {
            toast("Download failed")
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configure(web: WebView, tab: BrowserTab) {
        val s = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.useWideViewPort = true
        s.loadWithOverviewMode = true
        s.setSupportZoom(true)
        s.builtInZoomControls = true
        s.displayZoomControls = false
        s.mediaPlaybackRequiresUserGesture = false
        s.javaScriptCanOpenWindowsAutomatically = true
        s.setSupportMultipleWindows(true)
        s.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        s.userAgentString = desktopUserAgent(s.userAgentString)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)

        web.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            download(url, userAgent, contentDisposition, mimeType)
        }

        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                tab.url = url.orEmpty()
                tab.progress = 0.05f
                tab.canBack = view?.canGoBack() == true
                tab.canForward = view?.canGoForward() == true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                tab.url = url.orEmpty()
                tab.progress = 0f
                tab.canBack = view?.canGoBack() == true
                tab.canForward = view?.canGoForward() == true
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme ?: return false
                if (scheme in listOf("http", "https", "about", "data", "javascript", "blob")) return false
                try {
                    activity.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (e: Exception) {
                    // no app can handle this scheme; ignore
                }
                return true
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) tab.title = title
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                tab.progress = if (newProgress >= 100) 0f else newProgress / 100f
            }

            // window.open() and target=_blank (login popups, "open in new tab") become a new tab
            override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
                val msg = resultMsg ?: return false
                val transport = msg.obj as? WebView.WebViewTransport ?: return false
                val popup = addTab()
                transport.webView = popup.web
                msg.sendToTarget()
                return true
            }

            override fun onCloseWindow(window: WebView?) {
                val i = tabs.indexOfFirst { it.web === window }
                if (i >= 0) closeTab(i)
            }

            // file upload buttons on web pages
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: WebChromeClient.FileChooserParams?
            ): Boolean {
                if (filePathCallback == null || fileChooserParams == null) return false
                return chooseFile(filePathCallback, fileChooserParams)
            }

            // full-screen video
            override fun onShowCustomView(view: View?, callback: WebChromeClient.CustomViewCallback?) {
                if (view == null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customCallback = callback
            }

            override fun onHideCustomView() {
                hideCustomView()
            }
        }
    }

    companion object {
        /** Same Chromium version as the installed WebView, but a desktop (Linux) platform string. */
        fun desktopUserAgent(default: String): String {
            val v = Regex("Chrome/([\\d.]+)").find(default)?.groupValues?.get(1) ?: "124.0.0.0"
            return "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$v Safari/537.36"
        }

        fun normalize(input: String): String {
            val t = input.trim()
            if (t.isEmpty()) return t
            if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://").containsMatchIn(t)) return t
            val hostLike = !t.contains(' ') && (t.contains('.') || t.startsWith("localhost"))
            if (hostLike) {
                val local = t.startsWith("localhost") || Regex("^\\d{1,3}(\\.\\d{1,3}){3}").containsMatchIn(t)
                return (if (local) "http://" else "https://") + t
            }
            return "https://www.google.com/search?q=" + Uri.encode(t)
        }

        fun displayUrl(url: String): String =
            if (url.isEmpty() || url.startsWith(StartPage.BASE) || url.startsWith("about:") || url.startsWith("data:")) "" else url
    }
}
