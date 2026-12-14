package com.simplenote.app.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Light ("Kertas Terang") raw tokens
val LightPaperBackground = Color(0xFFF8F5F0)
val LightCardSurface = Color(0xFFFFFFFF)
val LightRaisedSurface = Color(0xFFF1ECE4)
val LightCharcoalInk = Color(0xFF1C1917)
val LightStoneMuted = Color(0xFF78716C)
val LightBorderBeige = Color(0xFFE8E0D8)
val LightTerracottaLight = Color(0xFFFDF6F0)
val LightEmeraldLight = Color(0xFFECFDF5)

// Dark ("Malam Hangat") raw tokens
val DarkPaperBackground = Color(0xFF121110)
val DarkCardSurface = Color(0xFF1C1A18)
val DarkRaisedSurface = Color(0xFF242220)
val DarkCharcoalInk = Color(0xFFF5F3EF)
val DarkStoneMuted = Color(0xFFA8A29E)
val DarkBorderBeige = Color(0xFF2C2926)
val DarkTerracottaLight = Color(0xFF2B1A13)
val DarkEmeraldLight = Color(0xFF112921)

object AlmiActiveThemeState {
    var isDark by mutableStateOf(false)
}

// Semantic Data Accents (Warna untuk Data)
val TerracottaPrimary: Color
    get() = if (AlmiActiveThemeState.isDark) Color(0xFFE06938) else Color(0xFFC1440E)
val TerracottaDark = Color(0xFF983208)
val TerracottaLight: Color
    get() = if (AlmiActiveThemeState.isDark) DarkTerracottaLight else LightTerracottaLight

val EmeraldPrimary: Color
    get() = if (AlmiActiveThemeState.isDark) Color(0xFF34D399) else Color(0xFF059669)
val EmeraldLight: Color
    get() = if (AlmiActiveThemeState.isDark) DarkEmeraldLight else LightEmeraldLight
val EmeraldDark = Color(0xFF047857)
val EmeraldMuted = Color(0xFF065F46)

// Reactive Surface & Ink Tokens (Tinta untuk Chrome)
val PaperBackground: Color
    get() = if (AlmiActiveThemeState.isDark) DarkPaperBackground else LightPaperBackground
val CharcoalInk: Color
    get() = if (AlmiActiveThemeState.isDark) DarkCharcoalInk else LightCharcoalInk
val CardSurface: Color
    get() = if (AlmiActiveThemeState.isDark) DarkCardSurface else LightCardSurface
val RaisedSurface: Color
    get() = if (AlmiActiveThemeState.isDark) DarkRaisedSurface else LightRaisedSurface
val StoneMuted: Color
    get() = if (AlmiActiveThemeState.isDark) DarkStoneMuted else LightStoneMuted
val BorderBeige: Color
    get() = if (AlmiActiveThemeState.isDark) DarkBorderBeige else LightBorderBeige

val NeutralCtaBg: Color
    get() = if (AlmiActiveThemeState.isDark) Color(0xFFF5F3EF) else Color(0xFF1C1917)
val NeutralCtaInk: Color
    get() = if (AlmiActiveThemeState.isDark) Color(0xFF121110) else Color(0xFFFFFFFF)

val SuccessGreen = Color(0xFF10B981)
val InfoAmber = Color(0xFFF59E0B)
val DangerRed: Color
    get() = if (AlmiActiveThemeState.isDark) Color(0xFFF87171) else Color(0xFFDC2626)

val WarmChartPalette = listOf(
    Color(0xFFC1440E), // Terracotta primary
    Color(0xFFD97706), // Amber gold
    Color(0xFFEA580C), // Burnt sienna
    Color(0xFF0F766E), // Deep teal
    Color(0xFF4D7C0F), // Warm olive
    Color(0xFFBE185D), // Dusty rose
    Color(0xFF475569), // Slate ink
    Color(0xFFB45309), // Warm ochre
    Color(0xFFE11D48), // Crimson rose
    Color(0xFF78716C)  // Warm stone
)
