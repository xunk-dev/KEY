package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefs
import com.spacekeyboard.keyboard.core.theme.ThemeChoice
import com.spacekeyboard.keyboard.core.theme.WallpaperChoice
import com.spacekeyboard.keyboard.ime.layout.LayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeSnapshot
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay

internal fun defaultComparison(theme: ThemeSnapshot, layout: LayoutSnapshot): Pair<ThemeSnapshot, LayoutSnapshot> {
    val choice = ThemeChoice()
    val prefs = layout.prefs
    val kept = KeyboardPrefs(
        language = prefs.language,
        languages = prefs.languages,
        orders = prefs.orders,
        keyFns = prefs.keyFns,
        typing = prefs.typing,
        arabicStyle = prefs.arabicStyle,
    )
    return ThemeSnapshot(choice, choice.palette(), theme.motion, WallpaperChoice.NONE) to layout.copy(prefs = kept)
}

@Composable
internal fun Modifier.holdToCompare(enabled: Boolean, onHold: (Boolean) -> Unit): Modifier {
    val timeout = LocalViewConfiguration.current.longPressTimeoutMillis
    val latest by rememberUpdatedState(onHold)
    var down by remember { mutableStateOf(false) }
    LaunchedEffect(down, enabled) {
        if (!down || !enabled) return@LaunchedEffect
        try {
            delay(timeout)
            latest(true)
            awaitCancellation()
        } finally {
            latest(false)
        }
    }
    if (!enabled) return this
    return pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                down = awaitPointerEvent(PointerEventPass.Initial).changes.any { it.pressed }
            }
        }
    }
}
