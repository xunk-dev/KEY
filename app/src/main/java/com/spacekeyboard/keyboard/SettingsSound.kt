package com.spacekeyboard.keyboard

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.sound.ClickSoundChoice
import com.spacekeyboard.keyboard.core.sound.ClickSoundStore
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.ime.ClickSoundPlayer

private class SoundOption(val label: Int, val preset: ClickPreset?, val bars: List<Int>?)

private fun calm(raw: Int): ClickPreset = CALM_PRESETS.first { it.raw == raw }

private val SoundOptions = listOf(
    SoundOption(R.string.sound_type_system, null, null),
    SoundOption(R.string.sound_preset_calm_marimba, calm(R.raw.click_calm_marimba), listOf(8, 16, 24, 14, 8)),
    SoundOption(R.string.sound_preset_calm_cotton, calm(R.raw.click_calm_cotton), listOf(10, 14, 14, 14, 10)),
    SoundOption(R.string.sound_preset_calm_droplet, calm(R.raw.click_calm_droplet), listOf(4, 6, 10, 16, 24)),
    SoundOption(R.string.sound_preset_calm_glass, calm(R.raw.click_calm_glass), listOf(6, 22, 8, 20, 6)),
)

@Composable
internal fun soundTypeItem(volume: Int): SettingItem {
    val context = LocalContext.current
    val store = remember(context) { ClickSoundStore(context) }
    val choice = rememberClickSound(store)
    val player = remember(context) { ClickSoundPlayer(context) }
    DisposableEffect(player) { onDispose { player.release() } }
    val chips = SoundOptions.map { option ->
        IconChip(option.label, isChosen(option, choice, stringResource(option.label)), soundGlyph(option)) {
            if (pickSound(context, store, option)) player.preview(levelOf(volume))
        }
    }
    return SettingItem(R.string.sound_type_title) { title -> IconChipsBlock(title, chips, multi = false) }
}

private fun isChosen(option: SoundOption, choice: ClickSoundChoice, label: String): Boolean =
    if (option.preset == null) !choice.custom else choice.custom && choice.name == label

private fun soundGlyph(option: SoundOption): @Composable (Color) -> Unit =
    option.bars?.let { barsGlyph(it) } ?: iconGlyph(SpaceIcon.SOUND)

private fun pickSound(context: Context, store: ClickSoundStore, option: SoundOption): Boolean {
    val preset = option.preset
    if (preset == null) {
        store.clear()
        return true
    }
    return installPreset(context, store, preset)
}
