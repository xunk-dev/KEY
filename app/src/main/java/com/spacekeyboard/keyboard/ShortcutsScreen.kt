package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutStore
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import kotlinx.coroutines.delay

private const val UNDO_MS = 5000L

private val points = listOf(
    HowPoint(SpaceIcon.SPACE_BAR, R.string.shortcuts_how_expand_title, R.string.shortcuts_how_expand_body),
    HowPoint(SpaceIcon.LOCK, R.string.shortcuts_how_skip_title, R.string.shortcuts_how_skip_body),
    HowPoint(SpaceIcon.SMART, R.string.shortcuts_how_vars_title, R.string.shortcuts_how_vars_body),
)

private class ShortcutsScreenState(private val store: ShortcutStore) {
    var entries by mutableStateOf(store.read())
        private set
    var trigger by mutableStateOf("")
        private set
    var text by mutableStateOf("")
    var removed by mutableStateOf<Pair<String, String>?>(null)
        private set
    var removedKey by mutableIntStateOf(0)
        private set

    fun check() = store.check(trigger, text)

    fun type(value: String) {
        trigger = value.filterNot(Char::isWhitespace)
    }

    fun add() {
        if (store.add(trigger, text)) {
            trigger = ""
            text = ""
            entries = store.read()
        }
    }

    fun edit(key: String, value: String) {
        trigger = key
        text = value
    }

    fun delete(key: String, value: String) {
        store.remove(key)
        entries = store.read()
        removed = key to value
        removedKey++
    }

    fun undo(gone: Pair<String, String>) {
        store.add(gone.first, gone.second)
        entries = store.read()
        removed = null
        removedKey++
    }

    fun expire() {
        removed = null
    }
}

@Composable
fun ShortcutsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val state = remember { ShortcutsScreenState(ShortcutStore(context)) }
    var sheet by remember { mutableStateOf(false) }
    val check = remember(state.trigger, state.text, state.entries) { state.check() }
    LaunchedEffect(state.removedKey) {
        if (state.removed != null) {
            delay(UNDO_MS)
            state.expire()
        }
    }
    Box(Modifier.fillMaxSize()) {
        ScreenFrame(R.string.shortcuts_title, onBack, roundBack = true) {
            ShortcutForm(
                trigger = state.trigger,
                text = state.text,
                latest = state.entries.entries.lastOrNull()?.toPair(),
                check = check,
                onTrigger = state::type,
                onText = { state.text = it },
                onAdd = state::add,
            )
            HowRow(R.string.shortcuts_how_title, { sheet = true })
            ShortcutList(entries = state.entries, onEdit = state::edit, onDelete = state::delete)
        }
        ShortcutUndo(state)
    }
    if (sheet) HowSheet(R.string.shortcuts_how_title, points) { sheet = false }
}

@Composable
private fun ShortcutUndo(state: ShortcutsScreenState) {
    AppTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            state.removed?.let { gone ->
                UndoToast(stringResource(R.string.shortcuts_deleted)) { state.undo(gone) }
            }
        }
    }
}
