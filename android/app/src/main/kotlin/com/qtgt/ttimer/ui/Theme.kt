/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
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
import com.qtgt.ttimer.ActivityColors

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
    val tileBottom: Color,
    val sandInk: Color,
    val sandFill: Color,
    val prepare: Color = Palette.Prepare,
    val work: Color = Palette.Work,
    val rest: Color = Palette.Rest,
    val setRest: Color = Palette.SetRest,
    val done: Color = Palette.Done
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
    tileBottom = Color(0xFFE2E8F3),
    sandInk = Color(0xFFA16207),
    sandFill = Color(0xFFE3A72F)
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
    tileBottom = Color(0xFF090D16),
    sandInk = Color(0xFFF5C04A),
    sandFill = Color(0xFFF5C04A)
)

/** Sand palette: ink is used for the digits and the logo T, fill for the hourglass inside the dial. */
fun withSand(base: AppColors, sand: String, dark: Boolean): AppColors {
    val ink: Color
    val fill: Color
    if (sand.length == 7 && sand[0] == '#') {
        val rgb = sand.substring(1).toLongOrNull(16)
        if (rgb != null) {
            fill = Color((0xFF000000L or rgb).toInt())
            ink = if (dark) blend(fill, Color.White, 0.10f) else blend(fill, Color.Black, 0.34f)
            return base.copy(sandInk = ink, sandFill = fill)
        }
    }
    when (sand) {
        "slate" -> if (dark) { ink = Color(0xFFA9B8D6); fill = ink } else { ink = Color(0xFF475569); fill = Color(0xFF7C8DB0) }
        "mint" -> if (dark) { ink = Color(0xFF5EEAD4); fill = Color(0xFF34D399) } else { ink = Color(0xFF047857); fill = Color(0xFF34D399) }
        "rose" -> if (dark) { ink = Color(0xFFFDA4AF); fill = Color(0xFFFB7185) } else { ink = Color(0xFFBE123C); fill = Color(0xFFFB7185) }
        else -> if (dark) { ink = Color(0xFFF5C04A); fill = ink } else { ink = Color(0xFFA16207); fill = Color(0xFFE3A72F) }
    }
    return base.copy(sandInk = ink, sandFill = fill)
}

/** Mixes two colours: t = 0 gives a, t = 1 gives b. */
fun mixColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t
)

private fun blend(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

val colors: AppColors
    @Composable @ReadOnlyComposable get() = LocalAppColors.current

/** Colour of an activity kind, following the user's activity colours. */
fun AppColors.phase(kind: String): Color = when (kind) {
    "prepare" -> prepare
    "work" -> work
    "rest" -> rest
    "setRest" -> setRest
    else -> done
}

/** Parses "#rrggbb"; returns null when the text is not a full hex colour. */
fun parseHexColor(hex: String, fallback: Color): Color {
    val v = hex.trim()
    if (v.length != 7 || v[0] != '#') return fallback
    val rgb = v.substring(1).toLongOrNull(16) ?: return fallback
    return Color((0xFF000000L or rgb).toInt())
}

fun resolveDark(theme: String, systemDark: Boolean): Boolean = when (theme) {
    "dark" -> true
    "light" -> false
    else -> systemDark
}

@Composable
fun systemDark(): Boolean = isSystemInDarkTheme()

@Composable
fun TTimerTheme(dark: Boolean, sand: String = "sand", activityColors: ActivityColors = ActivityColors(), content: @Composable () -> Unit) {
    val base = withSand(if (dark) DarkAppColors else LightAppColors, sand, dark)
    val ac = base.copy(
        prepare = parseHexColor(activityColors.prepare, Palette.Prepare),
        work = parseHexColor(activityColors.work, Palette.Work),
        rest = parseHexColor(activityColors.rest, Palette.Rest),
        setRest = parseHexColor(activityColors.setRest, Palette.SetRest)
    )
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
