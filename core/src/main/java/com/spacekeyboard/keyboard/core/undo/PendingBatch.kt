package com.spacekeyboard.keyboard.core.undo

data class PendingEntry<T>(val item: T, val position: Int)

open class PendingBatch<T>(private val idOf: (T) -> String, private val remove: (String) -> Unit) {
    var entries: List<PendingEntry<T>> = emptyList()
        private set

    val count: Int get() = entries.size

    val isEmpty: Boolean get() = entries.isEmpty()

    fun stage(visible: List<T>, ids: Set<String>): List<T> {
        commit()
        entries = visible.mapIndexedNotNull { index, item -> if (idOf(item) in ids) PendingEntry(item, index) else null }
        return visible.filter { idOf(it) !in ids }
    }

    fun undo(visible: List<T>): List<T> {
        val result = visible.toMutableList()
        entries.sortedBy { it.position }.forEach { result.add(it.position.coerceAtMost(result.size), it.item) }
        entries = emptyList()
        return result
    }

    fun commit() {
        val staged = entries
        entries = emptyList()
        staged.forEach { remove(idOf(it.item)) }
    }

    fun hide(listing: List<T>): List<T> {
        val hidden = entries.mapTo(HashSet()) { idOf(it.item) }
        return if (hidden.isEmpty()) listing else listing.filter { idOf(it) !in hidden }
    }
}
