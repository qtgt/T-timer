/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Holds the timer session and the saved data, and turns engine ticks into
 * sound, vibration and speech. Everything here runs on the main thread; the
 * ticker is a Handler loop so a paused app costs nothing.
 */
class TimerController(private val ctx: Context) {
    private val file = File(ctx.filesDir, "t-timer.json")
    private val handler = Handler(Looper.getMainLooper())

    var data by mutableStateOf(Store.decodeLocal(readFile()))
        private set
    var snapshot by mutableStateOf<Snapshot?>(null)
        private set
    var isRunning by mutableStateOf(false)
        private set

    private var session: Session? = null
    private var ticking = false
    private var lastTickSecond: Int? = null

    val lang: String get() = data.settings.lang

    val activePlan: Plan
        get() = data.plans.firstOrNull { it.id == data.activePlanId } ?: data.plans.first()

    /** Segments of the running session, or of the active plan when idle. */
    val segments: List<Segment>
        get() = session?.segments ?: Engine.buildSegments(activePlan)

    /** True while a session is on screen and has not finished (running or paused). */
    val hasActiveSession: Boolean
        get() = session?.let { !it.finished } ?: false

    /* ---------------- persistence ---------------- */

    private fun readFile(): String? = try {
        if (file.exists()) file.readText(Charsets.UTF_8) else null
    } catch (e: Exception) {
        null
    }

    private fun persist() {
        try {
            file.writeText(Store.encodeLocal(data), Charsets.UTF_8)
        } catch (e: Exception) {
            // Storage is best effort; the session keeps working from memory.
        }
    }

    /* ---------------- timer ---------------- */

    private val tickRunnable = object : Runnable {
        override fun run() {
            ticking = false
            val s = session ?: return
            if (!s.running) return
            step()
            if (session?.running == true) scheduleTick()
        }
    }

    private fun scheduleTick() {
        if (ticking) return
        ticking = true
        handler.postDelayed(tickRunnable, 100L)
    }

    private fun stopTicker() {
        handler.removeCallbacks(tickRunnable)
        ticking = false
    }

    fun toggleTimer() {
        val s = session
        if (s == null || s.finished) {
            startSession()
            return
        }
        val now = System.currentTimeMillis()
        if (s.running) {
            s.pause(now)
            isRunning = false
            stopTicker()
            snapshot = s.snapshot(now)
        } else {
            s.resume(now)
            isRunning = true
            ensureAudio()
            scheduleTick()
            snapshot = s.snapshot(now)
        }
    }

    private fun startSession() {
        val plan = activePlan
        session = Engine.createSession(plan, System.currentTimeMillis())
        lastTickSecond = null
        ensureAudio()
        isRunning = true
        scheduleTick()
        step()
    }

    private fun step() {
        val s = session ?: return
        val now = System.currentTimeMillis()
        val res = s.tick(now)
        val snap = res.snapshot
        if (snap.finished) {
            snapshot = snap
            finishSession()
            return
        }
        val seg = snap.segment!!
        if (res.changed) {
            lastTickSecond = null
            feedback(seg.kind)
        } else if (data.settings.tickSeconds > 0 && seg.duration > data.settings.tickSeconds && snap.remainingMs <= data.settings.tickSeconds * 1000L) {
            val sec = ((snap.remainingMs + 999) / 1000).toInt()
            if (sec != lastTickSecond) {
                lastTickSecond = sec
                tickTone()
            }
        }
        snapshot = snap
        isRunning = s.running
    }

    private fun finishSession() {
        val s = session ?: return
        if (s.recorded) return
        s.recorded = true
        stopTicker()
        isRunning = false
        lastTickSecond = null
        val now = System.currentTimeMillis()
        val entry = HistoryEntry(
            id = Engine.newId("h"),
            planId = s.plan.id,
            name = s.plan.name,
            startedAt = iso(s.startedAt),
            endedAt = iso(now),
            seconds = Math.round(s.total / 1000.0).toInt()
        )
        data = data.copy(history = (listOf(entry) + data.history).take(HISTORY_LIMIT))
        persist()
        feedback("done")
        snapshot = s.snapshot(now)
    }

    fun skipSegment() {
        val s = session ?: return
        if (s.finished) return
        val now = System.currentTimeMillis()
        val ended = s.skip(now)
        lastTickSecond = null
        if (ended) {
            snapshot = s.snapshot(now)
            finishSession()
        } else {
            step()
        }
    }

    fun resetTimer() {
        stopTicker()
        session = null
        snapshot = null
        isRunning = false
        lastTickSecond = null
    }

    /** Jumps to a segment of the running (or paused) session, from the schedule strip. */
    fun jumpToSegment(index: Int) {
        val s = session ?: return
        if (s.finished) return
        val seg = s.segments.getOrNull(index) ?: return
        val now = System.currentTimeMillis()
        s.elapsed = seg.start
        s.runStart = now
        s.index = -1
        if (!s.running) s.resume(now)
        lastTickSecond = null
        scheduleTick()
        step()
    }

    fun switchPlan(id: String) {
        if (data.plans.none { it.id == id }) return
        resetTimer()
        data = data.copy(activePlanId = id)
        persist()
    }

    /* ---------------- plans & data ---------------- */

    fun savePlan(plan: Plan) {
        val clean = Engine.normalizePlan(plan)
        val existing = data.plans.indexOfFirst { it.id == clean.id }
        val plans = if (existing >= 0) {
            data.plans.toMutableList().also { it[existing] = clean }
        } else {
            data.plans + clean
        }
        resetTimer()
        data = data.copy(plans = plans, activePlanId = clean.id)
        persist()
    }

    fun deletePlan(id: String) {
        val plans = data.plans.filter { it.id != id }.ifEmpty { Store.defaultPlans(lang) }
        resetTimer()
        val active = if (data.activePlanId == id) plans.first().id else data.activePlanId
        data = data.copy(plans = plans, activePlanId = active)
        persist()
    }

    fun clearHistory() {
        data = data.copy(history = emptyList())
        persist()
    }

    fun eraseAll() {
        resetTimer()
        data = Store.eraseAll(data, lang)
        persist()
    }

    fun updateSettings(transform: (Settings) -> Settings) {
        val before = data.settings
        val after = transform(before)
        if (after == before) return
        data = data.copy(settings = after)
        persist()
        if (after.lang != before.lang) applyTtsLocale()
    }

    fun setView(view: String) {
        updateSettings { it.copy(view = if (view == "cycle") "cycle" else "phase") }
    }

    fun exportFileName(now: Date = Date()): String {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(now)
        return "t-timer-backup-$stamp.json"
    }

    fun buildBackupText(): String = Store.encodeBackup(data, iso(System.currentTimeMillis()))

    fun readImportText(uri: Uri): String? = try {
        ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
    } catch (e: Exception) {
        null
    }

    fun applyImport(mode: String, backup: Backup) {
        data = if (mode == "replace") Store.replaceImport(data, backup) else Store.mergeImport(data, backup)
        resetTimer()
        persist()
        applyTtsLocale()
    }

    private fun iso(ms: Long): String {
        val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        df.timeZone = TimeZone.getTimeZone("UTC")
        return df.format(Date(ms))
    }

    /* ---------------- lifecycle ---------------- */

    /**
     * The ticker keeps running while the app is in the background so cues still
     * fire; coming back to the foreground re-reads the wall clock in case the
     * system throttled the handler while the screen was off.
     */
    fun onForeground() {
        val s = session
        if (s != null && s.running) {
            step()
            if (session?.running == true) scheduleTick()
        }
    }

    fun onBackground() {
        // Nothing to do: elapsed time is derived from the wall clock.
    }

    fun release() {
        stopTicker()
        try { tts?.shutdown() } catch (e: Exception) { }
        tts = null
        ttsReady = false
        try { tone?.release() } catch (e: Exception) { }
        try { tickGen?.release() } catch (e: Exception) { }
        tone = null
        tickGen = null
    }

    /* ---------------- audio & haptics ---------------- */

    private var tone: ToneGenerator? = null
    private var tickGen: ToneGenerator? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private fun ensureAudio() {
        if (tone == null) {
            tone = try { ToneGenerator(AudioManager.STREAM_MUSIC, 85) } catch (e: Exception) { null }
        }
        if (tickGen == null) {
            tickGen = try { ToneGenerator(AudioManager.STREAM_MUSIC, 45) } catch (e: Exception) { null }
        }
        ensureTts()
    }

    private fun ensureTts() {
        if (tts != null) return
        tts = try {
            TextToSpeech(ctx.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) applyTtsLocale()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun applyTtsLocale() {
        val t = tts ?: return
        if (!ttsReady) return
        try {
            val wanted = if (data.settings.lang == "zh") Locale.SIMPLIFIED_CHINESE else Locale.US
            val res = t.setLanguage(wanted)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                t.setLanguage(Locale.US)
            }
        } catch (e: Exception) {
            // Voice prompts are optional; ignore engines that refuse the locale.
        }
    }

    fun feedback(kind: String) {
        val s = data.settings
        if (s.sound) playTone(kind)
        if (s.vibrate) vibrateFor(kind)
        if (s.voice) speak(I18n.t(s.lang, "speak.$kind"))
    }

    private fun playTone(kind: String) {
        val g = tone ?: return
        try {
            when (kind) {
                Engine.KIND_PREPARE -> g.startTone(ToneGenerator.TONE_PROP_BEEP, 160)
                Engine.KIND_WORK -> g.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
                Engine.KIND_REST, Engine.KIND_SET_REST -> g.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                else -> g.startTone(ToneGenerator.TONE_PROP_BEEP2, 480)
            }
        } catch (e: Exception) {
        }
    }

    private fun tickTone() {
        try {
            tickGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
        } catch (e: Exception) {
        }
    }

    private fun speak(text: String) {
        ensureTts()
        val t = tts ?: return
        if (!ttsReady) return
        try {
            t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tt-" + System.currentTimeMillis())
        } catch (e: Exception) {
        }
    }

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun vibrateFor(kind: String) {
        val v = vibrator ?: return
        val pattern: LongArray = when (kind) {
            Engine.KIND_PREPARE -> longArrayOf(0, 60)
            Engine.KIND_WORK -> longArrayOf(0, 140)
            Engine.KIND_REST -> longArrayOf(0, 80)
            Engine.KIND_SET_REST -> longArrayOf(0, 70, 70, 70)
            else -> longArrayOf(0, 120, 90, 120, 90, 260)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(pattern, -1)
            }
        } catch (e: Exception) {
        }
    }
}

/** Process-wide holder so the running timer survives activity recreation. */
object AppGraph {
    @Volatile
    private var instance: TimerController? = null

    fun controller(ctx: Context): TimerController =
        instance ?: synchronized(this) {
            instance ?: TimerController(ctx.applicationContext).also { instance = it }
        }
}
