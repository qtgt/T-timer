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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qtgt.ttimer.Engine
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.Plan
import com.qtgt.ttimer.TimerController
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/* ---------------- shared date helpers ---------------- */

private fun parseIso(iso: String): Date? {
    if (iso.isBlank()) return null
    for (pattern in arrayOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")) {
        try {
            val df = SimpleDateFormat(pattern, Locale.US)
            df.timeZone = TimeZone.getTimeZone("UTC")
            return df.parse(iso)
        } catch (e: Exception) {
            // try the next pattern
        }
    }
    return null
}

/** ISO timestamp -> "Dec 31, 20:45" (en) or "12月31日 20:45" (zh); adds the year when it differs. */
fun formatStamp(iso: String, lang: String): String {
    val d = parseIso(iso) ?: return iso.take(16).replace('T', ' ')
    val nowYear = Calendar.getInstance().get(Calendar.YEAR)
    val cal = Calendar.getInstance().apply { time = d }
    val yearPrefix = if (cal.get(Calendar.YEAR) != nowYear) cal.get(Calendar.YEAR).toString() + " " else ""
    val pattern = if (lang == "zh") "M月d日 HH:mm" else "MMM d, HH:mm"
    val locale = if (lang == "zh") Locale.CHINA else Locale.US
    return yearPrefix + SimpleDateFormat(pattern, locale).format(d)
}

fun planSummary(p: Plan, lang: String): String {
    val total = Engine.formatTime(Engine.totalMs(p))
    return if (p.sets > 1) {
        I18n.t(
            lang, "plan.summary", "prepare" to p.prepare, "work" to p.work, "rest" to p.rest,
            "rounds" to p.rounds, "sets" to p.sets, "total" to total
        )
    } else {
        I18n.t(
            lang, "plan.summaryOne", "prepare" to p.prepare, "work" to p.work, "rest" to p.rest,
            "rounds" to p.rounds, "total" to total
        )
    }
}

/* ---------------- plans + history sheet ---------------- */

@Composable
fun PlansSheet(
    controller: TimerController,
    onClose: () -> Unit,
    onNew: () -> Unit,
    onEdit: (Plan) -> Unit,
    onSelect: (Plan) -> Unit,
    onClearHistory: () -> Unit
) {
    val c = colors
    val lang = controller.lang
    val data = controller.data
    Sheet(I18n.t(lang, "plans.title"), onClose) {
        Btn(I18n.t(lang, "plans.new"), onClick = onNew, primary = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        SectionLabel(I18n.t(lang, "plans.saved"))
        Spacer(Modifier.height(8.dp))
        for (p in data.plans) {
            val active = p.id == data.activePlanId
            val shape = RoundedCornerShape(16.dp)
            Column(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(shape)
                    .background(c.surface2)
                    .border(1.dp, if (active) Palette.Work else Color.Transparent, shape)
                    .clickable { onSelect(p) }
                    .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        p.name, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    if (active) {
                        Text(
                            I18n.t(lang, "plans.active").uppercase(), color = Palette.Work, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
                            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                                .background(Palette.Work.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        I18n.t(lang, "plans.edit"), color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onEdit(p) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(planSummary(p, lang), color = c.muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                I18n.t(lang, "history.title").uppercase(), color = c.muted, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.weight(1f)
            )
            if (data.history.isNotEmpty()) {
                Text(
                    I18n.t(lang, "history.clear"), color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClearHistory)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        if (data.history.isEmpty()) {
            Text(
                I18n.t(lang, "history.empty"), color = c.muted, fontSize = 13.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .border(1.dp, c.line, RoundedCornerShape(14.dp)).padding(14.dp)
            )
        } else {
            for (h in data.history) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            h.name, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            formatStamp(h.endedAt.ifEmpty { h.startedAt }, lang),
                            color = c.muted, fontSize = 12.sp
                        )
                    }
                    Text(
                        Engine.formatTime(h.seconds * 1000L), color = c.text, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = c.line)
            }
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(), color = colors.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}

/* ---------------- plan editor ---------------- */

private fun parseIntOr(text: String, fallback: Int): Int = text.trim().toIntOrNull() ?: fallback

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = colors
    OutlinedTextField(
        value = value,
        onValueChange = { v -> if (v.length <= 4 && v.all { it.isDigit() }) onChange(v) },
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.text, unfocusedTextColor = c.text,
            focusedBorderColor = Palette.Work, unfocusedBorderColor = c.line,
            focusedLabelColor = Palette.Work, unfocusedLabelColor = c.muted,
            cursorColor = Palette.Work,
            focusedContainerColor = c.surface, unfocusedContainerColor = c.surface
        )
    )
}

@Composable
fun PlanEditorDialog(
    initial: Plan?,
    lang: String,
    onSave: (Plan) -> Unit,
    onDelete: ((Plan) -> Unit)?,
    onClose: () -> Unit
) {
    val c = colors
    val isNew = initial == null
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var prepare by remember { mutableStateOf((initial?.prepare ?: 10).toString()) }
    var work by remember { mutableStateOf((initial?.work ?: 30).toString()) }
    var rest by remember { mutableStateOf((initial?.rest ?: 15).toString()) }
    var rounds by remember { mutableStateOf((initial?.rounds ?: 5).toString()) }
    var sets by remember { mutableStateOf((initial?.sets ?: 1).toString()) }
    var setRest by remember { mutableStateOf((initial?.setRest ?: 60).toString()) }
    var confirmDelete by remember { mutableStateOf(false) }

    val preview = Engine.normalizePlan(
        initial?.id, name,
        parseIntOr(prepare, 10), parseIntOr(work, 30), parseIntOr(rest, 15),
        parseIntOr(rounds, 5), parseIntOr(sets, 1), parseIntOr(setRest, 60)
    )

    Sheet(I18n.t(lang, if (isNew) "plan.newTitle" else "plan.editTitle"), onClose) {
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 40) name = it },
            label = { Text(I18n.t(lang, "plan.name"), fontSize = 13.sp) },
            placeholder = { Text(I18n.t(lang, "plan.untitled"), color = c.muted, fontSize = 14.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = c.text, unfocusedTextColor = c.text,
                focusedBorderColor = Palette.Work, unfocusedBorderColor = c.line,
                focusedLabelColor = Palette.Work, unfocusedLabelColor = c.muted,
                cursorColor = Palette.Work,
                focusedContainerColor = c.surface, unfocusedContainerColor = c.surface
            )
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(I18n.t(lang, "plan.prepare"), prepare, { prepare = it }, Modifier.weight(1f))
            NumField(I18n.t(lang, "plan.work"), work, { work = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(I18n.t(lang, "plan.rest"), rest, { rest = it }, Modifier.weight(1f))
            NumField(I18n.t(lang, "plan.setRest"), setRest, { setRest = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumField(I18n.t(lang, "plan.rounds"), rounds, { rounds = it }, Modifier.weight(1f))
            NumField(I18n.t(lang, "plan.sets"), sets, { sets = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            I18n.t(lang, "plan.total", "time" to Engine.formatTime(Engine.totalMs(preview))),
            color = Palette.Work, fontSize = 15.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!isNew && onDelete != null) {
                Btn(
                    I18n.t(lang, "plan.delete"), onClick = { confirmDelete = true }, danger = true,
                    modifier = Modifier.weight(1f), height = 50.dp, fontSize = 15
                )
            }
            Btn(
                I18n.t(lang, "plan.save"), onClick = { onSave(preview) }, primary = true,
                modifier = Modifier.weight(1.4f), height = 50.dp, fontSize = 16
            )
        }
    }

    if (confirmDelete && initial != null && onDelete != null) {
        ConfirmDialog(
            title = I18n.t(lang, "plan.delete"),
            text = I18n.t(lang, "confirm.deletePlan", "name" to initial.name),
            ok = I18n.t(lang, "plan.delete"), cancel = I18n.t(lang, "common.cancel"),
            onOk = { confirmDelete = false; onDelete(initial) },
            onCancel = { confirmDelete = false }
        )
    }
}
