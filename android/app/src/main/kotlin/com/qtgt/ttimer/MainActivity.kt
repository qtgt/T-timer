/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.qtgt.ttimer.ui.TimerApp
import com.qtgt.ttimer.ui.resolveDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val controller = AppGraph.controller(applicationContext)
        setContent {
            val dark = resolveDark(controller.data.settings.theme, isSystemInDarkTheme())
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            val keepOn = controller.isRunning && controller.data.settings.awake
            DisposableEffect(keepOn) {
                if (keepOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                onDispose { }
            }
            DisposableEffect(Unit) {
                controller.onForeground()
                onDispose { controller.onBackground() }
            }
            TimerApp(controller)
        }
    }
}
