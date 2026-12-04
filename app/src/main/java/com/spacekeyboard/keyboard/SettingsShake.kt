package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.core.shake.ShakeAction
import com.spacekeyboard.keyboard.core.shake.ShakeSensitivity
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon

private fun actionIcon(action: ShakeAction): SpaceIcon = when (action) {
    ShakeAction.CALCULATOR -> SpaceIcon.CALCULATOR
    ShakeAction.EMOJI -> SpaceIcon.EMOJI
    ShakeAction.CLIPBOARD -> SpaceIcon.CLIPBOARD
    ShakeAction.TRANSLATE -> SpaceIcon.TRANSLATE
    ShakeAction.SHORTCUTS -> SpaceIcon.SHORTCUTS
    ShakeAction.VOICE -> SpaceIcon.VOICE
    ShakeAction.SYMBOLS -> SpaceIcon.SYMBOLS
    ShakeAction.IMAGES -> SpaceIcon.IMAGES
    ShakeAction.DECOR -> SpaceIcon.DECORATE
    ShakeAction.FLOAT -> SpaceIcon.FLOAT
}

internal fun actionChips(selected: ShakeAction, onPick: (ShakeAction) -> Unit): List<IconChip> =
    ShakeAction.entries.map { action ->
        IconChip(actionLabel(action), action == selected, iconGlyph(actionIcon(action))) { onPick(action) }
    }

internal fun actionLabel(action: ShakeAction): Int = when (action) {
    ShakeAction.CALCULATOR -> R.string.shake_action_calculator
    ShakeAction.EMOJI -> R.string.shake_action_emoji
    ShakeAction.CLIPBOARD -> R.string.shake_action_clipboard
    ShakeAction.TRANSLATE -> R.string.shake_action_translate
    ShakeAction.SHORTCUTS -> R.string.shake_action_shortcuts
    ShakeAction.VOICE -> R.string.shake_action_voice
    ShakeAction.SYMBOLS -> R.string.shake_action_symbols
    ShakeAction.IMAGES -> R.string.shake_action_images
    ShakeAction.DECOR -> R.string.shake_action_decor
    ShakeAction.FLOAT -> R.string.shake_action_float
}

internal fun sensitivityLabel(level: ShakeSensitivity): Int = when (level) {
    ShakeSensitivity.LOW -> R.string.shake_sens_low
    ShakeSensitivity.MEDIUM -> R.string.shake_sens_medium
    ShakeSensitivity.HIGH -> R.string.shake_sens_high
}
