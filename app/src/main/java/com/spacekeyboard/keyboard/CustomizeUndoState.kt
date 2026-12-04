package com.spacekeyboard.keyboard

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefsStore
import com.spacekeyboard.keyboard.core.theme.ThemeStore
import com.spacekeyboard.keyboard.core.undo.PrefsUndo

@Composable
internal fun rememberPrefsUndo(onChange: (Boolean) -> Unit): PrefsUndo {
    val context = LocalContext.current
    val latest = rememberUpdatedState(onChange)
    val undo = remember(context) {
        PrefsUndo(KeyboardPrefsStore(context), ThemeStore(context), SystemClock::uptimeMillis) { latest.value(it) }
    }
    DisposableEffect(undo) { onDispose { undo.close() } }
    return undo
}
