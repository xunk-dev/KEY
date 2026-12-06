package com.spacekeyboard.keyboard.core.undo

import com.spacekeyboard.keyboard.core.layout.KeyboardPrefsStore
import com.spacekeyboard.keyboard.core.theme.ThemeStore

class PrefsUndo(
    private val keyboard: KeyboardPrefsStore,
    private val theme: ThemeStore,
    private val clock: () -> Long,
    private val onChange: (Boolean) -> Unit = {},
) : AutoCloseable {
    private data class State(val keyboard: Map<String, Any>, val theme: Map<String, Any>)

    private val stack = UndoStack(read())
    private var applying = false
    private val subscriptions = listOf(keyboard.observe(::changed), theme.observe(::changed))

    val canUndo: Boolean get() = stack.canUndo

    val depth: Int get() = stack.size

    fun undo(): Boolean {
        val previous = stack.undo() ?: return false
        applying = true
        try {
            keyboard.import(previous.keyboard)
            theme.import(previous.theme)
        } finally {
            applying = false
        }
        onChange(stack.canUndo)
        return true
    }

    override fun close() {
        subscriptions.forEach { it.close() }
        stack.clear()
        onChange(false)
    }

    private fun read() = State(keyboard.export(), theme.export())

    private fun changed() {
        if (applying) return
        stack.record(read(), clock())
        onChange(stack.canUndo)
    }
}
