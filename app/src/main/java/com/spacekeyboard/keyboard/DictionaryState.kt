package com.spacekeyboard.keyboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.spacekeyboard.keyboard.core.suggest.SuggestionStore
import com.spacekeyboard.keyboard.core.undo.PendingBatch

internal class DictionaryState(private val store: SuggestionStore) {
    private val pending = PendingBatch<String>({ it }, store::removeWord)

    var words by mutableStateOf(pending.hide(store.words()))
        private set
    var query by mutableStateOf("")
        private set
    var notice by mutableStateOf<String?>(null)
        private set
    var noticeBad by mutableStateOf(false)
        private set
    var selecting by mutableStateOf(false)
        private set
    var selection by mutableStateOf(emptySet<String>())
        private set
    var staged by mutableIntStateOf(0)
        private set
    var stagedKey by mutableIntStateOf(0)
        private set

    val needle: String get() = query.trim().lowercase()

    fun shown(): List<String> = if (needle.isEmpty()) words else words.filter { it.contains(needle) }

    fun type(value: String) {
        query = value.filterNot(Char::isWhitespace)
        notice = null
    }

    fun add(added: String, invalid: String) {
        val ok = store.addWord(query)
        if (ok) {
            query = ""
            reload()
        }
        notice = if (ok) added else invalid
        noticeBad = !ok
    }

    fun say(text: String) {
        notice = text
        noticeBad = false
    }

    fun reload() {
        words = pending.hide(store.words())
    }

    fun startSelecting() {
        selecting = true
        selection = emptySet()
    }

    fun toggle(word: String) {
        selection = if (word in selection) selection - word else selection + word
    }

    fun selectAll() {
        selection = selection + shown()
    }

    fun cancel() {
        selecting = false
        selection = emptySet()
    }

    fun deleteSelected() {
        if (selection.isEmpty()) return
        words = pending.stage(words, selection)
        staged = pending.count
        stagedKey++
        cancel()
    }

    fun undo() {
        words = pending.undo(words)
        staged = 0
        stagedKey++
    }

    fun commit() {
        pending.commit()
        staged = 0
    }
}
