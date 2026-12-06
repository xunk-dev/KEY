package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private const val CUT = 9
private const val SLOTS = 3
private const val ELLIPSIS = "\u2026"

private fun cut(word: String) = if (word.length <= CUT) word else word.take(CUT) + ELLIPSIS

@Composable
internal fun DictionaryArt(words: List<String>, needle: String) {
    val matches = remember(words, needle) { if (needle.isEmpty()) words else words.filter { it.contains(needle) } }
    val noMatch = needle.isNotEmpty() && matches.isEmpty()
    val picks = if (noMatch) listOf(needle) else matches.take(SLOTS)
    if (picks.isEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(74, 96, 74).forEach { Box(Modifier.size(it.dp, 36.dp).dashed(Glass.Mute, 14.dp)) }
        }
        return
    }
    val slots = if (noMatch) picks else picks + List(SLOTS - picks.size) { "" }
    val lit = if (picks.size >= 2) 1 else 0
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (needle.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PvText(needle, 16f)
                Box(Modifier.blink().size(2.dp, 16.dp).background(Glass.Acc))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            slots.forEachIndexed { index, word ->
                when {
                    word.isEmpty() -> Box(Modifier.size(70.dp, 34.dp).dashed(Glass.Mute, 14.dp))
                    index == lit -> Pill(Glass.Acc, 14f, 16f, 8f, Modifier.glow()) {
                        PvText(cut(word), 16f, color = Glass.OnAcc, weight = FontWeight.SemiBold)
                    }
                    else -> Pill(Glass.Fill2, 14f, 16f, 8f) { PvText(cut(word), 16f) }
                }
            }
        }
    }
}
