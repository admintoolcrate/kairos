package app.kairos.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The ToolCrate family palette (docs/family-look.md): black on white, true black at night, and
 * its cover's teal cloth and aqua foil: by day the accent is the cloth with foil on it,
 * at night the foil with cloth on it.
 * There is no red anywhere: errors use ink, because nothing in Kairos should look like an alarm.
 */
object Mono {
    // Light
    val Page = Color(0xFFFFFFFF)
    val Card = Color(0xFFF7F7F6)
    val Raised = Color(0xFFF0F0EE)
    val High = Color(0xFFF3F3F2)
    val Tint = Color(0xFFD8F0F0)
    val Ink = Color(0xFF111111)
    val Muted = Color(0xFF6E6E6E)
    val Line = Color(0xFFCFCFCC)
    val Hairline = Color(0xFFEAEAE8)
    val Accent = Color(0xFF0F2628)
    val OnAccent = Color(0xFF8FD3D3)

    // Dark (true black)
    val NightPage = Color(0xFF000000)
    val NightCard = Color(0xFF0E0E0D)
    val NightRaised = Color(0xFF171717)
    val NightHigh = Color(0xFF121212)
    val NightTint = Color(0xFF0F2628)
    // Softer at night: a warm off-white, and the foil mixed a fifth toward the cloth.
    val NightInk = Color(0xFFEBE8E3)
    val NightMuted = Color(0xFF8F8C87)
    val NightLine = Color(0xFF3A3A3A)
    val NightHairline = Color(0xFF1D1C1A)
    val NightAccent = Color(0xFF75B0B1)
    val NightOnAccent = Color(0xFF0F2628)
}
