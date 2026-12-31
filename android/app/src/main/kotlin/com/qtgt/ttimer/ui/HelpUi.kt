/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qtgt.ttimer.I18n
import com.qtgt.ttimer.R
import com.qtgt.ttimer.TimerController

private val MARKER = Regex("\\[\\[([a-z]+)\\|([^\\]]+)\\]\\]")

private fun blend(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)

/** Turns the [[k|word]] markers used in the help text into coloured, bold spans. */
@Composable
private fun rich(lang: String, key: String): AnnotatedString {
    val c = colors
    val raw = I18n.t(lang, key)
    return buildAnnotatedString {
        var i = 0
        for (m in MARKER.findAll(raw)) {
            append(raw.substring(i, m.range.first))
            val kind = m.groupValues[1]
            val text = m.groupValues[2]
            val col = when (kind) {
                "p" -> blend(c.prepare, c.text, 0.28f)
                "w" -> blend(c.work, c.text, 0.28f)
                "r" -> blend(c.rest, c.text, 0.28f)
                "s" -> blend(c.setRest, c.text, 0.28f)
                "d" -> c.sandInk
                else -> c.text
            }
            withStyle(SpanStyle(color = col, fontWeight = FontWeight.SemiBold)) { append(text) }
            i = m.range.last + 1
        }
        append(raw.substring(i))
    }
}

@Composable
private fun HelpSection(titleKey: String, bodyKey: String, lang: String) {
    val c = colors
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Text(I18n.t(lang, titleKey), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(rich(lang, bodyKey), color = c.muted, fontSize = 13.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun TermRow(labelKey: String, bodyKey: String, lang: String, chip: Color) {
    val c = colors
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.width(96.dp).clip(RoundedCornerShape(999.dp))
                .background(chip.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(rich(lang, labelKey), color = chip, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        Text(rich(lang, bodyKey), color = c.muted, fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun HelpGallery(lang: String) {
    val c = colors
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Text(I18n.t(lang, "help.galleryTitle"), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(0.82f), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.help_phone),
                    contentDescription = I18n.t(lang, "help.figPhoneAlt"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    I18n.t(lang, "help.figPhone"), color = c.muted, fontSize = 11.sp, lineHeight = 15.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            Column(Modifier.weight(1.38f), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.help_tablet),
                    contentDescription = I18n.t(lang, "help.figTabletAlt"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    I18n.t(lang, "help.figTablet"), color = c.muted, fontSize = 11.sp, lineHeight = 15.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun HelpSheet(controller: TimerController, onClose: () -> Unit) {
    val c = colors
    val lang = controller.lang
    Sheet(I18n.t(lang, "help.title"), onClose) {
        HelpGallery(lang)
        HelpSection("help.quickTitle", "help.quick", lang)

        Text(I18n.t(lang, "help.termsTitle"), color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        TermRow("help.termRepT", "help.termRep", lang, c.text)
        TermRow("help.termRoundT", "help.termRound", lang, c.text)
        TermRow("help.termSetT", "help.termSet", lang, c.text)
        TermRow("help.termSetRestT", "help.termSetRest", lang, c.setRest)
        TermRow("help.termPrepareT", "help.termPrepare", lang, c.prepare)
        TermRow("help.termWorkT", "help.termWork", lang, c.work)
        TermRow("help.termRestT", "help.termRest", lang, c.rest)
        TermRow("help.termViewsT", "help.termViews", lang, c.text)
        Spacer(Modifier.height(6.dp))

        HelpSection("help.dialTitle", "help.dial", lang)
        HelpSection("help.scheduleTitle", "help.schedule", lang)
        HelpSection("help.adjustTitle", "help.adjust", lang)
        HelpSection("help.cuesTitle", "help.cues", lang)
        HelpSection("help.settingsTitle", "help.settings", lang)
        HelpSection("help.backupTitle", "help.backup", lang)
        HelpSection("help.licenseTitle", "help.license", lang)
    }
}
