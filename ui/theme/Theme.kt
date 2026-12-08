package com.mayak.radar.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.mayak.radar.model.ThemeMode

data class MayakExtendedColors(
    val isDark: Boolean,
    val radarBg: Color,
    val radarRing: Color,
    val radarAccent: Color,
    val meshAmber: Color,
    val onlineGreen: Color,
    val cardBorder: Color,
    val textMuted: Color,
    val catHelp: Color,
    val catTaxi: Color,
    val catAuto: Color,
    val catFound: Color
)

val DarkExtended = MayakExtendedColors(
    isDark = true,
    radarBg = Color(0xFF09121D),
    radarRing = Color(0xFF1F384D),
    radarAccent = Color(0xFF10B981),
    meshAmber = Color(0xFFF59E0B),
    onlineGreen = Color(0xFF10B981),
    cardBorder = Color(0xFF1E293B),
    textMuted = Color(0xFF94A3B8),
    catHelp = Color(0xFFF43F5E),
    catTaxi = Color(0xFF38BDF8),
    catAuto = Color(0xFFF59E0B),
    catFound = Color(0xFF10B981)
)

val LightExtended = MayakExtendedColors(
    isDark = false,
    radarBg = Color(0xFFEFF6FF),
    radarRing = Color(0xFFCBD5E1),
    radarAccent = Color(0xFF059669),
    meshAmber = Color(0xFFD97706),
    onlineGreen = Color(0xFF059669),
    cardBorder = Color(0xFFE2E8F0),
    textMuted = Color(0xFF64748B),
    catHelp = Color(0xFFE11D48),
    catTaxi = Color(0xFF0284C7),
    catAuto = Color(0xFFD97706),
    catFound = Color(0xFF059669)
)

val LocalMayakColors = staticCompositionLocalOf { DarkExtended }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF10B981),
    onPrimary = Color(0xFF022C22),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    tertiary = Color(0xFFF59E0B),
    background = Color(0xFF0B111A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131C2B),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B2638),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF283548)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0284C7),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun MayakTheme(
    themeMode: ThemeMode,
    isRtl: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (useDark) DarkColorScheme else LightColorScheme
    val extended = if (useDark) DarkExtended else LightExtended
    val layoutDir = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colors.background.toArgb()
                window.navigationBarColor = colors.surface.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalMayakColors provides extended,
        LocalLayoutDirection provides layoutDir
    ) {
        MaterialTheme(
            colorScheme = colors,
            content = content
        )
    }
}
