package com.spacekeyboard.keyboard.core.undo

class UndoStack<T>(
    initial: T,
    private val limit: Int = DEFAULT_LIMIT,
    private val mergeWindowMs: Long = DEFAULT_MERGE_MS,
) {
    private val history = ArrayDeque<T>()
    private var lastChangeAt: Long? = null

    init {
        require(limit >= 1)
    }

    var current: T = initial
        private set

    val canUndo: Boolean get() = history.isNotEmpty()

    val size: Int get() = history.size

    fun record(next: T, nowMs: Long) {
        if (next == current) return
        val previous = lastChangeAt
        if (previous != null && nowMs - previous in 0..mergeWindowMs) {
            current = next
            lastChangeAt = nowMs
            if (history.lastOrNull() == next) {
                history.removeLast()
                lastChangeAt = null
            }
            return
        }
        history.addLast(current)
        while (history.size > limit) history.removeFirst()
        current = next
        lastChangeAt = nowMs
    }

    fun undo(): T? {
        if (history.isEmpty()) return null
        current = history.removeLast()
        lastChangeAt = null
        return current
    }

    fun clear() {
        history.clear()
        lastChangeAt = null
    }

    companion object {
        const val DEFAULT_LIMIT = 20
        const val DEFAULT_MERGE_MS = 800L
    }
}
