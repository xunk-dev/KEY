package com.spacekeyboard.keyboard

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.spacekeyboard.keyboard.images.ImageFilter
import com.spacekeyboard.keyboard.images.ImageItem
import com.spacekeyboard.keyboard.images.ImageSelection
import com.spacekeyboard.keyboard.images.ImageStatus
import com.spacekeyboard.keyboard.images.ImageStore
import com.spacekeyboard.keyboard.images.ImportResult
import com.spacekeyboard.keyboard.images.PendingRemoval

internal class ImagesState(val store: ImageStore) {
    private val pending = PendingRemoval(store::remove)

    var items by mutableStateOf(pending.hide(store.list()))
        private set
    var filter by mutableStateOf(ImageFilter.ALL)
    var selecting by mutableStateOf(false)
        private set
    var selection by mutableStateOf(ImageSelection())
        private set

    var staged by mutableIntStateOf(0)
        private set

    var stagedKey by mutableIntStateOf(0)
        private set

    val status: ImageStatus get() = ImageStatus.of(items.size)

    fun add(uris: List<Uri>, done: (ImportResult) -> Unit) {
        store.addAsync(uris) { result ->
            done(result)
            items = pending.hide(store.list())
        }
    }

    fun begin(id: String) {
        selecting = true
        selection = ImageSelection().toggle(id)
    }

    fun startSelecting() {
        selecting = true
        selection = ImageSelection()
    }

    fun toggle(id: String) {
        selection = selection.toggle(id)
    }

    fun selectAll(shown: List<ImageItem>) {
        selection = selection.addAll(shown)
    }

    fun cancel() {
        selecting = false
        selection = ImageSelection()
    }

    fun deleteSelected() {
        val ids = selection.ids
        if (ids.isEmpty()) return
        items = pending.stage(items, ids)
        staged = pending.count
        stagedKey++
        cancel()
    }

    fun undo() {
        items = pending.undo(items)
        staged = 0
        stagedKey++
    }

    fun commit() {
        pending.commit()
        staged = 0
    }

    fun clearAll() {
        commit()
        store.clear()
        items = pending.hide(store.list())
        cancel()
    }
}
