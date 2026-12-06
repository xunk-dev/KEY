package com.spacekeyboard.keyboard.ime

import android.view.inputmethod.InputConnection
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.emoji.model.SkinTone
import com.spacekeyboard.keyboard.emoji.ui.HubTab
import com.spacekeyboard.keyboard.emoji.ui.EmojiActions

class ImeEmojiActions(
    private val emoji: EmojiController,
    private val connection: () -> InputConnection?,
    private val onSwitch: (HubTab) -> Unit,
    private val onInserted: (String) -> Unit = {},
    private val redirect: (String) -> Boolean = { false },
    private val redirectDelete: () -> Boolean = { false },
) : EmojiActions {
    override fun onPick(text: String) {
        if (!redirect(text)) {
            connection()?.commitText(text, 1)
            onInserted(text)
        }
        emoji.record(text)
    }

    override fun onPickMany(text: String, count: Int) {
        if (count <= 0) return
        val all = text.repeat(count)
        if (redirect(all)) return
        connection()?.commitText(all, 1)
        onInserted(all)
    }

    override fun onDelete() {
        if (redirectDelete()) return
        connection()?.let(TextDeletion::deleteLast)
    }

    override fun onKeys() = emoji.close()

    override fun onSearch() = emoji.startSearch()

    override fun onCloseSearch() = emoji.stopSearch()

    override fun onGroup(id: String) = emoji.selectGroup(id)

    override fun onTone(tone: SkinTone) = emoji.setTone(tone)

    override fun onClearRecents() = emoji.clearRecents()

    override fun onRemoveRecent(text: String) = emoji.removeRecent(text)

    override fun onTab(tab: HubTab) = onSwitch(tab)
}
