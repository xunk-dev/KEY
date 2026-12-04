package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.spacekeyboard.keyboard.core.layout.Limits
import com.spacekeyboard.keyboard.core.shake.ShakePrefsStore
import com.spacekeyboard.keyboard.core.shake.ShakeSensitivity
import com.spacekeyboard.keyboard.ime.TouchVibrator

@Composable
internal fun touchItems(env: SettingsEnv): List<SettingItem> {
    val context = LocalContext.current
    val feedback = env.prefs.feedback
    val layouts = env.layouts
    val scalable = remember(context) { TouchVibrator.supportsStrength(context) }
    val items = mutableListOf(toggleItem(R.string.feedback_vibrate, feedback.vibrate, null, PreviewKind.VIB, layouts::setVibrate))
    if (feedback.vibrate && scalable) {
        items += levelItem(R.string.feedback_vibrate_strength, feedback.vibrateStrength, Limits.STRENGTH_MIN, Limits.STRENGTH_MAX, layouts::setVibrateStrength)
    }
    items += toggleItem(R.string.feedback_sound, feedback.sound, null, PreviewKind.SND, layouts::setSound)
    if (feedback.sound) {
        items += levelItem(R.string.feedback_sound_volume, feedback.soundVolume, Limits.VOLUME_MIN, Limits.VOLUME_MAX, layouts::setSoundVolume)
        items += soundTypeItem(feedback.soundVolume)
    }
    items += toggleItem(R.string.feedback_preview, feedback.preview, null, PreviewKind.BUBBLE, layouts::setPreview)
    return items + shakeItems()
}

@Composable
private fun shakeItems(): List<SettingItem> {
    val context = LocalContext.current
    val store = remember(context) { ShakePrefsStore(context) }
    var prefs by remember { mutableStateOf(store.read()) }
    val enable = toggleItem(R.string.shake_enable, prefs.enabled, null, PreviewKind.SHAKE) {
        store.setEnabled(it)
        prefs = store.read()
    }
    if (!prefs.enabled) return listOf(enable)
    val action = SettingItem(R.string.shake_action_title) { title ->
        IconChipsBlock(title, actionChips(prefs.action) { store.setAction(it); prefs = store.read() }, multi = false)
    }
    val sensitivity = chipsItem(R.string.shake_sensitivity_title, null, ShakeSensitivity.entries, prefs.sensitivity, ::sensitivityLabel) {
        store.setSensitivity(it)
        prefs = store.read()
    }
    return listOf(enable, action, sensitivity)
}

@Composable
internal fun privacyItems(env: SettingsEnv): List<SettingItem> = listOf(
    SettingItem(R.string.typing_incognito) { IncognitoCard(env.prefs.typing.incognito, env.layouts::setIncognito) },
    SettingItem(R.string.settings_clear_title) { ClearCard(env.emoji) },
    SettingItem(R.string.privacy_more) { MoreEntry() },
    SettingItem(R.string.autofix_wipe) { WipeAllButton() },
)

@Composable
internal fun libraryItems(env: SettingsEnv): List<SettingItem> = listOf(
    navItem(R.string.action_dictionary, PreviewKind.DIC) { env.onOpen(Screen.DICTIONARY) },
    navItem(R.string.action_backup, PreviewKind.BAK) { env.onOpen(Screen.BACKUP) },
)
