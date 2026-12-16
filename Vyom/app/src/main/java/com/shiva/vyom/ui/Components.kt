package com.shiva.vyom.ui

import androidx.compose.ui.input.pointer.isPressed

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.shiva.vyom.DesktopState
import com.shiva.vyom.data.Shortcut
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ------------------------------------------------------------------ icon cache

object IconCache {
    private val cache = HashMap<String, ImageBitmap?>()

    fun clear() = cache.clear()

    fun get(ctx: Context, pkg: String): ImageBitmap? {
        if (cache.containsKey(pkg)) return cache[pkg]
        val bmp = try {
            ctx.packageManager.getApplicationIcon(pkg).toBitmap(144, 144).asImageBitmap()
        } catch (e: Exception) {
            null
        }
        cache[pkg] = bmp
        return bmp
    }
}

// ------------------------------------------------------------------ shortcut icon

@Composable
fun ShortcutIcon(s: Shortcut, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val glyph = s.glyph
    val bmp = remember(s.pkg, glyph) { if (glyph == null) s.pkg?.let { IconCache.get(ctx, it) } else null }
    when {
        glyph != null -> GlyphIcon(glyph, size, modifier)
        bmp != null -> Image(bitmap = bmp, contentDescription = s.label, modifier = modifier.size(size))
        else -> LetterIcon(s.label, size, modifier)
    }
}

// ------------------------------------------------------------------ haptics + click sounds

class Feedback(private val view: View, private val state: DesktopState) {
    fun tap() {
        if (state.haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (state.sounds) view.playSoundEffect(SoundEffectConstants.CLICK)
    }

    fun heavy() {
        if (state.haptics) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        if (state.sounds) view.playSoundEffect(SoundEffectConstants.CLICK)
    }

    fun tick() {
        if (state.haptics) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }
}

@Composable
fun rememberFeedback(state: DesktopState): Feedback {
    val view = LocalView.current
    return remember(view, state) { Feedback(view, state) }
}

// ------------------------------------------------------------------ animation + input helpers

/** Soft pop-in (fade + slight scale). Instant in performance mode. */
fun Modifier.popIn(state: DesktopState): Modifier = composed {
    val a = remember { Animatable(if (state.perf) 1f else 0f) }
    LaunchedEffect(Unit) { if (a.value < 1f) a.animateTo(1f, tween(180)) }
    graphicsLayer {
        alpha = a.value
        val sc = 0.94f + 0.06f * a.value
        scaleX = sc
        scaleY = sc
    }
}

/** Right mouse button click. */
fun Modifier.secondaryClick(onClick: () -> Unit): Modifier = composed {
    val current by rememberUpdatedState(onClick)
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val e = awaitPointerEvent(PointerEventPass.Initial)
                if (e.type == PointerEventType.Press && e.buttons.isPressed(1)) current()
            }
        }
    }
}
