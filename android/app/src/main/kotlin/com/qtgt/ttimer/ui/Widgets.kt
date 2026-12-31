/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qtgt.ttimer.Engine
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.Segment
import com.qtgt.ttimer.Snapshot
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** In-app version of the launcher icon: the T stays inside the ring's outer circle. */
@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 38.dp, dark: Boolean = true, ink: Color? = null) {
    val c = colors
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val cx = s / 2f
        val cy = s / 2f
        val outer = s * 0.3525f
        val r = s * 0.295f
        val w = s * 0.115f
        val half = s * 0.030f
        val barY = s * 0.335f
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(c.tileTop, c.tileBottom),
                start = Offset(0f, 0f),
                end = Offset(s * 0.35f, s)
            ),
            cornerRadius = CornerRadius(s * 0.215f)
        )
        if (!dark) {
            drawRoundRect(
                color = c.line,
                cornerRadius = CornerRadius(s * 0.215f),
                style = Stroke(width = s * 0.02f)
            )
        }
        val stroke = Stroke(width = w, cap = StrokeCap.Butt)
        val barAngle = Math.toDegrees(asin(((barY - cy) / r).toDouble())).toFloat()
        val gap = 2.2f
        val topLeft = Offset(cx - r, cy - r)
        val oval = Size(r * 2f, r * 2f)
        val topA0 = -180f - barAngle + gap
        drawArc(c.prepare, topA0, (barAngle - gap) - topA0, false, topLeft, oval, style = stroke)
        val workA0 = barAngle + gap
        drawArc(c.work, workA0, (90f - gap) - workA0, false, topLeft, oval, style = stroke)
        val restA0 = 90f + gap
        drawArc(c.rest, restA0, (180f - barAngle - gap) - restA0, false, topLeft, oval, style = stroke)
        val dx = sqrt((outer - half) * (outer - half) - (barY - cy) * (barY - cy))
        val tInk = ink ?: c.ink
        drawLine(tInk, Offset(cx - dx, barY), Offset(cx + dx, barY), strokeWidth = 2f * half, cap = StrokeCap.Round)
        drawLine(tInk, Offset(cx, barY), Offset(cx, cy + outer - half), strokeWidth = 2f * half, cap = StrokeCap.Round)
    }
}

@Composable
fun Sheet(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = colors
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).heightIn(max = 680.dp),
                shape = RoundedCornerShape(24.dp),
                color = c.surface,
                shadowElevation = 16.dp
            ) {
                Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.text,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClose) { Text("✕", fontSize = 18.sp, color = c.muted) }
                    }
                    Column(
                        Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
fun TopButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = colors
    Box(
        modifier = modifier
            .height(38.dp)
            .widthIn(min = 38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun Btn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    danger: Boolean = false,
    height: Dp = 52.dp,
    fontSize: Int = 16,
    primaryColor: Color = Palette.Work,
    background: Color? = null,
    borderColor: Color? = null,
    textColor: Color? = null
) {
    val c = colors
    val bg = background ?: if (primary) primaryColor else c.surface
    val fg = textColor ?: when {
        primary -> Color.White
        danger -> c.danger
        else -> c.text
    }
    val edge = borderColor ?: if (primary) Color.Transparent else c.line
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) bg else bg.copy(alpha = 0.4f))
            .border(1.dp, edge, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (enabled) fg else fg.copy(alpha = 0.45f),
            fontSize = fontSize.sp,
            fontWeight = if (primary) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun PhaseBadge(label: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(7.dp))
        Text(label.uppercase(), color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}

@Composable
fun ToggleRow(title: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val c = colors
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = c.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Palette.Work,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = c.track,
                uncheckedBorderColor = c.line
            )
        )
    }
}

/** Small two-state pill switch, used for the Phase / Round view and for theme choices. */
@Composable
fun PillSwitch(options: List<Pair<String, String>>, selected: String, modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    val c = colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(c.surface2)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for ((value, label) in options) {
            val on = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (on) c.surface else Color.Transparent)
                    .border(1.dp, if (on) c.line else Color.Transparent, RoundedCornerShape(999.dp))
                    .clickable { onSelect(value) }
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (on) c.text else c.muted,
                    fontSize = 13.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

/** Compact dropdown menu: shows the current choice as a pill and opens a list of options. */
@Composable
fun Dropdown(options: List<Pair<String, String>>, selected: String, modifier: Modifier = Modifier, enabled: Boolean = true, onSelect: (String) -> Unit) {
    val c = colors
    var open by remember { mutableStateOf(false) }
    val label = options.firstOrNull { it.first == selected }?.second ?: selected
    Box(modifier.alpha(if (enabled) 1f else 0.5f)) {
        Row(
            Modifier
                .height(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.surface2)
                .border(1.dp, c.line, RoundedCornerShape(12.dp))
                .clickable(enabled = enabled) { open = true }
                .padding(start = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = c.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Spacer(Modifier.width(5.dp))
            Text("▾", color = c.muted, fontSize = 12.sp)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(14.dp),
            containerColor = c.surface,
            border = BorderStroke(1.dp, c.line)
        ) {
            for ((value, text) in options) {
                val on = value == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            text,
                            color = if (on) Palette.Work else c.text,
                            fontSize = 14.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    trailingIcon = if (on) {
                        { Text("✓", color = Palette.Work, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                    } else {
                        null
                    },
                    onClick = {
                        open = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}

/** Label on the left, dropdown on the right — the settings row for choice fields. */
@Composable
fun SelectRow(title: String, options: List<Pair<String, String>>, selected: String, enabled: Boolean = true, onSelect: (String) -> Unit) {
    val c = colors
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = c.text, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Dropdown(options, selected, enabled = enabled, onSelect = onSelect)
    }
}

/** Shared colours for the text fields in the sheets. */
@Composable
fun ttFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = colors.text, unfocusedTextColor = colors.text,
    focusedBorderColor = Palette.Work, unfocusedBorderColor = colors.line,
    focusedLabelColor = Palette.Work, unfocusedLabelColor = colors.muted,
    cursorColor = Palette.Work,
    focusedContainerColor = colors.surface, unfocusedContainerColor = colors.surface
)

@Composable
private fun CycleStats(segments: List<Segment>, snap: Snapshot, lang: String, smallSize: Float, labelSize: Float) {
    val cycle = Engine.cycleFor(segments, snap)
    val kinds = Engine.KINDS.filter { k -> k != Engine.KIND_SET_REST && cycle.segments.any { it.kind == k } }
        .ifEmpty { Engine.KINDS.filter { k -> cycle.segments.any { it.kind == k } } }
        .take(2)
    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(18.dp)) {
        for (kind in kinds) {
            val dur = cycle.segments.firstOrNull { it.kind == kind }?.duration ?: 0
            val col = colors.phase(kind)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Engine.formatTime(dur * 1000L),
                    color = col,
                    fontSize = smallSize.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    I18n.t(lang, "phase.$kind").uppercase(),
                    color = col,
                    fontSize = labelSize.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

/**
 * The big ring. Phase view fills a single arc for the current segment; Round
 * view draws every segment of the current round as its own coloured arc with a
 * marker that travels around the circle.
 */
@Composable
fun TimerRing(
    segments: List<Segment>,
    snap: Snapshot,
    view: String,
    lang: String,
    size: Dp,
    showCountdown: Boolean = true,
    hourglass: Boolean = true,
    dialFontBig: Int = 100,
    dialFontSmall: Int = 100,
    dialFontLabel: Int = 100
) {
    val c = colors
    val finished = snap.finished
    val kind = snap.segment?.kind ?: segments.firstOrNull()?.kind ?: Engine.KIND_PREPARE
    val phaseColor = if (finished) c.done else c.phase(kind)
    val timeMs = if (finished) 0L else snap.remainingMs
    val bigSize = (size.value * 0.205f).coerceIn(22f, 120f) * (dialFontBig.coerceIn(70, 140) / 100f)
    val smallSize = (size.value * 0.08f).coerceIn(11f, 48f) * (dialFontSmall.coerceIn(70, 140) / 100f)
    val labelSize = (size.value * 0.054f).coerceIn(10f, 32f) * (dialFontLabel.coerceIn(70, 140) / 100f)
    val showCycle = view == "cycle" && !finished && snap.segment != null

    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = this.size.minDimension
            val cx = s / 2f
            val cy = s / 2f
            val r = s * 0.44f
            val w = s * 0.085f
            val oval = Size(r * 2f, r * 2f)
            val topLeft = Offset(cx - r, cy - r)
            drawCircle(color = c.track, radius = r, center = Offset(cx, cy), style = Stroke(width = w))
            // hourglass: the dial face inside the ring drains downward as the segment runs out
            if (hourglass && !finished) {
                val innerR = r - w / 2f - s * 0.012f
                val frac = (1f - snap.progress).coerceIn(0f, 1f)
                if (innerR > 0f && frac > 0.001f) {
                    val bottom = cy + innerR
                    val top = bottom - 2f * innerR * frac
                    val clip = Path().apply { addOval(Rect(cx - innerR, cy - innerR, cx + innerR, cy + innerR)) }
                    clipPath(clip) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    c.sandFill.copy(alpha = 0.04f),
                                    c.sandFill.copy(alpha = 0.24f),
                                    c.sandFill.copy(alpha = 0.42f)
                                ),
                                startY = top,
                                endY = bottom
                            ),
                            topLeft = Offset(cx - innerR, top),
                            size = Size(2f * innerR, bottom - top)
                        )
                    }
                }
            }
            if (showCycle) {
                val cycle = Engine.cycleFor(segments, snap)
                if (cycle.totalMs > 0L) {
                    val gapDeg = (s * 0.014f / (2f * PI.toFloat() * r)) * 360f
                    var acc = 0L
                    for (seg in cycle.segments) {
                        val startAngle = -90f + (acc.toFloat() / cycle.totalMs) * 360f
                        val sweep = (seg.duration * 1000f / cycle.totalMs) * 360f
                        drawArc(
                            color = c.phase(seg.kind),
                            startAngle = startAngle + gapDeg / 2f,
                            sweepAngle = (sweep - gapDeg).coerceAtLeast(1.5f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = oval,
                            style = Stroke(width = w, cap = StrokeCap.Butt)
                        )
                        acc += seg.duration * 1000L
                    }
                    val ang = (-90f + (cycle.elapsedMs.toFloat() / cycle.totalMs) * 360f) * PI.toFloat() / 180f
                    val px = cx + r * cos(ang)
                    val py = cy + r * sin(ang)
                    drawCircle(color = c.surface, radius = s * 0.042f, center = Offset(px, py))
                    drawCircle(color = phaseColor, radius = s * 0.028f, center = Offset(px, py))
                }
            } else {
                val p = if (finished) 1f else snap.progress.coerceIn(0f, 1f)
                if (p > 0.001f) {
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f * p,
                        useCenter = false,
                        topLeft = topLeft,
                        size = oval,
                        style = Stroke(width = w, cap = StrokeCap.Round)
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(size * 0.72f)
        ) {
            if (showCycle && size >= 150.dp) {
                CycleStats(segments, snap, lang, smallSize, labelSize)
                Spacer(Modifier.height(6.dp))
            }
            if (showCountdown) {
                Text(
                    text = Engine.formatTime(timeMs),
                    color = phaseColor,
                    fontSize = bigSize.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = if (finished) I18n.t(lang, "speak.done") else I18n.t(lang, "phase.$kind"),
                color = phaseColor,
                fontSize = labelSize.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = if (showCycle) 1.2.sp else 0.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
