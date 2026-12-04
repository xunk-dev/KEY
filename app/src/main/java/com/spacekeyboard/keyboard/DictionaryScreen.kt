package com.spacekeyboard.keyboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.suggest.SuggestionStore
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.core.suggest.WordStats
import com.spacekeyboard.keyboard.dock.HideDockWhile
import kotlinx.coroutines.delay

private const val UNDO_MS = 5000L
private val BarClearance = 96.dp
private val points = listOf(
    HowPoint(SpaceIcon.KEYS, R.string.dictionary_how_sugg_title, R.string.dictionary_how_sugg_body),
    HowPoint(SpaceIcon.LOCK, R.string.dictionary_how_del_title, R.string.dictionary_how_del_body),
    HowPoint(SpaceIcon.FILTER_ALL, R.string.dictionary_how_files_title, R.string.dictionary_how_files_body),
    HowPoint(SpaceIcon.STORAGE, R.string.dictionary_how_import_title, R.string.dictionary_how_import_body, listOf(WordStats.MAX_IMPORT)),
)

@Composable
fun DictionaryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { SuggestionStore(context) }
    val state = remember { DictionaryState(store) }
    var sheet by remember { mutableStateOf(false) }
    HideDockWhile(state.selecting)
    DisposableEffect(Unit) { onDispose { state.commit() } }
    LaunchedEffect(state.stagedKey) {
        if (state.staged > 0) {
            delay(UNDO_MS)
            state.commit()
        }
    }
    Box(Modifier.fillMaxSize()) {
        ScreenFrame(R.string.dictionary_title, onBack, roundBack = true) {
            if (state.selecting) BackHandler(onBack = state::cancel)
            DictionaryForm(state)
            DictionaryFilesCard(store, state)
            HowRow(R.string.dictionary_how_title, { sheet = true })
            DictionaryLibrary(state)
            if (state.selecting) Spacer(Modifier.height(BarClearance))
        }
        AppTheme {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                if (state.selecting) {
                    SelectionBar(state.selection.size, state::deleteSelected)
                } else if (state.staged > 0) {
                    UndoToast(pluralText(R.plurals.dictionary_deleted_toast, state.staged), state::undo)
                }
            }
        }
    }
    if (sheet) HowSheet(R.string.dictionary_how_title, points) { sheet = false }
}
