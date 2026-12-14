package com.simplenote.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFC1440E),
    onPrimary = Color.White,
    primaryContainer = LightTerracottaLight,
    onPrimaryContainer = TerracottaDark,
    background = LightPaperBackground,
    onBackground = LightCharcoalInk,
    surface = LightCardSurface,
    onSurface = LightCharcoalInk,
    surfaceVariant = LightRaisedSurface,
    onSurfaceVariant = LightStoneMuted,
    outline = LightBorderBeige
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFE06938),
    onPrimary = Color(0xFF121110),
    primaryContainer = DarkTerracottaLight,
    onPrimaryContainer = Color(0xFFF5F3EF),
    background = DarkPaperBackground,
    onBackground = DarkCharcoalInk,
    surface = DarkCardSurface,
    onSurface = DarkCharcoalInk,
    surfaceVariant = DarkRaisedSurface,
    onSurfaceVariant = DarkStoneMuted,
    outline = DarkBorderBeige
)

@Composable
fun SimpleNoteTheme(
    themeMode: String = "light",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        "dark" -> true
        "system" -> systemDark
        else -> false
    }

    AlmiActiveThemeState.isDark = isDark
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val barColor = colorScheme.background.toArgb()
            window.statusBarColor = barColor
            window.navigationBarColor = barColor
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
