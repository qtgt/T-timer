# T-timer

**English** | [简体中文](#简体中文)

A modern interval timer for HIIT, Tabata and circuit training — as an offline web app (PWA) and a native Android app, built from the same engine and the same JSON backup format.

- Web app (GitHub Pages): https://qtgt.github.io/T-timer/
- Android APK: see the [Releases](../../releases) page

The ring is split into three coloured phases — get ready, work, rest — and a bold **T** separates them. The T stays inside the ring's outer circle. Inside the dial, an hourglass fill drains downward as each segment runs out; the hourglass and the T of the app logo share one dedicated sand colour, separate from the phase colours of the ring. All text inside the dial is drawn in the colour of the activity it belongs to, and the dial has just three text sizes: the big time, the small time and the activity text.

## Screenshots

| Phone (portrait) | Tablet (landscape) |
| --- | --- |
| ![T-timer on a phone in portrait layout](help/help-phone.webp) | ![T-timer on a tablet in landscape layout](help/help-tablet.webp) |
| The schedule sits below the dial. | The schedule sits on the right, at the height of the timer card. |

## Features

**Timer**
- Plan: get ready, work, rest, rounds, sets and rest between sets. Total time is shown while editing.
- Five starter plans: Tabata 20/10, HIIT 40/20, bodyweight squats (4 rounds × 2 sets), plank, Pomodoro.
- Two views of the dial:
  - **Phase** — one arc for the current segment; the big countdown and the activity name under it use the current activity's colour.
  - **Round** — the whole rep at once: every work/rest block is its own coloured arc with a marker travelling around the circle, and the middle lists the rep's activities — small time and activity name per activity, each pair in that activity's own colour — above the big time and its activity name, which follow the current activity's colour.
- Hourglass: the dial face inside the ring is a soft fill that drains downward with the remaining time of the current segment. It uses its own sand colour — Sand, Slate, Mint, Rose or a custom colour — and the T in the app logo is drawn in that same colour. The ring keeps the three phase colours, and the dial text takes the activity colours.
- **Schedule**: one row per rep, with that rep's activities inside as proportional coloured blocks. The current rep is pinned to the top of the list automatically; tap any block to jump straight to it. An overall progress bar and percentage sit above the rows. A **Display mode** setting decides where the schedule goes: *Auto* (default) uses two columns — timer card on the left, schedule on the right at the same height — when the window is at least 900 px wide, at least as wide as it is tall and at least 520 px tall, and keeps the schedule below the dial otherwise; *Landscape (narrow)* always uses the two-column layout (compactly on narrow screens); *Portrait (wide)* always keeps the schedule below the dial.
- Controls: start / pause / resume, skip, reset, restart. On the web: `Space` start or pause, `S` skip, `R` reset, `V` switch view.
- Time adjust buttons: four buttons sit under the Next / Total left row — `+10s`, `+30s`, `-30s`, `-10s` by default — and add time to or remove time from the current activity (extending or shortening it shifts everything after it, and Total left follows). Removing at least as much as the current activity has left skips straight to the next one. They match the height of Reset / Skip and take the current activity colour. While a session is running or paused they adjust the current activity; with the **Adjust when paused or stopped** switch on (the default) they also work before a session has started and after it has finished — pressing one then prepares a paused run and adjusts the first activity of the upcoming run (Reset returns to the plan unchanged). Turn the switch off to keep the buttons disabled until a session is running or paused. The two durations come from the exercise preference below. Each press of these buttons — like Pause / Resume / Reset — plays a short feedback tone while Sound is on; Start and Skip already play the phase cue.
- Sound & cues: one master **Sound** switch and a **Volume** slider (0–100 %, default 100 %) that scales every tone, countdown tick and spoken voice together; vibration is not affected. A **Cue style** dropdown decides which channel carries what. Two switches under Sound control individual sounds on their own: **Button tones** (the short blips when pressing the time adjust buttons, Pause / Resume and Reset) and **Activity cue** (the tone or voice announcing each activity change, e.g. "Rest"); both follow the master Sound switch, while vibration for activity changes stays on the separate **Vibration** switch:
  - *All tones* — phase changes and the countdown are tones.
  - *All voice (with 3-2-1)* — phase changes and the countdown are spoken.
  - *Phases by voice, countdown by tone* — spoken phase changes, tick tones for the countdown.
  - *Phases by tone, countdown by voice* — tones for phase changes, spoken countdown.
  The **Countdown cue** dropdown sets how many seconds before the end the countdown starts: Off, 3, 5, 10 seconds or a custom 1–60 seconds. **Vibration** is a separate switch, and **Keep screen on while running** keeps the device awake.
- **Exercise preference** sits right under Cue style: its **Short duration** and **Long duration** (seconds, 1–600, default 10 and 30) are the amounts the four time adjust buttons add or remove, so the buttons read `+10s +30s -30s -10s` by default and follow any change. **Adjust when paused or stopped** (on by default) lets the buttons work when nothing is running, adjusting the first activity of the upcoming run.
- Finishing a session records it in the history (last 100 sessions).

**Plans & settings**
- Plans live in their own sheet, behind the timer: create, edit, delete, switch. Switching while a session is active asks first.
- Settings are grouped from top to bottom: **Basic** (language, theme, keep screen on, display mode), **Sound & cues** (sound, vibration, button tones, activity cue, volume, cue style, exercise preference, countdown cue), **On screen** (countdown digits, "Next / Total left" row, schedule panel), **Customise** (hourglass fill and colour, activity colours, dial font sizes), and finally **Help & data** (How to use, Backup & restore).
- Dropdowns follow one pattern: Off, a few presets, then Custom — the countdown cue offers Off / 3 / 5 / 10 seconds / custom seconds, the hourglass colour offers Sand / Slate / Mint / Rose / custom colour, and each of the three dial font sizes offers Small / Standard / Large / Extra large / custom percent (70–140 %).
- **Activity colours**: the colours of Get ready, Work, Rest and Set rest are editable; they recolour the ring, badges, buttons, cycle arcs, schedule blocks and the dial text together, and "Reset colours" restores the defaults.
- **Dial font sizes**: the three text sizes inside the dial — **Big time** (the countdown digits), **Small time** (the activity durations in Round view) and **Activity text** (the activity names under the times and the hint text) — are set separately, each with its own presets or a custom 70–140 %. Text is sized against the dial itself, so even the largest settings stay inside the ring.
- **Help & data**: **How to use** opens a help sheet that starts with an **At a glance** gallery — the phone portrait and tablet landscape layouts shown above — followed by coloured highlights and a short **Key terms** glossary — what a rep, round, set, set rest, prepare, work, rest and the two views mean — followed by sections on the dial, schedule, adjusting time, sound & cues, display options, backup and the GPL-3.0 licence notice. **Backup & restore** opens export, import and erase. The help text uses the activity colours (prepare purple, work orange, rest blue, set rest green) and the sand colour for the words they describe. On desktop, under the shortcut hint sits a small credit line — `© 2026 qtgt · Free software under GPL-3.0-or-later · Source code` — linking to the author, the licence and the repository.
- English and Simplified Chinese, English by default. Light, dark or system theme.

**Backup & restore**
- Export a plain JSON backup and import it on the web app or the Android app — the formats are identical and interchangeable.
- Import previews what the file contains, then either **merges** (adds plans, renaming id clashes, appends unseen sessions) or **replaces** the current data.
- Erase all data restores the starter plans and keeps your preferences.
- The screen that holds export, import and erase is called **Backup & restore** on both platforms.

## Backup format

```json
{
  "app": "T-timer",
  "version": 1,
  "exportedAt": "2026-12-31T12:00:00.000Z",
  "data": {
    "settings": {
      "sound": true, "cueMode": "tone", "vibrate": true, "buttonTones": true, "activityCues": true, "volume": 100, "tickSeconds": 3, "awake": true,
      "showCountdown": true, "showMeta": true, "showSchedule": true,
      "hourglass": true, "sand": "sand",
      "colors": { "prepare": "#8b5cf6", "work": "#f97316", "rest": "#0ea5e9", "setRest": "#10b981" },
      "dialFontBig": 100, "dialFontSmall": 100, "dialFontLabel": 100, "displayMode": "auto", "stepShort": 10, "stepLong": 30, "adjustStopped": true,
      "lang": "en", "theme": "auto", "view": "phase"
    },
    "plans": [
      { "id": "p1", "name": "Tabata", "prepare": 10, "work": 20, "rest": 10, "rounds": 8, "sets": 1, "setRest": 60 }
    ],
    "history": [
      { "id": "h1", "planId": "p1", "name": "Tabata", "startedAt": "2026-12-31T11:56:00.000Z", "endedAt": "2026-12-31T12:00:00.000Z", "seconds": 240 }
    ]
  }
}
```

Times are in seconds. Unknown fields are ignored, missing fields fall back to defaults, and a file whose `app` is not `T-timer` is rejected.

- `sound` is the master audio switch; `cueMode` is one of `tone`, `voice`, `voiceCues`, `toneCues`.
- `volume` is the audio volume in percent (0–100, default 100); it scales tones, countdown ticks and speech, while vibration stays unaffected.
- `buttonTones` switches the button feedback blips on or off, and `activityCues` switches the activity-change cues (tone or voice) on or off; both default to `true` and still require `sound` to be on.
- `tickSeconds` is the countdown cue window (0 = off, otherwise 1–60).
- `sand` is `sand`, `slate`, `mint`, `rose` or a `#rrggbb` custom colour.
- `colors` holds the activity colours as `#rrggbb` (missing or invalid entries fall back to the defaults above).
- `dialFontBig`, `dialFontSmall` and `dialFontLabel` are the three dial text sizes in percent (70–140, 100 = standard) for the big time, the small time and the activity text. Older backups with a single `dialFont` seed all three from that value.
- `stepShort` and `stepLong` are the short and long durations in seconds (1–600, defaults 10 and 30) used by the time adjust buttons on the timer card.
- `adjustStopped` lets those buttons also work before a run starts and after it finishes (default `true`), adjusting the first activity of the upcoming run.
- `displayMode` is `auto`, `landscape` or `portrait` (see Display mode above).
- Backups from earlier versions that stored `sound` / `voice` as two separate switches, a boolean `tick` or a single `dialFont` are still accepted: `voice: true` becomes `cueMode: "voiceCues"`, `tick: true/false` becomes `tickSeconds: 3/0`, and `dialFont` is copied into `dialFontBig`, `dialFontSmall` and `dialFontLabel`. An older `wideSchedule: "below"` becomes `displayMode: "portrait"`; any other old value becomes `auto`.

## Web app

Pure HTML, CSS and JavaScript — no build step and no dependencies.

```bash
# from the repository root
python -m http.server 8123
# open http://127.0.0.1:8123/
```

- State is stored in `localStorage` under `t-timer.data.v1`.
- `manifest.webmanifest` + `sw.js` make it installable and usable offline; the service worker only registers over http(s).
- Layout adapts from small phones up to desktop widths. With the default *Auto* display mode the stage turns into two columns — timer card on the left, schedule on the right at matching height — when the window is at least 900 px wide, at least as wide as it is tall and at least 520 px tall, and also when a phone is held sideways (landscape, under 560 px tall and under 900 px wide), where the two columns switch to a compact variant; *Landscape (narrow)* forces the two-column layout (with the same compact variant under 900 px) and *Portrait (wide)* forces a single column with the schedule below the dial. With the schedule panel hidden the stage is always a single column.
- On phones and narrow windows (under 900 px) the single-column stage fills the viewport height: the schedule panel stretches into the leftover space instead of leaving blank space at the bottom, and the keyboard hotkey hint is hidden. When the screen is short the layout senses the height and shrinks — the dial follows the viewport height, paddings and gaps tighten, and the schedule keeps a compact scrolling list — so the timer card and the schedule stay together on one screen (e.g. 390×844, 375×667 and 320×568 all fit without page scrolling).

## Android app

Kotlin + Jetpack Compose, `minSdk 24`, `targetSdk 36`, JDK 17.

```bash
cd android
# local.properties with sdk.dir=... is needed (not committed)
./gradlew :app:testDebugUnitTest :app:assembleDebug --offline
# APK: android/app/build/outputs/apk/debug/app-debug.apk
```

- Same engine (`Engine.kt` mirrors `engine.js`) and the same data/backup layer (`Store.kt`), covered by JVM unit tests (`app/src/test/kotlin/com/qtgt/ttimer`).
- State is saved as JSON in the app's files directory; export/import uses the system file picker (Storage Access Framework).
- The dial is drawn on a Compose `Canvas`; the schedule is a rep-grouped list that scrolls the current rep to the top; the app logo is drawn in-app with the T tinted in the hourglass colour.
- Sound cues use `ToneGenerator`, prompts use `TextToSpeech`, haptics use `Vibrator` / `VibrationEffect`, and the screen stays on via `FLAG_KEEP_SCREEN_ON` while running.

## Project layout

```
index.html  style.css  app.js  engine.js      web app
manifest.webmanifest  sw.js  .nojekyll        PWA / Pages
icons/                                        icon.svg, icon-light.svg, PNGs (192/512)
help/                                         help-phone.webp, help-tablet.webp (screenshots, web help gallery)
android/                                      Gradle project
  app/src/main/kotlin/com/qtgt/ttimer/
    Engine.kt  I18n.kt  Json.kt  Store.kt  Controller.kt  MainActivity.kt
    ui/Theme.kt  ui/Widgets.kt  ui/TimerScreen.kt  ui/PlansUi.kt  ui/SettingsUi.kt  ui/HelpUi.kt
  app/src/main/res/drawable-nodpi/            help_phone.webp, help_tablet.webp (same screenshots for Android)
  app/src/test/kotlin/com/qtgt/ttimer/        EngineTest.kt  StoreTest.kt
LICENSE
```

## Icon

A dark or light rounded tile holding a circular timer ring cut into three phase arcs — purple for get ready, orange for work, blue for rest — by a white (dark tile) or navy (light tile) T. The three ends of the T stop at the ring's outer edge instead of sticking out. The light variant is used when the page or app is in a light theme. Inside the running app, the T of the logo is tinted with the same sand colour as the hourglass.

### Words we use

To keep the interface consistent, both the web app and the Android app use the same terms:

| Concept | English | 简体中文 |
| --- | --- | --- |
| The whole circular timer face (ring + interior) | dial | 表盘 |
| The coloured circular band | ring | 圆环 |
| The fill inside the dial that drains downward | hourglass | 沙漏 |
| The rep-by-rep progress list (below the dial, or on the right in landscape display mode) | schedule | 安排 |
| Where the schedule sits: Auto, two columns, or below the dial | display mode | 显示模式 |
| The two-column layout (timer card left, schedule right) | Landscape (narrow) | 横屏（窄屏） |
| The single-column layout (schedule below the dial) | Portrait (wide) | 竖屏（宽屏） |
| The colours of get ready, work, rest and set rest | activity colours | 活动类型颜色 |
| The three text sizes in the dial: big time, small time, activity text | dial font sizes | 表盘字号 |
| Overall loudness of tones, ticks and voice | volume | 音量 |
| One work block plus the rest that follows it | rep | rep（次） |
| How many reps a set repeats (e.g. 8 rounds) | round | 轮 |
| A group of rounds, separated by a longer break | set | 组 |
| The longer break between two sets | set rest | 组间休息 |
| One activity or stage: prepare, work, rest or set rest | activity / phase | 活动 / 阶段 |
| The help sheet behind How to use | help / How to use | 使用说明 |
| The settings group holding How to use and Backup & restore | Help & data | 帮助与数据 |
| The settings group holding sound, vibration, volume and cues | Sound & cues | 声音与提示 |
| The glossary of workout words in the help sheet | Key terms | 术语速查 |
| The seconds before a phase ends when the countdown plays | countdown cue | 倒计时提示 |
| Which channel (tones or voice) carries phase changes and the countdown | cue style | 提示方式 |
| Short and long amounts used by the +/− buttons on the timer card | exercise preference (short / long duration) | 运动偏好（短时长 / 长时长） |
| The four +/− buttons under Next / Total left | time adjust buttons | 时长调整按钮 |
| Short blips when pressing the timer buttons | button tones | 按钮提示音 |
| Tone or voice announcing each activity change | activity cue | 活动提示音 |
| Saved workout template | plan | 方案 |
| Finished workout record | history | 记录 |
| Export / import / erase screen | Backup & restore | 备份与还原 |
| The two dial views | Phase / Round | 单段 / 整轮 |

## License

T-timer © 2026 [qtgt](https://github.com/qtgt). Licensed under the **GNU General Public License v3.0 or later (GPL-3.0-or-later)** — a strong copyleft licence: anyone who distributes a modified version must release its source under the same licence. See [LICENSE](LICENSE) for the full terms.

---

## 简体中文

面向 HIIT、Tabata 和循环训练的现代间歇计时器：离线网页应用（PWA）与原生 Android 应用，共用同一套计时引擎和同一种 JSON 备份格式。

- 网页版（GitHub Pages）：https://qtgt.github.io/T-timer/
- Android APK：见 [Releases](../../releases) 页面

圆环被粗体的 **T** 分成准备、训练、休息三段颜色，T 的三端收在圆环外沿以内。表盘内部有一层随当前阶段剩余时间向下退去的沙漏填充，沙漏和图标里的 T 共用一种单独的沙色，与圆环的阶段颜色区分开。表盘里的文字都使用对应活动的颜色，并且只有三种字号：大时间、小时间和活动文字。

### 界面截图

| 手机（竖屏） | 平板（横屏） |
| --- | --- |
| ![手机竖屏下的 T-timer 界面](help/help-phone.webp) | ![平板横屏下的 T-timer 界面](help/help-tablet.webp) |
| 安排在表盘下方。 | 安排在右侧，与计时卡片等高。 |

### 功能

**计时**
- 方案：准备、训练、休息、轮数、组数、组间休息；编辑时实时显示总时长。
- 内置五个方案：Tabata 20/10、HIIT 40/20、深蹲（4 轮 × 2 组）、平板支撑、番茄钟。
- 表盘两种视图：
  - **单段**：只显示当前阶段的进度弧；大时间和下方的活动名称都使用当前活动的颜色。
  - **整轮**：一整个 rep 一起显示，每个训练/休息块各占一段彩色圆弧，圆点沿圆环移动；中间上方逐个列出本轮各活动的“小时间 + 活动名称”，每一对用该活动自己的颜色，下方的大时间及其活动名称则跟随当前活动的颜色。
- 沙漏：圆环内部的表盘是一层柔和的填充，随当前阶段剩余时间向下退去。它使用单独的沙色（沙金、雾灰、薄荷、玫瑰四选一，也可自定义颜色），应用左上角图标的 T 也使用同一种沙色；圆环仍保持三个阶段颜色，表盘文字使用活动颜色。
- **安排**：每个 rep 一行，行内按比例展示该 rep 的活动色块；当前 rep 会自动滚动置顶；点击任意色块可直接跳转；上方有总进度条与百分比。**显示模式**决定安排的位置：*自动*（默认）在窗口至少 900 px 宽、宽度不小于高度且高度至少 520 px 时变为两栏——计时卡片在左、安排在右且两者等高，否则安排在表盘下方；*横屏（窄屏）*始终使用两栏布局（窄屏下自动收紧间距）；*竖屏（宽屏）*始终单栏、安排在表盘下方。
- 控制：开始/暂停/继续、跳过、重置、再来一次。网页版快捷键：`空格` 开始或暂停、`S` 跳过、`R` 重置、`V` 切换视图。
- 时长调整按钮：“下一段 / 总剩余”下方有四个按钮，默认 `+10s`、`+30s`、`-30s`、`-10s`，用于增加或减少当前活动的时间（延长或缩短当前活动，后续活动与总剩余随之顺移）。减少量大于或等于当前活动剩余时长时，直接跳到下一段活动。按钮与“重置 / 跳过”等高，并使用当前活动的颜色突出显示。未开始或已结束时，只要**暂停或停止时也可调整**开关打开（默认打开），按钮同样可用：按下后会准备一次暂停中的计时并调整即将开始的首个活动，重置即可回到原方案；关闭该开关后，按钮仅在计时运行或暂停时可用。两个时长值来自“运动偏好”。在声音开启时，按下这四个按钮（以及暂停 / 继续、重置）会播放短促的反馈提示音；开始与跳过本身就会播放阶段提示。
- 提示：最上面是总**声音**开关和**音量**滑块（0–100 %，默认 100 %），音量统一调节所有提示音、倒计时滴答和语音的大小，震动不受影响。下面的**提示方式**下拉决定阶段切换和倒计时分别由哪个通道承担。声音下面还有两个独立开关：**按钮提示音**（按下时长调整按钮、暂停 / 继续、重置时的短促提示音）和**活动提示音**（每次活动切换时的提示音或语音，例如“休息”）；两者都受总声音开关控制，而活动切换的震动仍由单独的**震动**开关控制：
  - *全提示音*：阶段切换与倒计时都用提示音。
  - *全语音（含 3、2、1）*：阶段切换与倒计时都用语音。
  - *活动语音 + 倒计时提示音*：阶段切换用语音，倒计时用滴答提示音。
  - *活动提示音 + 倒计时语音*：阶段切换用提示音，倒计时用语音报数。
  **倒计时提示**下拉决定结束前几秒开始倒计时：关闭、3 秒、5 秒、10 秒或自定义 1–60 秒。**震动**是单独的开关；**运行时保持屏幕常亮**单独控制屏幕。
- **运动偏好**紧跟在“提示方式”下方：其中的**短时长**和**长时长**（秒，1–600，默认 10 和 30）就是四个时长调整按钮每次增减的秒数，所以默认按钮显示为 `+10s +30s -30s -10s`，修改后按钮文字随之更新。**暂停或停止时也可调整**（默认打开）让按钮在未运行或已结束时也能按，用来调整即将开始的首个活动。
- 完整做完一次训练会写入记录（最多保留 100 条）。

**方案与设置**
- 方案放在独立的后台弹层：新建、编辑、删除、切换；计时进行中切换会先确认。
- 设置从上到下依次分组：**基本**（语言、主题、运行时保持屏幕常亮、显示模式）、**声音与提示**（声音、震动、按钮提示音、活动提示音、音量、提示方式、运动偏好、倒计时提示）、**界面显示**（表盘中间的倒计时、下一段/总剩余、安排进度条）、**自定义**（表盘沙漏及颜色、活动类型颜色、表盘字号），最后是**帮助与数据**（使用说明、备份与还原）。
- 下拉选项遵循同一套形式：关闭、几个预设、再加自定义——倒计时提示是 关闭 / 3 秒 / 5 秒 / 10 秒 / 自定义秒数，沙漏颜色是 沙金 / 雾灰 / 薄荷 / 玫瑰 / 自定义颜色，三项表盘字号各自都是 小 / 标准 / 大 / 特大 / 自定义比例（70–140 %）。
- **活动类型颜色**：准备、训练、休息、组间休息四种颜色都可修改，圆环、徽标、按钮、整轮圆弧、安排色块和表盘文字会一起换色；“恢复默认颜色”可一键还原。
- **表盘字号**：表盘里的三种字号——**大时间**（倒计时数字）、**小时间**（整轮视图里的活动时长）和**活动文字**（时间下方的活动名称与提示文字）——可以分别设置，每项都有自己的预设和 70–140 % 自定义比例。文字都按表盘自身尺寸计算，调到最大也不会溢出圆环。
- **帮助与数据**：**使用说明**打开说明弹层，开头是**界面一览**——即上方手机竖屏与平板横屏两张示意图——接着是彩色高亮和一小段术语速查——解释 rep、轮、组、组间休息、准备、训练、休息和两种视图——后面依次是表盘、安排、临时增减时长、声音与提示、显示与外观、备份与还原和 GPL-3.0 许可说明。**备份与还原**打开导出、导入和清空。说明文字用活动颜色（准备紫、训练橙、休息蓝、组间休息绿）和沙色标出对应的词。桌面端在快捷键提示下方有一行版权说明——`© 2026 qtgt · 自由软件，采用 GPL-3.0-or-later 传染性开源协议 · 源代码`——分别链接到作者、许可条款和仓库。
- 支持 English 与简体中文，默认英文；主题可选浅色、深色或跟随系统。

**备份与还原**
- 导出普通 JSON 备份，网页版与 Android 版格式完全一致，可互相导入。
- 导入时先预览内容，再选择**合并**（追加方案、id 冲突自动改名、补充未见过的记录）或**替换**现有数据。
- 清空全部数据会恢复初始方案并保留偏好设置。
- 网页版与 Android 版中承载导出、导入、清空的页面统一叫“备份与还原”。

备份文件结构见上方 JSON 示例（时间单位为秒；未知字段忽略，缺失字段取默认值，`app` 不是 `T-timer` 的文件会被拒绝）。`sound` 是总声音开关，`cueMode` 取 `tone` / `voice` / `voiceCues` / `toneCues`；`volume` 为音量百分比（0–100，默认 100），统一调节提示音、倒计时滴答和语音，不影响震动；`buttonTones` 单独开关按钮提示音，`activityCues` 单独开关活动切换提示音（提示音或语音），两者默认 `true`，且仍需 `sound` 打开；`tickSeconds` 为倒计时提示窗口（0 为关闭，其余 1–60）；`sand` 为 `sand` / `slate` / `mint` / `rose` 或 `#rrggbb` 自定义色；`colors` 存四种活动类型颜色的 `#rrggbb`（缺失或非法时回退默认值）；`dialFontBig`、`dialFontSmall`、`dialFontLabel` 分别为大时间、小时间、活动文字的字号比例（70–140，100 为标准），旧备份里的单个 `dialFont` 会同时作为三者的初始值；`displayMode` 取 `auto` / `landscape` / `portrait`（含义见上文“显示模式”）；`stepShort` / `stepLong` 为时长调整按钮使用的短时长与长时长（秒，1–600，默认 10 与 30）；`adjustStopped` 控制按钮在未开始或已结束时是否也可用（默认 `true`），此时调整的是即将开始的首个活动。旧版本把 `sound` / `voice` 存成两个独立开关、`tick` 存成布尔值或只存一个 `dialFont` 的备份仍可导入：`voice: true` 转为 `cueMode: "voiceCues"`，`tick: true/false` 转为 `tickSeconds: 3/0`，`dialFont` 会复制到 `dialFontBig`、`dialFontSmall` 和 `dialFontLabel`；旧的 `wideSchedule: "below"` 转为 `displayMode: "portrait"`，其余旧值转为 `auto`。

用词约定：整个圆形计时面叫**表盘**，彩色圆环带叫**圆环**，表盘内向下退去的填充叫**沙漏**，按 rep 分行的进度列表叫**安排**（单栏时在表盘下方，横屏显示模式下在右侧），决定安排位置的设置叫**显示模式**（自动 / 横屏（窄屏）/ 竖屏（宽屏）），准备/训练/休息/组间休息的颜色叫**活动类型颜色**，表盘内三种文字（大时间、小时间、活动文字）的大小叫**表盘字号**，提示音、滴答和语音的整体响度叫**音量**，一个训练块加随后的休息叫 **rep（次）**，一组里重复多少个 rep 叫**轮**，若干轮合起来叫**组**，两组之间较长的休息叫**组间休息**，准备/训练/休息/组间休息各自是一段**活动（阶段）**，打开说明弹层的按钮叫**使用说明**，放使用说明和备份还原的分组叫**帮助与数据**，放声音、震动、音量与提示设置的分组叫**声音与提示**，说明弹层里的术语表叫**术语速查**，结束前几秒开始响的提示叫**倒计时提示**，阶段切换与倒计时由提示音还是语音承担叫**提示方式**，时长调整按钮每次增减的短、长秒数叫**运动偏好**（短时长 / 长时长），表盘下方四个增减按钮叫**时长调整按钮**，按下计时按钮时的短促提示音叫**按钮提示音**，每次活动切换时的提示音或语音叫**活动提示音**，训练模板叫**方案**，完成后的记录叫**记录**，导出/导入/清空所在的页面叫**备份与还原**，两种表盘视图叫**单段**与**整轮**。

### 网页版

纯 HTML + CSS + JavaScript，无构建步骤、无第三方依赖。

```bash
python -m http.server 8123
# 打开 http://127.0.0.1:8123/
```

数据保存在 `localStorage` 的 `t-timer.data.v1`；`manifest.webmanifest` 与 `sw.js` 让它可以安装并离线使用（Service Worker 仅在 http(s) 下注册）；布局会自动适配小屏手机与桌面宽度：默认的*自动*显示模式在窗口至少 900 px 宽、宽度不小于高度且高度至少 520 px 时，主区域变为两栏——计时卡片在左、安排在右且等高；手机横过来时（高度不足 560 px 且宽度不足 900 px 的横向屏幕）也自动使用两栏的紧凑样式；*横屏（窄屏）*强制两栏（屏幕宽度不足 900 px 时使用紧凑样式）；*竖屏（宽屏）*强制单栏、安排在表盘下方；关闭安排进度条时始终为单栏。宽度不足 900 px 时，单栏的主区域会占满视口高度：安排面板自动伸展填满剩余空间，底部不再留白，键盘快捷键提示会隐藏；屏幕较矮时会感知高度并适当收紧——表盘随视口高度缩小、内边距与间距压缩、安排保持紧凑的滚动列表，让计时卡片与安排尽量同屏显示（如 390×844、375×667、320×568 均可整屏放下而不需要滚动页面）。

### Android 版

Kotlin + Jetpack Compose，`minSdk 24`、`targetSdk 36`、JDK 17。

```bash
cd android
./gradlew :app:testDebugUnitTest :app:assembleDebug --offline
# APK：android/app/build/outputs/apk/debug/app-debug.apk
```

- `Engine.kt` 对应 `engine.js`，`Store.kt` 负责本地数据与备份，均有 JVM 单元测试。
- 本地数据存为应用私有目录下的 JSON；导出/导入使用系统文件选择器。
- 表盘用 Compose `Canvas` 绘制；安排按 rep 分行并把当前 rep 滚到顶部；应用内图标由 Canvas 绘制，T 使用沙漏颜色。
- 提示音用 `ToneGenerator`，语音用 `TextToSpeech`，震动用 `Vibrator`/`VibrationEffect`，运行时常亮用 `FLAG_KEEP_SCREEN_ON`。

### 图标

深色或浅色圆角底板，圆形计时环被 T 切成三段——紫色准备、橙色训练、蓝色休息——T 在深色底板上为白色、浅色底板上为深蓝。T 的三端都停在圆环外沿，不出头；页面或应用处于浅色主题时使用浅色版本。应用运行时的左上角图标里，T 会换成与沙漏相同的沙色。

### 许可

T-timer © 2026 [qtgt](https://github.com/qtgt)，采用 **GNU 通用公共许可证第 3 版或更高版本（GPL-3.0-or-later）**——强传染性开源协议：任何人分发修改后的版本，都必须以相同协议公开源代码。完整条款见 [LICENSE](LICENSE)。
