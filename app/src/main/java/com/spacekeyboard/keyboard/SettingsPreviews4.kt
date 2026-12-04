package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

private const val GHOST = "M12 3a6 6 0 0 0-6 6v11l2.2-1.6L10.4 20 12 18.5 13.6 20l2.2-1.6L18 20V9a6 6 0 0 0-6-6ZM9.5 10h.01M14.5 10h.01"
private const val TRASH = "M5 7h14M10 7V4h4v3M7 7l1 13h8l1-13M10 11v5M14 11v5"
private const val BOOK = "M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3V4ZM5 17a3 3 0 0 1 3-3h11"
private const val CLOUD = "M7 18a4 4 0 0 1-.5-7.97A5.5 5.5 0 0 1 17.2 11 3.5 3.5 0 0 1 17 18H7Z"
private const val CLOUD_ARROW = "M12 16v-5M9.8 13l2.2-2.2 2.2 2.2"
private const val PIP_DIM = 0.6f
private const val PIP_FAINT = 0.3f

@Composable
private fun WordNote(note: String, struck: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        PvText(
            text = stringResource(R.string.preview_my_word),
            size = 15f,
            tune = { if (struck) it.copy(textDecoration = TextDecoration.LineThrough) else it },
        )
        PvText(note, 12f, color = Glass.Mute)
    }
}

@Composable
internal fun IncogArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
        WordNote(stringResource(R.string.preview_saved), false)
        SvgPath(GHOST, Ink(Glass.Acc, 1.7f), 46f, Modifier.glow())
        WordNote(stringResource(R.string.preview_not_saved), true)
    }
}

@Composable
internal fun ClrArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            TextPill(stringResource(R.string.clear_chip_words), 12.5f, Glass.Fill2, Glass.Fg, 9f, 12f, 3f)
            TextPill(stringResource(R.string.clear_chip_clipboard), 12.5f, Glass.Fill2, Glass.Fg, 9f, 12f, 3f, Modifier.alpha(PIP_DIM))
            TextPill(stringResource(R.string.clear_chip_images), 12.5f, Glass.Fill2, Glass.Fg, 9f, 12f, 3f, Modifier.alpha(PIP_FAINT))
        }
        SvgPath(TRASH, Ink(Glass.Acc, 1.7f), 38f, Modifier.glow())
    }
}

@Composable
internal fun DicArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        SvgPath(BOOK, Ink(Glass.Fg, 1.6f), 40f)
        TextPill(stringResource(R.string.preview_my_word), 14f, Glass.Acc, Glass.OnAcc, 10f, 10f, 3f, Modifier.glow())
    }
}

@Composable
internal fun BakArt() {
    Box(Modifier.size(76.dp, 64.dp)) {
        SvgPath(CLOUD, Ink(Glass.Fg, 1.5f, Glass.Fill2), 76f, height = 64f)
        SvgPath(CLOUD_ARROW, Ink(Glass.Acc, 1.9f), 76f, Modifier.rise(), height = 64f)
    }
}
