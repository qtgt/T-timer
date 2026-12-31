/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qtgt.ttimer.Backup
import com.qtgt.ttimer.BackupException
import com.qtgt.ttimer.Engine
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.Plan
import com.qtgt.ttimer.Segment
import com.qtgt.ttimer.Settings
import com.qtgt.ttimer.Snapshot
import com.qtgt.ttimer.Store
import com.qtgt.ttimer.TimerController
import kotlinx.coroutines.delay

private enum class Overlay { NONE, PLANS, PLAN_EDITOR, SETTINGS, HELP, DATA }

@Composable
fun TimerApp(controller: TimerController) {
    val settings = controller.data.settings
    val dark = resolveDark(settings.theme, systemDark())
    TTimerTheme(dark, settings.sand, settings.colors) {
        val c = colors
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(c.bgGlow, c.bg), startY = 0f, endY = 620f)
            )
        ) {
            TimerScreen(controller, dark)
        }
    }
}

@Composable
fun TimerScreen(controller: TimerController, dark: Boolean) {
    val c = colors
    val ctx = LocalContext.current
    val lang = controller.lang
    val settings = controller.data.settings
    val plan = controller.activePlan
    val liveSnap = controller.snapshot
    val running = controller.isRunning
    val temp = remember(plan) { Engine.createSession(plan, 0L) }
    val display: Snapshot = liveSnap ?: temp.snapshot(0L)
    val segments: List<Segment> = if (liveSnap != null) controller.segments else temp.segments
    val finished = display.finished
    val hasSession = controller.hasActiveSession

    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var editingPlan by remember { mutableStateOf<Plan?>(null) }
    var pendingSwitch by remember { mutableStateOf<String?>(null) }
    var pendingReplace by remember { mutableStateOf<Backup?>(null) }
    var pendingClearHistory by remember { mutableStateOf(false) }
    var backupPreview by remember { mutableStateOf<Backup?>(null) }
    var importError by remember { mutableStateOf<String?>(null) }
    var toastKey by remember { mutableStateOf<String?>(null) }
    var toastId by remember { mutableStateOf(0) }

    fun toast(key: String) {
        toastKey = key
        toastId++
    }

    LaunchedEffect(toastId) {
        if (toastKey != null) {
            delay(2200)
            toastKey = null
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = try {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(controller.buildBackupText().toByteArray(Charsets.UTF_8))
                } != null
            } catch (e: Exception) {
                false
            }
            toast(if (ok) "toast.exported" else "err.write")
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = controller.readImportText(uri)
            if (text == null) {
                importError = "err.read"
                backupPreview = null
            } else {
                try {
                    backupPreview = Store.parseBackup(text)
                    importError = null
                } catch (e: BackupException) {
                    importError = e.key
                    backupPreview = null
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val screenW = maxWidth
            val screenH = maxHeight
            val mode = settings.displayMode
            val wide = screenW >= 900.dp && screenW >= screenH && screenH >= 520.dp
            val shortLand = screenW > screenH && screenH < 560.dp && screenW < 900.dp
            val side = mode == "landscape" || (mode != "portrait" && (wide || shortLand))
            val compact = screenH < 430.dp
            val dense = screenH < 700.dp

            val timerBody: @Composable (Dp, Boolean, Boolean, Modifier) -> Unit = { ring, compactMode, denseMode, m ->
                TimerBody(
                    controller = controller, plan = plan, segments = segments, snap = display,
                    running = running, lang = lang, view = settings.view, ring = ring,
                    finished = finished, compact = compactMode, dense = denseMode,
                    onToggle = { controller.toggleTimer() },
                    onSkip = { controller.skipSegment() },
                    onReset = { controller.resetTimer() },
                    onAdjust = { delta -> controller.adjustTime(delta) },
                    modifier = m
                )
            }

            Column(Modifier.fillMaxSize()) {
                TopBar(controller, dark, onPlans = { overlay = Overlay.PLANS }, onSettings = { overlay = Overlay.SETTINGS })
                if (side) {
                    if (settings.showSchedule) {
                        Row(
                            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BoxWithConstraints(Modifier.weight(1.12f).fillMaxHeight()) {
                                val ring = if (compact) {
                                    minOf(maxHeight - 20.dp, 240.dp, maxWidth * 0.42f, maxHeight * 0.62f).coerceAtLeast(90.dp)
                                } else {
                                    (maxHeight - 310.dp).coerceIn(120.dp, 330.dp)
                                }
                                timerBody(ring, compact, compact, Modifier.fillMaxSize())
                            }
                            ScheduleSection(
                                segments = segments, plan = plan, snap = display, lang = lang,
                                interactive = hasSession,
                                onJump = { controller.jumpToSegment(it) },
                                modifier = Modifier.weight(.88f).fillMaxHeight()
                            )
                        }
                    } else {
                        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
                            val ring = if (compact) {
                                minOf(maxHeight - 20.dp, 240.dp, maxWidth * 0.42f, maxHeight * 0.62f).coerceAtLeast(90.dp)
                            } else {
                                (maxHeight - 310.dp).coerceIn(120.dp, 340.dp)
                            }
                            timerBody(ring, compact, compact, Modifier.fillMaxSize())
                        }
                    }
                } else {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
                        val reserve = when {
                            !settings.showSchedule -> 330.dp
                            dense -> 450.dp
                            else -> 500.dp
                        }
                        val byHeight = maxHeight - reserve
                        val cap = when {
                            maxHeight < 600.dp -> minOf(maxWidth * 0.58f, 230.dp, maxHeight * 0.23f)
                            maxHeight < 760.dp -> minOf(maxWidth * 0.64f, 260.dp, maxHeight * 0.27f)
                            maxHeight < 860.dp -> minOf(maxWidth * 0.76f, 320.dp, maxHeight * 0.33f)
                            else -> minOf(maxWidth * 0.80f, 330.dp, maxHeight * 0.34f)
                        }
                        val ring = minOf(cap, byHeight.coerceAtLeast(96.dp)).coerceAtLeast(90.dp)
                        Column(Modifier.fillMaxSize()) {
                            timerBody(ring, false, dense, Modifier.fillMaxWidth())
                            if (settings.showSchedule) {
                                ScheduleSection(
                                    segments = segments, plan = plan, snap = display, lang = lang,
                                    interactive = hasSession,
                                    onJump = { controller.jumpToSegment(it) },
                                    modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 10.dp, bottom = 10.dp)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        val key = toastKey
        if (key != null) {
            Box(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 92.dp)
                    .clip(RoundedCornerShape(999.dp)).background(c.text)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(I18n.t(lang, key), color = c.bg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    when (overlay) {
        Overlay.PLANS -> PlansSheet(
            controller = controller,
            onClose = { overlay = Overlay.NONE },
            onNew = { editingPlan = null; overlay = Overlay.PLAN_EDITOR },
            onEdit = { editingPlan = it; overlay = Overlay.PLAN_EDITOR },
            onSelect = { p ->
                if (p.id == controller.activePlan.id) {
                    overlay = Overlay.NONE
                } else if (controller.hasActiveSession) {
                    pendingSwitch = p.id
                } else {
                    controller.switchPlan(p.id)
                    overlay = Overlay.NONE
                }
            },
            onClearHistory = { pendingClearHistory = true }
        )
        Overlay.PLAN_EDITOR -> PlanEditorDialog(
            initial = editingPlan,
            lang = lang,
            onSave = { p ->
                controller.savePlan(p)
                overlay = Overlay.PLANS
                toast("toast.saved")
            },
            onDelete = if (editingPlan != null) {
                { p ->
                    controller.deletePlan(p.id)
                    editingPlan = null
                    overlay = Overlay.PLANS
                    toast("toast.deleted")
                }
            } else null,
            onClose = { overlay = Overlay.PLANS }
        )
        Overlay.SETTINGS -> SettingsSheet(
            controller = controller,
            onClose = { overlay = Overlay.NONE },
            onOpenHelp = { overlay = Overlay.HELP },
            onOpenData = { overlay = Overlay.DATA }
        )
        Overlay.HELP -> HelpSheet(
            controller = controller,
            onClose = { overlay = Overlay.SETTINGS }
        )
        Overlay.DATA -> DataSheet(
            controller = controller,
            preview = backupPreview,
            errorKey = importError,
            onClose = { overlay = Overlay.NONE },
            onExport = { exportLauncher.launch(controller.exportFileName()) },
            onImport = { importError = null; importLauncher.launch(arrayOf("*/*")) },
            onApplyImport = { mode ->
                val parsed = backupPreview
                if (mode == "replace") {
                    if (parsed != null) pendingReplace = parsed
                } else {
                    if (parsed != null) controller.applyImport("merge", parsed)
                    backupPreview = null
                    importError = null
                    overlay = Overlay.NONE
                    toast("toast.imported")
                }
            },
            onDismissPreview = { backupPreview = null; importError = null },
            onErase = {
                controller.eraseAll()
                backupPreview = null
                importError = null
                overlay = Overlay.NONE
                toast("toast.erased")
            }
        )
        Overlay.NONE -> Unit
    }

    pendingSwitch?.let { id ->
        val name = controller.data.plans.firstOrNull { it.id == id }?.name ?: ""
        ConfirmDialog(
            title = name, text = I18n.t(lang, "confirm.switchPlan"),
            ok = I18n.t(lang, "common.ok"), cancel = I18n.t(lang, "common.cancel"),
            onOk = {
                controller.switchPlan(id)
                pendingSwitch = null
                overlay = Overlay.NONE
            },
            onCancel = { pendingSwitch = null }
        )
    }
    pendingReplace?.let { backup ->
        ConfirmDialog(
            title = I18n.t(lang, "data.title"), text = I18n.t(lang, "confirm.replace"),
            ok = I18n.t(lang, "data.replace"), cancel = I18n.t(lang, "common.cancel"),
            onOk = {
                controller.applyImport("replace", backup)
                pendingReplace = null
                backupPreview = null
                importError = null
                overlay = Overlay.NONE
                toast("toast.imported")
            },
            onCancel = { pendingReplace = null }
        )
    }
    if (pendingClearHistory) {
        ConfirmDialog(
            title = I18n.t(lang, "history.title"), text = I18n.t(lang, "confirm.clearHistory"),
            ok = I18n.t(lang, "common.ok"), cancel = I18n.t(lang, "common.cancel"),
            onOk = {
                controller.clearHistory()
                pendingClearHistory = false
                toast("toast.historyCleared")
            },
            onCancel = { pendingClearHistory = false }
        )
    }
}

@Composable
private fun TopBar(controller: TimerController, dark: Boolean, onPlans: () -> Unit, onSettings: () -> Unit) {
    val c = colors
    val lang = controller.lang
    val plan = controller.activePlan
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandMark(size = 38.dp, dark = dark, ink = c.sandInk)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("T-timer", color = c.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(plan.name, color = c.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            TopButton(I18n.t(lang, "lang.switch")) {
                controller.updateSettings { it.copy(lang = if (it.lang == "zh") "en" else "zh") }
            }
            TopButton(if (dark) "☀" else "☾") {
                controller.updateSettings { it.copy(theme = if (dark) "light" else "dark") }
            }
            TopButton("☰", onClick = onPlans)
            TopButton("⚙", onClick = onSettings)
        }
    }
}

@Composable
private fun TimerBody(
    controller: TimerController,
    plan: Plan,
    segments: List<Segment>,
    snap: Snapshot,
    running: Boolean,
    lang: String,
    view: String,
    ring: Dp,
    finished: Boolean,
    compact: Boolean,
    dense: Boolean,
    onToggle: () -> Unit,
    onSkip: () -> Unit,
    onReset: () -> Unit,
    onAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = colors
    val settings: Settings = controller.data.settings
    val hasSession = controller.hasActiveSession
    val phaseKind = snap.segment?.kind ?: Engine.KIND_PREPARE
    val phaseColor = if (finished) c.done else c.phase(phaseKind)
    val cardShape = RoundedCornerShape(26.dp)
    val hourglass = settings.hourglass
    val small = compact || dense
    val controlsH = if (small) 44.dp else 54.dp
    val adjustH = if (small) 42.dp else 54.dp
    val canAdjust = hasSession || settings.adjustStopped
    val adjBg = mixColor(phaseColor, c.surface2, 0.13f)
    val adjBorder = phaseColor.copy(alpha = 0.34f)

    val badgeRow: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PhaseBadge(I18n.t(lang, if (finished) "phase.done" else "phase.$phaseKind"), phaseColor)
            Text(
                roundText(plan, snap, lang),
                color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1
            )
        }
    }
    val metaRow: @Composable (Modifier) -> Unit = { m ->
        Row(m.widthIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (settings.showMeta) {
                MetaItem(I18n.t(lang, "timer.next"), nextText(snap, lang), Modifier.weight(1f))
                MetaItem(
                    I18n.t(lang, "timer.totalLeft"),
                    Engine.formatTime(if (finished) 0L else snap.remainingTotalMs),
                    Modifier.weight(1f)
                )
            }
        }
    }
    val adjustRow: @Composable (Modifier) -> Unit = { m ->
        Row(m.widthIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Btn(
                "+${settings.stepShort}s", onClick = { onAdjust(settings.stepShort) },
                enabled = canAdjust, modifier = Modifier.weight(1f), height = adjustH,
                fontSize = if (small) 13 else 14, background = adjBg, borderColor = adjBorder, textColor = c.text
            )
            Btn(
                "+${settings.stepLong}s", onClick = { onAdjust(settings.stepLong) },
                enabled = canAdjust, modifier = Modifier.weight(1f), height = adjustH,
                fontSize = if (small) 13 else 14, background = adjBg, borderColor = adjBorder, textColor = c.text
            )
            Btn(
                "-${settings.stepLong}s", onClick = { onAdjust(-settings.stepLong) },
                enabled = canAdjust, modifier = Modifier.weight(1f), height = adjustH,
                fontSize = if (small) 13 else 14, background = adjBg, borderColor = adjBorder, textColor = c.text
            )
            Btn(
                "-${settings.stepShort}s", onClick = { onAdjust(-settings.stepShort) },
                enabled = canAdjust, modifier = Modifier.weight(1f), height = adjustH,
                fontSize = if (small) 13 else 14, background = adjBg, borderColor = adjBorder, textColor = c.text
            )
        }
    }
    val controls: @Composable (Modifier) -> Unit = { m ->
        Row(m.widthIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Btn(
                I18n.t(lang, "controls.reset"), onClick = onReset, enabled = hasSession,
                modifier = Modifier.weight(1f), height = controlsH, fontSize = if (small) 14 else 15,
                background = c.surface2, borderColor = Color.Transparent
            )
            Btn(
                toggleLabel(lang, finished, running, hasSession), onClick = onToggle, primary = true,
                primaryColor = phaseColor,
                modifier = Modifier.weight(1.5f), height = controlsH, fontSize = if (small) 15 else 17
            )
            Btn(
                I18n.t(lang, "controls.skip"), onClick = onSkip, enabled = hasSession && !finished,
                modifier = Modifier.weight(1f), height = controlsH, fontSize = if (small) 14 else 15,
                background = c.surface2, borderColor = Color.Transparent
            )
        }
    }
    val viewSwitch: @Composable () -> Unit = {
        PillSwitch(
            listOf("phase" to I18n.t(lang, "view.phase"), "cycle" to I18n.t(lang, "view.cycle")),
            view
        ) { controller.setView(it) }
    }
    val ringView: @Composable () -> Unit = {
        TimerRing(
            segments, snap, view, lang, ring,
            showCountdown = settings.showCountdown, hourglass = hourglass,
            dialFontBig = settings.dialFontBig, dialFontSmall = settings.dialFontSmall, dialFontLabel = settings.dialFontLabel
        )
    }

    if (!compact) {
        Box(modifier.clip(cardShape).background(c.surface).border(1.dp, c.line, cardShape)) {
            Column(
                Modifier.fillMaxWidth().padding(
                    horizontal = if (dense) 14.dp else 14.dp,
                    vertical = if (dense) 10.dp else 12.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                badgeRow()
                Spacer(Modifier.height(if (dense) 6.dp else 10.dp))
                ringView()
                Spacer(Modifier.height(if (dense) 4.dp else 8.dp))
                if (settings.showMeta) {
                    metaRow(Modifier.fillMaxWidth())
                    Spacer(Modifier.height(if (dense) 6.dp else 12.dp))
                } else {
                    Spacer(Modifier.height(if (dense) 4.dp else 6.dp))
                }
                adjustRow(Modifier.fillMaxWidth())
                Spacer(Modifier.height(if (dense) 6.dp else 8.dp))
                controls(Modifier.fillMaxWidth())
                Spacer(Modifier.height(if (dense) 6.dp else 10.dp))
                viewSwitch()
            }
            Box(Modifier.align(Alignment.TopStart).fillMaxWidth().height(4.dp).background(phaseColor))
        }
    } else {
        Box(modifier.clip(cardShape).background(c.surface).border(1.dp, c.line, cardShape)) {
            Row(
                Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ringView()
                Spacer(Modifier.width(14.dp))
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    badgeRow()
                    Spacer(Modifier.height(6.dp))
                    if (settings.showMeta) {
                        metaRow(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                    }
                    adjustRow(Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    controls(Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    viewSwitch()
                }
            }
            Box(Modifier.align(Alignment.TopStart).fillMaxWidth().height(4.dp).background(phaseColor))
        }
    }
}

@Composable
private fun MetaItem(label: String, value: String, modifier: Modifier = Modifier) {
    val c = colors
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(c.surface2)
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = c.muted, fontSize = 11.sp, letterSpacing = 0.6.sp, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, color = c.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private data class RepGroup(val key: String, val label: String, val sub: String, val segs: List<Segment>)

/** One row per rep: work/rest pairs of a round, plus rows for get-ready and set rests. */
private fun scheduleGroups(segments: List<Segment>, plan: Plan, lang: String): List<RepGroup> {
    val out = ArrayList<RepGroup>()
    var curKey: String? = null
    var curLabel = ""
    var curSub = ""
    var curSegs = ArrayList<Segment>()
    fun flush() {
        val k = curKey
        if (k != null) out.add(RepGroup(k, curLabel, curSub, curSegs))
    }
    for (seg in segments) {
        val key = when (seg.kind) {
            Engine.KIND_WORK, Engine.KIND_REST -> "r|${seg.set}|${seg.round}"
            Engine.KIND_PREPARE -> "p"
            else -> "sr|${seg.set}"
        }
        if (key != curKey) {
            flush()
            curKey = key
            curSegs = ArrayList()
            when (seg.kind) {
                Engine.KIND_WORK, Engine.KIND_REST -> {
                    curLabel = I18n.t(lang, "round.label", "r" to seg.round, "n" to plan.rounds)
                    curSub = if (plan.sets > 1) I18n.t(lang, "set.label", "s" to seg.set, "n" to plan.sets) else ""
                }
                else -> {
                    curLabel = I18n.t(lang, "phase.${seg.kind}")
                    curSub = ""
                }
            }
        }
        curSegs.add(seg)
    }
    flush()
    return out
}

@Composable
private fun ScheduleSection(
    segments: List<Segment>,
    plan: Plan,
    snap: Snapshot,
    lang: String,
    interactive: Boolean,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = colors
    val total = snap.totalMs.coerceAtLeast(1L)
    val elapsed = snap.elapsedMs.coerceIn(0L, total)
    val pct = ((elapsed.toFloat() / total) * 100f).toInt().coerceIn(0, 100)
    val finished = snap.finished
    val activeColor = if (finished) c.done else c.phase(snap.segment?.kind ?: Engine.KIND_PREPARE)
    val groups = remember(segments, plan, lang) { scheduleGroups(segments, plan, lang) }
    val activeGroup = if (finished) -1 else groups.indexOfFirst { g -> g.segs.any { it.index == snap.index } }
    val shape = RoundedCornerShape(22.dp)

    val rowH = 40.dp
    val gap = 6.dp
    val stepPx = with(LocalDensity.current) { (rowH + gap).roundToPx() }
    val scroll = rememberScrollState()
    LaunchedEffect(activeGroup, groups.size) {
        if (activeGroup >= 0) scroll.animateScrollTo(activeGroup * stepPx)
    }

    Column(
        modifier.clip(shape).background(c.surface).border(1.dp, c.line, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                I18n.t(lang, "schedule.title").uppercase(),
                color = c.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp, modifier = Modifier.weight(1f)
            )
            Text("$pct%", color = c.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(c.track)) {
            Box(
                Modifier.fillMaxWidth(elapsed.toFloat() / total).fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp)).background(activeColor)
            )
        }
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            groups.forEachIndexed { gi, group ->
                val rowDone = finished || (activeGroup >= 0 && gi < activeGroup)
                val rowActive = gi == activeGroup
                Row(
                    Modifier.fillMaxWidth().height(rowH)
                        .alpha(if (rowDone) 0.5f else 1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (rowActive) c.surface else c.surface2)
                        .border(1.dp, if (rowActive) c.line else Color.Transparent, RoundedCornerShape(12.dp))
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.width(88.dp).padding(start = 10.dp, end = 4.dp)) {
                        Text(
                            group.label,
                            color = if (rowActive) c.text else c.muted,
                            fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        if (group.sub.isNotEmpty()) {
                            Text(
                                group.sub,
                                color = c.muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        Modifier.weight(1f).height(28.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (seg in group.segs) {
                            ScheduleBlock(
                                seg = seg, lang = lang,
                                done = finished || seg.end <= elapsed,
                                active = !finished && seg.index == snap.index,
                                fill = if (seg.end > seg.start) ((elapsed - seg.start).toFloat() / (seg.end - seg.start)).coerceIn(0f, 1f) else 0f,
                                enabled = interactive,
                                modifier = Modifier.weight(seg.duration.toFloat().coerceAtLeast(1f)),
                                onClick = { onJump(seg.index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleBlock(
    seg: Segment,
    lang: String,
    done: Boolean,
    active: Boolean,
    fill: Float,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val color = colors.phase(seg.kind)
    val text = I18n.t(lang, "phase.${seg.kind}") + " " + Engine.formatTime(seg.duration * 1000L)
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier.fillMaxHeight()
            .alpha(if (done && !active) 0.42f else 1f)
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(if (active) 1.5.dp else 1.dp, color.copy(alpha = if (active) 0.95f else 0.48f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (active && fill > 0f) {
            Box(
                Modifier.fillMaxHeight().fillMaxWidth(fill).align(Alignment.CenterStart)
                    .background(color.copy(alpha = 0.30f))
            )
        }
        Text(
            text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    ok: String,
    cancel: String,
    onOk: () -> Unit,
    onCancel: () -> Unit
) {
    val c = colors
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = c.surface,
        titleContentColor = c.text,
        textContentColor = c.muted,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = { Text(text, fontSize = 14.sp) },
        confirmButton = {
            TextButton(onClick = onOk) { Text(ok, color = c.work, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(cancel, color = c.muted, fontWeight = FontWeight.SemiBold) }
        }
    )
}

private fun roundText(plan: Plan, snap: Snapshot, lang: String): String {
    val seg = snap.segment
    if (seg != null && seg.round > 0) {
        var s = I18n.t(lang, "round.label", "r" to seg.round, "n" to plan.rounds)
        if (plan.sets > 1) s += " · " + I18n.t(lang, "set.label", "s" to seg.set, "n" to plan.sets)
        return s
    }
    return if (plan.sets > 1) I18n.t(lang, "round.total", "rounds" to plan.rounds, "sets" to plan.sets)
    else I18n.t(lang, "round.totalOne", "rounds" to plan.rounds)
}

private fun nextText(snap: Snapshot, lang: String): String {
    if (snap.finished) return "—"
    val next = snap.next ?: return I18n.t(lang, "timer.finish")
    return I18n.t(lang, "phase.${next.kind}") + " " + Engine.formatTime(next.duration * 1000L)
}

private fun toggleLabel(lang: String, finished: Boolean, running: Boolean, active: Boolean): String = when {
    finished -> I18n.t(lang, "controls.restart")
    running -> I18n.t(lang, "controls.pause")
    active -> I18n.t(lang, "controls.resume")
    else -> I18n.t(lang, "controls.start")
}
