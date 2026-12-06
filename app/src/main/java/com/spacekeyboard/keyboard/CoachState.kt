package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefs

private const val CELEBRATE_MS = 1100L

internal class CoachState(val tab: Coach, val active: Boolean, val celebrate: Boolean, val finish: () -> Unit, val replay: () -> Unit)

@Composable
internal fun rememberCoach(tab: CustomizeTab, prefs: KeyboardPrefs, held: Boolean): CoachState {
    val coach = coachFor(tab)
    val context = LocalContext.current
    val store = remember { CoachStore(context) }
    var tick by remember { mutableIntStateOf(0) }
    var replay by remember(coach) { mutableStateOf(false) }
    var celebrate by remember(coach) { mutableStateOf(false) }
    val seen = remember(coach, tick) { store.seen(coach) }
    val active = replay || !seen
    val finish: () -> Unit = {
        store.markSeen(coach)
        replay = false
        celebrate = false
        tick++
    }
    val signal: Any? = when (coach) {
        Coach.BAR -> prefs.barLayout
        Coach.KEYS -> prefs.orders
        Coach.COMPARE -> held
    }
    val baseline = remember(coach, active) { signal }
    LaunchedEffect(coach, signal) {
        if (active && signal != baseline) {
            if (coach.success != null) {
                celebrate = true
                delay(CELEBRATE_MS)
            }
            finish()
        }
    }
    return CoachState(coach, active, celebrate, finish) { replay = true }
}
