package com.shiva.vyom.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import kotlin.math.abs
import kotlin.math.hypot

/** 5x7 dot font. 'X' = lit dot, 'R' = red dot, '.' = off (ghost) dot. */
object DotFont {
    private fun blank() = List(7) { "....." }
    val glyphs: Map<Char, List<String>> = mapOf(
        ' ' to blank(),
        '?' to listOf(".XXX.", "X...X", "....X", "...X.", "..X..", ".....", "..X.."),
        ':' to listOf(".", ".", "R", ".", "R", ".", "."),
        '0' to listOf(".XXX.", "X...X", "X..XX", "X.X.X", "XX..X", "X...X", ".XXX."),
        '1' to listOf("..X..", ".XX..", "..X..", "..X..", "..X..", "..X..", ".XXX."),
        '2' to listOf(".XXX.", "X...X", "....X", "...X.", "..X..", ".X...", "XXXXX"),
        '3' to listOf("XXXXX", "...X.", "..X..", "...X.", "....X", "X...X", ".XXX."),
        '4' to listOf("...X.", "..XX.", ".X.X.", "X..X.", "XXXXX", "...X.", "...X."),
        '5' to listOf("XXXXX", "X....", "XXXX.", "....X", "....X", "X...X", ".XXX."),
        '6' to listOf("..XX.", ".X...", "X....", "XXXX.", "X...X", "X...X", ".XXX."),
        '7' to listOf("XXXXX", "....X", "...X.", "..X..", ".X...", ".X...", ".X..."),
        '8' to listOf(".XXX.", "X...X", "X...X", ".XXX.", "X...X", "X...X", ".XXX."),
        '9' to listOf(".XXX.", "X...X", "X...X", ".XXXX", "....X", "...X.", ".XX.."),
        'A' to listOf(".XXX.", "X...X", "X...X", "XXXXX", "X...X", "X...X", "X...X"),
        'B' to listOf("XXXX.", "X...X", "X...X", "XXXX.", "X...X", "X...X", "XXXX."),
        'C' to listOf(".XXX.", "X...X", "X....", "X....", "X....", "X...X", ".XXX."),
        'D' to listOf("XXXX.", "X...X", "X...X", "X...X", "X...X", "X...X", "XXXX."),
        'E' to listOf("XXXXX", "X....", "X....", "XXXX.", "X....", "X....", "XXXXX"),
        'F' to listOf("XXXXX", "X....", "X....", "XXXX.", "X....", "X....", "X...."),
        'G' to listOf(".XXX.", "X...X", "X....", "X.XXX", "X...X", "X...X", ".XXX."),
        'H' to listOf("X...X", "X...X", "X...X", "XXXXX", "X...X", "X...X", "X...X"),
        'I' to listOf(".XXX.", "..X..", "..X..", "..X..", "..X..", "..X..", ".XXX."),
        'J' to listOf("..XXX", "...X.", "...X.", "...X.", "...X.", "X..X.", ".XX.."),
        'K' to listOf("X...X", "X..X.", "X.X..", "XX...", "X.X..", "X..X.", "X...X"),
        'L' to listOf("X....", "X....", "X....", "X....", "X....", "X....", "XXXXX"),
        'M' to listOf("X...X", "XX.XX", "X.X.X", "X...X", "X...X", "X...X", "X...X"),
        'N' to listOf("X...X", "XX..X", "X.X.X", "X..XX", "X...X", "X...X", "X...X"),
        'O' to listOf(".XXX.", "X...X", "X...X", "X...X", "X...X", "X...X", ".XXX."),
        'P' to listOf("XXXX.", "X...X", "X...X", "XXXX.", "X....", "X....", "X...."),
        'Q' to listOf(".XXX.", "X...X", "X...X", "X...X", "X.X.X", "X..X.", ".XX.X"),
        'R' to listOf("XXXX.", "X...X", "X...X", "XXXX.", "X.X..", "X..X.", "X...X"),
        'S' to listOf(".XXXX", "X....", "X....", ".XXX.", "....X", "....X", "XXXX."),
        'T' to listOf("XXXXX", "..X..", "..X..", "..X..", "..X..", "..X..", "..X.."),
        'U' to listOf("X...X", "X...X", "X...X", "X...X", "X...X", "X...X", ".XXX."),
        'V' to listOf("X...X", "X...X", "X...X", "X...X", "X...X", ".X.X.", "..X.."),
        'W' to listOf("X...X", "X...X", "X...X", "X.X.X", "X.X.X", "XX.XX", "X...X"),
        'X' to listOf("X...X", "X...X", ".X.X.", "..X..", ".X.X.", "X...X", "X...X"),
        'Y' to listOf("X...X", "X...X", ".X.X.", "..X..", "..X..", "..X..", "..X.."),
        'Z' to listOf("XXXXX", "....X", "...X.", "..X..", ".X...", "X....", "XXXXX")
    )

    fun of(c: Char): List<String> = glyphs[c] ?: glyphs['?']!!
}

/** 9x9 dot icons, generated the same way as the design mock. */
object DotIcons {
    private val FIXED: Map<String, List<String>> = mapOf(
        "chat" to listOf(".........", ".XXXXXXX.", "X.......X", "X..R.R..X", "X.......X", ".XXXXXXX.", "..XX.....", "..X......", "........."),
        "phone" to listOf("..XXXXX..", "..X...X..", "..X...X..", "..X...X..", "..X...X..", "..X...X..", "..XXXXX..", "....R....", "........."),
        "wrench" to listOf("...XXX...", "...X.X...", "XXXXXXXXX", "X.......X", "X...R...X", "X.......X", "XXXXXXXXX", ".........", "........."),
        "folder" to listOf(".........", "XXXX.....", "X..X.....", "XXXXXXXXX", "X.......X", "X...R...X", "X.......X", "XXXXXXXXX", "........."),
        "pin" to listOf("...XXX...", "...XXX...", "...XXX...", "..XXXXX..", "....X....", "....X....", "....R....", "....R....", "........."),
        "back" to listOf(".........", "...X.....", "..X......", ".X.......", "XXXXXXXXX", ".X.......", "..X......", "...X.....", "........."),
        "reload" to listOf("...XXXRRR", ".XX....R.", ".X.......", "X.......X", "X.......X", "X.......X", ".X.....X.", ".XX...XX.", "...XXX..."),
        "plus" to listOf(".........", "....X....", "....X....", "....X....", ".XXXRXXX.", "....X....", "....X....", "....X....", "........."),
        "close" to listOf(".........", ".X.....X.", "..X...X..", "...X.X...", "....R....", "...X.X...", "..X...X..", ".X.....X.", "........."),
        "home" to listOf("....X....", "...X.X...", "..X...X..", ".X.....X.", ".X.....X.", ".X..R..X.", ".X..R..X.", ".XXXXXXX.", "........."),
        "bolt" to listOf("......X..", ".....X...", "....X....", "...X.....", ".XXXXXX..", ".....X...", "....X....", "...X.....", "..R......"),
        "forward" to listOf(".........", ".....X...", "......X..", ".......X.", "XXXXXXXXX", ".......X.", "......X..", ".....X...", ".........")
    )

    private val cache = HashMap<String, List<String>>()
    fun get(name: String): List<String> = cache.getOrPut(name) { build(name) }

    private fun build(name: String): List<String> {
        FIXED[name]?.let { return it }
        val g = Array(9) { CharArray(9) { '.' } }
        fun on(x: Int, y: Int, c: Char = 'X') {
            if (x in 0..8 && y in 0..8) g[y][x] = c
        }
        for (y in 0..8) for (x in 0..8) {
            val dx = x - 4
            val dy = y - 4
            val dist = hypot(dx.toDouble(), dy.toDouble())
            when (name) {
                "globe" -> if (abs(dist - 4.0) < 0.6 || dx == 0 || dy == 0) on(x, y)
                "spark" -> if (abs(dx) * abs(dy) <= 2 && abs(dx) + abs(dy) <= 4) on(x, y)
                "gear" -> if (abs(dist - 2.9) < 0.6) on(x, y)
            }
        }
        when (name) {
            "globe", "spark" -> on(4, 4, 'R')
            "gear" -> {
                listOf(4 to 0, 4 to 8, 0 to 4, 8 to 4, 1 to 1, 7 to 1, 1 to 7, 7 to 7).forEach { on(it.first, it.second) }
                on(4, 4, 'R')
            }
            "code" -> {
                listOf(2 to 2, 1 to 3, 0 to 4, 1 to 5, 2 to 6, 6 to 2, 7 to 3, 8 to 4, 7 to 5, 6 to 6).forEach { on(it.first, it.second) }
                listOf(5 to 2, 4 to 4, 3 to 6).forEach { on(it.first, it.second, 'R') }
            }
            "terminal" -> {
                listOf(1 to 2, 2 to 3, 3 to 4, 2 to 5, 1 to 6).forEach { on(it.first, it.second) }
                listOf(5 to 6, 6 to 6, 7 to 6).forEach { on(it.first, it.second, 'R') }
            }
            "grid" -> for (bx in listOf(0, 3, 6)) for (by in listOf(0, 3, 6)) for (ox in 0..1) for (oy in 0..1) {
                on(bx + ox, by + oy, if (bx == 3 && by == 3) 'R' else 'X')
            }
            "files" -> {
                for (x in 0..8) { on(x, 2); on(x, 7) }
                for (y in 2..7) { on(0, y); on(8, y) }
                on(0, 1, 'R'); on(1, 1, 'R'); on(2, 1, 'R')
            }
        }
        return g.map { String(it) }
    }
}

/** The Vyom mark: a V made of dots, the tip is the one red dot. 7 columns x 6 rows. */
val VMARK = listOf("X.....X", "X.....X", ".X...X.", ".X...X.", "..X.X..", "...R...")

fun textCols(text: String): Int = text.sumOf { DotFont.of(it)[0].length + 1 } - 1

/** Draws a dot grid. reveal (0..1) lights the dots in reading order, used by the splash. */
fun DrawScope.drawMatrix(
    rows: List<String>,
    origin: Offset,
    pitch: Float,
    radius: Float,
    on: Color = Vx.Ivory,
    ghost: Color? = Vx.Ghost,
    reveal: Float = 1f
) {
    val n = rows.size * rows[0].length
    rows.forEachIndexed { j, row ->
        row.forEachIndexed { i, c ->
            val idx = j * row.length + i
            val lit = reveal >= 1f || idx < reveal * n
            val col: Color? = when {
                c == '.' -> ghost
                !lit -> ghost
                c == 'R' -> Vx.Ember
                else -> on
            }
            if (col != null) {
                drawCircle(
                    color = col,
                    radius = radius,
                    center = Offset(origin.x + i * pitch + pitch / 2f, origin.y + j * pitch + pitch / 2f)
                )
            }
        }
    }
}

/** Draws text with the dot font. reveal (0..1) lights it column by column. */
fun DrawScope.drawDotText(
    text: String,
    origin: Offset,
    pitch: Float,
    radius: Float,
    on: Color = Vx.Ivory,
    ghost: Color? = Vx.Ghost,
    reveal: Float = 1f
) {
    val total = textCols(text)
    var base = 0
    text.forEach { ch ->
        val rows = DotFont.of(ch)
        val w = rows[0].length
        for (j in rows.indices) for (i in 0 until w) {
            val c = rows[j][i]
            val lit = reveal >= 1f || (base + i) < reveal * total
            val col: Color? = when {
                c == '.' -> ghost
                !lit -> ghost
                c == 'R' -> Vx.Ember
                else -> on
            }
            if (col != null) {
                drawCircle(
                    color = col,
                    radius = radius,
                    center = Offset(origin.x + (base + i) * pitch + pitch / 2f, origin.y + j * pitch + pitch / 2f)
                )
            }
        }
        base += w + 1
    }
}

@Composable
fun DotText(
    text: String,
    pitch: Dp,
    color: Color = Vx.Ivory,
    ghost: Boolean = false,
    reveal: () -> Float = { 1f },
    modifier: Modifier = Modifier
) {
    val cols = remember(text) { textCols(text) }
    Canvas(modifier.size(pitch * cols, pitch * 7)) {
        val p = pitch.toPx()
        drawDotText(text, Offset.Zero, p, p * 0.34f, color, if (ghost) Vx.Ghost else null, reveal())
    }
}

@Composable
fun VyomMark(size: Dp, modifier: Modifier = Modifier, ghost: Boolean = false) {
    Canvas(modifier.size(size)) {
        val pitch = this.size.width / 7f
        drawMatrix(VMARK, Offset.Zero, pitch, pitch * 0.36f, ghost = if (ghost) Vx.Ghost else null)
    }
}

@Composable
fun GlyphIcon(glyph: String, size: Dp, modifier: Modifier = Modifier) {
    val rows = remember(glyph) { DotIcons.get(glyph) }
    Canvas(modifier.size(size)) {
        val pitch = this.size.minDimension / 9f
        drawMatrix(rows, Offset.Zero, pitch, pitch * 0.30f, ghost = Color(0xFF19191C))
    }
}

@Composable
fun LetterIcon(label: String, size: Dp, modifier: Modifier = Modifier) {
    val rows = remember(label) { DotFont.of(label.firstOrNull()?.uppercaseChar() ?: '?') }
    Canvas(modifier.size(size)) {
        val pitch = this.size.minDimension / 9f
        drawMatrix(rows, Offset(pitch * 2f, pitch), pitch, pitch * 0.30f, ghost = Color(0xFF19191C))
    }
}
