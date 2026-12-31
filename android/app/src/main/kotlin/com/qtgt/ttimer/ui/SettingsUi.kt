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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qtgt.ttimer.Backup
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.TimerController

private val TICK_PRESETS = listOf("0", "3", "5", "10")
private val SAND_SWATCHES = listOf("#f5c04a", "#fb923c", "#f472b6", "#a78bfa", "#38bdf8", "#2dd4bf", "#a3e635")

/** Returns "#rrggbb" in lower case when the text is a full hex colour, otherwise null. */
private fun normalizeHex(text: String): String? {
    val v = text.trim().lowercase()
    if (v.length != 7 || v[0] != '#') return null
    return if (v.substring(1).all { it in '0'..'9' || it in 'a'..'f' }) v else null
}

private fun hexColor(hex: String): Color =
    Color((0xFF000000L or hex.substring(1).toLong(16)).toInt())

@Composable
private fun SandSwatch(hex: String, selected: Boolean, onPick: () -> Unit) {
    val c = colors
    Box(
        Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(hexColor(hex))
            .border(2.dp, if (selected) Palette.Work else c.line, CircleShape)
            .clickable(onClick = onPick)
    )
}

@Composable
fun SettingsSheet(controller: TimerController, onClose: () -> Unit, onOpenData: () -> Unit) {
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

    Sheet(I18n.t(lang, "settings.title"), onClose) {
        ToggleRow(I18n.t(lang, "settings.sound"), s.sound) { v -> controller.updateSettings { it.copy(sound = v) } }
        ToggleRow(I18n.t(lang, "settings.voice"), s.voice) { v -> controller.updateSettings { it.copy(voice = v) } }
        ToggleRow(I18n.t(lang, "settings.vibrate"), s.vibrate) { v -> controller.updateSettings { it.copy(vibrate = v) } }
        SelectRow(
            I18n.t(lang, "settings.tick"), tickOptions,
            if (tickCustomMode) "custom" else s.tickSeconds.toString()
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
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).onFocusChanged { st ->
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
        ToggleRow(I18n.t(lang, "settings.awake"), s.awake) { v -> controller.updateSettings { it.copy(awake = v) } }
        Spacer(Modifier.height(10.dp))
        SectionLabel(I18n.t(lang, "settings.display"))
        Spacer(Modifier.height(4.dp))
        ToggleRow(I18n.t(lang, "settings.showCountdown"), s.showCountdown) { v -> controller.updateSettings { it.copy(showCountdown = v) } }
        ToggleRow(I18n.t(lang, "settings.showMeta"), s.showMeta) { v -> controller.updateSettings { it.copy(showMeta = v) } }
        ToggleRow(I18n.t(lang, "settings.showSchedule"), s.showSchedule) { v -> controller.updateSettings { it.copy(showSchedule = v) } }
        ToggleRow(I18n.t(lang, "settings.hourglass"), s.hourglass) { v -> controller.updateSettings { it.copy(hourglass = v) } }
        Spacer(Modifier.height(8.dp))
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
                    SandSwatch(hex, selected = normalizeHex(s.sand) == hex) {
                        sandHex = hex
                        controller.updateSettings { it.copy(sand = hex) }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = c.line)
        Spacer(Modifier.height(14.dp))
        SectionLabel(I18n.t(lang, "settings.language"))
        Spacer(Modifier.height(8.dp))
        PillSwitch(
            listOf("en" to "English", "zh" to "中文"),
            if (s.lang == "zh") "zh" else "en"
        ) { v -> controller.updateSettings { it.copy(lang = v) } }
        Spacer(Modifier.height(16.dp))
        SectionLabel(I18n.t(lang, "settings.theme"))
        Spacer(Modifier.height(8.dp))
        PillSwitch(
            listOf(
                "auto" to I18n.t(lang, "settings.themeAuto"),
                "light" to I18n.t(lang, "settings.themeLight"),
                "dark" to I18n.t(lang, "settings.themeDark")
            ),
            s.theme
        ) { v -> controller.updateSettings { it.copy(theme = v) } }
        Spacer(Modifier.height(20.dp))
        Btn(I18n.t(lang, "data.open"), onClick = onOpenData, modifier = Modifier.fillMaxWidth())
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
