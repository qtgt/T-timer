/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

const val APP_ID = "T-timer"
const val DATA_VERSION = 1
const val HISTORY_LIMIT = 100

data class ActivityColors(
    val prepare: String = "#8b5cf6",
    val work: String = "#f97316",
    val rest: String = "#0ea5e9",
    val setRest: String = "#10b981"
)

data class Settings(
    val sound: Boolean = true,
    val cueMode: String = "tone",
    val vibrate: Boolean = true,
    val buttonTones: Boolean = true,
    val activityCues: Boolean = true,
    val volume: Int = 100,
    val tickSeconds: Int = 3,
    val awake: Boolean = true,
    val showCountdown: Boolean = true,
    val showMeta: Boolean = true,
    val showSchedule: Boolean = true,
    val hourglass: Boolean = true,
    val sand: String = "sand",
    val colors: ActivityColors = ActivityColors(),
    val dialFontBig: Int = 100,
    val dialFontSmall: Int = 100,
    val dialFontLabel: Int = 100,
    val displayMode: String = "auto",
    val stepShort: Int = 10,
    val stepLong: Int = 30,
    val adjustStopped: Boolean = true,
    val lang: String = "en",
    val theme: String = "auto",
    val view: String = "phase"
)

data class HistoryEntry(
    val id: String,
    val planId: String,
    val name: String,
    val startedAt: String,
    val endedAt: String,
    val seconds: Int
)

data class AppData(
    val settings: Settings = Settings(),
    val plans: List<Plan> = emptyList(),
    val history: List<HistoryEntry> = emptyList(),
    val activePlanId: String = ""
)

data class Backup(
    val exportedAt: String,
    val settings: Settings?,
    val plans: List<Plan>,
    val history: List<HistoryEntry>
)

/** Thrown with an I18n key describing why a backup file was rejected. */
class BackupException(val key: String) : Exception(key)

/**
 * Pure data layer: defaults, sanitising, the on-device document and the backup
 * document. The backup layout matches the web version byte for byte in shape:
 * { app, version, exportedAt, data: { settings, plans, history } }
 */
object Store {
    private val PRESETS = listOf(
        intArrayOf(10, 20, 10, 8, 1, 60),
        intArrayOf(10, 40, 20, 8, 1, 60),
        intArrayOf(10, 45, 15, 4, 2, 60),
        intArrayOf(10, 60, 20, 3, 1, 60),
        intArrayOf(0, 1500, 300, 4, 1, 60)
    )

    fun defaultPlans(lang: String): List<Plan> {
        val names = I18n.defaultPlanNames(lang)
        return PRESETS.mapIndexed { i, p ->
            Engine.normalizePlan("p" + (i + 1), names.getOrElse(i) { "Plan " + (i + 1) },
                p[0], p[1], p[2], p[3], p[4], p[5])
        }
    }

    fun defaultData(lang: String = "en"): AppData {
        val plans = defaultPlans(lang)
        return AppData(Settings(), plans, emptyList(), plans.first().id)
    }

    private fun bool(v: Any?, fallback: Boolean): Boolean = v as? Boolean ?: fallback

    private fun int(v: Any?, fallback: Int): Int = when (v) {
        is Number -> v.toInt()
        is String -> v.trim().toIntOrNull() ?: fallback
        else -> fallback
    }

    private fun str(v: Any?, fallback: String): String = v as? String ?: fallback

    private val CUE_MODES = listOf("tone", "voice", "voiceCues", "toneCues")
    private val DISPLAY_MODES = listOf("auto", "landscape", "portrait")

    /** Seconds before the end for the tick cue; 0 turns it off. Accepts the old boolean "tick" too. */
    private fun readTickSeconds(raw: Map<String, Any?>, fallback: Int): Int {
        val v = raw["tickSeconds"]
        if (v is Number) return v.toInt().coerceIn(0, 60)
        val legacy = raw["tick"]
        if (legacy is Boolean) return if (legacy) 3 else 0
        return fallback
    }

    /** Sand presets, or a custom "#rrggbb" colour; anything else falls back to the default. */
    private fun readSand(v: Any?): String {
        val s = (v as? String)?.trim()?.lowercase() ?: return "sand"
        if (s == "slate" || s == "mint" || s == "rose" || s == "sand") return s
        if (s.length == 7 && s[0] == '#' && s.substring(1).all { it in '0'..'9' || it in 'a'..'f' }) return s
        return "sand"
    }

    /** Full "#rrggbb" colours only; anything else falls back to the supplied default. */
    private fun readHex(v: Any?, fallback: String): String {
        val s = (v as? String)?.trim()?.lowercase() ?: return fallback
        return if (s.length == 7 && s[0] == '#' && s.substring(1).all { it in '0'..'9' || it in 'a'..'f' }) s else fallback
    }

    private fun readColors(v: Any?): ActivityColors {
        val d = ActivityColors()
        val m = v as? Map<*, *> ?: return d
        return ActivityColors(
            prepare = readHex(m["prepare"], d.prepare),
            work = readHex(m["work"], d.work),
            rest = readHex(m["rest"], d.rest),
            setRest = readHex(m["setRest"], d.setRest)
        )
    }

    private fun clampDial(v: Any?, fallback: Int): Int =
        if (v is Number) v.toInt().coerceIn(70, 140) else fallback.coerceIn(70, 140)

    private fun clampStep(v: Any?, fallback: Int): Int =
        if (v is Number) v.toInt().coerceIn(1, 600) else fallback

    fun sanitizeSettings(raw: Map<String, Any?>?): Settings {
        val d = Settings()
        if (raw == null) return d
        // Older backups kept "sound cues" and "voice prompts" as two separate switches.
        val legacySound = raw["sound"] as? Boolean
        val legacyVoice = raw["voice"] as? Boolean
        val rawCue = raw["cueMode"] as? String
        val cueMode: String
        val sound: Boolean
        if (rawCue != null && rawCue in CUE_MODES) {
            cueMode = rawCue
            sound = legacySound ?: d.sound
        } else if (legacyVoice == true) {
            sound = true
            cueMode = "voiceCues"
        } else {
            sound = legacySound ?: d.sound
            cueMode = "tone"
        }
        val vol = raw["volume"]
        val legacyDial = if (raw["dialFont"] is Number) (raw["dialFont"] as Number).toInt().coerceIn(70, 140) else 100
        val mode = raw["displayMode"] as? String
        val displayMode = when {
            mode != null && mode in DISPLAY_MODES -> mode
            raw["wideSchedule"] == "below" -> "portrait"
            else -> d.displayMode
        }
        return Settings(
            sound = sound,
            cueMode = cueMode,
            vibrate = bool(raw["vibrate"], d.vibrate),
            buttonTones = bool(raw["buttonTones"], d.buttonTones),
            activityCues = bool(raw["activityCues"], d.activityCues),
            volume = if (vol is Number) vol.toInt().coerceIn(0, 100) else d.volume,
            tickSeconds = readTickSeconds(raw, d.tickSeconds),
            awake = bool(raw["awake"], d.awake),
            showCountdown = bool(raw["showCountdown"], d.showCountdown),
            showMeta = bool(raw["showMeta"], d.showMeta),
            showSchedule = bool(raw["showSchedule"], d.showSchedule),
            hourglass = bool(raw["hourglass"], d.hourglass),
            sand = readSand(raw["sand"]),
            colors = readColors(raw["colors"]),
            dialFontBig = clampDial(raw["dialFontBig"], legacyDial),
            dialFontSmall = clampDial(raw["dialFontSmall"], legacyDial),
            dialFontLabel = clampDial(raw["dialFontLabel"], legacyDial),
            displayMode = displayMode,
            stepShort = clampStep(raw["stepShort"], d.stepShort),
            stepLong = clampStep(raw["stepLong"], d.stepLong),
            adjustStopped = bool(raw["adjustStopped"], d.adjustStopped),
            lang = if (raw["lang"] == "zh") "zh" else "en",
            theme = when (raw["theme"]) { "light", "dark" -> raw["theme"] as String; else -> "auto" },
            view = if (raw["view"] == "cycle") "cycle" else "phase"
        )
    }

    private fun planFrom(raw: Any?): Plan? {
        val m = raw as? Map<*, *> ?: return null
        @Suppress("UNCHECKED_CAST")
        val map = m as Map<String, Any?>
        return Engine.normalizePlan(
            id = map["id"] as? String,
            name = map["name"] as? String,
            prepare = int(map["prepare"], 10),
            work = int(map["work"], 30),
            rest = int(map["rest"], 15),
            rounds = int(map["rounds"], 5),
            sets = int(map["sets"], 1),
            setRest = int(map["setRest"], 60)
        )
    }

    /** Parses plans and makes sure ids stay unique inside the list. */
    fun uniquePlans(raw: Any?): List<Plan> {
        val list = raw as? List<*> ?: return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<Plan>(list.size)
        for (item in list) {
            var plan = planFrom(item) ?: continue
            while (!seen.add(plan.id)) plan = plan.copy(id = Engine.newId("p"))
            out.add(plan)
        }
        return out
    }

    fun sanitizeHistory(raw: Any?): List<HistoryEntry> {
        val list = raw as? List<*> ?: return emptyList()
        val out = ArrayList<HistoryEntry>()
        for (item in list) {
            if (out.size >= HISTORY_LIMIT) break
            val m = item as? Map<*, *> ?: continue
            val seconds = Engine.clampInt(int(m["seconds"], 0), 0, 86400 * 7)
            if (seconds <= 0) continue
            val id = (m["id"] as? String)?.take(48)?.ifEmpty { null } ?: Engine.newId("h")
            val name = (m["name"] as? String)?.trim()?.take(40)?.ifEmpty { null } ?: "Untitled"
            out.add(
                HistoryEntry(
                    id = id,
                    planId = (m["planId"] as? String)?.take(40) ?: "",
                    name = name,
                    startedAt = (m["startedAt"] as? String)?.take(32) ?: "",
                    endedAt = (m["endedAt"] as? String)?.take(32) ?: "",
                    seconds = seconds
                )
            )
        }
        return out
    }

    fun planToMap(p: Plan): Map<String, Any?> = linkedMapOf(
        "id" to p.id, "name" to p.name, "prepare" to p.prepare, "work" to p.work,
        "rest" to p.rest, "rounds" to p.rounds, "sets" to p.sets, "setRest" to p.setRest
    )

    fun historyToMap(h: HistoryEntry): Map<String, Any?> = linkedMapOf(
        "id" to h.id, "planId" to h.planId, "name" to h.name,
        "startedAt" to h.startedAt, "endedAt" to h.endedAt, "seconds" to h.seconds
    )

    fun settingsToMap(s: Settings): Map<String, Any?> = linkedMapOf(
        "sound" to s.sound, "cueMode" to s.cueMode, "vibrate" to s.vibrate,
        "buttonTones" to s.buttonTones, "activityCues" to s.activityCues, "volume" to s.volume,
        "tickSeconds" to s.tickSeconds, "awake" to s.awake,
        "showCountdown" to s.showCountdown, "showMeta" to s.showMeta,
        "showSchedule" to s.showSchedule, "hourglass" to s.hourglass, "sand" to s.sand,
        "colors" to linkedMapOf(
            "prepare" to s.colors.prepare, "work" to s.colors.work,
            "rest" to s.colors.rest, "setRest" to s.colors.setRest
        ),
        "dialFontBig" to s.dialFontBig, "dialFontSmall" to s.dialFontSmall, "dialFontLabel" to s.dialFontLabel,
        "displayMode" to s.displayMode, "stepShort" to s.stepShort, "stepLong" to s.stepLong,
        "adjustStopped" to s.adjustStopped,
        "lang" to s.lang, "theme" to s.theme, "view" to s.view
    )

    private fun dataMap(data: AppData): Map<String, Any?> = linkedMapOf(
        "settings" to settingsToMap(data.settings),
        "plans" to data.plans.map { planToMap(it) },
        "history" to data.history.map { historyToMap(it) }
    )

    /** On-device document; also remembers which plan is in front. */
    fun encodeLocal(data: AppData): String = Json.pretty(linkedMapOf(
        "version" to DATA_VERSION,
        "activePlanId" to data.activePlanId,
        "settings" to settingsToMap(data.settings),
        "plans" to data.plans.map { planToMap(it) },
        "history" to data.history.map { historyToMap(it) }
    ))

    /** Tolerant loader: anything unreadable falls back to the defaults. */
    fun decodeLocal(text: String?): AppData {
        if (text.isNullOrBlank()) return defaultData()
        val obj = try { Json.parse(text) as? Map<*, *> } catch (e: Exception) { null } ?: return defaultData()
        val plans = uniquePlans(obj["plans"]).ifEmpty { defaultPlans("en") }
        @Suppress("UNCHECKED_CAST")
        val settings = sanitizeSettings(obj["settings"] as? Map<String, Any?>)
        val active = (obj["activePlanId"] as? String)?.takeIf { id -> plans.any { it.id == id } } ?: plans.first().id
        return AppData(settings, plans, sanitizeHistory(obj["history"]), active)
    }

    fun encodeBackup(data: AppData, exportedAt: String): String = Json.pretty(linkedMapOf(
        "app" to APP_ID,
        "version" to DATA_VERSION,
        "exportedAt" to exportedAt,
        "data" to dataMap(data)
    ))

    fun parseBackup(text: String): Backup {
        val obj = try { Json.parse(text) } catch (e: Exception) { throw BackupException("err.notJson") }
        val root = obj as? Map<*, *> ?: throw BackupException("err.notBackup")
        if (root["app"] != APP_ID) throw BackupException("err.notBackup")
        val data = root["data"] as? Map<*, *> ?: throw BackupException("err.notBackup")
        if (data["plans"] !is List<*>) throw BackupException("err.notBackup")
        val plans = uniquePlans(data["plans"])
        if (plans.isEmpty()) throw BackupException("err.noPlans")
        @Suppress("UNCHECKED_CAST")
        val rawSettings = data["settings"] as? Map<String, Any?>
        return Backup(
            exportedAt = (root["exportedAt"] as? String) ?: "",
            settings = rawSettings?.let { sanitizeSettings(it) },
            plans = plans,
            history = sanitizeHistory(data["history"])
        )
    }

    private fun sortHistory(list: List<HistoryEntry>): List<HistoryEntry> =
        list.sortedWith(compareByDescending<HistoryEntry> { it.endedAt.ifEmpty { it.startedAt } }
            .thenByDescending { it.startedAt })
            .take(HISTORY_LIMIT)

    /** Adds the backup's plans (fresh ids on collision) and any new sessions. */
    fun mergeImport(data: AppData, backup: Backup): AppData {
        val plans = ArrayList(data.plans)
        val ids = data.plans.mapTo(HashSet()) { it.id }
        for (p in backup.plans) {
            var copy = Engine.normalizePlan(p)
            while (!ids.add(copy.id)) copy = copy.copy(id = Engine.newId("p"))
            plans.add(copy)
        }
        val have = data.history.mapTo(HashSet()) { it.id }
        val history = ArrayList(data.history)
        for (h in backup.history) {
            if (have.add(h.id)) history.add(h)
        }
        val active = data.activePlanId.takeIf { id -> plans.any { it.id == id } } ?: plans.first().id
        return data.copy(plans = plans, history = sortHistory(history), activePlanId = active)
    }

    fun replaceImport(data: AppData, backup: Backup): AppData {
        val plans = backup.plans.ifEmpty { data.plans }
        return AppData(
            settings = backup.settings ?: data.settings,
            plans = plans,
            history = sortHistory(backup.history),
            activePlanId = plans.first().id
        )
    }

    /** Restores the starter plans and clears history, keeping preferences. */
    fun eraseAll(data: AppData, lang: String): AppData {
        val plans = defaultPlans(lang)
        return data.copy(plans = plans, history = emptyList(), activePlanId = plans.first().id)
    }
}
