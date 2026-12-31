package com.qtgt.ttimer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qtgt.ttimer.Backup
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.TimerController

@Composable
fun SettingsSheet(controller: TimerController, onClose: () -> Unit, onOpenData: () -> Unit) {
    val c = colors
    val lang = controller.lang
    val s = controller.data.settings
    Sheet(I18n.t(lang, "settings.title"), onClose) {
        ToggleRow(I18n.t(lang, "settings.sound"), s.sound) { v -> controller.updateSettings { it.copy(sound = v) } }
        ToggleRow(I18n.t(lang, "settings.voice"), s.voice) { v -> controller.updateSettings { it.copy(voice = v) } }
        ToggleRow(I18n.t(lang, "settings.vibrate"), s.vibrate) { v -> controller.updateSettings { it.copy(vibrate = v) } }
        ToggleRow(I18n.t(lang, "settings.tick"), s.tick) { v -> controller.updateSettings { it.copy(tick = v) } }
        ToggleRow(I18n.t(lang, "settings.awake"), s.awake) { v -> controller.updateSettings { it.copy(awake = v) } }
        Spacer(Modifier.height(10.dp))
        SectionLabel(I18n.t(lang, "settings.display"))
        Spacer(Modifier.height(4.dp))
        ToggleRow(I18n.t(lang, "settings.showCountdown"), s.showCountdown) { v -> controller.updateSettings { it.copy(showCountdown = v) } }
        ToggleRow(I18n.t(lang, "settings.showMeta"), s.showMeta) { v -> controller.updateSettings { it.copy(showMeta = v) } }
        ToggleRow(I18n.t(lang, "settings.showSchedule"), s.showSchedule) { v -> controller.updateSettings { it.copy(showSchedule = v) } }
        ToggleRow(I18n.t(lang, "settings.hourglass"), s.hourglass) { v -> controller.updateSettings { it.copy(hourglass = v) } }
        Spacer(Modifier.height(12.dp))
        SectionLabel(I18n.t(lang, "settings.sand"))
        Spacer(Modifier.height(8.dp))
        PillSwitch(
            listOf("sand", "slate", "mint", "rose").map { it to I18n.t(lang, "sand.$it") },
            s.sand
        ) { v -> controller.updateSettings { it.copy(sand = v) } }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = c.line)
        Spacer(Modifier.height(14.dp))
        SectionLabel(I18n.t(lang, "settings.language"))
        Spacer(Modifier.height(8.dp))
        PillSwitch(
            listOf("en" to "English", "zh" to "中文"),
            if (s.lang == "zh") "zh" else "en"
        ) { v -> controller.updateSettings { it.copy(lang = v) } }
        Spacer(Modifier.height(16.dp))
        SectionLabel(I18n.t(lang, "settings.theme"))
        Spacer(Modifier.height(8.dp))
        PillSwitch(
            listOf(
                "auto" to I18n.t(lang, "settings.themeAuto"),
                "light" to I18n.t(lang, "settings.themeLight"),
                "dark" to I18n.t(lang, "settings.themeDark")
            ),
            s.theme
        ) { v -> controller.updateSettings { it.copy(theme = v) } }
        Spacer(Modifier.height(20.dp))
        Btn(I18n.t(lang, "data.open"), onClick = onOpenData, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun DataSheet(
    controller: TimerController,
    preview: Backup?,
    errorKey: String?,
    onClose: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onApplyImport: (String) -> Unit,
    onDismissPreview: () -> Unit,
    onErase: () -> Unit
) {
    val c = colors
    val lang = controller.lang
    val data = controller.data
    var confirmErase by remember { mutableStateOf(false) }

    Sheet(I18n.t(lang, "data.title"), onClose) {
        Text(
            I18n.t(lang, "data.stats", "plans" to data.plans.size, "sessions" to data.history.size),
            color = c.muted, fontSize = 13.sp
        )
        Spacer(Modifier.height(12.dp))
        Btn(I18n.t(lang, "data.export"), onClick = onExport, primary = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Btn(I18n.t(lang, "data.import"), onClick = onImport, modifier = Modifier.fillMaxWidth())
        if (errorKey != null) {
            Spacer(Modifier.height(10.dp))
            Text(I18n.t(lang, errorKey), color = c.danger, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        if (preview != null) {
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface2)
                    .padding(14.dp)
            ) {
                Text(
                    I18n.t(
                        lang, "data.preview",
                        "plans" to preview.plans.size,
                        "sessions" to preview.history.size,
                        "date" to formatStamp(preview.exportedAt, lang)
                    ),
                    color = c.text, fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))
                Btn(
                    I18n.t(lang, "data.merge"), onClick = { onApplyImport("merge") },
                    modifier = Modifier.fillMaxWidth(), height = 44.dp, fontSize = 14
                )
                Spacer(Modifier.height(6.dp))
                Btn(
                    I18n.t(lang, "data.replace"), onClick = { onApplyImport("replace") },
                    modifier = Modifier.fillMaxWidth(), height = 44.dp, fontSize = 14
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    I18n.t(lang, "common.cancel"), color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onDismissPreview).padding(vertical = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(I18n.t(lang, "data.stored"), color = c.muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = c.line)
        Spacer(Modifier.height(12.dp))
        Btn(
            I18n.t(lang, "data.erase"), onClick = { confirmErase = true }, danger = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (confirmErase) {
        ConfirmDialog(
            title = I18n.t(lang, "data.erase"),
            text = I18n.t(lang, "confirm.erase"),
            ok = I18n.t(lang, "data.erase"), cancel = I18n.t(lang, "common.cancel"),
            onOk = { confirmErase = false; onErase() },
            onCancel = { confirmErase = false }
        )
    }
}
