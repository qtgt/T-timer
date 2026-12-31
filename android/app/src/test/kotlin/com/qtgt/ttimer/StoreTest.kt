/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class StoreTest {
    private fun sampleData(): AppData {
        val plans = listOf(
            Engine.normalizePlan("p1", "Tabata", 10, 20, 10, 8, 1, 60),
            Engine.normalizePlan("p2", "Squats", 10, 45, 15, 4, 2, 60)
        )
        val history = listOf(
            HistoryEntry("h1", "p1", "Tabata", "2026-01-01T10:00:00.000Z", "2026-01-01T10:04:00.000Z", 240),
            HistoryEntry("h2", "p2", "Squats", "2026-01-02T10:00:00.000Z", "2026-01-02T10:09:00.000Z", 540)
        )
        return AppData(Settings(lang = "zh", theme = "dark", view = "cycle"), plans, history, "p2")
    }

    @Test
    fun defaultsAreFiveEnglishPresets() {
        val d = Store.defaultData()
        assertEquals(5, d.plans.size)
        assertEquals(listOf("Tabata", "HIIT 40/20", "Bodyweight squats", "Plank", "Pomodoro"), d.plans.map { it.name })
        assertEquals("p1", d.activePlanId)
        assertEquals("en", d.settings.lang)
        assertEquals("auto", d.settings.theme)
        assertEquals("phase", d.settings.view)
        assertTrue(d.settings.sound && d.settings.vibrate && d.settings.awake)
        assertEquals(3, d.settings.tickSeconds)
        assertEquals("tone", d.settings.cueMode)
        assertEquals(100, d.settings.volume)
        assertTrue(d.settings.buttonTones && d.settings.activityCues && d.settings.adjustStopped)
        assertEquals(10, d.settings.stepShort)
        assertEquals(30, d.settings.stepLong)
        assertEquals("auto", d.settings.displayMode)
        assertEquals(ActivityColors(), d.settings.colors)
        assertEquals(100, d.settings.dialFontBig)
        assertTrue(d.settings.showCountdown && d.settings.showMeta && d.settings.showSchedule && d.settings.hourglass)
        assertEquals("sand", d.settings.sand)
        assertTrue(d.history.isEmpty())
        assertEquals(240_000L, Engine.totalMs(d.plans[0]))
        assertEquals(4 * 1500_000L + 3 * 300_000L, Engine.totalMs(d.plans[4]))
    }

    @Test
    fun chineseDefaultsUseLocalNames() {
        assertEquals(listOf("Tabata", "HIIT 40/20", "深蹲", "平板支撑", "番茄钟"), Store.defaultPlans("zh").map { it.name })
    }

    @Test
    fun backupRoundTripKeepsEverything() {
        val data = sampleData()
        val text = Store.encodeBackup(data, "2026-12-31T12:00:00.000Z")
        assertTrue(text.contains("\"app\": \"T-timer\""))
        assertTrue(text.contains("\"version\": 1"))
        assertTrue(text.contains("\"exportedAt\": \"2026-12-31T12:00:00.000Z\""))
        val parsed = Store.parseBackup(text)
        assertEquals("2026-12-31T12:00:00.000Z", parsed.exportedAt)
        assertTrue(text.contains("\"hourglass\": true"))
        assertTrue(text.contains("\"sand\": \"sand\""))
        assertEquals(data.plans, parsed.plans)
        assertEquals(data.history, parsed.history)
        assertEquals(data.settings, parsed.settings)
    }

    @Test
    fun webStyleBackupWithUnknownFieldsParses() {
        val text = """
            {
              "app": "T-timer",
              "version": 1,
              "exportedAt": "2026-11-08T22:50:30.000Z",
              "extra": true,
              "data": {
                "settings": {"sound": false, "lang": "zh", "theme": "neon", "view": "cycle", "unknown": 1},
                "plans": [
                  {"id": "p9", "name": "Imported A", "prepare": 5, "work": 30, "rest": 15, "rounds": 3, "sets": 1, "setRest": 60},
                  {"id": "p9", "name": "Duplicate id", "work": 40}
                ],
                "history": [
                  {"id": "h1", "planId": "p9", "name": "Imported A", "startedAt": "2026-11-08T22:00:00.000Z", "endedAt": "2026-11-08T22:02:00.000Z", "seconds": 120},
                  {"id": "bad", "seconds": 0},
                  "nonsense"
                ]
              }
            }
        """.trimIndent()
        val b = Store.parseBackup(text)
        assertEquals(2, b.plans.size)
        assertEquals("Imported A", b.plans[0].name)
        assertEquals(5, b.plans[0].prepare)
        // second plan keeps its shape but gets a fresh id because p9 was taken
        assertEquals("Duplicate id", b.plans[1].name)
        assertEquals(40, b.plans[1].work)
        assertEquals(15, b.plans[1].rest)
        assertTrue(b.plans[1].id != b.plans[0].id)
        assertEquals(1, b.history.size)
        assertEquals(120, b.history[0].seconds)
        assertNotNull(b.settings)
        assertEquals(false, b.settings!!.sound)
        assertEquals("zh", b.settings!!.lang)
        assertEquals("auto", b.settings!!.theme)
        assertEquals("cycle", b.settings!!.view)
    }

    @Test
    fun brokenBackupsReportTheRightReason() {
        assertBackupError("not json at all", "err.notJson")
        assertBackupError("[]", "err.notBackup")
        assertBackupError("{\"app\":\"Other\"}", "err.notBackup")
        assertBackupError("{\"app\":\"T-timer\"}", "err.notBackup")
        assertBackupError("{\"app\":\"T-timer\",\"data\":{\"plans\":\"nope\"}}", "err.notBackup")
        assertBackupError("{\"app\":\"T-timer\",\"data\":{\"plans\":[]}}", "err.noPlans")
    }

    private fun assertBackupError(text: String, key: String) {
        try {
            Store.parseBackup(text)
            fail("expected BackupException($key)")
        } catch (e: BackupException) {
            assertEquals(key, e.key)
        }
    }

    @Test
    fun mergeAddsPlansWithFreshIdsAndNewSessions() {
        val current = AppData(
            Settings(),
            listOf(Engine.normalizePlan("p1", "Mine", 10, 20, 10, 8, 1, 60)),
            listOf(HistoryEntry("h0", "p1", "Mine", "2026-01-01T00:00:00.000Z", "2026-01-01T00:04:00.000Z", 240)),
            "p1"
        )
        val backup = Backup(
            "2026-02-01T00:00:00.000Z",
            Settings(lang = "zh"),
            listOf(
                Engine.normalizePlan("p1", "Imported", 5, 30, 15, 3, 1, 60),
                Engine.normalizePlan("p7", "Other", 0, 60, 20, 3, 1, 60)
            ),
            listOf(
                HistoryEntry("h1", "p1", "Imported", "2026-02-01T00:00:00.000Z", "2026-02-01T00:02:00.000Z", 120),
                HistoryEntry("h0", "p1", "Mine", "2026-01-01T00:00:00.000Z", "2026-01-01T00:04:00.000Z", 240)
            )
        )
        val merged = Store.mergeImport(current, backup)
        assertEquals(3, merged.plans.size)
        assertEquals(listOf("Mine", "Imported", "Other"), merged.plans.map { it.name })
        assertEquals(3, merged.plans.map { it.id }.toSet().size)
        assertEquals("p1", merged.plans[0].id)
        assertTrue(merged.plans[1].id != "p1")
        // h0 already existed, h1 is new; newest first
        assertEquals(listOf("h1", "h0"), merged.history.map { it.id })
        // settings stay as they were
        assertEquals("en", merged.settings.lang)
        assertEquals("p1", merged.activePlanId)
    }

    @Test
    fun mergeTrimsHistoryToTheLimit() {
        val many = (1..120).map {
            HistoryEntry("h$it", "p1", "X", "2026-01-01T00:00:00.000Z", String.format("2026-01-%02dT00:00:00.000Z", (it % 28) + 1), 60)
        }
        val current = AppData(Settings(), Store.defaultPlans("en"), many.take(60), "p1")
        val backup = Backup("", null, emptyList(), many.drop(60))
        val merged = Store.mergeImport(current, backup)
        assertEquals(HISTORY_LIMIT, merged.history.size)
        assertEquals(HISTORY_LIMIT, merged.history.map { it.id }.toSet().size)
    }

    @Test
    fun replaceSwapsDataAndKeepsSettingsWhenMissing() {
        val current = sampleData()
        val withSettings = Backup(
            "2026-03-01T00:00:00.000Z",
            Settings(lang = "en", theme = "light"),
            listOf(Engine.normalizePlan("x1", "Replaced", 0, 30, 10, 4, 1, 60)),
            listOf(HistoryEntry("n1", "x1", "Replaced", "2026-03-01T00:00:00.000Z", "2026-03-01T00:02:40.000Z", 160))
        )
        val r1 = Store.replaceImport(current, withSettings)
        assertEquals(listOf("Replaced"), r1.plans.map { it.name })
        assertEquals("x1", r1.activePlanId)
        assertEquals("en", r1.settings.lang)
        assertEquals("light", r1.settings.theme)
        assertEquals(listOf("n1"), r1.history.map { it.id })

        val noSettings = withSettings.copy(settings = null)
        val r2 = Store.replaceImport(current, noSettings)
        assertEquals("zh", r2.settings.lang)
        assertEquals("dark", r2.settings.theme)
    }

    @Test
    fun eraseRestoresStarterPlansAndKeepsPreferences() {
        val data = sampleData()
        val erased = Store.eraseAll(data, data.settings.lang)
        assertEquals(5, erased.plans.size)
        assertEquals("深蹲", erased.plans[2].name)
        assertTrue(erased.history.isEmpty())
        assertEquals("p1", erased.activePlanId)
        assertEquals("zh", erased.settings.lang)
        assertEquals("dark", erased.settings.theme)
        assertEquals("cycle", erased.settings.view)
    }

    @Test
    fun localDocumentRemembersActivePlanAndSurvivesGarbage() {
        val data = sampleData()
        val text = Store.encodeLocal(data)
        val back = Store.decodeLocal(text)
        assertEquals(data, back)
        assertEquals("p2", back.activePlanId)

        val unknownActive = Store.decodeLocal(text.replace("\"activePlanId\": \"p2\"", "\"activePlanId\": \"missing\""))
        assertEquals("p1", unknownActive.activePlanId)

        assertEquals(Store.defaultData(), Store.decodeLocal(null))
        assertEquals(Store.defaultData(), Store.decodeLocal("{broken"))
        assertEquals(Store.defaultData(), Store.decodeLocal("{\"plans\": []}"))
    }

    @Test
    fun settingsAreSanitized() {
        val s = Store.sanitizeSettings(mapOf(
            "sound" to "yes", "voice" to true, "vibrate" to false, "tickSeconds" to 99,
            "awake" to false, "hourglass" to false, "sand" to "neon", "lang" to "fr", "theme" to "dark", "view" to "weird"
        ))
        assertEquals(false, s.hourglass)
        assertEquals("sand", s.sand)
        assertEquals(true, s.sound)
        // the old separate "voice" switch migrates to the voice cues style
        assertEquals("voiceCues", s.cueMode)
        assertEquals(false, s.vibrate)
        assertEquals(60, s.tickSeconds)
        assertEquals(false, s.awake)
        assertEquals("en", s.lang)
        assertEquals("dark", s.theme)
        assertEquals("phase", s.view)

        val d = Store.sanitizeSettings(null)
        assertEquals(Settings(), d)
        assertEquals("mint", Store.sanitizeSettings(mapOf("sand" to "mint")).sand)
        assertEquals("rose", Store.sanitizeSettings(mapOf("sand" to "rose")).sand)
        assertEquals("slate", Store.sanitizeSettings(mapOf("sand" to "slate")).sand)
        // custom sand colours must be full #rrggbb and are stored in lower case
        assertEquals("#22c55e", Store.sanitizeSettings(mapOf("sand" to "#22C55E")).sand)
        assertEquals("sand", Store.sanitizeSettings(mapOf("sand" to "#12345")).sand)
        assertEquals("sand", Store.sanitizeSettings(mapOf("sand" to "#gggggg")).sand)
        assertEquals("sand", Store.sanitizeSettings(mapOf("sand" to "22c55e")).sand)
    }

    @Test
    fun tickSecondsAcceptsPresetsCustomAndTheOldSwitch() {
        assertEquals(0, Store.sanitizeSettings(mapOf("tickSeconds" to 0)).tickSeconds)
        assertEquals(5, Store.sanitizeSettings(mapOf("tickSeconds" to 5)).tickSeconds)
        assertEquals(7, Store.sanitizeSettings(mapOf("tickSeconds" to 7)).tickSeconds)
        assertEquals(60, Store.sanitizeSettings(mapOf("tickSeconds" to 999)).tickSeconds)
        assertEquals(0, Store.sanitizeSettings(mapOf("tickSeconds" to -4)).tickSeconds)
        // backups written before the dropdown existed carry a boolean "tick"
        assertEquals(3, Store.sanitizeSettings(mapOf("tick" to true)).tickSeconds)
        assertEquals(0, Store.sanitizeSettings(mapOf("tick" to false)).tickSeconds)
        // a numeric tickSeconds wins over a stale boolean
        assertEquals(10, Store.sanitizeSettings(mapOf("tickSeconds" to 10, "tick" to false)).tickSeconds)
        // a non-numeric tickSeconds falls back to the boolean
        assertEquals(0, Store.sanitizeSettings(mapOf("tickSeconds" to "soon", "tick" to false)).tickSeconds)
        assertEquals(3, Store.sanitizeSettings(mapOf("tickSeconds" to "soon")).tickSeconds)
    }

    @Test
    fun customTickAndSandSurviveBackupAndReload() {
        val data = sampleData().copy(settings = Settings(tickSeconds = 7, sand = "#22c55e", hourglass = true))
        val text = Store.encodeBackup(data, "2026-12-31T12:00:00.000Z")
        assertTrue(text.contains("\"tickSeconds\": 7"))
        assertTrue(text.contains("\"sand\": \"#22c55e\""))
        val back = Store.parseBackup(text)
        assertEquals(7, back.settings!!.tickSeconds)
        assertEquals("#22c55e", back.settings!!.sand)
        assertEquals(data.settings, Store.decodeLocal(Store.encodeLocal(data)).settings)
    }

    @Test
    fun historyIsSanitized() {
        val raw = listOf(
            mapOf("id" to "a", "planId" to "p1", "name" to "  ", "seconds" to 90, "startedAt" to "s", "endedAt" to "e"),
            mapOf("id" to "b", "seconds" to -5),
            mapOf("id" to "c", "seconds" to "120"),
            mapOf("id" to "d", "seconds" to 999999999),
            "junk"
        )
        val list = Store.sanitizeHistory(raw)
        assertEquals(3, list.size)
        assertEquals("Untitled", list[0].name)
        assertEquals(90, list[0].seconds)
        assertEquals(120, list[1].seconds)
        assertEquals(86400 * 7, list[2].seconds)
        assertNull(list.firstOrNull { it.planId == "zzz" })
    }

    @Test
    fun jsonHandlesEscapesUnicodeAndNumbers() {
        val src = mapOf(
            "text" to "line\nbreak \"quoted\" \\slash 中文",
            "int" to 42L,
            "neg" to -7L,
            "float" to 1.5,
            "flag" to true,
            "none" to null,
            "list" to listOf(1L, "two", false),
            "nested" to linkedMapOf("a" to "b")
        )
        val compact = Json.stringify(src)
        val pretty = Json.pretty(src)
        @Suppress("UNCHECKED_CAST")
        val back1 = Json.parse(compact) as Map<String, Any?>
        @Suppress("UNCHECKED_CAST")
        val back2 = Json.parse(pretty) as Map<String, Any?>
        assertEquals(src, back1)
        assertEquals(src, back2)
        assertTrue(pretty, pretty.contains("\n  \"text\": "))
        assertTrue(Json.parse("{\"u\":\"\\u4e2d\"}") .let { (it as Map<*, *>)["u"] } == "中")
        assertEquals("[]", Json.stringify(emptyList<Any>()))
        assertEquals("{}", Json.stringify(emptyMap<String, Any>()))
        assertEquals("1", Json.stringify(1.0))
    }

    @Test
    fun cueModesAndLegacyVoiceSwitch() {
        assertEquals("tone", Store.sanitizeSettings(mapOf("sound" to false)).cueMode)
        assertEquals(false, Store.sanitizeSettings(mapOf("sound" to false)).sound)
        assertEquals("toneCues", Store.sanitizeSettings(mapOf("cueMode" to "toneCues")).cueMode)
        assertEquals("voice", Store.sanitizeSettings(mapOf("cueMode" to "voice")).cueMode)
        // legacy voice=true turns sound on and picks voice for phases and tone for the countdown
        val legacy = Store.sanitizeSettings(mapOf("voice" to true, "sound" to false))
        assertEquals(true, legacy.sound)
        assertEquals("voiceCues", legacy.cueMode)
        // a known cueMode wins over a stale voice flag
        assertEquals("tone", Store.sanitizeSettings(mapOf("cueMode" to "tone", "voice" to true)).cueMode)
    }

    @Test
    fun volumeColorsFontsDisplayModeAndStepsAreSanitized() {
        val s = Store.sanitizeSettings(mapOf(
            "volume" to 250, "buttonTones" to false, "activityCues" to false,
            "dialFont" to 120,
            "colors" to mapOf("prepare" to "#FF0000", "work" to "nope", "rest" to "#00ff00"),
            "displayMode" to "landscape", "stepShort" to 0, "stepLong" to 999, "adjustStopped" to false
        ))
        assertEquals(100, s.volume)
        assertEquals(false, s.buttonTones)
        assertEquals(false, s.activityCues)
        // the single legacy dialFont seeds all three sizes
        assertEquals(120, s.dialFontBig)
        assertEquals(120, s.dialFontSmall)
        assertEquals(120, s.dialFontLabel)
        assertEquals("#ff0000", s.colors.prepare)
        assertEquals("#f97316", s.colors.work)
        assertEquals("#00ff00", s.colors.rest)
        assertEquals("#10b981", s.colors.setRest)
        assertEquals("landscape", s.displayMode)
        assertEquals(1, s.stepShort)
        assertEquals(600, s.stepLong)
        assertEquals(false, s.adjustStopped)

        assertEquals("portrait", Store.sanitizeSettings(mapOf("wideSchedule" to "below")).displayMode)
        assertEquals("auto", Store.sanitizeSettings(mapOf("displayMode" to "weird")).displayMode)
        assertEquals(70, Store.sanitizeSettings(mapOf("dialFontBig" to 10)).dialFontBig)
        assertEquals(140, Store.sanitizeSettings(mapOf("dialFontLabel" to 500)).dialFontLabel)
        assertEquals(0, Store.sanitizeSettings(mapOf("volume" to -5)).volume)
    }

    @Test
    fun settingsMapMatchesWebKeys() {
        val m = Store.settingsToMap(Settings())
        for (key in listOf(
            "sound", "cueMode", "vibrate", "buttonTones", "activityCues", "volume", "tickSeconds",
            "awake", "showCountdown", "showMeta", "showSchedule", "hourglass", "sand", "colors",
            "dialFontBig", "dialFontSmall", "dialFontLabel", "displayMode", "stepShort", "stepLong",
            "adjustStopped", "lang", "theme", "view"
        )) assertTrue("missing $key", m.containsKey(key))
        assertTrue(!m.containsKey("voice") && !m.containsKey("tick") && !m.containsKey("dialFont"))
    }
}
