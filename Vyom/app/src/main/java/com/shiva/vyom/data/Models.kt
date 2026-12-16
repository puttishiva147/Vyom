package com.shiva.vyom.data

import android.provider.Settings

data class Shortcut(
    val id: String,
    val label: String,
    val pkg: String? = null,
    val url: String? = null,
    val action: String? = null,
    val glyph: String? = null,
    val shortcutId: String? = null,
    val shortcutPkg: String? = null,
    val webApp: Boolean = false
)

data class DesktopItem(val shortcut: Shortcut, val x: Int, val y: Int)

object Defaults {
    val dock = listOf(
        Shortcut("browser", "Browser", url = "vyom://start", glyph = "globe"),
        Shortcut("claude", "Claude", url = "https://claude.ai", glyph = "chat", webApp = true),
        Shortcut("claude-code", "Claude Code", url = "https://claude.ai/code", glyph = "spark", webApp = true),
        Shortcut("codex", "Codex", url = "https://chatgpt.com/codex", glyph = "bolt", webApp = true),
        Shortcut("vscode", "VS Code", url = "https://vscode.dev", glyph = "code", webApp = true),
        Shortcut("termux", "Terminal", pkg = "com.termux", glyph = "terminal"),
        Shortcut("settings", "Settings", action = Settings.ACTION_SETTINGS, glyph = "gear")
    )

    val desktop = listOf(
        DesktopItem(Shortcut("setup:pair", "Pair phone", glyph = "phone"), 120, 560),
        DesktopItem(Shortcut("setup:devkit", "Dev kit", glyph = "wrench"), 300, 560),
        DesktopItem(Shortcut("codespaces", "Codespaces", url = "https://github.com/codespaces", glyph = "code", webApp = true), 480, 560),
        DesktopItem(Shortcut("github", "GitHub", url = "https://github.com", glyph = "globe", webApp = true), 660, 560)
    )
}
