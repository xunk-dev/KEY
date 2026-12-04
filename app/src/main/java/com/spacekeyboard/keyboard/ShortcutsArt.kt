package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private const val SHOW_MAX = 24
private const val ELLIPSIS = "\u2026"

private fun oneLine(text: String): String {
    val flat = text.replace('\n', ' ').trim()
    val count = flat.codePointCount(0, flat.length)
    return if (count <= SHOW_MAX) flat else flat.substring(0, flat.offsetByCodePoints(0, SHOW_MAX)) + ELLIPSIS
}

@Composable
internal fun ShortcutsArt(trigger: String, text: String, fallback: Pair<String, String>?) {
    val key = remember(trigger, fallback) { trigger.ifBlank { fallback?.first.orEmpty() } }
    val body = remember(text, fallback) { oneLine(text.ifBlank { fallback?.second.orEmpty() }) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (key.isEmpty()) {
            Box(Modifier.size(120.dp, 32.dp).dashed(Glass.Mute, 14.dp))
        } else {
            Pill(Glass.Fill2, 14f, 16f, 6f) {
                PvText(key, 17f)
                Box(Modifier.blink().size(2.dp, 16.dp).background(Glass.Acc))
            }
        }
        DownArrow()
        if (body.isEmpty()) {
            Box(Modifier.size(170.dp, 34.dp).dashed(Glass.Mute, 14.dp))
        } else {
            Pill(Glass.Acc, 14f, 16f, 7f, Modifier.glow().widthIn(max = 230.dp)) {
                PvText(body, 17f, color = Glass.OnAcc, weight = FontWeight.SemiBold)
            }
        }
    }
}
