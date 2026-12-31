(function () {
  'use strict';

  var E = window.TTimerEngine;
  var STORAGE_KEY = 't-timer.data.v1';
  var APP_ID = 'T-timer';
  var RING_C = 2 * Math.PI * 132;
  var HISTORY_LIMIT = 100;

  /* ---------------- i18n ---------------- */

  var I18N = {
    en: {
      'phase.prepare': 'Get ready', 'phase.work': 'Work', 'phase.rest': 'Rest', 'phase.setRest': 'Set rest', 'phase.done': 'Done',
      'speak.prepare': 'Get ready', 'speak.work': 'Go', 'speak.rest': 'Rest', 'speak.setRest': 'Rest between sets', 'speak.done': 'Workout complete',
      'controls.start': 'Start', 'controls.pause': 'Pause', 'controls.resume': 'Resume', 'controls.restart': 'Restart', 'controls.skip': 'Skip', 'controls.reset': 'Reset',
      'timer.next': 'Next', 'timer.totalLeft': 'Total left', 'timer.finish': 'Finish',
      'round.label': 'Round {r}/{n}', 'set.label': 'Set {s}/{n}', 'round.total': '{rounds} rounds × {sets} sets', 'round.totalOne': '{rounds} rounds',
      'plans.title': 'Plans', 'plans.new': 'New plan', 'plans.saved': 'Saved plans',
      'schedule.title': 'Schedule', 'schedule.item': '{label} {r}',
      'plan.newTitle': 'New plan', 'plan.editTitle': 'Edit plan', 'plan.name': 'Name', 'plan.namePlaceholder': 'e.g. Morning HIIT',
      'plan.prepare': 'Get ready (s)', 'plan.work': 'Work (s)', 'plan.rest': 'Rest (s)', 'plan.rounds': 'Rounds', 'plan.sets': 'Sets', 'plan.setRest': 'Rest between sets (s)',
      'plan.total': 'Total {time}', 'plan.summary': '{prepare}s prep · {work}s work · {rest}s rest · {rounds} rounds × {sets} sets · {total}', 'plan.summaryOne': '{prepare}s prep · {work}s work · {rest}s rest · {rounds} rounds · {total}',
      'plan.save': 'Save', 'plan.delete': 'Delete', 'plan.untitled': 'Untitled', 'plan.keepOne': 'Keep at least one plan.',
      'history.title': 'History', 'history.clear': 'Clear', 'history.empty': 'No sessions yet. Finished workouts show up here.',
      'hotkeys': 'Space: start / pause · S: skip · R: reset · V: switch view',
      'copyright.license': 'Free software under GPL-3.0-or-later',
      'copyright.source': 'Source code',
      'view.phase': 'Phase', 'view.cycle': 'Round',
      'settings.title': 'Settings', 'settings.basic': 'Basic', 'settings.sound': 'Sound', 'settings.vibrate': 'Vibration', 'settings.buttonTones': 'Button tones', 'settings.activityCues': 'Activity cue', 'settings.tick': 'Countdown cue', 'settings.awake': 'Keep screen on while running',
      'settings.cues': 'Sound & cues', 'settings.cueMode': 'Cue style', 'settings.customise': 'Customise',
      'settings.pref': 'Exercise preference', 'settings.prefShort': 'Short duration (s)', 'settings.prefLong': 'Long duration (s)', 'settings.adjustStopped': 'Adjust when paused or stopped',
      'adjust.group': 'Adjust current activity', 'adjust.add': 'Add {s} s to the current activity', 'adjust.sub': 'Subtract {s} s from the current activity',
      'settings.displayMode': 'Display mode', 'mode.auto': 'Auto', 'mode.landscape': 'Landscape (narrow)', 'mode.portrait': 'Portrait (wide)',
      'cue.tone': 'All tones', 'cue.voice': 'All voice (with 3-2-1)', 'cue.voiceCues': 'Phases by voice, countdown by tone', 'cue.toneCues': 'Phases by tone, countdown by voice',
      'settings.language': 'Language', 'settings.theme': 'Theme', 'settings.themeAuto': 'System', 'settings.themeLight': 'Light', 'settings.themeDark': 'Dark',
      'settings.display': 'On screen', 'settings.showCountdown': 'Countdown in the dial',
      'settings.showMeta': 'Next & total left', 'settings.showSchedule': 'Schedule panel',
      'settings.hourglass': 'Hourglass fill', 'settings.sand': 'Hourglass colour',
      'settings.sandCustom': 'Custom colour',
      'settings.colors': 'Activity colours', 'settings.colorsReset': 'Reset colours',
      'font.small': 'Small', 'font.normal': 'Standard', 'font.large': 'Large', 'font.xlarge': 'Extra large',
      'font.custom': 'Custom…', 'font.big': 'Big time', 'font.smallTime': 'Small time', 'font.label': 'Activity text',
      'settings.volume': 'Volume', 'settings.dialFonts': 'Dial font sizes',
      'sand.sand': 'Sand', 'sand.slate': 'Slate', 'sand.mint': 'Mint', 'sand.rose': 'Rose', 'sand.custom': 'Custom…',
      'tick.off': 'Off', 'tick.3': '3 seconds', 'tick.5': '5 seconds', 'tick.10': '10 seconds',
      'tick.custom': 'Custom…', 'tick.customLabel': 'Seconds before the end',
      'settings.more': 'Help & data', 'help.open': 'How to use', 'help.title': 'How to use',
      'help.galleryTitle': 'At a glance',
      'help.figPhone': 'Phone (portrait): the schedule sits below the dial.',
      'help.figPhoneAlt': 'T-timer on a phone in portrait layout',
      'help.figTablet': 'Tablet (landscape): the schedule sits on the right.',
      'help.figTabletAlt': 'T-timer on a tablet in landscape layout',
      'help.quickTitle': 'Start a workout',
      'help.quick': 'Pick a plan from [[e|Plans]], then press [[e|Start]]. [[e|Space]] starts or pauses, [[e|S]] skips the current activity, [[e|R]] resets and [[e|V]] switches between [[e|Phase]] and [[e|Round]]. A finished workout is saved to [[e|History]] inside Plans.',
      'help.termsTitle': 'Key terms',
      'help.termRepT': '[[e|Rep]]',
      'help.termRep': 'Short for repetition: one work block plus the rest that follows it, e.g. 20 s work + 10 s rest. Each rep is one row in the schedule.',
      'help.termRoundT': '[[e|Round]]',
      'help.termRound': 'How many reps a set repeats. "8 rounds" means 8 reps in a row; the badge at the top right shows the current round, e.g. Round 3/8.',
      'help.termSetT': '[[e|Set]]',
      'help.termSet': 'A group of rounds. Most plans have 1 set; plans with several sets take a longer set rest between them.',
      'help.termSetRestT': '[[s|Set rest]]',
      'help.termSetRest': 'The longer break between two sets.',
      'help.termPrepareT': '[[p|Prepare]]',
      'help.termPrepare': 'Warm-up countdown before the first rep starts (also shown as Get ready).',
      'help.termWorkT': '[[w|Work]]',
      'help.termWork': 'The active effort part of a rep.',
      'help.termRestT': '[[r|Rest]]',
      'help.termRest': 'Recovery time after work inside the same rep.',
      'help.termViewsT': '[[e|Views]]',
      'help.termViews': 'Phase shows only the current activity on the dial; Round shows the whole rep at once.',
      'help.dialTitle': 'Reading the dial',
      'help.dial': '[[e|Phase]] shows the current activity as one arc; [[e|Round]] shows the whole rep with each activity as its own arc and a dot travelling around. All text inside the dial takes the colour of its activity, and there are only three text sizes: the big time, the small time and the activity text. The fill inside the dial drains with the remaining time and uses its own [[d|sand colour]], which also colours the T in the logo.',
      'help.scheduleTitle': 'Schedule',
      'help.schedule': 'Each [[w|rep]] is one row with its activities as coloured blocks; the current rep is pinned to the top. Tap any block to jump straight to it. An overall bar and percentage sit above the rows.',
      'help.adjustTitle': 'Adjusting time on the fly',
      'help.adjust': 'The four buttons under [[e|Next / Total left]] add or remove the short and long durations (10 s and 30 s by default, set in [[e|Exercise preference]]) on the current activity; everything after it shifts and Total left follows. Removing at least what is left skips to the next activity. While the timer is running or paused they change the current activity; with [[e|Adjust when paused or stopped]] on, they also work before starting and after finishing to adjust the first activity of the next run.',
      'help.cuesTitle': 'Sound & cues',
      'help.cues': '[[e|Sound]] is the master switch and [[e|Volume]] sets how loud tones and voice are. [[e|Button tones]] and [[e|Activity cue]] can be switched off separately. [[e|Cue style]] decides whether activity changes and the countdown use tones, voice or a mix, and [[e|Countdown cue]] sets how many seconds before the end the countdown starts. [[e|Vibration]] is separate.',
      'help.settingsTitle': 'Display and look',
      'help.settings': '[[e|Display mode]] chooses Auto, Landscape (narrow) with the schedule on the right, or Portrait (wide) with the schedule below the dial. [[e|Activity colours]] recolour the ring, buttons, arcs and schedule blocks of [[p|Prepare]], [[w|Work]], [[r|Rest]] and [[s|Set rest]] together. [[e|Dial font sizes]] sets the big time, the small time and the activity text separately, each with presets or a custom percentage. Hourglass fill and colour are under Customise too.',
      'help.backupTitle': 'Backup & restore',
      'help.backup': '[[e|Export backup]] saves plans, settings and history as one JSON file. [[e|Import backup]] can merge (add plans, rename clashing ids, append unseen sessions) or replace everything. The same format is used by the Android app, so backups move freely between the two.',
      'help.licenseTitle': 'License',
      'help.license': 'T-timer is free software, © 2026 [[e|qtgt]] ([[e|github.com/qtgt]]). It is released under the [[e|GNU General Public License v3.0 or later]] (GPL-3.0-or-later), a strong copyleft licence: you may use, study, share and modify it, and anyone who distributes a modified version must release its source under the same licence. It comes with no warranty. The full text is in the [[e|LICENSE]] file of the repository.',
      'data.button': 'Backup', 'data.open': 'Backup & restore', 'data.title': 'Backup & restore', 'data.export': 'Export backup', 'data.import': 'Import backup', 'data.replace': 'Replace current data', 'data.merge': 'Merge plans & history',
      'data.erase': 'Erase all data', 'data.stats': '{plans} plans · {sessions} sessions', 'data.stored': 'Everything is kept in this browser. Export a backup before clearing site data or moving to another device.',
      'data.preview': 'This backup contains {plans} plans and {sessions} sessions, exported {date}.',
      'common.cancel': 'Cancel', 'common.done': 'Done',
      'confirm.deletePlan': 'Delete "{name}"?', 'confirm.erase': 'Erase all plans and history? This cannot be undone.', 'confirm.switchPlan': 'Switching plans stops the current timer. Continue?', 'confirm.clearHistory': 'Clear all history?', 'confirm.replace': 'Replace all current plans, settings and history with this backup?',
      'toast.exported': 'Backup exported.', 'toast.imported': 'Backup imported.', 'toast.saved': 'Plan saved.', 'toast.deleted': 'Plan deleted.', 'toast.erased': 'All data erased.', 'toast.historyCleared': 'History cleared.',
      'err.notJson': 'That file is not valid JSON.', 'err.notBackup': 'That file is not a T-timer backup.', 'err.noPlans': 'The backup contains no plans.', 'err.read': 'Could not read the file.',
      'title.running': '{time} · {phase} — T-timer', 'title.paused': 'Paused · {time} — T-timer', 'title.finished': 'Done — T-timer',
      'dateLocale': 'en-US',
      'defaults': ['Tabata', 'HIIT 40/20', 'Bodyweight squats', 'Plank', 'Pomodoro']
    },
    zh: {
      'phase.prepare': '准备', 'phase.work': '训练', 'phase.rest': '休息', 'phase.setRest': '组间休息', 'phase.done': '完成',
      'speak.prepare': '准备', 'speak.work': '开始', 'speak.rest': '休息', 'speak.setRest': '组间休息', 'speak.done': '训练结束',
      'controls.start': '开始', 'controls.pause': '暂停', 'controls.resume': '继续', 'controls.restart': '再来一次', 'controls.skip': '跳过', 'controls.reset': '重置',
      'timer.next': '下一段', 'timer.totalLeft': '总剩余', 'timer.finish': '结束',
      'round.label': '第 {r}/{n} 轮', 'set.label': '第 {s}/{n} 组', 'round.total': '{rounds} 轮 × {sets} 组', 'round.totalOne': '{rounds} 轮',
      'plans.title': '方案', 'plans.new': '新建方案', 'plans.saved': '已保存的方案',
      'schedule.title': '安排', 'schedule.item': '{label} {r}',
      'plan.newTitle': '新建方案', 'plan.editTitle': '编辑方案', 'plan.name': '名称', 'plan.namePlaceholder': '比如 晨间 HIIT',
      'plan.prepare': '准备（秒）', 'plan.work': '训练（秒）', 'plan.rest': '休息（秒）', 'plan.rounds': '轮数', 'plan.sets': '组数', 'plan.setRest': '组间休息（秒）',
      'plan.total': '合计 {time}', 'plan.summary': '准备 {prepare}s · 训练 {work}s · 休息 {rest}s · {rounds} 轮 × {sets} 组 · 共 {total}', 'plan.summaryOne': '准备 {prepare}s · 训练 {work}s · 休息 {rest}s · {rounds} 轮 · 共 {total}',
      'plan.save': '保存', 'plan.delete': '删除', 'plan.untitled': '未命名', 'plan.keepOne': '至少保留一个方案。',
      'history.title': '记录', 'history.clear': '清空', 'history.empty': '还没有记录，完整做完一次训练会出现在这里。',
      'hotkeys': '空格：开始 / 暂停 · S：跳过 · R：重置 · V：切换视图',
      'copyright.license': '自由软件，采用 GPL-3.0-or-later 传染性开源协议',
      'copyright.source': '源代码',
      'view.phase': '单段', 'view.cycle': '整轮',
      'settings.title': '设置', 'settings.basic': '基本', 'settings.sound': '声音', 'settings.vibrate': '震动', 'settings.buttonTones': '按钮提示音', 'settings.activityCues': '活动提示音', 'settings.tick': '倒计时提示', 'settings.awake': '运行时保持屏幕常亮',
      'settings.cues': '声音与提示', 'settings.cueMode': '提示方式', 'settings.customise': '自定义',
      'settings.pref': '运动偏好', 'settings.prefShort': '短时长（秒）', 'settings.prefLong': '长时长（秒）', 'settings.adjustStopped': '暂停或停止时也可调整',
      'adjust.group': '调整当前活动时间', 'adjust.add': '当前活动增加 {s} 秒', 'adjust.sub': '当前活动减少 {s} 秒',
      'settings.displayMode': '显示模式', 'mode.auto': '自动', 'mode.landscape': '横屏（窄屏）', 'mode.portrait': '竖屏（宽屏）',
      'cue.tone': '全提示音', 'cue.voice': '全语音（含 3、2、1）', 'cue.voiceCues': '活动语音 + 倒计时提示音', 'cue.toneCues': '活动提示音 + 倒计时语音',
      'settings.language': '语言', 'settings.theme': '主题', 'settings.themeAuto': '跟随系统', 'settings.themeLight': '浅色', 'settings.themeDark': '深色',
      'settings.display': '界面显示', 'settings.showCountdown': '表盘中间显示倒计时',
      'settings.showMeta': '下一段与总剩余', 'settings.showSchedule': '安排进度条',
      'settings.hourglass': '表盘沙漏', 'settings.sand': '沙漏颜色',
      'settings.sandCustom': '自定义颜色',
      'settings.colors': '活动类型颜色', 'settings.colorsReset': '恢复默认颜色',
      'font.small': '小', 'font.normal': '标准', 'font.large': '大', 'font.xlarge': '特大',
      'font.custom': '自定义…', 'font.big': '大时间', 'font.smallTime': '小时间', 'font.label': '活动文字',
      'settings.volume': '音量', 'settings.dialFonts': '表盘字号',
      'sand.sand': '沙金', 'sand.slate': '雾灰', 'sand.mint': '薄荷', 'sand.rose': '玫瑰', 'sand.custom': '自定义…',
      'tick.off': '关闭', 'tick.3': '3 秒', 'tick.5': '5 秒', 'tick.10': '10 秒',
      'tick.custom': '自定义…', 'tick.customLabel': '结束前秒数',
      'settings.more': '帮助与数据', 'help.open': '使用说明', 'help.title': '使用说明',
      'help.galleryTitle': '界面一览',
      'help.figPhone': '手机竖屏：安排在表盘下方。',
      'help.figPhoneAlt': '手机竖屏下的 T-timer 界面',
      'help.figTablet': '平板横屏：安排在右侧。',
      'help.figTabletAlt': '平板横屏下的 T-timer 界面',
      'help.quickTitle': '开始训练',
      'help.quick': '在[[e|方案]]里选一个方案，然后点[[e|开始]]。[[e|空格键]]开始或暂停，[[e|S]] 跳过当前活动，[[e|R]] 重置，[[e|V]] 在[[e|单段]]和[[e|整轮]]之间切换。完整做完的训练会保存在“方案”里的[[e|记录]]中。',
      'help.termsTitle': '术语速查',
      'help.termRepT': '[[e|Rep 次]]',
      'help.termRep': 'repetition（重复）的缩写：指“一次训练 + 随后的休息”，例如 20 秒训练 + 10 秒休息。安排里每个 rep 占一行。',
      'help.termRoundT': '[[e|Round 轮]]',
      'help.termRound': '一组里重复多少个 rep。“8 轮”就是连续做 8 个 rep；卡片右上角会显示当前是第几轮，例如“第 3/8 轮”。',
      'help.termSetT': '[[e|Set 组]]',
      'help.termSet': '由若干轮组成。大多数方案只有 1 组；多组方案会在组与组之间安排较长的组间休息。',
      'help.termSetRestT': '[[s|组间休息]]',
      'help.termSetRest': '两组之间较长的休息，英文界面显示为 Set rest。',
      'help.termPrepareT': '[[p|准备]]',
      'help.termPrepare': '第一个 rep 开始前的准备倒计时，英文界面显示为 Prepare 或 Get ready。',
      'help.termWorkT': '[[w|训练]]',
      'help.termWork': '一个 rep 里真正发力训练的部分，英文界面显示为 Work。',
      'help.termRestT': '[[r|休息]]',
      'help.termRest': '同一个 rep 里训练之后的恢复时间，英文界面显示为 Rest。',
      'help.termViewsT': '[[e|视图]]',
      'help.termViews': '表盘的两种视图：单段（Phase）只显示当前活动；整轮（Round）一次显示整个 rep。',
      'help.dialTitle': '看懂表盘',
      'help.dial': '[[e|单段]]只用一段圆弧显示当前活动；[[e|整轮]]把整个 rep 一起显示，每个活动各占一段圆弧，并有一个圆点沿圆环移动。表盘里的文字都使用对应活动的颜色，并且只有三种字号：大时间、小时间和活动文字。表盘内的填充随剩余时间向下退去，使用单独的[[d|沙色]]，图标里的 T 也用同一种颜色。',
      'help.scheduleTitle': '安排',
      'help.schedule': '每个 [[w|rep]] 一行，行内是该 rep 的彩色活动色块；当前 rep 会自动置顶。点击任意色块可以直接跳转。上方是总进度条和百分比。',
      'help.adjustTitle': '临时增减时长',
      'help.adjust': '[[e|下一段 / 总剩余]]下方的四个按钮，按[[e|运动偏好]]里的短时长和长时长（默认 10 秒和 30 秒）增减当前活动的时间；后续活动与总剩余随之顺移。减少量不小于当前活动剩余时长时，直接跳到下一段活动。计时运行或暂停时调整的是当前活动；打开[[e|暂停或停止时也可调整]]后，未开始或已结束时也能按，用来调整即将开始的首个活动。',
      'help.cuesTitle': '声音与提示',
      'help.cues': '[[e|声音]]是总开关，[[e|音量]]统一调节提示音和语音的大小。[[e|按钮提示音]]和[[e|活动提示音]]可分别关闭。[[e|提示方式]]决定活动切换和倒计时用提示音、语音还是混合；[[e|倒计时提示]]决定结束前几秒开始倒计时。[[e|震动]]是单独的开关。',
      'help.settingsTitle': '显示与外观',
      'help.settings': '[[e|显示模式]]可选自动、横屏（窄屏，安排在右侧）或竖屏（宽屏，安排在表盘下方）。[[e|活动类型颜色]]会同时改变[[p|准备]]、[[w|训练]]、[[r|休息]]和[[s|组间休息]]的圆环、按钮、整轮圆弧和安排色块；[[e|表盘字号]]可分别设置大时间、小时间和活动文字，每项都有预设和自定义百分比。沙漏的显示与颜色也在[[e|自定义]]里。',
      'help.backupTitle': '备份与还原',
      'help.backup': '[[e|导出备份]]把方案、设置和记录保存为一个 JSON 文件。[[e|导入备份]]可以合并（追加方案、重名自动改名、补充未见过的记录）或替换现有数据。网页版与 Android 版格式一致，备份可以互相导入。',
      'help.licenseTitle': '许可',
      'help.license': 'T-timer 是自由软件，© 2026 [[e|qtgt]]（[[e|github.com/qtgt]]）。采用 [[e|GNU 通用公共许可证第 3 版或更高版本]]（GPL-3.0-or-later），这是强传染性开源协议：你可以使用、研究、分享和修改它；任何人分发修改后的版本，都必须以相同协议公开源代码。本程序不提供任何担保。完整条款见仓库中的 [[e|LICENSE]] 文件。',
      'data.button': '备份', 'data.open': '备份与还原', 'data.title': '备份与还原', 'data.export': '导出备份', 'data.import': '导入备份', 'data.replace': '替换现有数据', 'data.merge': '合并方案和记录',
      'data.erase': '清空全部数据', 'data.stats': '{plans} 个方案 · {sessions} 条记录', 'data.stored': '数据存在当前浏览器里。清站点数据或换设备之前先导出备份。',
      'data.preview': '这份备份包含 {plans} 个方案、{sessions} 条记录，导出于 {date}。',
      'common.cancel': '取消', 'common.done': '完成',
      'confirm.deletePlan': '删除“{name}”？', 'confirm.erase': '清空所有方案和记录？不能撤销。', 'confirm.switchPlan': '切换方案会停掉当前计时，继续吗？', 'confirm.clearHistory': '清空全部记录？', 'confirm.replace': '用这份备份替换现有的方案、设置和记录？',
      'toast.exported': '备份已导出。', 'toast.imported': '备份已导入。', 'toast.saved': '方案已保存。', 'toast.deleted': '方案已删除。', 'toast.erased': '数据已清空。', 'toast.historyCleared': '记录已清空。',
      'err.notJson': '这个文件不是有效的 JSON。', 'err.notBackup': '这个文件不是 T-timer 的备份。', 'err.noPlans': '备份里没有方案。', 'err.read': '读取文件失败。',
      'title.running': '{time} · {phase} — T-timer', 'title.paused': '已暂停 · {time} — T-timer', 'title.finished': '完成 — T-timer',
      'dateLocale': 'zh-CN',
      'defaults': ['Tabata', 'HIIT 40/20', '深蹲', '平板支撑', '番茄钟']
    }
  };

  function lang() { return state.data.settings.lang; }

  function t(key, params) {
    var table = I18N[lang()] || I18N.en;
    var s = table[key];
    if (s === undefined) s = I18N.en[key];
    if (s === undefined) return key;
    if (params) {
      s = s.replace(/\{(\w+)\}/g, function (m, k) {
        return params[k] !== undefined ? params[k] : m;
      });
    }
    return s;
  }

  /* Help text marks coloured emphasis with [[k|word]] tokens: p/w/r/s are the activity colours,
     d is the sand colour and e is plain bold. Markers are turned into spans after escaping. */
  var RICH_KINDS = { p: 'prepare', w: 'work', r: 'rest', s: 'setrest', e: 'em', d: 'sand' };
  function richText(str) {
    var safe = String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
    return safe.replace(/\[\[([a-z]+)\|([^\]]+)\]\]/g, function (m, k, txt) {
      return '<span class="hl ' + (RICH_KINDS[k] || 'em') + '">' + txt + '</span>';
    });
  }

  /* ---------------- data ---------------- */

  var DEFAULT_SETTINGS = { sound: true, cueMode: 'tone', vibrate: true, buttonTones: true, activityCues: true, volume: 100, tickSeconds: 3, awake: true, showCountdown: true, showMeta: true, showSchedule: true, hourglass: true, sand: 'sand', colors: { prepare: '#8b5cf6', work: '#f97316', rest: '#0ea5e9', setRest: '#10b981' }, dialFontBig: 100, dialFontSmall: 100, dialFontLabel: 100, displayMode: 'auto', stepShort: 10, stepLong: 30, adjustStopped: true, lang: 'en', theme: 'auto', view: 'phase' };

  var CUE_MODES = ['tone', 'voice', 'voiceCues', 'toneCues'];
  var DISPLAY_MODES = ['auto', 'landscape', 'portrait'];
  var ACTIVITY_KINDS = ['prepare', 'work', 'rest', 'setRest'];

  function cleanColors(input) {
    var src = (input && typeof input === 'object') ? input : {};
    var out = {};
    for (var i = 0; i < ACTIVITY_KINDS.length; i++) {
      var k = ACTIVITY_KINDS[i];
      var v = src[k];
      out[k] = (typeof v === 'string' && /^#[0-9a-fA-F]{6}$/.test(v)) ? v.toLowerCase() : DEFAULT_SETTINGS.colors[k];
    }
    return out;
  }

  function defaultPlans(l) {
    var names = (I18N[l] || I18N.en).defaults;
    var presets = [
      { prepare: 10, work: 20, rest: 10, rounds: 8, sets: 1, setRest: 60 },
      { prepare: 10, work: 40, rest: 20, rounds: 8, sets: 1, setRest: 60 },
      { prepare: 10, work: 45, rest: 15, rounds: 4, sets: 2, setRest: 60 },
      { prepare: 10, work: 60, rest: 20, rounds: 3, sets: 1, setRest: 60 },
      { prepare: 0, work: 1500, rest: 300, rounds: 4, sets: 1, setRest: 60 }
    ];
    return presets.map(function (p, i) {
      var plan = E.normalizePlan(p, 'p' + (i + 1));
      plan.name = names[i];
      return plan;
    });
  }

  function cleanSand(v) {
    if (v === 'sand' || v === 'slate' || v === 'mint' || v === 'rose') return v;
    if (typeof v === 'string' && /^#[0-9a-fA-F]{6}$/.test(v)) return v.toLowerCase();
    return 'sand';
  }

  function clampStep(v, fallback) {
    var n = typeof v === 'number' ? v : parseInt(v, 10);
    if (!isFinite(n)) n = fallback;
    return Math.max(1, Math.min(600, Math.round(n)));
  }

  function sanitizeSettings(input) {
    input = input || {};
    var out = {};
    var legacySound = typeof input.sound === 'boolean' ? input.sound : null;
    var legacyVoice = typeof input.voice === 'boolean' ? input.voice : null;
    if (CUE_MODES.indexOf(input.cueMode) !== -1) {
      out.cueMode = input.cueMode;
      out.sound = legacySound !== null ? legacySound : DEFAULT_SETTINGS.sound;
    } else if (legacyVoice === true) {
      // older backups kept "sound cues" and "voice prompts" as two separate switches
      out.sound = true;
      out.cueMode = 'voiceCues';
    } else {
      out.sound = legacySound !== null ? legacySound : DEFAULT_SETTINGS.sound;
      out.cueMode = 'tone';
    }
    out.vibrate = typeof input.vibrate === 'boolean' ? input.vibrate : DEFAULT_SETTINGS.vibrate;
    out.buttonTones = typeof input.buttonTones === 'boolean' ? input.buttonTones : DEFAULT_SETTINGS.buttonTones;
    out.activityCues = typeof input.activityCues === 'boolean' ? input.activityCues : DEFAULT_SETTINGS.activityCues;
    var vv = input.volume;
    out.volume = (typeof vv === 'number' && isFinite(vv)) ? Math.max(0, Math.min(100, Math.round(vv))) : DEFAULT_SETTINGS.volume;
    var ts = input.tickSeconds;
    if (typeof ts !== 'number' || !isFinite(ts)) ts = (typeof input.tick === 'boolean') ? (input.tick ? 3 : 0) : DEFAULT_SETTINGS.tickSeconds;
    out.tickSeconds = Math.max(0, Math.min(60, Math.round(ts)));
    out.awake = typeof input.awake === 'boolean' ? input.awake : DEFAULT_SETTINGS.awake;
    out.showCountdown = typeof input.showCountdown === 'boolean' ? input.showCountdown : DEFAULT_SETTINGS.showCountdown;
    out.showMeta = typeof input.showMeta === 'boolean' ? input.showMeta : DEFAULT_SETTINGS.showMeta;
    out.showSchedule = typeof input.showSchedule === 'boolean' ? input.showSchedule : DEFAULT_SETTINGS.showSchedule;
    out.hourglass = typeof input.hourglass === 'boolean' ? input.hourglass : DEFAULT_SETTINGS.hourglass;
    out.sand = cleanSand(input.sand);
    out.colors = cleanColors(input.colors);
    // older backups stored one shared dial font size; it now seeds all three sizes
    var legacyDial = (typeof input.dialFont === 'number' && isFinite(input.dialFont)) ? Math.max(70, Math.min(140, Math.round(input.dialFont))) : 100;
    out.dialFontBig = clampDial(input.dialFontBig, legacyDial);
    out.dialFontSmall = clampDial(input.dialFontSmall, legacyDial);
    out.dialFontLabel = clampDial(input.dialFontLabel, legacyDial);
    // older backups stored the wide-screen choice as wideSchedule: side / below
    if (DISPLAY_MODES.indexOf(input.displayMode) !== -1) out.displayMode = input.displayMode;
    else if (input.wideSchedule === 'below') out.displayMode = 'portrait';
    else out.displayMode = DEFAULT_SETTINGS.displayMode;
    out.stepShort = clampStep(input.stepShort, DEFAULT_SETTINGS.stepShort);
    out.stepLong = clampStep(input.stepLong, DEFAULT_SETTINGS.stepLong);
    out.adjustStopped = typeof input.adjustStopped === 'boolean' ? input.adjustStopped : DEFAULT_SETTINGS.adjustStopped;
    out.lang = input.lang === 'zh' ? 'zh' : 'en';
    out.theme = (input.theme === 'light' || input.theme === 'dark') ? input.theme : 'auto';
    out.view = input.view === 'cycle' ? 'cycle' : 'phase';
    return out;
  }

  function uniquePlans(list) {
    var seen = {};
    return list.map(function (p) {
      var plan = E.normalizePlan(p);
      while (seen[plan.id]) plan.id = E.newId('p');
      seen[plan.id] = true;
      return plan;
    });
  }

  function sanitizeHistory(input) {
    if (!Array.isArray(input)) return [];
    var out = [];
    for (var i = 0; i < input.length && out.length < HISTORY_LIMIT; i++) {
      var h = input[i];
      if (!h || typeof h !== 'object') continue;
      var sec = E.clampInt(h.seconds, 0, 86400 * 7, 0);
      if (!sec) continue;
      out.push({
        id: typeof h.id === 'string' && h.id ? h.id.slice(0, 48) : E.newId('h'),
        planId: typeof h.planId === 'string' ? h.planId.slice(0, 40) : '',
        name: typeof h.name === 'string' && h.name.trim() ? h.name.trim().slice(0, 40) : 'Untitled',
        startedAt: typeof h.startedAt === 'string' ? h.startedAt.slice(0, 32) : '',
        endedAt: typeof h.endedAt === 'string' ? h.endedAt.slice(0, 32) : '',
        seconds: sec
      });
    }
    return out;
  }

  function defaultData() {
    return { version: 1, settings: sanitizeSettings(null), plans: defaultPlans('en'), history: [] };
  }

  function loadData() {
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultData();
      var parsed = JSON.parse(raw);
      if (!parsed || typeof parsed !== 'object') return defaultData();
      var plans = Array.isArray(parsed.plans) && parsed.plans.length ? uniquePlans(parsed.plans) : defaultPlans('en');
      return {
        version: 1,
        settings: sanitizeSettings(parsed.settings),
        plans: plans,
        history: sanitizeHistory(parsed.history)
      };
    } catch (e) {
      return defaultData();
    }
  }

  function saveData() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state.data));
    } catch (e) { /* storage full or blocked */ }
  }

  var state = { data: loadData(), planId: null };
  state.planId = state.data.plans[0].id;

  /* ---------------- dom refs ---------------- */

  function $(id) { return document.getElementById(id); }

  var el = {
    activePlanName: $('activePlanName'),
    brandMark: $('brandMark'),
    btnLang: $('btnLang'), btnTheme: $('btnTheme'), btnSettings: $('btnSettings'), btnPlans: $('btnPlans'), btnData: $('btnData'),
    dlgPlans: $('dlgPlans'),
    timerCard: $('timerCard'), phaseBadge: $('phaseBadge'), roundInfo: $('roundInfo'),
    phaseRing: $('phaseRing'), cycleRing: $('cycleRing'), cycleArcs: $('cycleArcs'), cycleDot: $('cycleDot'), cycleStats: $('cycleStats'),
    viewPhase: $('viewPhase'), viewCycle: $('viewCycle'),
    ringProgress: $('ringProgress'), timeText: $('timeText'), subText: $('subText'),
    nextText: $('nextText'), totalText: $('totalText'),
    btnReset: $('btnReset'), btnToggle: $('btnToggle'), btnSkip: $('btnSkip'),
    adjustRow: $('adjustRow'), btnAdjPlusShort: $('btnAdjPlusShort'), btnAdjPlusLong: $('btnAdjPlusLong'),
    btnAdjMinusLong: $('btnAdjMinusLong'), btnAdjMinusShort: $('btnAdjMinusShort'),
    setPrefShort: $('setPrefShort'), setPrefLong: $('setPrefLong'), setAdjustStopped: $('setAdjustStopped'),
    btnNewPlan: $('btnNewPlan'), planList: $('planList'),
    btnClearHistory: $('btnClearHistory'), historyList: $('historyList'),
    scheduleStrip: $('scheduleStrip'), overallFill: $('overallFill'), schedulePercent: $('schedulePercent'),
    dlgPlan: $('dlgPlan'), planForm: $('planForm'), planDlgTitle: $('planDlgTitle'),
    pfName: $('pfName'), pfPrepare: $('pfPrepare'), pfWork: $('pfWork'), pfRest: $('pfRest'),
    pfRounds: $('pfRounds'), pfSets: $('pfSets'), pfSetRest: $('pfSetRest'), pfTotal: $('pfTotal'),
    btnDeletePlan: $('btnDeletePlan'),
    dlgSettings: $('dlgSettings'),
    setSound: $('setSound'), setCueMode: $('setCueMode'), setVibrate: $('setVibrate'), setButtonTones: $('setButtonTones'), setActivityCues: $('setActivityCues'), setVolume: $('setVolume'), volumeVal: $('volumeVal'), setTick: $('setTick'), setAwake: $('setAwake'),
    audioOptions: $('audioOptions'), setDisplayMode: $('setDisplayMode'),
    setShowCountdown: $('setShowCountdown'), setShowMeta: $('setShowMeta'), setShowSchedule: $('setShowSchedule'), metaRow: $('metaRow'), scheduleSection: $('scheduleSection'),
    setHourglass: $('setHourglass'), setSand: $('setSand'), hourglass: $('hourglass'), hourglassFill: $('hourglassFill'),
    setTickCustom: $('setTickCustom'), tickCustomField: $('tickCustomField'), setSandCustom: $('setSandCustom'), sandCustomField: $('sandCustomField'),
    setColorPrepare: $('setColorPrepare'), setColorWork: $('setColorWork'), setColorRest: $('setColorRest'), setColorSetRest: $('setColorSetRest'),
    btnResetColors: $('btnResetColors'),
    setDialFontBig: $('setDialFontBig'), setDialFontBigCustom: $('setDialFontBigCustom'), dialFontBigCustomField: $('dialFontBigCustomField'),
    setDialFontSmall: $('setDialFontSmall'), setDialFontSmallCustom: $('setDialFontSmallCustom'), dialFontSmallCustomField: $('dialFontSmallCustomField'),
    setDialFontLabel: $('setDialFontLabel'), setDialFontLabelCustom: $('setDialFontLabelCustom'), dialFontLabelCustomField: $('dialFontLabelCustomField'),
    setLang: $('setLang'), setTheme: $('setTheme'),
    btnHelp: $('btnHelp'), dlgHelp: $('dlgHelp'),
    dlgData: $('dlgData'), dataStats: $('dataStats'), btnExport: $('btnExport'), btnImport: $('btnImport'),
    fileImport: $('fileImport'), importBox: $('importBox'), importSummary: $('importSummary'),
    btnImportReplace: $('btnImportReplace'), btnImportMerge: $('btnImportMerge'), btnImportCancel: $('btnImportCancel'),
    btnErase: $('btnErase'), toast: $('toast')
  };

  /* ---------------- feedback: audio / speech / vibration ---------------- */

  var audioCtx = null;

  function ensureAudio() {
    var C = window.AudioContext || window.webkitAudioContext;
    if (!C) return null;
    if (!audioCtx) {
      try { audioCtx = new C(); } catch (e) { return null; }
    }
    if (audioCtx.state === 'suspended') {
      try { audioCtx.resume(); } catch (e) {}
    }
    return audioCtx;
  }

  /* Cue style: which channel carries phase changes and which carries the countdown. */
  function phaseTone() { var m = state.data.settings.cueMode; return m === 'tone' || m === 'toneCues'; }
  function phaseVoice() { var m = state.data.settings.cueMode; return m === 'voice' || m === 'voiceCues'; }
  function countdownTone() { var m = state.data.settings.cueMode; return m === 'tone' || m === 'voiceCues'; }
  function countdownVoice() { var m = state.data.settings.cueMode; return m === 'voice' || m === 'toneCues'; }

  /* Volume (0-100) scales every tone and the spoken voice; vibration is not affected. */
  function volumeScale() {
    var v = state.data.settings.volume;
    return Math.max(0, Math.min(100, typeof v === 'number' ? v : 100)) / 100;
  }

  function tone(freq, dur, delay, type, vol) {
    if (!state.data.settings.sound) return;
    var level = (vol || 0.18) * volumeScale();
    if (level <= 0.001) return;
    var ctx = ensureAudio();
    if (!ctx) return;
    try {
      var t0 = ctx.currentTime + (delay || 0);
      var osc = ctx.createOscillator();
      var g = ctx.createGain();
      osc.type = type || 'sine';
      osc.frequency.setValueAtTime(freq, t0);
      g.gain.setValueAtTime(0.0001, t0);
      g.gain.exponentialRampToValueAtTime(level, t0 + 0.012);
      g.gain.exponentialRampToValueAtTime(0.0001, t0 + dur);
      osc.connect(g);
      g.connect(ctx.destination);
      osc.start(t0);
      osc.stop(t0 + dur + 0.03);
    } catch (e) {}
  }

  function cue(kind) {
    if (kind === 'prepare') { tone(660, 0.14, 0, 'sine', 0.16); }
    else if (kind === 'work') { tone(880, 0.12, 0, 'sine', 0.2); tone(880, 0.12, 0.16, 'sine', 0.2); }
    else if (kind === 'rest') { tone(520, 0.2, 0, 'sine', 0.16); }
    else if (kind === 'setRest') { tone(520, 0.16, 0, 'sine', 0.16); tone(660, 0.16, 0.2, 'sine', 0.16); }
    else if (kind === 'done') { tone(660, 0.14, 0, 'sine', 0.2); tone(880, 0.14, 0.18, 'sine', 0.2); tone(1100, 0.32, 0.36, 'sine', 0.22); }
  }

  /* Short blips for the timer buttons; the master sound switch still applies. */
  function uiTone(kind) {
    if (!state.data.settings.sound || !state.data.settings.buttonTones) return;
    if (kind === 'plus') { tone(700, 0.07, 0, 'sine', 0.12); tone(940, 0.09, 0.06, 'sine', 0.12); }
    else if (kind === 'minus') { tone(620, 0.07, 0, 'sine', 0.12); tone(460, 0.09, 0.06, 'sine', 0.12); }
    else if (kind === 'pause') { tone(600, 0.08, 0, 'sine', 0.1); }
    else if (kind === 'resume') { tone(760, 0.08, 0, 'sine', 0.1); }
    else if (kind === 'reset') { tone(420, 0.1, 0, 'sine', 0.1); }
  }

  function tickTone() {
    if (!state.data.settings.sound || !(state.data.settings.tickSeconds > 0)) return;
    var level = 0.05 * volumeScale();
    if (level <= 0.001) return;
    var ctx = ensureAudio();
    if (!ctx) return;
    try {
      var t0 = ctx.currentTime;
      var osc = ctx.createOscillator();
      var g = ctx.createGain();
      osc.type = 'square';
      osc.frequency.setValueAtTime(920, t0);
      g.gain.setValueAtTime(0.0001, t0);
      g.gain.exponentialRampToValueAtTime(level, t0 + 0.005);
      g.gain.exponentialRampToValueAtTime(0.0001, t0 + 0.05);
      osc.connect(g);
      g.connect(ctx.destination);
      osc.start(t0);
      osc.stop(t0 + 0.07);
    } catch (e) {}
  }

  function speak(text) {
    if (!state.data.settings.sound) return;
    var level = volumeScale();
    if (level <= 0) return;
    if (!('speechSynthesis' in window) || typeof SpeechSynthesisUtterance === 'undefined') return;
    try {
      var u = new SpeechSynthesisUtterance(text);
      u.lang = lang() === 'zh' ? 'zh-CN' : 'en-US';
      u.rate = 1.05;
      u.volume = Math.min(1, level);
      window.speechSynthesis.cancel();
      window.speechSynthesis.speak(u);
    } catch (e) {}
  }

  function vibrate(pattern) {
    if (!state.data.settings.vibrate) return;
    if (navigator.vibrate) {
      try { navigator.vibrate(pattern); } catch (e) {}
    }
  }

  function feedback(kind) {
    if (state.data.settings.activityCues) {
      if (phaseTone()) cue(kind);
      if (phaseVoice()) speak(t('speak.' + kind));
    }
    if (kind === 'work') vibrate([120, 60, 120]);
    else if (kind === 'done') vibrate([160, 80, 160, 80, 260]);
    else if (kind === 'setRest') vibrate([90, 60, 90]);
    else vibrate([70]);
  }

  /* One countdown step: either the tick tone, the spoken number, or both depending on the cue style. */
  function countdownCue(sec) {
    if (countdownTone()) tickTone();
    if (countdownVoice()) speak(String(sec));
  }

  /* ---------------- screen wake lock ---------------- */

  var wakeLock = null;

  function requestWake() {
    if (!state.data.settings.awake) return;
    if (!('wakeLock' in navigator) || wakeLock) return;
    try {
      navigator.wakeLock.request('screen').then(function (lock) {
        wakeLock = lock;
        lock.addEventListener('release', function () { wakeLock = null; });
      }).catch(function () {});
    } catch (e) {}
  }

  function releaseWake() {
    if (!wakeLock) return;
    try { wakeLock.release(); } catch (e) {}
    wakeLock = null;
  }

  /* ---------------- timer ---------------- */

  var session = null;
  var loopId = null;
  var lastTickSecond = null;

  function currentPlan() {
    for (var i = 0; i < state.data.plans.length; i++) {
      if (state.data.plans[i].id === state.planId) return state.data.plans[i];
    }
    state.planId = state.data.plans[0].id;
    return state.data.plans[0];
  }

  function startLoop() {
    if (loopId) return;
    loopId = setInterval(step, 100);
  }

  function stopLoop() {
    if (loopId) {
      clearInterval(loopId);
      loopId = null;
    }
  }

  function phaseLabel(kind) { return t('phase.' + kind); }

  function roundText(plan, seg) {
    if (seg && seg.round > 0) {
      var s = t('round.label', { r: seg.round, n: plan.rounds });
      if (plan.sets > 1) s += ' · ' + t('set.label', { s: seg.set, n: plan.sets });
      return s;
    }
    return plan.sets > 1 ? t('round.total', { rounds: plan.rounds, sets: plan.sets }) : t('round.totalOne', { rounds: plan.rounds });
  }

  function startSession() {
    var plan = currentPlan();
    session = E.createSession(plan, Date.now());
    lastTickSecond = null;
    ensureAudio();
    requestWake();
    startLoop();
    step();
    updateToggleButton();
  }

  function step() {
    if (!session) return;
    var now = Date.now();
    var res = E.tick(session, now);
    var snap = res.snapshot;

    if (snap.finished) {
      renderSnapshot(snap);
      finishSession();
      return;
    }

    if (res.changed) {
      lastTickSecond = null;
      feedback(snap.segment.kind);
    } else if (state.data.settings.tickSeconds > 0 && snap.segment.duration > state.data.settings.tickSeconds && snap.remainingMs <= state.data.settings.tickSeconds * 1000) {
      var sec = Math.ceil(snap.remainingMs / 1000);
      if (sec !== lastTickSecond) {
        lastTickSecond = sec;
        countdownCue(sec);
      }
    }
    renderSnapshot(snap);
  }

  function finishSession() {
    if (!session || session._recorded) return;
    session._recorded = true;
    stopLoop();
    releaseWake();
    lastTickSecond = null;

    var plan = session.plan;
    var entry = {
      id: E.newId('h'),
      planId: plan.id,
      name: plan.name,
      startedAt: new Date(session.startedAt).toISOString(),
      endedAt: new Date().toISOString(),
      seconds: Math.round(session.total / 1000)
    };
    state.data.history.unshift(entry);
    if (state.data.history.length > HISTORY_LIMIT) state.data.history.length = HISTORY_LIMIT;
    saveData();

    feedback('done');
    renderHistory();
    updateToggleButton();
    setTitle('finished');
  }

  function toggleTimer() {
    if (!session || session.finished) {
      startSession();
      return;
    }
    var now = Date.now();
    if (session.running) {
      E.pause(session, now);
      stopLoop();
      releaseWake();
      uiTone('pause');
      renderSnapshot(E.snapshot(session, now));
    } else {
      E.resume(session, now);
      ensureAudio();
      requestWake();
      startLoop();
      // a session prepared by the adjust buttons has not played its first phase cue yet
      if (session.index !== -1) uiTone('resume');
      renderSnapshot(E.snapshot(session, now));
    }
    updateToggleButton();
  }

  function skipSegment() {
    if (!session || session.finished) return;
    var res = E.skip(session, Date.now());
    lastTickSecond = null;
    if (res.finished) {
      renderSnapshot(E.snapshot(session, Date.now()));
      finishSession();
    } else {
      step();
    }
  }

  // Adds or removes time on the current activity; cutting more than what is left skips it.
  // When nothing is running (not started yet, or just finished) and the setting allows it,
  // a paused session is prepared and the first activity of the upcoming run is adjusted instead.
  function adjustTime(deltaSec) {
    var now = Date.now();
    var prepared = false;
    if (!session || session.finished) {
      if (!state.data.settings.adjustStopped) return;
      var fresh = E.createSession(currentPlan(), now);
      if (fresh.finished) return;
      fresh.running = false;
      fresh.elapsed = 0;
      fresh.runStart = now;
      session = fresh;
      prepared = true;
    }
    var res = E.adjust(session, now, deltaSec * 1000);
    if (!res.adjusted && !res.skipped) {
      updateToggleButton();
      return;
    }
    lastTickSecond = null;
    if (res.adjusted) uiTone(deltaSec > 0 ? 'plus' : 'minus');
    if (res.finished) {
      if (prepared) {
        resetTimer();
        return;
      }
      renderSnapshot(E.snapshot(session, Date.now()));
      finishSession();
    } else if (prepared) {
      renderSnapshot(E.snapshot(session, now));
      updateToggleButton();
    } else {
      step();
    }
  }

  function resetTimer() {
    if (session) uiTone('reset');
    stopLoop();
    releaseWake();
    session = null;
    lastTickSecond = null;
    renderIdle();
    updateToggleButton();
  }

  function selectPlan(id) {
    if (id === state.planId && !session) return;
    if (session && !session.finished && (session.running || session.elapsed > 0)) {
      if (!window.confirm(t('confirm.switchPlan'))) return;
    }
    state.planId = id;
    resetTimer();
    renderPlans();
    renderIdle();
    if (el.dlgPlans.open) closeDialog(el.dlgPlans);
  }

  /* ---------------- rendering ---------------- */

  function setTitle(mode, snap) {
    var plan = session ? session.plan : currentPlan();
    if (mode === 'idle') { document.title = 'T-timer'; return; }
    if (mode === 'finished') { document.title = t('title.finished'); return; }
    var time = E.formatTime(snap.remainingMs);
    var phase = phaseLabel(snap.segment.kind);
    document.title = t(session && session.running ? 'title.running' : 'title.paused', { time: time, phase: phase });
  }

  function setRing(progress) {
    var p = Math.max(0, Math.min(1, progress));
    el.ringProgress.style.strokeDasharray = RING_C + '';
    el.ringProgress.style.strokeDashoffset = (RING_C * (1 - p)) + '';
  }

  var SVG_NS = 'http://www.w3.org/2000/svg';

  function currentView() { return state.data.settings.view === 'cycle' ? 'cycle' : 'phase'; }

  // SVG elements do not reflect the hidden IDL property, so toggle the attribute directly.
  function setHidden(node, hide) {
    if (hide) node.setAttribute('hidden', '');
    else node.removeAttribute('hidden');
  }

  function applyView() {
    var v = currentView();
    el.timerCard.dataset.view = v;
    el.viewPhase.setAttribute('aria-selected', v === 'phase' ? 'true' : 'false');
    el.viewCycle.setAttribute('aria-selected', v === 'cycle' ? 'true' : 'false');
    if (v !== 'cycle') {
      setHidden(el.cycleRing, true);
      setHidden(el.phaseRing, false);
      setHidden(el.cycleStats, true);
    }
  }

  // Segments of the round the current phase belongs to (prepare is grouped with round 1).
  function cycleFor(segments, snap) {
    var seg = snap.segment;
    var list = [];
    var i;
    if (seg.kind === 'prepare') {
      list.push(seg);
      for (i = seg.index + 1; i < segments.length; i++) {
        var s = segments[i];
        if ((s.kind === 'work' || s.kind === 'rest') && s.set === 1 && s.round === 1) list.push(s);
        else break;
      }
    } else if (seg.kind === 'work' || seg.kind === 'rest') {
      for (i = 0; i < segments.length; i++) {
        var t2 = segments[i];
        if ((t2.kind === 'work' || t2.kind === 'rest') && t2.set === seg.set && t2.round === seg.round) list.push(t2);
      }
    } else {
      list.push(seg);
    }
    if (!list.length) list.push(seg);
    var startMs = list[0].start;
    var totalMs = list[list.length - 1].end - startMs;
    var elapsed = Math.max(0, Math.min(totalMs, snap.elapsedMs - startMs));
    return { list: list, totalMs: totalMs, elapsedMs: elapsed };
  }

  function renderCycle(segments, snap) {
    var cycle = cycleFor(segments, snap);
    var C = RING_C;
    var r = 132;
    while (el.cycleArcs.firstChild) el.cycleArcs.removeChild(el.cycleArcs.firstChild);
    var offsetMs = 0;
    var gap = 5;
    for (var i = 0; i < cycle.list.length; i++) {
      var s = cycle.list[i];
      var len = (s.duration * 1000 / cycle.totalMs) * C;
      var draw = Math.max(1, len - gap);
      var circle = document.createElementNS(SVG_NS, 'circle');
      circle.setAttribute('cx', '150');
      circle.setAttribute('cy', '150');
      circle.setAttribute('r', r + '');
      circle.setAttribute('class', 'cycle-arc');
      circle.setAttribute('transform', 'rotate(-90 150 150)');
      circle.style.stroke = 'var(--' + s.kind.toLowerCase() + ')';
      circle.setAttribute('stroke-dasharray', draw + ' ' + (C - draw));
      circle.setAttribute('stroke-dashoffset', (-(offsetMs / cycle.totalMs) * C) + '');
      el.cycleArcs.appendChild(circle);
      offsetMs += s.duration * 1000;
    }
    var angle = -Math.PI / 2 + (cycle.elapsedMs / cycle.totalMs) * Math.PI * 2;
    el.cycleDot.setAttribute('cx', (150 + r * Math.cos(angle)).toFixed(2));
    el.cycleDot.setAttribute('cy', (150 + r * Math.sin(angle)).toFixed(2));
    setHidden(el.cycleRing, false);
    setHidden(el.phaseRing, true);
    renderCycleStats(cycle.list);
  }

  function renderCycleStats(list) {
    var kinds = [];
    for (var i = 0; i < list.length; i++) {
      var k = list[i].kind;
      if (kinds.indexOf(k) < 0) kinds.push(k);
    }
    // keep the order prepare, work, rest no matter what the round looks like
    kinds.sort(function (a, b) { return E.KINDS.indexOf(a) - E.KINDS.indexOf(b); });
    var shown = kinds.filter(function (k) { return k !== 'setRest'; });
    if (!shown.length) shown = kinds;
    el.cycleStats.innerHTML = '';
    shown.slice(0, 2).forEach(function (kind) {
      var dur = 0;
      for (var j = 0; j < list.length; j++) if (list[j].kind === kind) dur = list[j].duration;
      var box = document.createElement('div');
      box.className = 'cs';
      box.setAttribute('data-kind', kind);
      var val = document.createElement('span');
      val.className = 'cs-val';
      val.textContent = E.formatTime(dur * 1000);
      var lab = document.createElement('span');
      lab.className = 'cs-label';
      lab.textContent = phaseLabel(kind);
      box.appendChild(val);
      box.appendChild(lab);
      el.cycleStats.appendChild(box);
    });
    setHidden(el.cycleStats, false);
  }

  var scheduleKey = null;
  var scheduleActiveGroup = -1;
  var scheduleRows = [];
  var scheduleSegEls = [];

  /* One row per rep (round); prepare and set rests get their own rows. */
  function scheduleGroups(segments, plan) {
    var groups = [];
    var cur = null;
    for (var i = 0; i < segments.length; i++) {
      var seg = segments[i];
      var key;
      if (seg.kind === 'work' || seg.kind === 'rest') key = 'r|' + seg.set + '|' + seg.round;
      else if (seg.kind === 'prepare') key = 'p';
      else key = 'sr|' + seg.set;
      if (!cur || cur.key !== key) {
        var label, sub = '';
        if (seg.kind === 'prepare' || seg.kind === 'setRest') {
          label = phaseLabel(seg.kind);
        } else {
          label = t('round.label', { r: seg.round, n: plan.rounds });
          if (plan.sets > 1) sub = t('set.label', { s: seg.set, n: plan.sets });
        }
        cur = { key: key, label: label, sub: sub, segs: [] };
        groups.push(cur);
      }
      cur.segs.push(seg);
    }
    return groups;
  }

  function jumpToSegment(index) {
    if (!session || session.finished) return;
    var segs = session.segments;
    if (index < 0 || index >= segs.length) return;
    session.elapsed = segs[index].start;
    session.runStart = Date.now();
    session.index = -1;
    lastTickSecond = null;
    if (!session.running) {
      session.running = true;
      ensureAudio();
      requestWake();
      startLoop();
    }
    step();
    updateToggleButton();
  }

  function onChipClick(e) {
    var idx = parseInt(e.currentTarget.getAttribute('data-index'), 10);
    if (!isNaN(idx)) jumpToSegment(idx);
  }

  function updateSchedule(segments, plan, snap) {
    var key = plan.id + '|' + segments.length + '|' + segments[0].duration + '|' + segments[segments.length - 1].end + '|' + lang() + '|' + plan.rounds + '|' + plan.sets;
    if (key !== scheduleKey) {
      scheduleKey = key;
      scheduleActiveGroup = -1;
      scheduleRows = [];
      scheduleSegEls = [];
      el.scheduleStrip.innerHTML = '';
      var groups = scheduleGroups(segments, plan);
      for (var g = 0; g < groups.length; g++) {
        var grp = groups[g];
        var row = document.createElement('div');
        row.className = 'rep-row';
        row.setAttribute('data-group', g);
        var lab = document.createElement('div');
        lab.className = 'rep-label';
        var main = document.createElement('span');
        main.className = 'rep-label-main';
        main.textContent = grp.label;
        lab.appendChild(main);
        if (grp.sub) {
          var sub = document.createElement('span');
          sub.className = 'rep-label-sub';
          sub.textContent = grp.sub;
          lab.appendChild(sub);
        }
        row.appendChild(lab);
        var track = document.createElement('div');
        track.className = 'rep-track';
        for (var k = 0; k < grp.segs.length; k++) {
          var seg = grp.segs[k];
          var b = document.createElement('button');
          b.type = 'button';
          b.className = 'rep-seg';
          b.setAttribute('data-kind', seg.kind);
          b.setAttribute('data-index', seg.index);
          b.style.flexGrow = String(Math.max(1, seg.duration));
          var nm = document.createElement('span');
          nm.className = 'seg-name';
          nm.textContent = phaseLabel(seg.kind);
          var tm = document.createElement('span');
          tm.className = 'seg-time';
          tm.textContent = E.formatTime(seg.duration * 1000);
          b.appendChild(nm);
          b.appendChild(tm);
          b.addEventListener('click', onChipClick);
          track.appendChild(b);
          scheduleSegEls.push({ el: b, group: g, seg: seg });
        }
        row.appendChild(track);
        el.scheduleStrip.appendChild(row);
        scheduleRows.push(row);
      }
    }
    var idx = snap.finished ? -1 : snap.index;
    var pct = snap.finished ? 1 : (snap.totalMs ? snap.elapsedMs / snap.totalMs : 0);
    el.overallFill.style.width = Math.round(pct * 100) + '%';
    el.overallFill.style.background = snap.finished ? 'var(--done)' : 'var(--phase)';
    el.schedulePercent.textContent = Math.round(pct * 100) + '%';
    var activeGroup = -1;
    for (var s = 0; s < scheduleSegEls.length; s++) {
      var rec = scheduleSegEls[s];
      var seg = rec.seg;
      var done = snap.finished || seg.end <= snap.elapsedMs;
      var active = !snap.finished && seg.index === idx;
      rec.el.classList.toggle('done', done);
      rec.el.classList.toggle('active', active);
      if (active) {
        activeGroup = rec.group;
        var fill = seg.end > seg.start ? (snap.elapsedMs - seg.start) / (seg.end - seg.start) : 0;
        rec.el.style.setProperty('--fill', (Math.max(0, Math.min(1, fill)) * 100).toFixed(1) + '%');
      } else {
        rec.el.style.removeProperty('--fill');
      }
    }
    for (var r = 0; r < scheduleRows.length; r++) {
      scheduleRows[r].classList.toggle('done', snap.finished || (activeGroup >= 0 && r < activeGroup));
      scheduleRows[r].classList.toggle('active', r === activeGroup);
    }
    if (activeGroup >= 0 && activeGroup !== scheduleActiveGroup) {
      scheduleActiveGroup = activeGroup;
      var row = scheduleRows[activeGroup];
      if (row && el.scheduleStrip.scrollTo) {
        var padTop = parseFloat(getComputedStyle(el.scheduleStrip).paddingTop) || 0;
        var top = Math.max(0, row.offsetTop - padTop);
        try { el.scheduleStrip.scrollTo({ top: top, behavior: 'smooth' }); }
        catch (err) { el.scheduleStrip.scrollTop = top; }
      }
    }
  }

  function setHourglass(remainingFraction) {
    var f = Math.max(0, Math.min(1, remainingFraction));
    el.hourglassFill.style.height = (f * 100).toFixed(1) + '%';
  }

  function renderSnapshot(snap) {
    var plan = session.plan;
    if (snap.finished) {
      setHourglass(0);
      el.timerCard.dataset.phase = 'done';
      el.phaseBadge.textContent = phaseLabel('done');
      el.timeText.textContent = '00:00';
      el.subText.textContent = t('speak.done');
      el.roundInfo.textContent = '';
      el.nextText.textContent = '—';
      el.totalText.textContent = '00:00';
      setHidden(el.cycleRing, true);
      setHidden(el.phaseRing, false);
      setHidden(el.cycleStats, true);
      setRing(1);
      setTitle('finished');
      updateSchedule(session.segments, session.plan, snap);
      return;
    }
    var seg = snap.segment;
    setHourglass(1 - snap.progress);
    el.timerCard.dataset.phase = seg.kind;
    el.phaseBadge.textContent = phaseLabel(seg.kind);
    el.timeText.textContent = E.formatTime(snap.remainingMs);
    el.subText.textContent = phaseLabel(seg.kind);
    el.roundInfo.textContent = roundText(plan, seg);
    el.nextText.textContent = snap.next
      ? phaseLabel(snap.next.kind) + ' ' + E.formatTime(snap.next.duration * 1000)
      : t('timer.finish');
    el.totalText.textContent = E.formatTime(snap.remainingTotalMs);
    if (currentView() === 'cycle') {
      renderCycle(session.segments, snap);
    } else {
      setHidden(el.cycleRing, true);
      setHidden(el.phaseRing, false);
      setHidden(el.cycleStats, true);
      setRing(snap.progress);
    }
    updateSchedule(session.segments, plan, snap);
    setTitle('run', snap);
  }

  function renderIdle() {
    var plan = currentPlan();
    var temp = E.createSession(plan, 0);
    var segs = temp.segments;
    var snap = E.snapshot(temp, 0);
    var first = segs[0];
    var total = E.totalMs(plan);
    el.activePlanName.textContent = plan.name;
    setHourglass(1);
    el.timerCard.dataset.phase = first.kind;
    el.phaseBadge.textContent = phaseLabel(first.kind);
    el.timeText.textContent = E.formatTime(first.duration * 1000);
    el.subText.textContent = phaseLabel(first.kind);
    el.roundInfo.textContent = roundText(plan, first);
    el.nextText.textContent = segs[1]
      ? phaseLabel(segs[1].kind) + ' ' + E.formatTime(segs[1].duration * 1000)
      : t('timer.finish');
    el.totalText.textContent = E.formatTime(total);
    if (currentView() === 'cycle') {
      renderCycle(segs, snap);
    } else {
      setHidden(el.cycleRing, true);
      setHidden(el.phaseRing, false);
      setHidden(el.cycleStats, true);
      setRing(0);
    }
    updateSchedule(segs, plan, snap);
    document.title = 'T-timer';
  }

  function updateToggleButton() {
    var label;
    if (!session) label = t('controls.start');
    else if (session.finished) label = t('controls.restart');
    else if (session.running) label = t('controls.pause');
    else label = t('controls.resume');
    el.btnToggle.textContent = label;
    el.btnSkip.disabled = !session || session.finished;
    el.btnReset.disabled = !session;
    var active = !!session && !session.finished;
    var canAdjust = active || !!state.data.settings.adjustStopped;
    el.btnAdjPlusShort.disabled = !canAdjust;
    el.btnAdjPlusLong.disabled = !canAdjust;
    el.btnAdjMinusLong.disabled = !canAdjust;
    el.btnAdjMinusShort.disabled = !canAdjust;
  }

  function planSummary(plan) {
    var total = E.formatTime(E.totalMs(plan));
    var params = { prepare: plan.prepare, work: plan.work, rest: plan.rest, rounds: plan.rounds, sets: plan.sets, total: total };
    return t(plan.sets > 1 ? 'plan.summary' : 'plan.summaryOne', params);
  }

  function renderPlans() {
    el.planList.innerHTML = '';
    state.data.plans.forEach(function (plan) {
      var item = document.createElement('div');
      item.className = 'plan-item' + (plan.id === state.planId ? ' active' : '');

      var main = document.createElement('button');
      main.type = 'button';
      main.className = 'plan-main';
      var name = document.createElement('span');
      name.className = 'plan-name';
      name.textContent = plan.name;
      var meta = document.createElement('span');
      meta.className = 'plan-meta';
      meta.textContent = planSummary(plan);
      main.appendChild(name);
      main.appendChild(meta);
      main.addEventListener('click', function () { selectPlan(plan.id); });

      var edit = document.createElement('button');
      edit.type = 'button';
      edit.className = 'plan-edit';
      edit.title = t('plan.editTitle');
      edit.setAttribute('aria-label', t('plan.editTitle'));
      edit.innerHTML = '<svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path fill="currentColor" d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zm17.71-10.21a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"/></svg>';
      edit.addEventListener('click', function () { openPlanDialog(plan); });

      item.appendChild(main);
      item.appendChild(edit);
      el.planList.appendChild(item);
    });
  }

  function formatDate(iso) {
    var d = new Date(iso);
    if (isNaN(d.getTime())) return '';
    try {
      return d.toLocaleString(t('dateLocale'), { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
    } catch (e) {
      return d.toISOString().slice(0, 16).replace('T', ' ');
    }
  }

  function renderHistory() {
    el.historyList.innerHTML = '';
    if (!state.data.history.length) {
      var li = document.createElement('li');
      li.className = 'empty';
      li.textContent = t('history.empty');
      el.historyList.appendChild(li);
      return;
    }
    state.data.history.forEach(function (h) {
      var li = document.createElement('li');
      li.className = 'history-item';
      var name = document.createElement('span');
      name.className = 'history-name';
      name.textContent = h.name;
      var meta = document.createElement('span');
      meta.className = 'history-meta';
      meta.textContent = formatDate(h.endedAt || h.startedAt) + ' · ' + E.formatTime(h.seconds * 1000);
      li.appendChild(name);
      li.appendChild(meta);
      el.historyList.appendChild(li);
    });
  }

  function applyI18n() {
    document.documentElement.lang = lang() === 'zh' ? 'zh-CN' : 'en';
    var nodes = document.querySelectorAll('[data-i18n]');
    for (var i = 0; i < nodes.length; i++) {
      nodes[i].textContent = t(nodes[i].getAttribute('data-i18n'));
    }
    var rich = document.querySelectorAll('[data-i18n-html]');
    for (var r = 0; r < rich.length; r++) {
      rich[r].innerHTML = richText(t(rich[r].getAttribute('data-i18n-html')));
    }
    var titles = document.querySelectorAll('[data-i18n-title]');
    for (var j = 0; j < titles.length; j++) {
      titles[j].title = t(titles[j].getAttribute('data-i18n-title'));
    }
    var alts = document.querySelectorAll('[data-i18n-alt]');
    for (var a = 0; a < alts.length; a++) {
      alts[a].setAttribute('alt', t(alts[a].getAttribute('data-i18n-alt')));
    }
    el.pfName.placeholder = t('plan.namePlaceholder');
    el.btnLang.textContent = lang() === 'en' ? '中文' : 'EN';
    el.btnLang.title = lang() === 'en' ? '切换到中文' : 'Switch to English';
  }

  function prefersDark() {
    return !!(window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
  }

  function isDarkTheme() {
    var theme = state.data.settings.theme;
    return theme === 'dark' || (theme !== 'light' && prefersDark());
  }

  function applyTheme() {
    var theme = state.data.settings.theme;
    if (theme === 'light' || theme === 'dark') {
      document.documentElement.setAttribute('data-theme', theme);
    } else {
      document.documentElement.removeAttribute('data-theme');
    }
  }

  if (window.matchMedia) {
    var mq = window.matchMedia('(prefers-color-scheme: dark)');
    var onScheme = function () { if (state.data.settings.theme === 'auto') applyTheme(); };
    if (mq.addEventListener) mq.addEventListener('change', onScheme);
    else if (mq.addListener) mq.addListener(onScheme);
  }

  /* Countdown digits, hourglass fill and the T in the brand mark share one sand colour. */
  function applySand() {
    var sand = state.data.settings.sand;
    var root = document.documentElement;
    var custom = sand.charAt(0) === '#';
    if (custom) {
      root.setAttribute('data-sand', 'custom');
      root.style.setProperty('--sand-custom', sand);
      el.setSand.value = 'custom';
      el.setSandCustom.value = sand;
    } else {
      root.setAttribute('data-sand', sand);
      root.style.removeProperty('--sand-custom');
      el.setSand.value = sand;
    }
    setHidden(el.sandCustomField, !custom);
  }

  function syncTickUi() {
    var ts = state.data.settings.tickSeconds;
    var preset = (ts === 0 || ts === 3 || ts === 5 || ts === 10);
    el.setTick.value = preset ? String(ts) : 'custom';
    el.setTickCustom.value = String(ts > 0 ? ts : 3);
    setHidden(el.tickCustomField, preset);
  }

  function clampTick(v) {
    var n = parseInt(v, 10);
    if (!isFinite(n)) n = 3;
    return Math.max(1, Math.min(60, n));
  }

  /* Activity colours and the dial font scale live in CSS custom properties on :root. */
  function applyDial() {
    var s = state.data.settings;
    var root = document.documentElement;
    for (var i = 0; i < ACTIVITY_KINDS.length; i++) {
      root.style.setProperty('--' + ACTIVITY_KINDS[i].toLowerCase(), s.colors[ACTIVITY_KINDS[i]]);
    }
    root.style.setProperty('--dial-scale-big', String(s.dialFontBig / 100));
    root.style.setProperty('--dial-scale-small', String(s.dialFontSmall / 100));
    root.style.setProperty('--dial-scale-label', String(s.dialFontLabel / 100));
  }

  function clampDial(v, fallback) {
    var n = parseInt(v, 10);
    if (!isFinite(n)) n = (typeof fallback === 'number' && isFinite(fallback)) ? fallback : 100;
    return Math.max(70, Math.min(140, n));
  }

  var DIAL_FONTS = [['Big', 'dialFontBig', 'font.big'], ['Small', 'dialFontSmall', 'font.smallTime'], ['Label', 'dialFontLabel', 'font.label']];

  function syncDialUi() {
    var s = state.data.settings;
    el.setColorPrepare.value = s.colors.prepare;
    el.setColorWork.value = s.colors.work;
    el.setColorRest.value = s.colors.rest;
    el.setColorSetRest.value = s.colors.setRest;
    DIAL_FONTS.forEach(function (pair) {
      var v = s[pair[1]];
      var preset = (v === 85 || v === 100 || v === 115 || v === 130);
      var sel = el['setDialFont' + pair[0]];
      var inp = el['setDialFont' + pair[0] + 'Custom'];
      var fld = el['dialFont' + pair[0] + 'CustomField'];
      sel.value = preset ? String(v) : 'custom';
      inp.value = String(v);
      setHidden(fld, preset);
      sel.setAttribute('aria-label', t(pair[2]));
      inp.setAttribute('aria-label', t(pair[2]) + ' (%)');
    });
  }

  /* Landscape layout (timer left, schedule right) is used when the window is at least 900px wide,
     at least as wide as it is tall and at least 520px tall, or on a phone held sideways (short and
     wide); displayMode can force either layout. */
  var WIDE_MQ = window.matchMedia ? window.matchMedia('(min-width: 900px) and (min-aspect-ratio: 1/1) and (min-height: 520px)') : null;
  var SHORT_LAND_MQ = window.matchMedia ? window.matchMedia('(max-height: 560px) and (orientation: landscape) and (max-width: 899px)') : null;

  function applyLayout() {
    var mode = state.data.settings.displayMode;
    var wide = WIDE_MQ ? WIDE_MQ.matches : (window.innerWidth >= 900 && window.innerWidth >= window.innerHeight && window.innerHeight >= 520);
    var shortLand = SHORT_LAND_MQ ? SHORT_LAND_MQ.matches : (window.innerWidth > window.innerHeight && window.innerHeight < 560 && window.innerWidth < 900);
    var side = mode === 'landscape' || (mode !== 'portrait' && (wide || shortLand));
    document.documentElement.setAttribute('data-layout', side ? 'side' : 'below');
  }

  function applyDisplay() {
    var s = state.data.settings;
    setHidden(el.timeText, !s.showCountdown);
    setHidden(el.metaRow, !s.showMeta);
    setHidden(el.scheduleSection, !s.showSchedule);
    setHidden(el.hourglass, !s.hourglass);
    var root = document.documentElement;
    root.setAttribute('data-schedule', s.showSchedule ? '1' : '0');
    root.setAttribute('data-display', s.displayMode);
    applyLayout();
  }

  /* The +/- buttons under the stats row use the short and long durations from the exercise preference. */
  function syncStepUi() {
    var s = state.data.settings;
    el.setPrefShort.value = String(s.stepShort);
    el.setPrefLong.value = String(s.stepLong);
    el.btnAdjPlusShort.textContent = '+' + s.stepShort + 's';
    el.btnAdjPlusLong.textContent = '+' + s.stepLong + 's';
    el.btnAdjMinusLong.textContent = '-' + s.stepLong + 's';
    el.btnAdjMinusShort.textContent = '-' + s.stepShort + 's';
    el.adjustRow.setAttribute('aria-label', t('adjust.group'));
    el.btnAdjPlusShort.setAttribute('aria-label', t('adjust.add', { s: s.stepShort }));
    el.btnAdjPlusLong.setAttribute('aria-label', t('adjust.add', { s: s.stepLong }));
    el.btnAdjMinusLong.setAttribute('aria-label', t('adjust.sub', { s: s.stepLong }));
    el.btnAdjMinusShort.setAttribute('aria-label', t('adjust.sub', { s: s.stepShort }));
  }

  /* The cue style and countdown pickers only matter while the master sound switch is on. */
  function syncAudioUi() {
    var s = state.data.settings;
    el.setCueMode.value = s.cueMode;
    el.setCueMode.disabled = !s.sound;
    el.setTick.disabled = !s.sound;
    el.setTickCustom.disabled = !s.sound;
    el.setVolume.value = String(s.volume);
    el.setVolume.disabled = !s.sound;
    el.setVolume.style.setProperty('--vol', s.volume + '%');
    el.volumeVal.textContent = s.volume + '%';
    el.setVolume.setAttribute('aria-label', t('settings.volume'));
    var groups = document.querySelectorAll('.audio-options, .audio-only');
    for (var i = 0; i < groups.length; i++) groups[i].classList.toggle('off', !s.sound);
  }

  function syncSettingsInputs() {
    var s = state.data.settings;
    el.setSound.checked = s.sound;
    el.setVibrate.checked = s.vibrate;
    el.setButtonTones.checked = s.buttonTones;
    el.setActivityCues.checked = s.activityCues;
    el.setAdjustStopped.checked = s.adjustStopped;
    el.setAwake.checked = s.awake;
    el.setShowCountdown.checked = s.showCountdown;
    el.setShowMeta.checked = s.showMeta;
    el.setShowSchedule.checked = s.showSchedule;
    el.setHourglass.checked = s.hourglass;
    applySand();
    syncTickUi();
    syncStepUi();
    syncAudioUi();
    applyDial();
    syncDialUi();
    applyDisplay();
    el.setDisplayMode.value = s.displayMode;
    el.setLang.value = s.lang;
    el.setTheme.value = s.theme;
  }

  function renderAll() {
    renderPlans();
    renderHistory();
    syncSettingsInputs();
    if (session && !session.finished) {
      renderSnapshot(E.snapshot(session, Date.now()));
      updateToggleButton();
    } else if (session && session.finished) {
      renderSnapshot(E.snapshot(session, Date.now()));
      updateToggleButton();
    } else {
      renderIdle();
      updateToggleButton();
    }
  }

  function refreshLanguage() {
    scheduleKey = null;
    applyI18n();
    renderAll();
  }

  /* ---------------- toast ---------------- */

  var toastTimer = null;

  function toast(msg, isError) {
    el.toast.textContent = msg;
    el.toast.style.background = isError ? '#b91c1c' : '#111827';
    el.toast.classList.add('show');
    if (toastTimer) clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { el.toast.classList.remove('show'); }, isError ? 3200 : 1800);
  }

  /* ---------------- plan dialog ---------------- */

  var editingPlanId = null;

  function readPlanForm() {
    var raw = {
      name: el.pfName.value,
      prepare: el.pfPrepare.value,
      work: el.pfWork.value,
      rest: el.pfRest.value,
      rounds: el.pfRounds.value,
      sets: el.pfSets.value,
      setRest: el.pfSetRest.value
    };
    return E.normalizePlan(raw, editingPlanId || undefined);
  }

  function updatePlanTotalHint() {
    var plan = readPlanForm();
    el.pfTotal.textContent = t('plan.total', { time: E.formatTime(E.totalMs(plan)) });
  }

  function openPlanDialog(plan) {
    editingPlanId = plan ? plan.id : null;
    el.planDlgTitle.textContent = t(plan ? 'plan.editTitle' : 'plan.newTitle');
    var p = plan || E.normalizePlan({ name: '', prepare: 10, work: 30, rest: 15, rounds: 5, sets: 1, setRest: 60 });
    el.pfName.value = plan ? p.name : '';
    el.pfPrepare.value = p.prepare;
    el.pfWork.value = p.work;
    el.pfRest.value = p.rest;
    el.pfRounds.value = p.rounds;
    el.pfSets.value = p.sets;
    el.pfSetRest.value = p.setRest;
    el.btnDeletePlan.disabled = !plan || state.data.plans.length <= 1;
    updatePlanTotalHint();
    if (typeof el.dlgPlan.showModal === 'function') el.dlgPlan.showModal();
    else el.dlgPlan.setAttribute('open', '');
    el.pfName.focus();
    el.pfName.select();
  }

  function closeDialog(dlg) {
    if (typeof dlg.close === 'function') dlg.close();
    else dlg.removeAttribute('open');
  }

  function savePlanFromDialog() {
    var plan = readPlanForm();
    if (!el.pfName.value.trim()) plan.name = t('plan.untitled');
    if (editingPlanId) {
      for (var i = 0; i < state.data.plans.length; i++) {
        if (state.data.plans[i].id === editingPlanId) {
          plan.id = editingPlanId;
          state.data.plans[i] = plan;
          break;
        }
      }
    } else {
      plan.id = E.newId('p');
      state.data.plans.push(plan);
    }
    state.planId = plan.id;
    saveData();
    closeDialog(el.dlgPlan);
    resetTimer();
    renderPlans();
    renderIdle();
    updateToggleButton();
    toast(t('toast.saved'));
  }

  function deleteEditingPlan() {
    if (!editingPlanId || state.data.plans.length <= 1) return;
    var target = null;
    for (var i = 0; i < state.data.plans.length; i++) {
      if (state.data.plans[i].id === editingPlanId) { target = state.data.plans[i]; break; }
    }
    if (!target) return;
    if (!window.confirm(t('confirm.deletePlan', { name: target.name }))) return;
    state.data.plans = state.data.plans.filter(function (p) { return p.id !== editingPlanId; });
    if (state.planId === editingPlanId) state.planId = state.data.plans[0].id;
    saveData();
    closeDialog(el.dlgPlan);
    resetTimer();
    renderPlans();
    renderIdle();
    updateToggleButton();
    toast(t('toast.deleted'));
  }

  /* ---------------- backup ---------------- */

  function pad2(n) { return n < 10 ? '0' + n : '' + n; }

  function exportStamp() {
    var d = new Date();
    return d.getFullYear() + pad2(d.getMonth() + 1) + pad2(d.getDate()) + '-' + pad2(d.getHours()) + pad2(d.getMinutes());
  }

  function exportBackup() {
    var payload = {
      app: APP_ID,
      version: 1,
      exportedAt: new Date().toISOString(),
      data: {
        settings: state.data.settings,
        plans: state.data.plans,
        history: state.data.history
      }
    };
    var blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = 't-timer-backup-' + exportStamp() + '.json';
    document.body.appendChild(a);
    a.click();
    a.remove();
    setTimeout(function () { URL.revokeObjectURL(url); }, 1500);
    toast(t('toast.exported'));
  }

  function parseBackup(text) {
    var obj;
    try { obj = JSON.parse(text); } catch (e) { throw new Error(t('err.notJson')); }
    if (!obj || typeof obj !== 'object' || obj.app !== APP_ID) throw new Error(t('err.notBackup'));
    var data = obj.data;
    if (!data || typeof data !== 'object' || !Array.isArray(data.plans)) throw new Error(t('err.notBackup'));
    var plans = uniquePlans(data.plans);
    if (!plans.length) throw new Error(t('err.noPlans'));
    return {
      exportedAt: typeof obj.exportedAt === 'string' ? obj.exportedAt : '',
      settings: data.settings && typeof data.settings === 'object' ? sanitizeSettings(data.settings) : null,
      plans: plans,
      history: sanitizeHistory(data.history)
    };
  }

  var pendingImport = null;

  function showImportPreview(parsed) {
    pendingImport = parsed;
    el.importSummary.textContent = t('data.preview', {
      plans: parsed.plans.length,
      sessions: parsed.history.length,
      date: parsed.exportedAt ? formatDate(parsed.exportedAt) : '—'
    });
    el.importBox.hidden = false;
  }

  function applyImport(mode) {
    if (!pendingImport) return;
    var parsed = pendingImport;
    if (mode === 'replace') {
      if (!window.confirm(t('confirm.replace'))) return;
      if (parsed.settings) state.data.settings = parsed.settings;
      state.data.plans = parsed.plans;
      state.data.history = parsed.history;
      state.planId = state.data.plans[0].id;
      applyTheme();
      syncSettingsInputs();
      applyI18n();
    } else {
      var ids = {};
      state.data.plans.forEach(function (p) { ids[p.id] = true; });
      parsed.plans.forEach(function (p) {
        var copy = E.normalizePlan(p);
        if (ids[copy.id]) copy.id = E.newId('p');
        ids[copy.id] = true;
        state.data.plans.push(copy);
      });
      var have = {};
      state.data.history.forEach(function (h) { have[h.id] = true; });
      parsed.history.forEach(function (h) {
        if (!have[h.id]) {
          have[h.id] = true;
          state.data.history.push(h);
        }
      });
      state.data.history.sort(function (a, b) {
        return String(b.endedAt || b.startedAt).localeCompare(String(a.endedAt || a.startedAt));
      });
      if (state.data.history.length > HISTORY_LIMIT) state.data.history.length = HISTORY_LIMIT;
    }
    pendingImport = null;
    el.importBox.hidden = true;
    el.fileImport.value = '';
    saveData();
    resetTimer();
    renderAll();
    renderDataStats();
    toast(t('toast.imported'));
  }

  function renderDataStats() {
    el.dataStats.textContent = t('data.stats', { plans: state.data.plans.length, sessions: state.data.history.length });
  }

  function eraseAll() {
    if (!window.confirm(t('confirm.erase'))) return;
    state.data.plans = defaultPlans(lang());
    state.data.history = [];
    state.planId = state.data.plans[0].id;
    saveData();
    resetTimer();
    renderAll();
    renderDataStats();
    toast(t('toast.erased'));
  }

  /* ---------------- events ---------------- */

  function setView(view) {
    if (view !== 'cycle') view = 'phase';
    if (state.data.settings.view === view) return;
    state.data.settings.view = view;
    saveData();
    applyView();
    if (session && !session.finished) renderSnapshot(E.snapshot(session, Date.now()));
    else if (session && session.finished) renderSnapshot(E.snapshot(session, Date.now()));
    else renderIdle();
  }

  el.viewPhase.addEventListener('click', function () { setView('phase'); });
  el.viewCycle.addEventListener('click', function () { setView('cycle'); });

  el.btnToggle.addEventListener('click', toggleTimer);
  el.btnSkip.addEventListener('click', skipSegment);
  el.btnReset.addEventListener('click', resetTimer);
  el.btnAdjPlusShort.addEventListener('click', function () { adjustTime(state.data.settings.stepShort); });
  el.btnAdjPlusLong.addEventListener('click', function () { adjustTime(state.data.settings.stepLong); });
  el.btnAdjMinusLong.addEventListener('click', function () { adjustTime(-state.data.settings.stepLong); });
  el.btnAdjMinusShort.addEventListener('click', function () { adjustTime(-state.data.settings.stepShort); });

  el.btnLang.addEventListener('click', function () {
    state.data.settings.lang = lang() === 'en' ? 'zh' : 'en';
    saveData();
    refreshLanguage();
    renderDataStats();
  });

  el.btnTheme.addEventListener('click', function () {
    var dark = document.documentElement.getAttribute('data-theme') === 'dark' ||
      (state.data.settings.theme === 'auto' && window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches);
    state.data.settings.theme = dark ? 'light' : 'dark';
    applyTheme();
    syncSettingsInputs();
    saveData();
  });

  el.btnSettings.addEventListener('click', function () {
    syncSettingsInputs();
    if (typeof el.dlgSettings.showModal === 'function') el.dlgSettings.showModal();
    else el.dlgSettings.setAttribute('open', '');
  });

  el.btnPlans.addEventListener('click', function () {
    renderPlans();
    renderHistory();
    if (typeof el.dlgPlans.showModal === 'function') el.dlgPlans.showModal();
    else el.dlgPlans.setAttribute('open', '');
  });

  el.btnHelp.addEventListener('click', function () {
    if (typeof el.dlgHelp.showModal === 'function') el.dlgHelp.showModal();
    else el.dlgHelp.setAttribute('open', '');
  });

  el.btnData.addEventListener('click', function () {
    pendingImport = null;
    el.importBox.hidden = true;
    el.fileImport.value = '';
    renderDataStats();
    if (typeof el.dlgData.showModal === 'function') el.dlgData.showModal();
    else el.dlgData.setAttribute('open', '');
  });

  el.btnNewPlan.addEventListener('click', function () { openPlanDialog(null); });

  el.planForm.addEventListener('submit', function (e) {
    e.preventDefault();
    savePlanFromDialog();
  });

  el.btnDeletePlan.addEventListener('click', deleteEditingPlan);

  [['pfPrepare'], ['pfWork'], ['pfRest'], ['pfRounds'], ['pfSets'], ['pfSetRest']].forEach(function (pair) {
    el[pair[0]].addEventListener('input', updatePlanTotalHint);
  });

  document.querySelectorAll('[data-close]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var dlg = $(btn.getAttribute('data-close'));
      if (dlg) closeDialog(dlg);
    });
  });

  [el.dlgPlan, el.dlgPlans, el.dlgSettings, el.dlgHelp, el.dlgData].forEach(function (dlg) {
    dlg.addEventListener('click', function (e) {
      if (e.target === dlg) closeDialog(dlg);
    });
  });

  function bindSetting(checkbox, key, after) {
    checkbox.addEventListener('change', function () {
      state.data.settings[key] = checkbox.checked;
      saveData();
      if (after) after();
    });
  }

  bindSetting(el.setSound, 'sound', syncAudioUi);
  el.setVolume.addEventListener('input', function () {
    var v = parseInt(el.setVolume.value, 10);
    if (!isFinite(v)) v = 100;
    state.data.settings.volume = Math.max(0, Math.min(100, v));
    el.setVolume.style.setProperty('--vol', state.data.settings.volume + '%');
    el.volumeVal.textContent = state.data.settings.volume + '%';
    saveData();
  });
  bindSetting(el.setVibrate, 'vibrate');
  bindSetting(el.setButtonTones, 'buttonTones');
  bindSetting(el.setActivityCues, 'activityCues');
  bindSetting(el.setAdjustStopped, 'adjustStopped', updateToggleButton);
  bindSetting(el.setShowCountdown, 'showCountdown', applyDisplay);
  bindSetting(el.setShowMeta, 'showMeta', applyDisplay);
  bindSetting(el.setShowSchedule, 'showSchedule', applyDisplay);
  bindSetting(el.setHourglass, 'hourglass', applyDisplay);
  el.setCueMode.addEventListener('change', function () {
    var v = el.setCueMode.value;
    state.data.settings.cueMode = CUE_MODES.indexOf(v) !== -1 ? v : 'tone';
    syncAudioUi();
    saveData();
    if (state.data.settings.sound) {
      if (phaseVoice() || countdownVoice()) speak(t('speak.work')); else cue('work');
    }
  });
  [['setPrefShort', 'stepShort', 10], ['setPrefLong', 'stepLong', 30]].forEach(function (triple) {
    var input = el[triple[0]];
    input.addEventListener('input', function () {
      if (input.value === '') return;
      state.data.settings[triple[1]] = clampStep(input.value, triple[2]);
      syncStepUi();
      saveData();
    });
    input.addEventListener('change', function () {
      state.data.settings[triple[1]] = clampStep(input.value, triple[2]);
      syncStepUi();
      saveData();
    });
  });
  el.setDisplayMode.addEventListener('change', function () {
    var v = el.setDisplayMode.value;
    state.data.settings.displayMode = DISPLAY_MODES.indexOf(v) !== -1 ? v : 'auto';
    applyDisplay();
    saveData();
  });
  [WIDE_MQ, SHORT_LAND_MQ].forEach(function (mq) {
    if (!mq) return;
    if (mq.addEventListener) mq.addEventListener('change', applyLayout);
    else if (mq.addListener) mq.addListener(applyLayout);
  });
  el.setSand.addEventListener('change', function () {
    var v = el.setSand.value;
    if (v === 'custom') {
      var hex = el.setSandCustom.value;
      state.data.settings.sand = /^#[0-9a-fA-F]{6}$/.test(hex) ? hex.toLowerCase() : '#f5c04a';
    } else {
      state.data.settings.sand = cleanSand(v);
    }
    applySand();
    saveData();
  });
  el.setSandCustom.addEventListener('input', function () {
    if (!/^#[0-9a-fA-F]{6}$/.test(el.setSandCustom.value)) return;
    state.data.settings.sand = el.setSandCustom.value.toLowerCase();
    applySand();
    saveData();
  });
  [['setColorPrepare', 'prepare'], ['setColorWork', 'work'], ['setColorRest', 'rest'], ['setColorSetRest', 'setRest']].forEach(function (pair) {
    var input = el[pair[0]];
    input.addEventListener('input', function () {
      if (!/^#[0-9a-fA-F]{6}$/.test(input.value)) return;
      state.data.settings.colors[pair[1]] = input.value.toLowerCase();
      applyDial();
      saveData();
    });
  });
  el.btnResetColors.addEventListener('click', function () {
    state.data.settings.colors = cleanColors(null);
    applyDial();
    syncDialUi();
    saveData();
  });
  function onDialFontPick(e) {
    var name = e.target.id.replace('setDialFont', '');
    var key = 'dialFont' + name;
    var sel = el['setDialFont' + name];
    var inp = el['setDialFont' + name + 'Custom'];
    var fld = el['dialFont' + name + 'CustomField'];
    var v = sel.value;
    if (v === 'custom') {
      state.data.settings[key] = clampDial(inp.value);
      setHidden(fld, false);
      inp.value = String(state.data.settings[key]);
    } else {
      state.data.settings[key] = clampDial(v);
      setHidden(fld, true);
    }
    applyDial();
    saveData();
  }
  DIAL_FONTS.forEach(function (pair) {
    var sel = el['setDialFont' + pair[0]];
    var inp = el['setDialFont' + pair[0] + 'Custom'];
    sel.addEventListener('change', onDialFontPick);
    inp.addEventListener('input', function () {
      if (inp.value === '') return;
      state.data.settings[pair[1]] = clampDial(inp.value);
      applyDial();
      saveData();
    });
    inp.addEventListener('change', function () {
      state.data.settings[pair[1]] = clampDial(inp.value);
      inp.value = String(state.data.settings[pair[1]]);
      applyDial();
      saveData();
    });
  });
  el.setTick.addEventListener('change', function () {
    var v = el.setTick.value;
    if (v === 'custom') {
      state.data.settings.tickSeconds = clampTick(el.setTickCustom.value);
      setHidden(el.tickCustomField, false);
      el.setTickCustom.value = String(state.data.settings.tickSeconds);
    } else {
      state.data.settings.tickSeconds = parseInt(v, 10) || 0;
      setHidden(el.tickCustomField, true);
    }
    saveData();
  });
  el.setTickCustom.addEventListener('input', function () {
    if (el.setTickCustom.value === '') return;
    state.data.settings.tickSeconds = clampTick(el.setTickCustom.value);
    saveData();
  });
  el.setTickCustom.addEventListener('change', function () {
    state.data.settings.tickSeconds = clampTick(el.setTickCustom.value);
    el.setTickCustom.value = String(state.data.settings.tickSeconds);
    saveData();
  });
  bindSetting(el.setAwake, 'awake', function () {
    if (!state.data.settings.awake) releaseWake();
    else if (session && session.running) requestWake();
  });

  el.setLang.addEventListener('change', function () {
    state.data.settings.lang = el.setLang.value === 'zh' ? 'zh' : 'en';
    saveData();
    refreshLanguage();
    renderDataStats();
  });

  el.setTheme.addEventListener('change', function () {
    state.data.settings.theme = el.setTheme.value;
    applyTheme();
    saveData();
  });

  el.btnExport.addEventListener('click', exportBackup);

  el.btnImport.addEventListener('click', function () { el.fileImport.click(); });

  el.fileImport.addEventListener('change', function () {
    var file = el.fileImport.files && el.fileImport.files[0];
    if (!file) return;
    if (typeof file.text === 'function') {
      file.text().then(function (text) {
        try {
          showImportPreview(parseBackup(text));
        } catch (err) {
          pendingImport = null;
          el.importBox.hidden = true;
          el.fileImport.value = '';
          toast(err && err.message ? err.message : t('err.read'), true);
        }
      }).catch(function () {
        toast(t('err.read'), true);
      });
    } else {
      var reader = new FileReader();
      reader.onload = function () {
        try {
          showImportPreview(parseBackup(String(reader.result)));
        } catch (err) {
          toast(err && err.message ? err.message : t('err.read'), true);
        }
      };
      reader.onerror = function () { toast(t('err.read'), true); };
      reader.readAsText(file);
    }
  });

  el.btnImportReplace.addEventListener('click', function () { applyImport('replace'); });
  el.btnImportMerge.addEventListener('click', function () { applyImport('merge'); });
  el.btnImportCancel.addEventListener('click', function () {
    pendingImport = null;
    el.importBox.hidden = true;
    el.fileImport.value = '';
  });

  el.btnErase.addEventListener('click', eraseAll);

  el.btnClearHistory.addEventListener('click', function () {
    if (!state.data.history.length) return;
    if (!window.confirm(t('confirm.clearHistory'))) return;
    state.data.history = [];
    saveData();
    renderHistory();
    renderDataStats();
    toast(t('toast.historyCleared'));
  });

  document.addEventListener('keydown', function (e) {
    var tag = e.target && e.target.tagName ? e.target.tagName.toUpperCase() : '';
    if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;
    if (el.dlgPlan.open || el.dlgPlans.open || el.dlgSettings.open || el.dlgHelp.open || el.dlgData.open) return;
    if (e.ctrlKey || e.metaKey || e.altKey) return;
    if (e.code === 'Space') {
      e.preventDefault();
      toggleTimer();
    } else if (e.key === 's' || e.key === 'S') {
      skipSegment();
    } else if (e.key === 'r' || e.key === 'R') {
      resetTimer();
    } else if (e.key === 'v' || e.key === 'V') {
      setView(currentView() === 'phase' ? 'cycle' : 'phase');
    }
  });

  document.addEventListener('visibilitychange', function () {
    if (document.visibilityState === 'visible' && session && session.running) {
      requestWake();
      step();
    }
  });

  /* ---------------- boot ---------------- */

  applyTheme();
  applyI18n();
  applyView();
  renderPlans();
  renderHistory();
  syncSettingsInputs();
  renderIdle();
  updateToggleButton();

  if ('serviceWorker' in navigator && location.protocol.indexOf('http') === 0) {
    window.addEventListener('load', function () {
      navigator.serviceWorker.register('sw.js').catch(function () {});
    });
  }
})();
