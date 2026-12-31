/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

object I18n {
    private val en = mapOf(
        "phase.prepare" to "Get ready", "phase.work" to "Work", "phase.rest" to "Rest",
        "phase.setRest" to "Set rest", "phase.done" to "Done",
        "speak.prepare" to "Get ready", "speak.work" to "Go", "speak.rest" to "Rest",
        "speak.setRest" to "Rest between sets", "speak.done" to "Workout complete",
        "controls.start" to "Start", "controls.pause" to "Pause", "controls.resume" to "Resume",
        "controls.restart" to "Restart", "controls.skip" to "Skip", "controls.reset" to "Reset",
        "timer.next" to "Next", "timer.totalLeft" to "Total left", "timer.finish" to "Finish",
        "round.label" to "Round {r}/{n}", "set.label" to "Set {s}/{n}",
        "round.total" to "{rounds} rounds × {sets} sets", "round.totalOne" to "{rounds} rounds",
        "view.phase" to "Phase", "view.cycle" to "Round",
        "schedule.title" to "Schedule", "schedule.item" to "{label} {r}",
        "plans.title" to "Plans", "plans.new" to "New plan", "plans.saved" to "Saved plans",
        "plan.newTitle" to "New plan", "plan.editTitle" to "Edit plan", "plan.name" to "Name",
        "plan.prepare" to "Get ready (s)", "plan.work" to "Work (s)", "plan.rest" to "Rest (s)",
        "plan.rounds" to "Rounds", "plan.sets" to "Sets", "plan.setRest" to "Rest between sets (s)",
        "plan.total" to "Total {time}",
        "plan.summary" to "{prepare}s prep · {work}s work · {rest}s rest · {rounds} rounds × {sets} sets · {total}",
        "plan.summaryOne" to "{prepare}s prep · {work}s work · {rest}s rest · {rounds} rounds · {total}",
        "plan.save" to "Save", "plan.delete" to "Delete", "plan.untitled" to "Untitled",
        "history.title" to "History", "history.clear" to "Clear",
        "history.empty" to "No sessions yet. Finished workouts show up here.",
        "settings.title" to "Settings", "settings.sound" to "Sound cues", "settings.voice" to "Voice prompts",
        "settings.vibrate" to "Vibration", "settings.tick" to "Tick before the end",
        "settings.awake" to "Keep screen on while running", "settings.language" to "Language",
        "settings.theme" to "Theme", "settings.themeAuto" to "System", "settings.themeLight" to "Light",
        "settings.themeDark" to "Dark",
        "settings.display" to "On screen", "settings.showCountdown" to "Countdown in the dial",
        "settings.showMeta" to "Next & total left", "settings.showSchedule" to "Schedule below the dial",
        "settings.hourglass" to "Hourglass fill", "settings.sand" to "Hourglass colour",
        "settings.sandCustom" to "Custom colour",
        "sand.sand" to "Sand", "sand.slate" to "Slate", "sand.mint" to "Mint", "sand.rose" to "Rose", "sand.custom" to "Custom…",
        "tick.off" to "Off", "tick.3" to "3 seconds", "tick.5" to "5 seconds", "tick.10" to "10 seconds",
        "tick.custom" to "Custom…", "tick.customLabel" to "Seconds before the end",
        "data.open" to "Backup & restore", "data.title" to "Backup & restore", "data.export" to "Export backup",
        "data.import" to "Import backup", "data.replace" to "Replace current data",
        "data.merge" to "Merge plans & history", "data.erase" to "Erase all data",
        "data.stats" to "{plans} plans · {sessions} sessions",
        "data.stored" to "Backups are plain JSON files, the same format as the web version.",
        "data.preview" to "This backup contains {plans} plans and {sessions} sessions, exported {date}.",
        "common.cancel" to "Cancel", "common.ok" to "OK", "common.done" to "Done", "common.close" to "Close",
        "plans.active" to "Active", "plans.edit" to "Edit",
        "confirm.deletePlan" to "Delete \"{name}\"?", "confirm.erase" to "Erase all plans and history? This cannot be undone.",
        "confirm.switchPlan" to "Switching plans stops the current timer. Continue?",
        "confirm.clearHistory" to "Clear all history?",
        "confirm.replace" to "Replace all current plans, settings and history with this backup?",
        "toast.exported" to "Backup exported.", "toast.imported" to "Backup imported.",
        "toast.saved" to "Plan saved.", "toast.deleted" to "Plan deleted.",
        "toast.erased" to "All data erased.", "toast.historyCleared" to "History cleared.",
        "err.notJson" to "That file is not valid JSON.", "err.notBackup" to "That file is not a T-timer backup.",
        "err.noPlans" to "The backup contains no plans.", "err.read" to "Could not read the file.",
        "err.write" to "Could not save the file.",
        "title.finished" to "Done — T-timer",
        "lang.switch" to "中文"
    )

    private val zh = mapOf(
        "phase.prepare" to "准备", "phase.work" to "训练", "phase.rest" to "休息",
        "phase.setRest" to "组间休息", "phase.done" to "完成",
        "speak.prepare" to "准备", "speak.work" to "开始", "speak.rest" to "休息",
        "speak.setRest" to "组间休息", "speak.done" to "训练结束",
        "controls.start" to "开始", "controls.pause" to "暂停", "controls.resume" to "继续",
        "controls.restart" to "再来一次", "controls.skip" to "跳过", "controls.reset" to "重置",
        "timer.next" to "下一段", "timer.totalLeft" to "总剩余", "timer.finish" to "结束",
        "round.label" to "第 {r}/{n} 轮", "set.label" to "第 {s}/{n} 组",
        "round.total" to "{rounds} 轮 × {sets} 组", "round.totalOne" to "{rounds} 轮",
        "view.phase" to "单段", "view.cycle" to "整轮",
        "schedule.title" to "安排", "schedule.item" to "{label} {r}",
        "plans.title" to "方案", "plans.new" to "新建方案", "plans.saved" to "已保存的方案",
        "plan.newTitle" to "新建方案", "plan.editTitle" to "编辑方案", "plan.name" to "名称",
        "plan.prepare" to "准备（秒）", "plan.work" to "训练（秒）", "plan.rest" to "休息（秒）",
        "plan.rounds" to "轮数", "plan.sets" to "组数", "plan.setRest" to "组间休息（秒）",
        "plan.total" to "合计 {time}",
        "plan.summary" to "准备 {prepare}s · 训练 {work}s · 休息 {rest}s · {rounds} 轮 × {sets} 组 · 共 {total}",
        "plan.summaryOne" to "准备 {prepare}s · 训练 {work}s · 休息 {rest}s · {rounds} 轮 · 共 {total}",
        "plan.save" to "保存", "plan.delete" to "删除", "plan.untitled" to "未命名",
        "history.title" to "记录", "history.clear" to "清空",
        "history.empty" to "还没有记录，完整做完一次训练会出现在这里。",
        "settings.title" to "设置", "settings.sound" to "提示音", "settings.voice" to "语音口令",
        "settings.vibrate" to "震动", "settings.tick" to "结束前滴答提示",
        "settings.awake" to "运行时保持屏幕常亮", "settings.language" to "语言",
        "settings.theme" to "主题", "settings.themeAuto" to "跟随系统", "settings.themeLight" to "浅色",
        "settings.themeDark" to "深色",
        "settings.display" to "界面显示", "settings.showCountdown" to "表盘中间显示倒计时",
        "settings.showMeta" to "下一段与总剩余", "settings.showSchedule" to "表盘下方的安排",
        "settings.hourglass" to "表盘沙漏", "settings.sand" to "沙漏颜色",
        "settings.sandCustom" to "自定义颜色",
        "sand.sand" to "沙金", "sand.slate" to "雾灰", "sand.mint" to "薄荷", "sand.rose" to "玫瑰", "sand.custom" to "自定义…",
        "tick.off" to "关闭", "tick.3" to "3 秒", "tick.5" to "5 秒", "tick.10" to "10 秒",
        "tick.custom" to "自定义…", "tick.customLabel" to "结束前秒数",
        "data.open" to "备份与还原", "data.title" to "备份与还原", "data.export" to "导出备份",
        "data.import" to "导入备份", "data.replace" to "替换现有数据",
        "data.merge" to "合并方案和记录", "data.erase" to "清空全部数据",
        "data.stats" to "{plans} 个方案 · {sessions} 条记录",
        "data.stored" to "备份是普通 JSON 文件，和网页版格式一致，可以互相导入。",
        "data.preview" to "这份备份包含 {plans} 个方案、{sessions} 条记录，导出于 {date}。",
        "common.cancel" to "取消", "common.ok" to "确定", "common.done" to "完成", "common.close" to "关闭",
        "plans.active" to "当前", "plans.edit" to "编辑",
        "confirm.deletePlan" to "删除“{name}”？", "confirm.erase" to "清空所有方案和记录？不能撤销。",
        "confirm.switchPlan" to "切换方案会停掉当前计时，继续吗？",
        "confirm.clearHistory" to "清空全部记录？",
        "confirm.replace" to "用这份备份替换现有的方案、设置和记录？",
        "toast.exported" to "备份已导出。", "toast.imported" to "备份已导入。",
        "toast.saved" to "方案已保存。", "toast.deleted" to "方案已删除。",
        "toast.erased" to "数据已清空。", "toast.historyCleared" to "记录已清空。",
        "err.notJson" to "这个文件不是有效的 JSON。", "err.notBackup" to "这个文件不是 T-timer 的备份。",
        "err.noPlans" to "备份里没有方案。", "err.read" to "读取文件失败。",
        "err.write" to "保存文件失败。",
        "title.finished" to "完成 — T-timer",
        "lang.switch" to "EN"
    )

    fun t(lang: String, key: String, vararg args: Pair<String, Any>): String {
        var s = (if (lang == "zh") zh else en)[key] ?: en[key] ?: key
        for ((k, v) in args) s = s.replace("{$k}", v.toString())
        return s
    }

    fun defaultPlanNames(lang: String): List<String> =
        if (lang == "zh") listOf("Tabata", "HIIT 40/20", "深蹲", "平板支撑", "番茄钟")
        else listOf("Tabata", "HIIT 40/20", "Bodyweight squats", "Plank", "Pomodoro")
}
