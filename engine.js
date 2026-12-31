/*
 * T-timer timing engine. Pure functions + a small session object; no DOM, no storage.
 * Times inside a session are milliseconds; plan fields are seconds.
 *
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
(function (root, factory) {
  if (typeof module === 'object' && module.exports) {
    module.exports = factory();
  } else {
    root.TTimerEngine = factory();
  }
})(typeof self !== 'undefined' ? self : this, function () {
  'use strict';

  var KINDS = ['prepare', 'work', 'rest', 'setRest'];

  var PLAN_FIELDS = {
    prepare: { min: 0, max: 3600, def: 10 },
    work: { min: 1, max: 7200, def: 30 },
    rest: { min: 0, max: 3600, def: 15 },
    rounds: { min: 1, max: 999, def: 5 },
    sets: { min: 1, max: 99, def: 1 },
    setRest: { min: 0, max: 3600, def: 60 }
  };

  function clampInt(value, min, max, fallback) {
    var n = typeof value === 'number' ? value : parseInt(value, 10);
    if (!isFinite(n)) n = fallback;
    n = Math.round(n);
    if (n < min) n = min;
    if (n > max) n = max;
    return n;
  }

  function newId(prefix) {
    return (prefix || 'p') + Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
  }

  function normalizePlan(input, forceId) {
    input = input || {};
    var name = typeof input.name === 'string' ? input.name.trim().slice(0, 40) : '';
    if (!name) name = 'Untitled';
    var plan = {
      id: typeof input.id === 'string' && input.id ? input.id.slice(0, 40) : (forceId || newId('p')),
      name: name
    };
    for (var k in PLAN_FIELDS) {
      plan[k] = clampInt(input[k], PLAN_FIELDS[k].min, PLAN_FIELDS[k].max, PLAN_FIELDS[k].def);
    }
    return plan;
  }

  // prepare -> (work, rest) x rounds, per set, with setRest between sets; no trailing rest.
  function buildSegments(plan) {
    var p = normalizePlan(plan);
    var segs = [];
    function push(kind, duration, round, set) {
      if (duration <= 0) return;
      segs.push({ kind: kind, duration: duration, round: round, set: set });
    }
    push('prepare', p.prepare, 0, 0);
    for (var s = 1; s <= p.sets; s++) {
      for (var r = 1; r <= p.rounds; r++) {
        push('work', p.work, r, s);
        if (r < p.rounds) push('rest', p.rest, r, s);
      }
      if (s < p.sets) push('setRest', p.setRest, p.rounds, s);
    }
    var t = 0;
    for (var i = 0; i < segs.length; i++) {
      segs[i].index = i;
      segs[i].start = t;
      t += segs[i].duration * 1000;
      segs[i].end = t;
    }
    return segs;
  }

  function totalMs(plan) {
    var segs = buildSegments(plan);
    return segs.length ? segs[segs.length - 1].end : 0;
  }

  function createSession(plan, now) {
    var p = normalizePlan(plan);
    var segs = buildSegments(p);
    var total = segs.length ? segs[segs.length - 1].end : 0;
    return {
      plan: p,
      segments: segs,
      total: total,
      elapsed: 0,
      running: true,
      runStart: now,
      finished: total === 0,
      startedAt: now,
      index: -1
    };
  }

  function elapsedAt(session, now) {
    return session.running ? session.elapsed + Math.max(0, now - session.runStart) : session.elapsed;
  }

  function findIndex(segments, ms) {
    var lo = 0;
    var hi = segments.length - 1;
    while (lo <= hi) {
      var mid = (lo + hi) >> 1;
      if (ms < segments[mid].start) hi = mid - 1;
      else if (ms >= segments[mid].end) lo = mid + 1;
      else return mid;
    }
    return -1;
  }

  function snapshot(session, now) {
    if (session.finished) {
      return {
        finished: true, index: -1, segment: null, next: null,
        remainingMs: 0, elapsedMs: session.total, totalMs: session.total,
        remainingTotalMs: 0, progress: 1
      };
    }
    var e = elapsedAt(session, now);
    if (e >= session.total) {
      return {
        finished: true, index: -1, segment: null, next: null,
        remainingMs: 0, elapsedMs: session.total, totalMs: session.total,
        remainingTotalMs: 0, progress: 1
      };
    }
    var idx = findIndex(session.segments, e);
    var seg = session.segments[idx];
    return {
      finished: false,
      index: idx,
      segment: seg,
      next: session.segments[idx + 1] || null,
      remainingMs: seg.end - e,
      elapsedMs: e,
      totalMs: session.total,
      remainingTotalMs: session.total - e,
      progress: (e - seg.start) / (seg.end - seg.start)
    };
  }

  // Advances the session clock to `now` and reports whether the active segment changed.
  function tick(session, now) {
    var snap = snapshot(session, now);
    var prev = session.index;
    if (snap.finished) {
      session.finished = true;
      session.running = false;
      session.elapsed = session.total;
      session.index = -1;
      return { snapshot: snap, changed: prev !== -1, prevIndex: prev, justFinished: prev !== -1 || session.total === 0 };
    }
    var changed = prev !== snap.index;
    session.index = snap.index;
    return { snapshot: snap, changed: changed, prevIndex: prev, justFinished: false };
  }

  function pause(session, now) {
    if (!session || session.finished || !session.running) return false;
    session.elapsed = Math.min(session.total, elapsedAt(session, now));
    session.running = false;
    return true;
  }

  function resume(session, now) {
    if (!session || session.finished || session.running) return false;
    session.runStart = now;
    session.running = true;
    return true;
  }

  // Jumps to the end of the current segment (and finishes if that was the last one).
  function skip(session, now) {
    if (!session || session.finished) return { skipped: false, finished: true };
    var e = elapsedAt(session, now);
    var idx = findIndex(session.segments, e);
    if (idx < 0) {
      session.finished = true;
      session.running = false;
      session.elapsed = session.total;
      session.index = -1;
      return { skipped: false, finished: true };
    }
    var target = session.segments[idx].end;
    if (target >= session.total) {
      session.finished = true;
      session.running = false;
      session.elapsed = session.total;
      session.index = -1;
      return { skipped: true, finished: true };
    }
    session.elapsed = target;
    session.runStart = now;
    return { skipped: true, finished: false };
  }

  // Adds or removes time on the current segment; everything after it shifts along.
  // Removing at least what is left of the current segment skips to the next one.
  function adjust(session, now, deltaMs) {
    if (!session || session.finished || !deltaMs) return { adjusted: false, skipped: false, finished: !!(session && session.finished) };
    var e = elapsedAt(session, now);
    var idx = findIndex(session.segments, e);
    if (idx < 0) return { adjusted: false, skipped: false, finished: true };
    var seg = session.segments[idx];
    var remaining = seg.end - e;
    if (deltaMs < 0 && -deltaMs >= remaining) {
      var res = skip(session, now);
      return { adjusted: false, skipped: true, finished: res.finished };
    }
    seg.end += deltaMs;
    seg.duration = (seg.end - seg.start) / 1000;
    for (var i = idx + 1; i < session.segments.length; i++) {
      session.segments[i].start += deltaMs;
      session.segments[i].end += deltaMs;
    }
    session.total += deltaMs;
    return { adjusted: true, skipped: false, finished: false, index: idx, deltaMs: deltaMs };
  }

  function formatTime(ms) {
    var totalSec = Math.max(0, Math.ceil(ms / 1000));
    var h = Math.floor(totalSec / 3600);
    var m = Math.floor((totalSec % 3600) / 60);
    var s = totalSec % 60;
    function pad(n) { return n < 10 ? '0' + n : '' + n; }
    if (h > 0) return h + ':' + pad(m) + ':' + pad(s);
    return pad(m) + ':' + pad(s);
  }

  return {
    KINDS: KINDS,
    PLAN_FIELDS: PLAN_FIELDS,
    clampInt: clampInt,
    newId: newId,
    normalizePlan: normalizePlan,
    buildSegments: buildSegments,
    totalMs: totalMs,
    createSession: createSession,
    elapsedAt: elapsedAt,
    findIndex: findIndex,
    snapshot: snapshot,
    tick: tick,
    pause: pause,
    resume: resume,
    skip: skip,
    adjust: adjust,
    formatTime: formatTime
  };
});
