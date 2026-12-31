/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineTest {
    private fun plan(
        prepare: Int = 10, work: Int = 20, rest: Int = 10, rounds: Int = 8,
        sets: Int = 1, setRest: Int = 60, name: String = "Tabata"
    ) = Engine.normalizePlan("p1", name, prepare, work, rest, rounds, sets, setRest)

    @Test
    fun tabataHasSixteenSegmentsAndFourMinutes() {
        val p = plan()
        val segs = Engine.buildSegments(p)
        assertEquals(16, segs.size)
        assertEquals(240_000L, Engine.totalMs(p))
        assertEquals(Engine.KIND_PREPARE, segs.first().kind)
        assertEquals(0L, segs.first().start)
        assertEquals(10_000L, segs.first().end)
        // round 1 work runs from 10s to 30s, its rest from 30s to 40s
        assertEquals(Engine.KIND_WORK, segs[1].kind)
        assertEquals(10_000L, segs[1].start)
        assertEquals(30_000L, segs[1].end)
        assertEquals(Engine.KIND_REST, segs[2].kind)
        assertEquals(40_000L, segs[2].end)
        // the last round has no trailing rest
        val last = segs.last()
        assertEquals(Engine.KIND_WORK, last.kind)
        assertEquals(8, last.round)
        assertEquals(220_000L, last.start)
        assertEquals(240_000L, last.end)
    }

    @Test
    fun setsAddSetRestBetweenThemOnly() {
        val p = plan(prepare = 0, work = 30, rest = 10, rounds = 2, sets = 2, setRest = 40)
        val segs = Engine.buildSegments(p)
        assertEquals(listOf("work", "rest", "work", "setRest", "work", "rest", "work"), segs.map { it.kind })
        assertEquals(180_000L, Engine.totalMs(p))
        val sr = segs[3]
        assertEquals(1, sr.set)
        assertEquals(2, sr.round)
        assertEquals(40, sr.duration)
        assertEquals(110_000L, segs[4].start)
        assertEquals(2, segs[4].set)
        assertEquals(1, segs[4].round)
    }

    @Test
    fun zeroLengthSegmentsAreSkipped() {
        val p = plan(prepare = 0, work = 20, rest = 0, rounds = 3, sets = 1)
        val segs = Engine.buildSegments(p)
        assertEquals(3, segs.size)
        assertTrue(segs.all { it.kind == Engine.KIND_WORK })
        assertEquals(60_000L, Engine.totalMs(p))
    }

    @Test
    fun normalizeClampsOutOfRangeValues() {
        val p = Engine.normalizePlan("", "   ", 99999, 0, -5, 0, 0, 99999)
        assertEquals("Untitled", p.name)
        assertEquals(3600, p.prepare)
        assertEquals(1, p.work)
        assertEquals(0, p.rest)
        assertEquals(1, p.rounds)
        assertEquals(1, p.sets)
        assertEquals(3600, p.setRest)
        assertTrue(p.id.startsWith("p"))
    }

    @Test
    fun tickReportsSegmentChangesOnce() {
        val p = plan()
        val s = Engine.createSession(p, 0L)
        val first = s.tick(0L)
        assertTrue(first.changed)
        assertEquals(0, first.snapshot.index)
        assertEquals(10_000L, first.snapshot.remainingMs)
        assertEquals(Engine.KIND_WORK, first.snapshot.next!!.kind)
        assertFalse(s.tick(500L).changed)
        val second = s.tick(10_000L)
        assertTrue(second.changed)
        assertEquals(1, second.snapshot.index)
        assertEquals(Engine.KIND_WORK, second.snapshot.segment!!.kind)
        assertEquals(20_000L, second.snapshot.remainingMs)
        assertEquals(10_000L, second.snapshot.next!!.duration * 1000L)
        assertEquals(0, second.prevIndex)
    }

    @Test
    fun pauseAndResumeKeepElapsedTime() {
        val s = Engine.createSession(plan(), 1_000L)
        assertEquals(2_000L, s.elapsedAt(3_000L))
        assertTrue(s.pause(3_000L))
        assertEquals(2_000L, s.elapsedAt(9_000L))
        assertFalse(s.pause(9_500L))
        assertTrue(s.resume(9_000L))
        assertEquals(3_000L, s.elapsedAt(10_000L))
        assertFalse(s.resume(10_500L))
    }

    @Test
    fun skipMovesToNextSegmentAndFinishesAtTheEnd() {
        val s = Engine.createSession(plan(), 0L)
        assertFalse(s.skip(0L))
        assertEquals(10_000L, s.elapsed)
        val t = s.tick(0L)
        assertEquals(1, t.snapshot.index)

        // near the end, skipping reports the end and closes the session
        s.elapsed = 239_500L
        s.runStart = 0L
        assertTrue(s.skip(0L))
        assertTrue(s.finished)
        assertFalse(s.running)
        assertEquals(240_000L, s.elapsed)
        val end = s.tick(0L)
        assertTrue(end.snapshot.finished)
        assertNull(end.snapshot.segment)
        // the end was already reported by skip, so the tick does not report it twice
        assertFalse(end.justFinished)
        assertFalse(s.tick(100L).justFinished)
    }

    @Test
    fun tickFinishesWhenTimeRunsOut() {
        val s = Engine.createSession(plan(), 0L)
        s.tick(0L)
        val end = s.tick(250_000L)
        assertTrue(end.justFinished)
        assertTrue(s.finished)
        assertFalse(s.running)
        assertEquals(240_000L, s.elapsed)
        assertEquals(-1, s.index)
    }

    @Test
    fun cycleGroupsTheCurrentRound() {
        val p = plan()
        val s = Engine.createSession(p, 0L)
        // 35s in: round 1 rest (30s..40s)
        val snap = s.snapshot(35_000L)
        assertEquals(Engine.KIND_REST, snap.segment!!.kind)
        val cycle = Engine.cycleFor(s.segments, snap)
        assertEquals(listOf("work", "rest"), cycle.segments.map { it.kind })
        assertEquals(30_000L, cycle.totalMs)
        assertEquals(25_000L, cycle.elapsedMs)

        // prepare is shown together with round 1
        val prep = s.snapshot(5_000L)
        val c2 = Engine.cycleFor(s.segments, prep)
        assertEquals(listOf("prepare", "work", "rest"), c2.segments.map { it.kind })
        assertEquals(40_000L, c2.totalMs)
        assertEquals(5_000L, c2.elapsedMs)
    }

    @Test
    fun formatTimeRoundsUpAndAddsHours() {
        assertEquals("00:00", Engine.formatTime(0L))
        assertEquals("00:01", Engine.formatTime(1L))
        assertEquals("00:01", Engine.formatTime(999L))
        assertEquals("00:10", Engine.formatTime(10_000L))
        assertEquals("01:00", Engine.formatTime(60_000L))
        assertEquals("1:00:00", Engine.formatTime(3_600_000L))
        assertEquals("1:01:01", Engine.formatTime(3_661_000L))
    }

    @Test
    fun findIndexHandlesBounds() {
        val segs = Engine.buildSegments(plan())
        assertEquals(0, Engine.findIndex(segs, 0L))
        assertEquals(0, Engine.findIndex(segs, 9_999L))
        assertEquals(1, Engine.findIndex(segs, 10_000L))
        assertEquals(15, Engine.findIndex(segs, 239_999L))
        assertEquals(-1, Engine.findIndex(segs, 240_000L))
        assertEquals(-1, Engine.findIndex(segs, -1L))
    }

    @Test
    fun adjustAddsTimeToCurrentSegmentAndShiftsTheRest() {
        val s = Engine.createSession(plan(), 0L)
        s.tick(0L)
        val res = Engine.adjust(s, 5_000L, 10_000L)
        assertTrue(res.adjusted)
        assertFalse(res.skipped)
        assertEquals(0, res.index)
        assertEquals(20_000L, s.segments[0].duration * 1000L)
        assertEquals(20_000L, s.segments[0].end)
        assertEquals(20_000L, s.segments[1].start)
        assertEquals(250_000L, s.total)
        assertEquals(15_000L, s.snapshot(5_000L).remainingMs)
    }

    @Test
    fun adjustRemovingAtLeastWhatIsLeftSkipsToNextSegment() {
        val s = Engine.createSession(plan(), 0L)
        s.tick(0L)
        // 5s in, 5s left: removing 10s skips the prepare segment
        val res = Engine.adjust(s, 5_000L, -10_000L)
        assertFalse(res.adjusted)
        assertTrue(res.skipped)
        assertFalse(res.finished)
        assertEquals(10_000L, s.elapsed)
        assertEquals(240_000L, s.total)
        // removing less than what is left shortens the current segment instead
        val s2 = Engine.createSession(plan(), 0L)
        s2.tick(0L)
        val res2 = Engine.adjust(s2, 2_000L, -3_000L)
        assertTrue(res2.adjusted)
        assertEquals(7_000L, s2.segments[0].duration * 1000L)
        assertEquals(237_000L, s2.total)
    }

    @Test
    fun adjustWorksOnAPausedPreparedSession() {
        val fresh = Engine.createSession(plan(), 0L)
        fresh.running = false
        fresh.elapsed = 0L
        val res = Engine.adjust(fresh, 0L, 30_000L)
        assertTrue(res.adjusted)
        assertEquals(40_000L, fresh.segments[0].duration * 1000L)
        assertEquals(270_000L, fresh.total)
        assertFalse(fresh.running)
    }
}
