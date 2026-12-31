/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qtgt.ttimer.Backup
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.TimerController

private val SAND_SWATCHES = listOf("#f5c04a", "#fb923c", "#f472b6", "#a78bfa", "#38bdf8", "#2dd4bf", "#a3e635")
private val COLOR_SWATCHES = listOf(
    "#8b5cf6", "#f97316", "#0ea5e9", "#10b981", "#ef4444", "#f59e0b",
    "#eab308", "#84cc16", "#14b8a6", "#06b6d4", "#3b82f6", "#6366f1",
    "#a855f7", "#ec4899", "#64748b", "#94a3b8"
)

/** Returns "#rrggbb" in lower case when the text is a full hex colour, otherwise null. */
private fun normalizeHex(text: String): String? {
    val v = text.trim().lowercase()
    if (v.length != 7 || v[0] != '#') return null
    return if (v.substring(1).all { it in '0'..'9' || it in 'a'..'f' }) v else null
}

private fun hexColor(hex: String): Color =
    Color((0xFF000000L or hex.substring(1).toLong(16)).toInt())

@Composable
private fun Swatch(hex: String, selected: Boolean, size: Int = 32, onPick: () -> Unit) {
    val c = colors
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(hexColor(hex))
            .border(2.dp, if (selected) c.text else c.line, CircleShape)
            .clickable(onClick = onPick)
    )
}

@Composable
private fun ColorPickerDialog(title: String, initial: String, lang: String, onPick: (String) -> Unit, onClose: () -> Unit) {
    val c = colors
    var hex by remember { mutableStateOf(initial) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                shape = RoundedCornerShape(24.dp),
                color = c.surface,
                shadowElevation = 16.dp
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(title, color = c.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(hexColor(normalizeHex(hex) ?: "#8b5cf6"))
                                .border(1.dp, c.line, CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        OutlinedTextField(
                            value = hex,
                            onValueChange = { v ->
                                val clean = v.take(7).filter { it == '#' || it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
                                hex = clean
                                val h = normalizeHex(clean)
                                if (h != null) onPick(h)
                            },
                            label = { Text("Hex", fontSize = 12.sp) },
                            singleLine = true,
                            colors = ttFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    for (row in COLOR_SWATCHES.chunked(6)) {
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (h in row) {
                                Swatch(h, selected = normalizeHex(hex) == h) { hex = h; onPick(h) }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Btn(I18n.t(lang, "common.done"), onClick = onClose, primary = true, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun DialFontRow(title: String, value: Int, lang: String, onChange: (Int) -> Unit) {
    val c = colors
    val presets = listOf(85 to "font.small", 100 to "font.normal", 115 to "font.large", 130 to "font.xlarge")
    val isPreset = presets.any { it.first == value }
    var customMode by remember { mutableStateOf(!isPreset) }
    var text by remember { mutableStateOf(value.toString()) }
    val options = presets.map { it.first.toString() to (it.first.toString() + "% · " + I18n.t(lang, it.second)) } +
        ("custom" to I18n.t(lang, "font.custom"))
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Dropdown(options = options, selected = if (customMode) "custom" else value.toString()) { v ->
                if (v == "custom") {
                    customMode = true
                    text = value.toString()
                } else {
                    customMode = false
                    onChange(v.toInt())
                }
            }
        }
        if (customMode) {
            OutlinedTextField(
                value = text,
                onValueChange = { v ->
                    val digits = v.filter { it.isDigit() }.take(3)
                    text = digits
                    val n = digits.toIntOrNull()
                    if (n != null) onChange(n.coerceIn(70, 140))
                },
                label = { Text(title + " (%)", fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = ttFieldColors(),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).onFocusChanged { st ->
                    if (!st.isFocused) {
                        val n = (text.toIntOrNull() ?: value).coerceIn(70, 140)
                        text = n.toString()
                        if (n != value) onChange(n)
                    }
                }
            )
        }
    }
}

@Composable
private fun RowScope.ActivityColorCell(label: String, hex: String, onClick: () -> Unit) {
    val c = colors
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(34.dp).clip(CircleShape)
                .background(hexColor(normalizeHex(hex) ?: "#8b5cf6"))
                .border(1.dp, c.line, CircleShape)
                .clickable(onClick = onClick)
        )
        Spacer(Modifier.height(4.dp))
        Text(label, color = c.muted, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
fun SettingsSheet(controller: TimerController, onClose: () -> Unit, onOpenHelp: () -> Unit, onOpenData: () -> Unit) {
    val c = colors
    val lang = controller.lang
    val s = controller.data.settings

    // Tick cue: preset choice or a custom number of seconds (1-60).
    var tickCustomMode by remember { mutableStateOf(s.tickSeconds !in setOf(0, 3, 5, 10)) }
    var tickCustomText by remember { mutableStateOf((if (s.tickSeconds > 0) s.tickSeconds else 3).toString()) }
    val tickOptions = listOf(
        "0" to I18n.t(lang, "tick.off"),
        "3" to I18n.t(lang, "tick.3"),
        "5" to I18n.t(lang, "tick.5"),
        "10" to I18n.t(lang, "tick.10"),
        "custom" to I18n.t(lang, "tick.custom")
    )

    // Hourglass colour: presets or a custom hex colour.
    var sandCustomMode by remember { mutableStateOf(normalizeHex(s.sand) != null) }
    var sandHex by remember { mutableStateOf(normalizeHex(s.sand) ?: "#f5c04a") }
    val sandOptions = listOf("sand", "slate", "mint", "rose").map { it to I18n.t(lang, "sand.$it") } +
        ("custom" to I18n.t(lang, "sand.custom"))
    val sandPreview = hexColor(normalizeHex(sandHex) ?: "#f5c04a")

    // Exercise preference numbers.
    var shortText by remember { mutableStateOf(s.stepShort.toString()) }
    var longText by remember { mutableStateOf(s.stepLong.toString()) }

    // Activity colour picker.
    var pickColor by remember { mutableStateOf<String?>(null) }

    val cueOptions = listOf(
        "tone" to I18n.t(lang, "cue.tone"),
        "voice" to I18n.t(lang, "cue.voice"),
        "voiceCues" to I18n.t(lang, "cue.voiceCues"),
        "toneCues" to I18n.t(lang, "cue.toneCues")
    )
    val modeOptions = listOf(
        "auto" to I18n.t(lang, "mode.auto"),
        "landscape" to I18n.t(lang, "mode.landscape"),
        "portrait" to I18n.t(lang, "mode.portrait")
    )

    Sheet(I18n.t(lang, "settings.title"), onClose) {
        // ---------- Basic ----------
        SectionLabel(I18n.t(lang, "settings.basic"))
        Spacer(Modifier.height(4.dp))
        SelectRow(
            I18n.t(lang, "settings.language"),
            listOf("en" to "English", "zh" to "中文"),
            if (s.lang == "zh") "zh" else "en"
        ) { v -> controller.updateSettings { it.copy(lang = v) } }
        SelectRow(
            I18n.t(lang, "settings.theme"),
            listOf(
                "auto" to I18n.t(lang, "settings.themeAuto"),
                "light" to I18n.t(lang, "settings.themeLight"),
                "dark" to I18n.t(lang, "settings.themeDark")
            ),
            s.theme
        ) { v -> controller.updateSettings { it.copy(theme = v) } }
        ToggleRow(I18n.t(lang, "settings.awake"), s.awake) { v -> controller.updateSettings { it.copy(awake = v) } }
        SelectRow(I18n.t(lang, "settings.displayMode"), modeOptions, s.displayMode) { v ->
            controller.updateSettings { it.copy(displayMode = v) }
        }

        // ---------- Sound & cues ----------
        Spacer(Modifier.height(10.dp))
        SectionLabel(I18n.t(lang, "settings.cues"))
        Spacer(Modifier.height(4.dp))
        ToggleRow(I18n.t(lang, "settings.sound"), s.sound) { v -> controller.updateSettings { it.copy(sound = v) } }
        ToggleRow(I18n.t(lang, "settings.vibrate"), s.vibrate) { v -> controller.updateSettings { it.copy(vibrate = v) } }
        ToggleRow(I18n.t(lang, "settings.buttonTones"), s.buttonTones) { v -> controller.updateSettings { it.copy(buttonTones = v) } }
        ToggleRow(I18n.t(lang, "settings.activityCues"), s.activityCues) { v -> controller.updateSettings { it.copy(activityCues = v) } }

        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp).alpha(if (s.sound) 1f else 0.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(I18n.t(lang, "settings.volume"), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("${s.volume}%", color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = s.volume.toFloat(),
            onValueChange = { v -> controller.updateSettings { it.copy(volume = v.toInt().coerceIn(0, 100)) } },
            valueRange = 0f..100f,
            steps = 19,
            enabled = s.sound,
            colors = SliderDefaults.colors(
                thumbColor = Palette.Work,
                activeTrackColor = Palette.Work,
                inactiveTrackColor = c.track,
                disabledThumbColor = c.muted,
                disabledActiveTrackColor = c.line,
                disabledInactiveTrackColor = c.track
            ),
            modifier = Modifier.fillMaxWidth().alpha(if (s.sound) 1f else 0.5f)
        )
        SelectRow(I18n.t(lang, "settings.cueMode"), cueOptions, s.cueMode, enabled = s.sound) { v ->
            controller.updateSettings { it.copy(cueMode = v) }
        }

        Text(I18n.t(lang, "settings.pref"), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = shortText,
                onValueChange = { v ->
                    val digits = v.filter { it.isDigit() }.take(3)
                    shortText = digits
                    val n = digits.toIntOrNull()
                    if (n != null && n in 1..600) controller.updateSettings { it.copy(stepShort = n) }
                },
                label = { Text(I18n.t(lang, "settings.prefShort"), fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = ttFieldColors(),
                modifier = Modifier.weight(1f).onFocusChanged { st ->
                    if (!st.isFocused) {
                        val n = (shortText.toIntOrNull() ?: controller.data.settings.stepShort).coerceIn(1, 600)
                        shortText = n.toString()
                        if (n != controller.data.settings.stepShort) controller.updateSettings { it.copy(stepShort = n) }
                    }
                }
            )
            OutlinedTextField(
                value = longText,
                onValueChange = { v ->
                    val digits = v.filter { it.isDigit() }.take(3)
                    longText = digits
                    val n = digits.toIntOrNull()
                    if (n != null && n in 1..600) controller.updateSettings { it.copy(stepLong = n) }
                },
                label = { Text(I18n.t(lang, "settings.prefLong"), fontSize = 11.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = ttFieldColors(),
                modifier = Modifier.weight(1f).onFocusChanged { st ->
                    if (!st.isFocused) {
                        val n = (longText.toIntOrNull() ?: controller.data.settings.stepLong).coerceIn(1, 600)
                        longText = n.toString()
                        if (n != controller.data.settings.stepLong) controller.updateSettings { it.copy(stepLong = n) }
                    }
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        ToggleRow(I18n.t(lang, "settings.adjustStopped"), s.adjustStopped) { v ->
            controller.updateSettings { it.copy(adjustStopped = v) }
        }
        SelectRow(
            I18n.t(lang, "settings.tick"), tickOptions,
            if (tickCustomMode) "custom" else s.tickSeconds.toString(),
            enabled = s.sound
        ) { v ->
            if (v == "custom") {
                tickCustomMode = true
                val n = (tickCustomText.toIntOrNull() ?: 3).coerceIn(1, 60)
                tickCustomText = n.toString()
                controller.updateSettings { it.copy(tickSeconds = n) }
            } else {
                tickCustomMode = false
                controller.updateSettings { it.copy(tickSeconds = v.toIntOrNull() ?: 0) }
            }
        }
        if (tickCustomMode) {
            OutlinedTextField(
                value = tickCustomText,
                enabled = s.sound,
                onValueChange = { v ->
                    val digits = v.filter { it.isDigit() }.take(2)
                    tickCustomText = digits
                    val n = digits.toIntOrNull()
                    if (n != null) controller.updateSettings { it.copy(tickSeconds = n.coerceIn(1, 60)) }
                },
                label = { Text(I18n.t(lang, "tick.customLabel"), fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = ttFieldColors(),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).alpha(if (s.sound) 1f else 0.5f).onFocusChanged { st ->
                    if (!st.isFocused) {
                        val n = (tickCustomText.toIntOrNull() ?: 3).coerceIn(1, 60)
                        tickCustomText = n.toString()
                        if (n != controller.data.settings.tickSeconds) {
                            controller.updateSettings { it.copy(tickSeconds = n) }
                        }
                    }
                }
            )
        }

        // ---------- On screen ----------
        Spacer(Modifier.height(10.dp))
        SectionLabel(I18n.t(lang, "settings.display"))
        Spacer(Modifier.height(4.dp))
        ToggleRow(I18n.t(lang, "settings.showCountdown"), s.showCountdown) { v -> controller.updateSettings { it.copy(showCountdown = v) } }
        ToggleRow(I18n.t(lang, "settings.showMeta"), s.showMeta) { v -> controller.updateSettings { it.copy(showMeta = v) } }
        ToggleRow(I18n.t(lang, "settings.showSchedule"), s.showSchedule) { v -> controller.updateSettings { it.copy(showSchedule = v) } }

        // ---------- Customise ----------
        Spacer(Modifier.height(10.dp))
        SectionLabel(I18n.t(lang, "settings.customise"))
        Spacer(Modifier.height(4.dp))
        ToggleRow(I18n.t(lang, "settings.hourglass"), s.hourglass) { v -> controller.updateSettings { it.copy(hourglass = v) } }
        SelectRow(
            I18n.t(lang, "settings.sand"), sandOptions,
            if (sandCustomMode) "custom" else s.sand
        ) { v ->
            if (v == "custom") {
                sandCustomMode = true
                val hex = normalizeHex(sandHex) ?: "#f5c04a"
                sandHex = hex
                controller.updateSettings { it.copy(sand = hex) }
            } else {
                sandCustomMode = false
                controller.updateSettings { it.copy(sand = v) }
            }
        }
        if (sandCustomMode) {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(30.dp).clip(CircleShape).background(sandPreview)
                        .border(1.dp, c.line, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                OutlinedTextField(
                    value = sandHex,
                    onValueChange = { v ->
                        val clean = v.take(7).filter { it == '#' || it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
                        sandHex = clean
                        val hex = normalizeHex(clean)
                        if (hex != null) controller.updateSettings { it.copy(sand = hex) }
                    },
                    label = { Text(I18n.t(lang, "settings.sandCustom"), fontSize = 12.sp) },
                    singleLine = true,
                    colors = ttFieldColors(),
                    modifier = Modifier.weight(1f).onFocusChanged { st ->
                        if (!st.isFocused) {
                            val hex = normalizeHex(sandHex) ?: "#f5c04a"
                            sandHex = hex
                            if (hex != controller.data.settings.sand) {
                                controller.updateSettings { it.copy(sand = hex) }
                            }
                        }
                    }
                )
            }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (hex in SAND_SWATCHES) {
                    Swatch(hex, selected = normalizeHex(s.sand) == hex) {
                        sandHex = hex
                        controller.updateSettings { it.copy(sand = hex) }
                    }
                }
            }
        }

        Text(I18n.t(lang, "settings.colors"), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ActivityColorCell(I18n.t(lang, "phase.prepare"), s.colors.prepare) { pickColor = "prepare" }
            ActivityColorCell(I18n.t(lang, "phase.work"), s.colors.work) { pickColor = "work" }
            ActivityColorCell(I18n.t(lang, "phase.rest"), s.colors.rest) { pickColor = "rest" }
            ActivityColorCell(I18n.t(lang, "phase.setRest"), s.colors.setRest) { pickColor = "setRest" }
        }
        Spacer(Modifier.height(8.dp))
        Btn(
            I18n.t(lang, "settings.colorsReset"),
            onClick = { controller.updateSettings { it.copy(colors = com.qtgt.ttimer.ActivityColors()) } },
            modifier = Modifier.fillMaxWidth(), height = 40.dp, fontSize = 13
        )

        Text(I18n.t(lang, "settings.dialFonts"), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
        DialFontRow(I18n.t(lang, "font.big"), s.dialFontBig, lang) { v -> controller.updateSettings { it.copy(dialFontBig = v) } }
        DialFontRow(I18n.t(lang, "font.smallTime"), s.dialFontSmall, lang) { v -> controller.updateSettings { it.copy(dialFontSmall = v) } }
        DialFontRow(I18n.t(lang, "font.label"), s.dialFontLabel, lang) { v -> controller.updateSettings { it.copy(dialFontLabel = v) } }

        // ---------- Help & data ----------
        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = c.line)
        Spacer(Modifier.height(12.dp))
        SectionLabel(I18n.t(lang, "settings.more"))
        Spacer(Modifier.height(8.dp))
        Btn(I18n.t(lang, "help.open"), onClick = onOpenHelp, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Btn(I18n.t(lang, "data.open"), onClick = onOpenData, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        Btn(I18n.t(lang, "common.done"), onClick = onClose, primary = true, modifier = Modifier.fillMaxWidth())
    }

    val pc = pickColor
    if (pc != null) {
        val current = when (pc) {
            "prepare" -> s.colors.prepare
            "work" -> s.colors.work
            "rest" -> s.colors.rest
            else -> s.colors.setRest
        }
        ColorPickerDialog(
            title = I18n.t(lang, "phase.$pc"),
            initial = current,
            lang = lang,
            onPick = { hex ->
                controller.updateSettings { st ->
                    val col = st.colors
                    st.copy(
                        colors = when (pc) {
                            "prepare" -> col.copy(prepare = hex)
                            "work" -> col.copy(work = hex)
                            "rest" -> col.copy(rest = hex)
                            else -> col.copy(setRest = hex)
                        }
                    )
                }
            },
            onClose = { pickColor = null }
        )
    }
}

@Composable
fun DataSheet(
    controller: TimerController,
    preview: Backup?,
    errorKey: String?,
    onClose: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onApplyImport: (String) -> Unit,
    onDismissPreview: () -> Unit,
    onErase: () -> Unit
) {
    val c = colors
    val lang = controller.lang
    val data = controller.data
    var confirmErase by remember { mutableStateOf(false) }

    Sheet(I18n.t(lang, "data.title"), onClose) {
        Text(
            I18n.t(lang, "data.stats", "plans" to data.plans.size, "sessions" to data.history.size),
            color = c.muted, fontSize = 13.sp
        )
        Spacer(Modifier.height(12.dp))
        Btn(I18n.t(lang, "data.export"), onClick = onExport, primary = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Btn(I18n.t(lang, "data.import"), onClick = onImport, modifier = Modifier.fillMaxWidth())
        if (errorKey != null) {
            Spacer(Modifier.height(10.dp))
            Text(I18n.t(lang, errorKey), color = c.danger, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        if (preview != null) {
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface2)
                    .padding(14.dp)
            ) {
                Text(
                    I18n.t(
                        lang, "data.preview",
                        "plans" to preview.plans.size,
                        "sessions" to preview.history.size,
                        "date" to formatStamp(preview.exportedAt, lang)
                    ),
                    color = c.text, fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                Btn(
                    I18n.t(lang, "data.merge"), onClick = { onApplyImport("merge") },
                    modifier = Modifier.fillMaxWidth(), height = 44.dp, fontSize = 14
                )
                Spacer(Modifier.height(6.dp))
                Btn(
                    I18n.t(lang, "data.replace"), onClick = { onApplyImport("replace") },
                    modifier = Modifier.fillMaxWidth(), height = 44.dp, fontSize = 14
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    I18n.t(lang, "common.cancel"), color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onDismissPreview).padding(vertical = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(I18n.t(lang, "data.stored"), color = c.muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = c.line)
        Spacer(Modifier.height(12.dp))
        Btn(
            I18n.t(lang, "data.erase"), onClick = { confirmErase = true }, danger = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (confirmErase) {
        ConfirmDialog(
            title = I18n.t(lang, "data.erase"),
            text = I18n.t(lang, "confirm.erase"),
            ok = I18n.t(lang, "data.erase"), cancel = I18n.t(lang, "common.cancel"),
            onOk = { confirmErase = false; onErase() },
            onCancel = { confirmErase = false }
        )
    }
}
