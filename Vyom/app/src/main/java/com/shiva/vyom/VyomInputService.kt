package com.shiva.vyom

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.PixelFormat
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.shiva.vyom.system.InputBridge
import com.shiva.vyom.system.RemoteServer
import org.json.JSONObject

/**
 * Lets a paired phone (or a keyboard) drive the whole TV: draws a cursor, taps, scrolls, types into the
 * focused field, and adds PC-style shortcuts. It is an accessibility service, so the user has to enable it once.
 */
class VyomInputService : AccessibilityService() {

    private val main = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var cursor: View? = null
    private var cursorParams: WindowManager.LayoutParams? = null
    private var cursorSize = 0
    private var cx = 0f
    private var cy = 0f
    @Volatile private var remotePointerMode = false
    private var dragFromX = -1f
    private var dragFromY = -1f
    private val hideCursor = Runnable { cursor?.visibility = View.GONE }

    private class CursorView(context: Context) : View(context) {
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = 0xFFEDEDEA.toInt()
        }
        private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF4D2E.toInt() }

        override fun onDraw(canvas: Canvas) {
            val c = width / 2f
            canvas.drawCircle(c, c, c - 4f, ring)
            canvas.drawCircle(c, c, c / 3f, dot)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        InputBridge.service = this
        RemoteServer.start(applicationContext)
        val dm = resources.displayMetrics
        cx = dm.widthPixels / 2f
        cy = dm.heightPixels / 2f
        addCursor()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // events are not needed
    }

    override fun onInterrupt() {
        // nothing to interrupt
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        InputBridge.service = null
        removeCursor()
        return super.onUnbind(intent)
    }

    // ------------------------------------------------------------ cursor

    private fun addCursor() {
        if (cursor != null) return
        cursorSize = (34 * resources.displayMetrics.density).toInt()
        val view = CursorView(this)
        val params = WindowManager.LayoutParams(
            cursorSize, cursorSize,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = (cx - cursorSize / 2f).toInt()
        params.y = (cy - cursorSize / 2f).toInt()
        view.visibility = View.GONE
        try {
            val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm.addView(view, params)
            windowManager = wm
            cursor = view
            cursorParams = params
        } catch (e: Exception) {
            // overlay not allowed on this device; taps still work without the cursor
        }
    }

    private fun removeCursor() {
        main.removeCallbacks(hideCursor)
        try {
            cursor?.let { windowManager?.removeView(it) }
        } catch (e: Exception) {
            // already gone
        }
        cursor = null
        cursorParams = null
    }

    private fun showCursor() {
        cursor?.visibility = View.VISIBLE
        main.removeCallbacks(hideCursor)
        main.postDelayed(hideCursor, 6000)
    }

    private fun moveCursor(dx: Float, dy: Float) {
        val dm = resources.displayMetrics
        cx = (cx + dx).coerceIn(0f, dm.widthPixels - 1f)
        cy = (cy + dy).coerceIn(0f, dm.heightPixels - 1f)
        val view = cursor ?: return
        val params = cursorParams ?: return
        params.x = (cx - cursorSize / 2f).toInt()
        params.y = (cy - cursorSize / 2f).toInt()
        try {
            windowManager?.updateViewLayout(view, params)
        } catch (e: Exception) {
            // view detached
        }
    }

    // ------------------------------------------------------------ commands from the phone

    fun handle(o: JSONObject) {
        when (o.optString("t")) {
            "move" -> {
                showCursor()
                moveCursor(o.optDouble("dx", 0.0).toFloat(), o.optDouble("dy", 0.0).toFloat())
            }
            "tap" -> { showCursor(); tap(40) }
            "long", "rightClick" -> { showCursor(); longPress() }
            "scroll" -> { showCursor(); scroll(o.optDouble("dy", 0.0).toFloat()) }
            "dragStart" -> { showCursor(); dragFromX = cx; dragFromY = cy }
            "dragEnd" -> {
                if (dragFromX >= 0f) swipe(dragFromX, dragFromY, cx, cy, 350)
                dragFromX = -1f
                dragFromY = -1f
            }
            "text" -> {
                if (!typeText(o.optString("s"))) {
                    Toast.makeText(this, "Tap an editable field on the TV first. This screen does not expose a text input.", Toast.LENGTH_SHORT).show()
                }
            }
            "key" -> key(o.optString("k"))
            "global" -> global(o.optString("a"))
            "combo" -> combo(o.optString("c"))
        }
    }

    fun setRemotePointerMode(enabled: Boolean) { remotePointerMode = enabled; if (enabled) showCursor() else cursor?.visibility = View.GONE }

    fun goHome() {
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    /**
     * Android TV devices frequently have no touchscreen. dispatchGesture() therefore cannot
     * be the foundation of the remote mouse. Resolve the pointer against the accessibility
     * tree and invoke the target's semantic click action instead.
     */
    private fun nodeAtPointer(): AccessibilityNodeInfo? {
        val x = cx.toInt()
        val y = cy.toInt()

        // rootInActiveWindow is not always the window underneath the remote pointer
        // (especially with WebView/app windows and TV overlays). Hit-test visible app
        // windows from top to bottom, ignoring our own non-touchable cursor overlay.
        val candidates = try {
            windows.sortedByDescending { it.layer }
        } catch (_: Exception) {
            emptyList()
        }
        for (window in candidates) {
            if (window.type == android.view.accessibility.AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue
            val bounds = Rect()
            window.getBoundsInScreen(bounds)
            if (!bounds.contains(x, y)) continue
            val root = try { window.root } catch (_: Exception) { null } ?: continue
            val hit = deepestNodeAt(root, x, y)
            if (hit != null) return hit
        }

        val root = rootInActiveWindow ?: return null
        return deepestNodeAt(root, x, y)
    }

    private fun deepestNodeAt(
        node: AccessibilityNodeInfo,
        x: Int,
        y: Int
    ): AccessibilityNodeInfo? {
        if (!node.isVisibleToUser) return null
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        if (!bounds.contains(x, y)) return null

        // Prefer a clickable/editable target over a merely focusable decorative child.
        var best: AccessibilityNodeInfo? = null
        var bestArea = Long.MAX_VALUE
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = deepestNodeAt(child, x, y)
            if (found != null) {
                val r = Rect()
                found.getBoundsInScreen(r)
                val area = r.width().toLong() * r.height().toLong()
                if (area < bestArea) {
                    best = found
                    bestArea = area
                }
            }
        }
        if (best != null) return best

        return if (node.isClickable || node.isFocusable || node.isEditable ||
            node.isScrollable || node.isLongClickable) node else null
    }

    /**
     * First invoke the actual accessibility target. If a WebView exposes a focusable
     * element instead of a clickable node, focus it and send the TV's centre/OK action.
     */
    private fun performAtPointer(action: Int, fallbackAction: Int? = null): Boolean {
        var node = nodeAtPointer() ?: return false
        var depth = 0
        while (depth++ < 16) {
            if (node.isVisibleToUser) {
                if (node.performAction(action)) return true
                if (fallbackAction != null && node.performAction(fallbackAction)) return true

                val focused = node.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS) ||
                    node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                if (focused && action == AccessibilityNodeInfo.ACTION_CLICK) {
                    if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                    if (Build.VERSION.SDK_INT >= 33 &&
                        performGlobalAction(GLOBAL_ACTION_DPAD_CENTER)) return true
                }
            }
            val parent = node.parent ?: break
            node = parent
        }
        return false
    }

    private fun tap(durationMs: Long) {
        showCursor()

        // A semantic ACTION_CLICK can return true for a WebView/container node without
        // activating the actual DOM control. Prefer a real coordinate tap first so
        // browser links, canvas controls and custom app buttons receive normal touch input.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val x = cx.coerceIn(1f, resources.displayMetrics.widthPixels - 2f)
            val y = cy.coerceIn(1f, resources.displayMetrics.heightPixels - 2f)
            val path = Path().apply { moveTo(x, y); lineTo(x + 0.5f, y + 0.5f) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs.coerceAtLeast(60L)))
                .build()
            val dispatched = try {
                dispatchGesture(gesture, object : GestureResultCallback() {
                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        main.post { performAtPointer(AccessibilityNodeInfo.ACTION_CLICK) }
                    }
                }, main)
            } catch (_: Exception) { false }

            if (dispatched) return
        }

        // Fallback for devices/windows that reject gesture injection.
        performAtPointer(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun longPress() {
        showCursor()
        if (performAtPointer(
                AccessibilityNodeInfo.ACTION_LONG_CLICK,
                AccessibilityNodeInfo.ACTION_CLICK
            )) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val path = Path().apply { moveTo(cx, cy); lineTo(cx + 1f, cy + 1f) }
            dispatch(path, 850L)
        }
    }

    /** Scroll the scrollable accessibility node beneath the pointer, not a simulated touchscreen. */
    private fun scroll(dy: Float) {
        val root = rootInActiveWindow ?: return
        var node = nodeAtPointer() ?: root
        val action = if (dy >= 0f) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        while (true) {
            if (node.isScrollable && node.performAction(action)) return
            val parent = node.parent ?: break
            node = parent
        }
        // WebViews sometimes expose the scroll container as a sibling/ancestor of the hit node.
        val fallback = findScrollable(root)
        fallback?.performAction(action)
    }

    private fun findScrollable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isVisibleToUser && node.isScrollable) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findScrollable(child)
            if (found != null) return found
        }
        return null
    }

    private fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
            dispatch(path, durationMs)
        }
    }

    private fun dispatch(path: Path, durationMs: Long) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        try {
            val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
            dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, main)
        } catch (_: Exception) {
            // No touchscreen or a window transition; semantic accessibility actions are preferred.
        }
    }

    // ------------------------------------------------------------ text and keys

    private fun focusedInput(): AccessibilityNodeInfo? {
        val root = rootInActiveWindow ?: return null

        // findFocus(FOCUS_INPUT) can return the WebView/container itself on Android TV.
        // That node may be focused but is NOT an editable text field. Returning it early
        // prevents us from reaching the actual input/textarea/contenteditable descendant.
        val direct = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        if (direct?.isEditable == true) return direct

        val focusedEditable = findFocusedEditable(root)
        if (focusedEditable != null) return focusedEditable

        // Some WebView builds expose the editable child as accessibility-focused rather
        // than input-focused. Search editable descendants only; never paste into the
        // non-editable WebView container.
        return findEditableDescendant(root)
    }

    private fun findEditableDescendant(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isVisibleToUser && node.isEditable && node.isEnabled) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findEditableDescendant(child)
            if (found != null) return found
        }
        return null
    }

    private fun findFocusedEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isVisibleToUser && node.isEditable && (node.isFocused || node.isAccessibilityFocused)) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findFocusedEditable(child)
            if (found != null) return found
        }
        return null
    }

    private fun setText(node: AccessibilityNodeInfo, text: String): Boolean {
        val args = Bundle()
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    private fun setSelection(node: AccessibilityNodeInfo, start: Int, end: Int) {
        val args = Bundle()
        args.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, start)
        args.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, end)
        node.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, args)
    }

    private fun currentText(node: AccessibilityNodeInfo): String =
        if (node.isShowingHintText) "" else (node.text?.toString() ?: "")

    private fun typeText(s: String): Boolean {
        if (s.isEmpty()) return true
        val node = focusedInput()
        if (node != null) {
            val cur = currentText(node)
            val st = if (node.textSelectionStart in 0..cur.length) node.textSelectionStart else cur.length
            val en = if (node.textSelectionEnd in st..cur.length) node.textSelectionEnd else st
            val updated = cur.substring(0, st) + s + cur.substring(en)
            if (setText(node, updated)) {
                setSelection(node, st + s.length, st + s.length)
                return true
            }
            // Some WebView and browser editors reject SET_TEXT but accept the standard paste action.
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("VYOM Remote", s))
            if (node.performAction(AccessibilityNodeInfo.ACTION_PASTE)) return true
        }
        return false
    }

    private fun backspace() {
        val node = focusedInput() ?: return
        val cur = currentText(node)
        val st = if (node.textSelectionStart in 0..cur.length) node.textSelectionStart else cur.length
        val en = if (node.textSelectionEnd in st..cur.length) node.textSelectionEnd else st
        if (en > st) {
            setText(node, cur.substring(0, st) + cur.substring(en))
            setSelection(node, st, st)
        } else if (st > 0) {
            setText(node, cur.substring(0, st - 1) + cur.substring(st))
            setSelection(node, st - 1, st - 1)
        }
    }

    private fun enter() {
        val node = focusedInput()
        if (node != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)) return
        }
        if (Build.VERSION.SDK_INT >= 33) performGlobalAction(GLOBAL_ACTION_DPAD_CENTER)
    }

    private fun key(k: String) {
        when (k) {
            "backspace" -> backspace()
            "enter" -> enter()
            "ok" -> if (!dpad(k)) clickFocused()
            "up" -> if (!dpad(k)) moveAccessibilityFocus(View.FOCUS_UP)
            "down" -> if (!dpad(k)) moveAccessibilityFocus(View.FOCUS_DOWN)
            "left" -> if (!dpad(k)) moveAccessibilityFocus(View.FOCUS_LEFT)
            "right" -> if (!dpad(k)) moveAccessibilityFocus(View.FOCUS_RIGHT)
        }
    }

    /** Newer TVs can press the real remote buttons; older ones use the focus tree below. */
    private fun dpad(k: String): Boolean {
        if (Build.VERSION.SDK_INT < 33) return false
        return performGlobalAction(
            when (k) {
                "up" -> GLOBAL_ACTION_DPAD_UP
                "down" -> GLOBAL_ACTION_DPAD_DOWN
                "left" -> GLOBAL_ACTION_DPAD_LEFT
                "right" -> GLOBAL_ACTION_DPAD_RIGHT
                else -> GLOBAL_ACTION_DPAD_CENTER
            }
        )
    }

    /** OK presses what is highlighted now, not the item after it. */
    private fun clickFocused() {
        val root = rootInActiveWindow ?: return
        var node = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: root.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
        while (node != null) {
            if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
            node = node.parent
        }
    }

    /** Screen off (standby) where the TV allows it, otherwise the TV's own power menu. */
    fun sleep(): Boolean =
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)) ||
            performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)

    /**
     * Navigate the active window's accessibility focus tree. Unlike GLOBAL_ACTION_DPAD_*,
     * this works on Android TV versions before Android 13 as well.
     */
    private fun moveAccessibilityFocus(direction: Int, click: Boolean = false) {
        val root = rootInActiveWindow ?: return
        val current = root.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
            ?: root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        val target = findDirectionalTarget(root, current, direction)
        if (target != null) {
            val focused = target.performAction(AccessibilityNodeInfo.ACTION_FOCUS) ||
                target.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
            if (click && focused) target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return
        }

        // Web pages often expose a scrollable container rather than another focusable item.
        val scrollAction = when (direction) {
            View.FOCUS_DOWN, View.FOCUS_RIGHT -> AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
            View.FOCUS_UP, View.FOCUS_LEFT -> AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            else -> AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        }
        var node: AccessibilityNodeInfo? = current ?: root
        while (node != null) {
            if (node.isScrollable && node.performAction(scrollAction)) return
            node = node.parent
        }
        if (click) current?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    /** Select the nearest focusable item in the requested geometric direction. */
    private fun findDirectionalTarget(
        root: AccessibilityNodeInfo,
        current: AccessibilityNodeInfo?,
        direction: Int
    ): AccessibilityNodeInfo? {
        val origin = Rect()
        current?.getBoundsInScreen(origin)
        val hasOrigin = current != null && !origin.isEmpty
        var best: AccessibilityNodeInfo? = null
        var bestScore = Float.MAX_VALUE

        fun visit(node: AccessibilityNodeInfo) {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            val eligible = node.isVisibleToUser && rect.width() > 0 && rect.height() > 0 &&
                (node.isFocusable || node.isClickable || node.isCheckable || node.isEditable)
            if (eligible && node != current) {
                if (!hasOrigin) {
                    if (best == null) best = node
                } else {
                    val ox = origin.exactCenterX()
                    val oy = origin.exactCenterY()
                    val tx = rect.exactCenterX()
                    val ty = rect.exactCenterY()
                    val primary: Float
                    val cross: Float
                    val valid: Boolean
                    when (direction) {
                        View.FOCUS_UP -> { primary = oy - ty; cross = kotlin.math.abs(ox - tx); valid = ty < oy - 2f }
                        View.FOCUS_DOWN -> { primary = ty - oy; cross = kotlin.math.abs(ox - tx); valid = ty > oy + 2f }
                        View.FOCUS_LEFT -> { primary = ox - tx; cross = kotlin.math.abs(oy - ty); valid = tx < ox - 2f }
                        else -> { primary = tx - ox; cross = kotlin.math.abs(oy - ty); valid = tx > ox + 2f }
                    }
                    if (valid) {
                        val score = primary + cross * 1.8f + (cross * cross / (primary + 1f)) * 0.15f
                        if (score < bestScore) {
                            bestScore = score
                            best = node
                        }
                    }
                }
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                visit(child)
            }
        }
        visit(root)
        return best
    }

    private fun combo(c: String) {
        val node = focusedInput()
        when (c) {
            "copy" -> node?.performAction(AccessibilityNodeInfo.ACTION_COPY)
            "paste" -> node?.performAction(AccessibilityNodeInfo.ACTION_PASTE)
            "cut" -> node?.performAction(AccessibilityNodeInfo.ACTION_CUT)
            "all" -> if (node != null) setSelection(node, 0, currentText(node).length)
        }
    }

    private fun global(a: String) {
        when (a) {
            "back" -> performGlobalAction(GLOBAL_ACTION_BACK)
            "home" -> performGlobalAction(GLOBAL_ACTION_HOME)
            "recents" -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            "notifications" -> performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            "power" -> performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
            "lock" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            "screenshot" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
        }
    }

    // ------------------------------------------------------------ PC shortcuts on a physical keyboard, system-wide

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (remotePointerMode) {
            if (event.action != KeyEvent.ACTION_DOWN) return event.keyCode == KeyEvent.KEYCODE_DPAD_CENTER
            val step = if (event.repeatCount > 0) 34f else 22f
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> { showCursor(); moveCursor(-step, 0f); return true }
                KeyEvent.KEYCODE_DPAD_RIGHT -> { showCursor(); moveCursor(step, 0f); return true }
                KeyEvent.KEYCODE_DPAD_UP -> { showCursor(); if (event.repeatCount > 2) scroll(110f) else moveCursor(0f, -step); return true }
                KeyEvent.KEYCODE_DPAD_DOWN -> { showCursor(); if (event.repeatCount > 2) scroll(-110f) else moveCursor(0f, step); return true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> { showCursor(); tap(if (event.repeatCount > 0) 650 else 45); return true }
            }
        }
        if (event.action != KeyEvent.ACTION_DOWN) return false
        val ctrl = event.isCtrlPressed
        val alt = event.isAltPressed
        val meta = event.isMetaPressed
        return when {
            (ctrl || meta) && event.keyCode == KeyEvent.KEYCODE_SPACE -> {
                InputBridge.pending = "spotlight"
                goHome()
                true
            }
            alt && event.keyCode == KeyEvent.KEYCODE_TAB -> {
                performGlobalAction(GLOBAL_ACTION_RECENTS)
                true
            }
            ctrl && alt && event.keyCode == KeyEvent.KEYCODE_T -> {
                InputBridge.pending = "terminal"
                goHome()
                true
            }
            meta && event.keyCode == KeyEvent.KEYCODE_D -> {
                goHome()
                true
            }
            else -> false
        }
    }
}
