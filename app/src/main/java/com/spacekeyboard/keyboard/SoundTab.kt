package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.layout.Limits
import com.spacekeyboard.keyboard.core.sound.ClickSoundChoice
import com.spacekeyboard.keyboard.core.sound.ClickSoundStore
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.ime.ClickSoundPlayer
import com.spacekeyboard.keyboard.ime.TouchVibrator
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

@Composable
internal fun TouchTab(layouts: LayoutController) {
    val context = LocalContext.current
    val feedback = rememberLayoutSnapshot(layouts).prefs.feedback
    val scalable = remember(context) { TouchVibrator.supportsStrength(context) }
    CustomCard {
        CardHeader(stringResource(R.string.ctab_touch), { resetTouch(layouts) })
        SwitchRow(stringResource(R.string.feedback_vibrate), feedback.vibrate, layouts::setVibrate)
        Reveal(feedback.vibrate && scalable) {
            ValueSlider(
                stringResource(R.string.feedback_vibrate_strength), feedback.vibrateStrength,
                Limits.STRENGTH_MIN, Limits.STRENGTH_MAX, layouts::setVibrateStrength,
            )
        }
    }
    CustomCard { SwitchRow(stringResource(R.string.feedback_preview), feedback.preview, layouts::setPreview) }
    Hint(R.string.feedback_note)
}

@Composable
internal fun SoundTab(layouts: LayoutController) {
    val context = LocalContext.current
    val feedback = rememberLayoutSnapshot(layouts).prefs.feedback
    val store = remember(context) { ClickSoundStore(context) }
    val choice = rememberClickSound(store)
    CustomCard {
        CardHeader(stringResource(R.string.ctab_sound), { resetSound(layouts) })
        SoundBasics(feedback, layouts)
        Hint(R.string.sound_volume_note)
    }
    Reveal(!feedback.sound) { Notice(R.string.sound_off_note) }
    ClickSoundSection(store, choice, feedback.soundVolume)
}

@Composable
internal fun ClicksTab(layouts: LayoutController) {
    val context = LocalContext.current
    val volume = rememberLayoutSnapshot(layouts).prefs.feedback.soundVolume
    val store = remember(context) { ClickSoundStore(context) }
    val choice = rememberClickSound(store)
    val player = remember(context) { ClickSoundPlayer(context) }
    DisposableEffect(player) { onDispose { player.release() } }
    var space by rememberSaveable { mutableStateOf(false) }
    SegmentedChoice(listOf(false, true), space, { if (it) R.string.cz_clicks_space else R.string.cz_clicks_calm }) { space = it }
    CustomCard {
        Hint(R.string.cz_clicks_hint)
        ClickPresetGrid(store, choice, if (space) SPACE_PRESETS else CALM_PRESETS) { player.preview(levelOf(volume)) }
    }
}

private fun resetTouch(layouts: LayoutController) {
    layouts.setVibrate(true)
    layouts.setVibrateStrength(Limits.STRENGTH_DEFAULT)
    layouts.setPreview(false)
}

private fun resetSound(layouts: LayoutController) {
    layouts.setSound(false)
    layouts.setSoundVolume(Limits.VOLUME_DEFAULT)
}

@Composable
internal fun rememberClickSound(store: ClickSoundStore): ClickSoundChoice {
    var choice by remember(store) { mutableStateOf(store.read()) }
    DisposableEffect(store) {
        val subscription = store.observe { choice = store.read() }
        onDispose { subscription.close() }
    }
    return choice
}
