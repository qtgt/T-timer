/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

import kotlin.math.max
import kotlin.math.min

data class Plan(
    val id: String,
    val name: String,
    val prepare: Int = 10,
    val work: Int = 30,
    val rest: Int = 15,
    val rounds: Int = 5,
    val sets: Int = 1,
    val setRest: Int = 60
)

data class Segment(
    val index: Int,
    val kind: String,
    var duration: Int,
    val round: Int,
    val set: Int,
    var start: Long,
    var end: Long
)

data class Snapshot(
    val finished: Boolean,
    val index: Int,
    val segment: Segment?,
    val next: Segment?,
    val remainingMs: Long,
    val elapsedMs: Long,
    val totalMs: Long,
    val remainingTotalMs: Long,
    val progress: Float
)

data class TickResult(
    val snapshot: Snapshot,
    val changed: Boolean,
    val prevIndex: Int,
    val justFinished: Boolean
)

data class Cycle(
    val segments: List<Segment>,
    val totalMs: Long,
    val elapsedMs: Long
)

data class AdjustResult(
    val adjusted: Boolean,
    val skipped: Boolean,
    val finished: Boolean,
    val index: Int = -1,
    val deltaMs: Long = 0L
)

class Session(
    val plan: Plan,
    val segments: List<Segment>,
    var total: Long,
    val startedAt: Long
) {
    var elapsed: Long = 0L
    var running: Boolean = true
    var runStart: Long = startedAt
    var finished: Boolean = total == 0L
    var index: Int = -1
    var recorded: Boolean = false

    fun elapsedAt(now: Long): Long = if (running) elapsed + max(0L, now - runStart) else elapsed

    fun snapshot(now: Long): Snapshot {
        if (finished) return finishedSnapshot()
        val e = elapsedAt(now)
        if (e >= total) return finishedSnapshot()
        val idx = Engine.findIndex(segments, e)
        val seg = segments[idx]
        return Snapshot(
            finished = false,
            index = idx,
            segment = seg,
            next = segments.getOrNull(idx + 1),
            remainingMs = seg.end - e,
            elapsedMs = e,
            totalMs = total,
            remainingTotalMs = total - e,
            progress = ((e - seg.start).toFloat() / (seg.end - seg.start).toFloat()).coerceIn(0f, 1f)
        )
    }

    private fun finishedSnapshot() = Snapshot(
        finished = true,
        index = -1,
        segment = null,
        next = null,
        remainingMs = 0L,
        elapsedMs = total,
        totalMs = total,
        remainingTotalMs = 0L,
        progress = 1f
    )

    fun tick(now: Long): TickResult {
        val prev = index
        val snap = snapshot(now)
        if (snap.finished) {
            finished = true
            running = false
            elapsed = total
            index = -1
            return TickResult(snap, prev != -1, prev, prev != -1 || total == 0L)
        }
        val changed = prev != snap.index
        index = snap.index
        return TickResult(snap, changed, prev, false)
    }

    fun pause(now: Long): Boolean {
        if (finished || !running) return false
        elapsed = min(total, elapsedAt(now))
        running = false
        return true
    }

    fun resume(now: Long): Boolean {
        if (finished || running) return false
        runStart = now
        running = true
        return true
    }

    /** Returns true when the skip moved past the last segment. */
    fun skip(now: Long): Boolean {
        if (finished) return true
        val e = elapsedAt(now)
        val idx = Engine.findIndex(segments, e)
        if (idx < 0) {
            finished = true
            running = false
            elapsed = total
            index = -1
            return true
        }
        val target = segments[idx].end
        if (target >= total) {
            finished = true
            running = false
            elapsed = total
            index = -1
            return true
        }
        elapsed = target
        runStart = now
        return false
    }
}

object Engine {
    const val KIND_PREPARE = "prepare"
    const val KIND_WORK = "work"
    const val KIND_REST = "rest"
    const val KIND_SET_REST = "setRest"
    val KINDS = listOf(KIND_PREPARE, KIND_WORK, KIND_REST, KIND_SET_REST)

    fun clampInt(value: Int, min: Int, max: Int): Int = value.coerceIn(min, max)

    fun parseClamped(text: String?, min: Int, max: Int, fallback: Int): Int {
        val n = text?.trim()?.toIntOrNull() ?: fallback
        return n.coerceIn(min, max)
    }

    fun newId(prefix: String): String =
        prefix + System.currentTimeMillis().toString(36) + (1000 + (Math.random() * 8999).toInt()).toString(36)

    fun normalizePlan(
        id: String?,
        name: String?,
        prepare: Int,
        work: Int,
        rest: Int,
        rounds: Int,
        sets: Int,
        setRest: Int
    ): Plan {
        val cleanName = (name ?: "").trim().take(40).ifEmpty { "Untitled" }
        return Plan(
            id = if (!id.isNullOrBlank()) id.take(40) else newId("p"),
            name = cleanName,
            prepare = clampInt(prepare, 0, 3600),
            work = clampInt(work, 1, 7200),
            rest = clampInt(rest, 0, 3600),
            rounds = clampInt(rounds, 1, 999),
            sets = clampInt(sets, 1, 99),
            setRest = clampInt(setRest, 0, 3600)
        )
    }

    fun normalizePlan(plan: Plan): Plan = normalizePlan(
        plan.id, plan.name, plan.prepare, plan.work, plan.rest, plan.rounds, plan.sets, plan.setRest
    )

    /** prepare -> (work, rest) x rounds per set, setRest between sets; no trailing rest. */
    fun buildSegments(plan: Plan): List<Segment> {
        val p = normalizePlan(plan)
        val raw = ArrayList<Triple<String, Int, IntArray>>() // kind, duration, [round, set]
        fun push(kind: String, duration: Int, round: Int, set: Int) {
            if (duration > 0) raw.add(Triple(kind, duration, intArrayOf(round, set)))
        }
        push(KIND_PREPARE, p.prepare, 0, 0)
        for (s in 1..p.sets) {
            for (r in 1..p.rounds) {
                push(KIND_WORK, p.work, r, s)
                if (r < p.rounds) push(KIND_REST, p.rest, r, s)
            }
            if (s < p.sets) push(KIND_SET_REST, p.setRest, p.rounds, s)
        }
        val out = ArrayList<Segment>(raw.size)
        var t = 0L
        raw.forEachIndexed { i, item ->
            val start = t
            t += item.second * 1000L
            out.add(Segment(i, item.first, item.second, item.third[0], item.third[1], start, t))
        }
        return out
    }

    fun totalMs(plan: Plan): Long = buildSegments(plan).lastOrNull()?.end ?: 0L

    fun createSession(plan: Plan, now: Long): Session {
        val p = normalizePlan(plan)
        val segs = buildSegments(p)
        val total = segs.lastOrNull()?.end ?: 0L
        return Session(p, segs, total, now)
    }

    fun findIndex(segments: List<Segment>, ms: Long): Int {
        var lo = 0
        var hi = segments.size - 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            val seg = segments[mid]
            if (ms < seg.start) hi = mid - 1
            else if (ms >= seg.end) lo = mid + 1
            else return mid
        }
        return -1
    }

    /**
     * Adds or removes time on the current segment; everything after it shifts along.
     * Removing at least what is left of the current segment skips to the next one.
     */
    fun adjust(session: Session, now: Long, deltaMs: Long): AdjustResult {
        if (session.finished || deltaMs == 0L) return AdjustResult(false, false, session.finished)
        val e = session.elapsedAt(now)
        val idx = findIndex(session.segments, e)
        if (idx < 0) return AdjustResult(false, false, true)
        val seg = session.segments[idx]
        val remaining = seg.end - e
        if (deltaMs < 0 && -deltaMs >= remaining) {
            val ended = session.skip(now)
            return AdjustResult(false, true, ended)
        }
        seg.end += deltaMs
        seg.duration = ((seg.end - seg.start) / 1000L).toInt()
        for (i in idx + 1 until session.segments.size) {
            val s = session.segments[i]
            s.start += deltaMs
            s.end += deltaMs
        }
        session.total += deltaMs
        return AdjustResult(true, false, false, idx, deltaMs)
    }

    /** Segments of the round the current phase belongs to (prepare is grouped with round 1). */
    fun cycleFor(segments: List<Segment>, snap: Snapshot): Cycle {
        val seg = snap.segment
            ?: return Cycle(emptyList(), 0L, 0L)
        val list = ArrayList<Segment>()
        if (seg.kind == KIND_PREPARE) {
            list.add(seg)
            for (i in seg.index + 1 until segments.size) {
                val s = segments[i]
                if ((s.kind == KIND_WORK || s.kind == KIND_REST) && s.set == 1 && s.round == 1) list.add(s) else break
            }
        } else if (seg.kind == KIND_WORK || seg.kind == KIND_REST) {
            for (s in segments) {
                if ((s.kind == KIND_WORK || s.kind == KIND_REST) && s.set == seg.set && s.round == seg.round) list.add(s)
            }
        } else {
            list.add(seg)
        }
        if (list.isEmpty()) list.add(seg)
        val startMs = list.first().start
        val totalMs = list.last().end - startMs
        val elapsed = (snap.elapsedMs - startMs).coerceIn(0L, totalMs)
        return Cycle(list, totalMs, elapsed)
    }

    fun formatTime(ms: Long): String {
        val totalSec = max(0L, (ms + 999) / 1000)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        fun pad(n: Long) = if (n < 10) "0$n" else "$n"
        return if (h > 0) "$h:${pad(m)}:${pad(s)}" else "${pad(m)}:${pad(s)}"
    }
}
