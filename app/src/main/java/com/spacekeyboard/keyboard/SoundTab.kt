package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.spacekeyboard.keyboard.core.sound.ClickSoundChoice
import com.spacekeyboard.keyboard.core.sound.ClickSoundStore
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.ime.ClickSoundPlayer
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

@Composable
internal fun TouchTab(onMore: (MoreSettings) -> Unit) {
    MoreSettingsButton(MoreSettings.TOUCH, onMore, R.string.feedback_note)
}

@Composable
internal fun SoundTab(layouts: LayoutController, onMore: (MoreSettings) -> Unit) {
    val context = LocalContext.current
    val feedback = rememberLayoutSnapshot(layouts).prefs.feedback
    val store = remember(context) { ClickSoundStore(context) }
    val choice = rememberClickSound(store)
    MoreSettingsButton(MoreSettings.TOUCH, onMore, R.string.sound_volume_note)
    Reveal(!feedback.sound) { Notice(R.string.sound_off_note) }
    ClickSoundSection(store, choice, feedback.soundVolume)
}

@Composable
internal fun ClicksTab(layouts: LayoutController, onMore: (MoreSettings) -> Unit) {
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
    MoreSettingsButton(MoreSettings.TOUCH, onMore)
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
