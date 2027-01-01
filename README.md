# T-timer

Offline interval timer for HIIT, Tabata, circuit training and Pomodoro. Available as a web app (PWA) and an Android app; both share the same plans and JSON backup format.

面向 HIIT、Tabata、循环训练和番茄钟的离线间歇计时器：提供网页版（PWA）与 Android 版，方案、记录与 JSON 备份互通。

**English** | [简体中文](#简体中文)

- Web app: https://qtgt.github.io/T-timer/
- Android APK: see [Releases](../../releases)

## Screenshots

| Phone (portrait) | Tablet (landscape) |
| --- | --- |
| ![T-timer on a phone](help/help-phone.webp) | ![T-timer on a tablet](help/help-tablet.webp) |

<table>
<tr><th>Dark theme</th><th>Edit plan</th><th>Settings (English)</th><th>设置（中文）</th></tr>
<tr>
<td><img src="help/help-dark.png" width="180" height="404" alt="T-timer in dark theme"></td>
<td><img src="help/help-plan.png" width="180" height="404" alt="Edit plan sheet"></td>
<td><img src="help/help-settings-en.png" width="180" height="404" alt="Settings in English"></td>
<td><img src="help/help-settings-zh.png" width="180" height="404" alt="中文设置页"></td>
</tr>
</table>

## Features

- Custom plans (prepare, work, rest, rounds, sets, set rest) plus five starter plans: Tabata 20/10, HIIT 40/20, squats, plank, Pomodoro.
- Two dial views (single segment / full round) and a progress schedule; tap a block to jump to it.
- Start / pause / skip / reset / restart, and +10s / +30s / -30s / -10s buttons to adjust the current activity.
- Sound or voice cues, countdown cue, vibration, keep screen on; light / dark theme; English and Simplified Chinese.
- Web shortcuts: `Space` start/pause, `S` skip, `R` reset, `V` switch view.
- JSON export / import (merge or replace) between web and Android; history keeps the last 100 sessions.

## Web app

Pure HTML, CSS and JavaScript — no build step or dependencies.

```bash
python -m http.server 8123
# open http://127.0.0.1:8123/
```

Data is stored in `localStorage`; `manifest.webmanifest` and `sw.js` enable install and offline use.

## Android app

Kotlin + Jetpack Compose, `minSdk 24`, `targetSdk 36`, JDK 17.

```bash
cd android
# create local.properties with sdk.dir=... (not committed)
./gradlew :app:testDebugUnitTest :app:assembleDebug --offline
# APK: android/app/build/outputs/apk/debug/app-debug.apk
```

The timer engine and backup format match the web app.

## Backup format

One JSON file with `settings`, `plans` and `history` (times in seconds). Unknown fields are ignored, missing fields fall back to defaults, and files whose `app` is not `T-timer` are rejected.

```json
{
  "app": "T-timer",
  "version": 1,
  "exportedAt": "2026-12-31T12:00:00.000Z",
  "data": {
    "settings": { "sound": true, "cueMode": "tone", "lang": "en", "theme": "auto", "view": "phase" },
    "plans": [{ "id": "p1", "name": "Tabata", "prepare": 10, "work": 20, "rest": 10, "rounds": 8, "sets": 1, "setRest": 60 }],
    "history": [{ "id": "h1", "planId": "p1", "name": "Tabata", "startedAt": "2026-12-31T11:56:00.000Z", "endedAt": "2026-12-31T12:00:00.000Z", "seconds": 240 }]
  }
}
```

## License

GPL-3.0-or-later. See [LICENSE](LICENSE).

---

## 简体中文

- 网页版：https://qtgt.github.io/T-timer/
- Android APK：见 [Releases](../../releases)

界面截图见上方。

功能：自定义方案（准备、训练、休息、轮数、组数、组间休息）及 5 个内置方案；单段 / 整轮两种表盘视图与进度安排；开始 / 暂停 / 跳过 / 重置、±10s / ±30s 临时调时；提示音或语音、倒计时提示、震动、屏幕常亮；浅色 / 深色主题，中英双语；JSON 导出导入（合并或替换），保留最近 100 条记录。网页端快捷键：`空格` 开始/暂停、`S` 跳过、`R` 重置、`V` 切换视图。

网页版为纯 HTML/CSS/JS，无需构建，在仓库根目录运行 `python -m http.server 8123` 后打开 http://127.0.0.1:8123/ ；数据保存在 `localStorage`，可安装并离线使用。

Android 版为 Kotlin + Jetpack Compose（minSdk 24、targetSdk 36、JDK 17）；在 `android/local.properties` 配置 `sdk.dir` 后运行 `./gradlew :app:testDebugUnitTest :app:assembleDebug --offline`，APK 输出在 `android/app/build/outputs/apk/debug/app-debug.apk`。

备份为单个 JSON 文件，含 `settings`、`plans`、`history`（时间单位秒）；未知字段忽略，缺失字段取默认值，`app` 非 `T-timer` 的文件会被拒绝。采用 GPL-3.0-or-later 许可证，见 [LICENSE](LICENSE)。
