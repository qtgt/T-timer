package com.qtgt.ttimer.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The app's phase colours, shared by the icon, the rings and the schedule chips. */
object Palette {
    val Prepare = Color(0xFF8B5CF6)
    val Work = Color(0xFFF97316)
    val Rest = Color(0xFF0EA5E9)
    val SetRest = Color(0xFF10B981)
    val Done = Color(0xFF22C55E)

    fun phase(kind: String): Color = when (kind) {
        "prepare" -> Prepare
        "work" -> Work
        "rest" -> Rest
        "setRest" -> SetRest
        else -> Done
    }
}

data class AppColors(
    val bg: Color,
    val bgGlow: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val track: Color,
    val ink: Color,
    val danger: Color,
    val tileTop: Color,
    val tileBottom: Color
)

val LightAppColors = AppColors(
    bg = Color(0xFFF4F5F7),
    bgGlow = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF1F3F6),
    line = Color(0xFFE3E6EC),
    text = Color(0xFF12161F),
    muted = Color(0xFF687083),
    track = Color(0xFFE7E9EF),
    ink = Color(0xFF1E293B),
    danger = Color(0xFFDC2626),
    tileTop = Color(0xFFFFFFFF),
    tileBottom = Color(0xFFE2E8F3)
)

val DarkAppColors = AppColors(
    bg = Color(0xFF0B0F17),
    bgGlow = Color(0xFF131A27),
    surface = Color(0xFF121826),
    surface2 = Color(0xFF1A2233),
    line = Color(0xFF253046),
    text = Color(0xFFF1F5FB),
    muted = Color(0xFF94A0B8),
    track = Color(0xFF222C40),
    ink = Color(0xFFFFFFFF),
    danger = Color(0xFFF87171),
    tileTop = Color(0xFF1A2233),
    tileBottom = Color(0xFF090D16)
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

val colors: AppColors
    @Composable @ReadOnlyComposable get() = LocalAppColors.current

fun resolveDark(theme: String, systemDark: Boolean): Boolean = when (theme) {
    "dark" -> true
    "light" -> false
    else -> systemDark
}

@Composable
fun systemDark(): Boolean = isSystemInDarkTheme()

@Composable
fun TTimerTheme(dark: Boolean, content: @Composable () -> Unit) {
    val ac = if (dark) DarkAppColors else LightAppColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = Palette.Work, onPrimary = Color.White, onSecondary = Color.White,
            background = ac.bg, onBackground = ac.text,
            surface = ac.surface, onSurface = ac.text,
            surfaceVariant = ac.surface2, onSurfaceVariant = ac.muted,
            outline = ac.line, outlineVariant = ac.line,
            error = ac.danger, onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = Palette.Work, onPrimary = Color.White, onSecondary = Color.White,
            background = ac.bg, onBackground = ac.text,
            surface = ac.surface, onSurface = ac.text,
            surfaceVariant = ac.surface2, onSurfaceVariant = ac.muted,
            outline = ac.line, outlineVariant = ac.line,
            error = ac.danger, onError = Color.White
        )
    }
    CompositionLocalProvider(LocalAppColors provides ac) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
