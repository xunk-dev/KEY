package com.spacekeyboard.keyboard

import android.content.Context
import com.spacekeyboard.keyboard.autofix.AutoFixPrefsStore
import com.spacekeyboard.keyboard.autofix.ModelStore
import com.spacekeyboard.keyboard.clipboard.ClipPrefsStore
import com.spacekeyboard.keyboard.clipboard.ClipStoreFactory
import com.spacekeyboard.keyboard.core.apps.AppLanguageStore
import com.spacekeyboard.keyboard.core.macro.MacroStore
import com.spacekeyboard.keyboard.core.suggest.ScopedStore
import com.spacekeyboard.keyboard.core.suggest.SuggestionStore
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.images.ImageStore

internal class ClearChoice(val label: Int, val icon: SpaceIcon, val source: Int)

internal val ClearChoices = listOf(
    ClearChoice(R.string.clear_chip_words, SpaceIcon.PENCIL, R.string.typing_clear_learned),
    ClearChoice(R.string.clear_chip_clipboard, SpaceIcon.CLIPBOARD, R.string.clipboard_wipe),
    ClearChoice(R.string.clear_chip_emoji, SpaceIcon.EMOJI, R.string.emoji_clear_recents),
    ClearChoice(R.string.clear_chip_images, SpaceIcon.IMAGES, R.string.images_clear),
)

internal class ClearItem(val label: Int, val run: (Context) -> Unit)

internal val ForgetApps = ClearItem(R.string.settings_clear_languages) { AppLanguageStore(it).clear() }

internal val WipeLearned = ClearItem(R.string.autofix_wipe) { ModelStore(it).clear(); AutoFixPrefsStore(it).bumpEpoch() }

internal val ClearMacros = ClearItem(R.string.macro_clear_all) { MacroStore(it).clear() }

internal fun clearItems(emoji: EmojiController) = listOf(
    ClearItem(R.string.typing_clear_learned) { SuggestionStore(it).clear(); ScopedStore(it).clear() },
    ClearItem(R.string.clipboard_wipe) { ClipStoreFactory.wipe(it); ClipPrefsStore(it).requestWipe() },
    ClearItem(R.string.emoji_clear_recents) { emoji.clearRecents() },
    ClearItem(R.string.images_clear) { ImageStore(it).clear() },
)

internal fun restoreBlockedSuggestions(context: Context) = SuggestionStore(context).restoreBlocked()
