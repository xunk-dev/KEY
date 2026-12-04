package com.spacekeyboard.keyboard

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefsStore
import com.spacekeyboard.keyboard.dock.HideDockWhile
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.images.ImageMessages
import com.spacekeyboard.keyboard.images.ImageStatus
import com.spacekeyboard.keyboard.images.ImageStore
import kotlinx.coroutines.delay

private const val UNDO_MS = 5000L
private val BarClearance = 96.dp

@Composable
fun ImagesScreen(layouts: LayoutController, onBack: () -> Unit) {
    val context = LocalContext.current
    val state = remember { ImagesState(ImageStore(context)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        if (uris.isNotEmpty()) state.add(uris) { ImageMessages.show(context, it) }
    }
    val onAdd = {
        if (state.status == ImageStatus.FULL) {
            ImageMessages.showFull(context)
        } else {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
    HideDockWhile(state.selecting)
    DisposableEffect(Unit) { onDispose { state.commit() } }
    LaunchedEffect(state.stagedKey) {
        if (state.staged > 0) {
            delay(UNDO_MS)
            state.commit()
        }
    }
    val suggest = rememberLayoutSnapshot(layouts).prefs.typing.imageSuggestions
    Box(Modifier.fillMaxSize()) {
        ScreenFrame(R.string.images_screen_title, onBack, roundBack = true, fixedHeight = true) {
            if (state.selecting) BackHandler(onBack = state::cancel)
            ImagesBody(state, suggest, onAdd)
        }
        AppTheme {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                if (state.selecting) {
                    SelectionBar(state.selection.count, state::deleteSelected)
                } else if (state.staged > 0) {
                    UndoToast(pluralText(R.plurals.images_deleted_toast, state.staged), state::undo)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.ImagesBody(state: ImagesState, suggest: Boolean, onAdd: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { KeyboardPrefsStore(context) }
    var enabled by remember(suggest) { mutableStateOf(suggest) }
    var sheet by remember { mutableStateOf(false) }
    val shown = remember(state.items, state.filter) { state.items.filter { state.filter.accepts(it) } }
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(bottom = if (state.selecting) BarClearance else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "top", span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ImagesStatusCard(state.items.size, onAdd)
                ImagesSettingCard(enabled) {
                    enabled = it
                    prefs.setImageSuggestions(it)
                }
                ImagesHowRow { sheet = true }
            }
        }
        libraryItems(state, shown)
        if (state.items.isNotEmpty() && !state.selecting) {
            item(key = "wipe", span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.padding(top = 8.dp)) {
                    WipeAction(R.string.images_clear, R.string.images_clear_ask, R.string.images_clear_yes, R.string.images_clear_no, state::clearAll)
                }
            }
        }
    }
    if (sheet) ImagesHowSheet { sheet = false }
}
