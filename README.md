# T-timer

**English** | [简体中文](#简体中文)

A modern interval timer for HIIT, Tabata and circuit training — as an offline web app (PWA) and a native Android app, built from the same engine and the same JSON backup format.

- Web app (GitHub Pages): https://qtgt.github.io/T-timer/
- Android APK: see the [Releases](../../releases) page

The ring is split into three coloured phases — get ready, work, rest — and a bold **T** separates them. The T stays inside the ring's outer circle, and the countdown in the middle shares its colour with the T.

## Features

**Timer**
- Plan: get ready, work, rest, rounds, sets and rest between sets. Total time is shown while editing.
- Five starter plans: Tabata 20/10, HIIT 40/20, bodyweight squats (4 rounds × 2 sets), plank, Pomodoro.
- Two views of the dial:
  - **Phase** — one arc for the current segment.
  - **Round** — the whole rep at once: every work/rest block is its own coloured arc with a marker travelling around the circle, plus the durations of the rep in the middle.
- The countdown digits are drawn in the live phase colour, and the T in the app logo is rendered in the same colour.
- **Schedule** below the dial: one row per rep, with that rep's activities inside as proportional coloured blocks. The current rep is pinned to the top of the list automatically; tap any block to jump straight to it. An overall progress bar and percentage sit above the rows.
- Controls: start / pause / resume, skip, reset, restart. On the web: `Space` start or pause, `S` skip, `R` reset, `V` switch view.
- Cues: sound (phase tones and a tick in the last 3 seconds), vibration, spoken prompts (system text-to-speech), and keep-screen-on while running.
- Finishing a session records it in the history (last 100 sessions).

**Plans & settings**
- Plans live in their own sheet, behind the timer: create, edit, delete, switch. Switching while a session is active asks first.
- Display options in Settings let you show or hide the countdown digits, the "Next / Total left" row and the schedule below the dial.
- English and Simplified Chinese, English by default. Light, dark or system theme.

**Backup**
- Export a plain JSON backup and import it on the web app or the Android app — the formats are identical and interchangeable.
- Import previews what the file contains, then either **merges** (adds plans, renaming id clashes, appends unseen sessions) or **replaces** the current data.
- Erase all data restores the starter plans and keeps your preferences.

## Backup format

```json
{
  "app": "T-timer",
  "version": 1,
  "exportedAt": "2026-12-31T12:00:00.000Z",
  "data": {
    "settings": {
      "sound": true, "voice": false, "vibrate": true, "tick": true, "awake": true,
      "showCountdown": true, "showMeta": true, "showSchedule": true,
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

## Web app

Pure HTML, CSS and JavaScript — no build step and no dependencies.

```bash
# from the repository root
python -m http.server 8123
# open http://127.0.0.1:8123/
```

- State is stored in `localStorage` under `t-timer.data.v1`.
- `manifest.webmanifest` + `sw.js` make it installable and usable offline; the service worker only registers over http(s).
- Layout adapts from small phones (ring and schedule scale to the viewport, landscape phones switch to a compact side-by-side layout) up to desktop widths.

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
- The dial is drawn on a Compose `Canvas`; the schedule is a rep-grouped list that scrolls the current rep to the top; the app logo is drawn in-app with the T tinted in the live phase colour.
- Sound cues use `ToneGenerator`, prompts use `TextToSpeech`, haptics use `Vibrator` / `VibrationEffect`, and the screen stays on via `FLAG_KEEP_SCREEN_ON` while running.

## Project layout

```
index.html  style.css  app.js  engine.js      web app
manifest.webmanifest  sw.js  .nojekyll        PWA / Pages
icons/                                        icon.svg, icon-light.svg, PNGs (192/512)
android/                                      Gradle project
  app/src/main/kotlin/com/qtgt/ttimer/
    Engine.kt  I18n.kt  Json.kt  Store.kt  Controller.kt  MainActivity.kt
    ui/Theme.kt  ui/Widgets.kt  ui/TimerScreen.kt  ui/PlansUi.kt  ui/SettingsUi.kt
  app/src/test/kotlin/com/qtgt/ttimer/        EngineTest.kt  StoreTest.kt
LICENSE
```

## Icon

A dark or light rounded tile holding a circular timer ring cut into three phase arcs — purple for get ready, orange for work, blue for rest — by a white (dark tile) or navy (light tile) T. The three ends of the T stop at the ring's outer edge instead of sticking out. The light variant is used when the page or app is in a light theme.

## License

MIT — see [LICENSE](LICENSE).

---

## 简体中文

面向 HIIT、Tabata 和循环训练的现代间歇计时器：离线网页应用（PWA）与原生 Android 应用，共用同一套计时引擎和同一种 JSON 备份格式。

- 网页版（GitHub Pages）：https://qtgt.github.io/T-timer/
- Android APK：见 [Releases](../../releases) 页面

圆环被粗体的 **T** 分成准备、训练、休息三段颜色；T 的三端收在圆环外沿以内，中间的倒计时与 T 使用同一种颜色。

### 功能

**计时**
- 方案：准备、训练、休息、轮数、组数、组间休息；编辑时实时显示总时长。
- 内置五个方案：Tabata 20/10、HIIT 40/20、深蹲（4 轮 × 2 组）、平板支撑、番茄钟。
- 表盘两种视图：
  - **单段**：只显示当前阶段的进度弧。
  - **整轮**：一整个 rep 一起显示，每个训练/休息块各占一段彩色圆弧，圆点沿圆环移动，中间显示本轮各阶段时长。
- 倒计时数字使用当前阶段的颜色，应用左上角图标的 T 也同步为同一种颜色。
- 表盘下方是**安排**：每个 rep 一行，行内按比例展示该 rep 的活动色块；当前 rep 会自动滚动置顶；点击任意色块可直接跳转；上方有总进度条与百分比。
- 控制：开始/暂停/继续、跳过、重置、再来一次。网页版快捷键：`空格` 开始或暂停、`S` 跳过、`R` 重置、`V` 切换视图。
- 提示：提示音（阶段音与最后 3 秒滴答）、震动、语音口令（系统 TTS）、运行时保持屏幕常亮。
- 完整做完一次训练会写入记录（最多保留 100 条）。

**方案与设置**
- 方案放在独立的后台弹层：新建、编辑、删除、切换；计时进行中切换会先确认。
- 设置里可调整界面显示：圆环中间的倒计时、下一段/总剩余、表盘下方的进度安排，均可单独显示或隐藏。
- 支持 English 与简体中文，默认英文；主题可选浅色、深色或跟随系统。

**备份**
- 导出普通 JSON 备份，网页版与 Android 版格式完全一致，可互相导入。
- 导入时先预览内容，再选择**合并**（追加方案、id 冲突自动改名、补充未见过的记录）或**替换**现有数据。
- 清空全部数据会恢复初始方案并保留偏好设置。

备份文件结构见上方 JSON 示例（时间单位为秒；未知字段忽略，缺失字段取默认值，`app` 不是 `T-timer` 的文件会被拒绝）。

### 网页版

纯 HTML + CSS + JavaScript，无构建步骤、无第三方依赖。

```bash
python -m http.server 8123
# 打开 http://127.0.0.1:8123/
```

数据保存在 `localStorage` 的 `t-timer.data.v1`；`manifest.webmanifest` 与 `sw.js` 让它可以安装并离线使用（Service Worker 仅在 http(s) 下注册）；布局会自动适配小屏手机、横屏与桌面宽度。

### Android 版

Kotlin + Jetpack Compose，`minSdk 24`、`targetSdk 36`、JDK 17。

```bash
cd android
./gradlew :app:testDebugUnitTest :app:assembleDebug --offline
# APK：android/app/build/outputs/apk/debug/app-debug.apk
```

- `Engine.kt` 对应 `engine.js`，`Store.kt` 负责本地数据与备份，均有 JVM 单元测试。
- 本地数据存为应用私有目录下的 JSON；导出/导入使用系统文件选择器。
- 表盘用 Compose `Canvas` 绘制；安排按 rep 分行并把当前 rep 滚到顶部；应用内图标由 Canvas 绘制，T 使用当前阶段颜色。
- 提示音用 `ToneGenerator`，语音用 `TextToSpeech`，震动用 `Vibrator`/`VibrationEffect`，运行时常亮用 `FLAG_KEEP_SCREEN_ON`。

### 图标

深色或浅色圆角底板，圆形计时环被 T 切成三段——紫色准备、橙色训练、蓝色休息——T 在深色底板上为白色、浅色底板上为深蓝。T 的三端都停在圆环外沿，不出头；页面或应用处于浅色主题时使用浅色版本。

### 许可

MIT，见 [LICENSE](LICENSE)。
