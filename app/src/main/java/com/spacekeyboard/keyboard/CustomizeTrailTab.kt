package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.layout.TrailLimits
import com.spacekeyboard.keyboard.core.layout.TrailPrefs
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot

private enum class TrailMode(val label: Int) {
    THEME(R.string.cz_trail_theme),
    CUSTOM(R.string.cz_trail_custom),
    RAINBOW(R.string.cz_trail_rainbow),
}

private fun TrailPrefs.mode(): TrailMode = when {
    rainbow -> TrailMode.RAINBOW
    followTheme -> TrailMode.THEME
    else -> TrailMode.CUSTOM
}

@Composable
internal fun TrailTab(theme: ThemeController, layouts: LayoutController) {
    val trail = rememberLayoutSnapshot(layouts).prefs.trail
    val glow = rememberThemeSnapshot(theme).palette.glow
    TrailPreview(trail, glow)
    CustomCard {
        CardHeader(stringResource(R.string.trail_show), layouts::resetTrail, { HeaderToggle(stringResource(R.string.trail_show), trail.show, layouts::setTrailShow) })
        Reveal(trail.show) { TrailOptions(trail, layouts) }
    }
}

@Composable
private fun TrailOptions(trail: TrailPrefs, layouts: LayoutController) {
    val mode = trail.mode()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SegmentedChoice(TrailMode.entries, mode, { it.label }) { applyMode(it, layouts) }
        Reveal(mode == TrailMode.CUSTOM) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Swatches(layouts::setTrailColor)
                ColorSliders(trail.color, layouts::setTrailColor)
            }
        }
        ValueSlider(
            stringResource(R.string.trail_width), trail.widthPercent,
            TrailLimits.WIDTH_MIN, TrailLimits.WIDTH_MAX, layouts::setTrailWidth,
        )
        ValueSlider(
            stringResource(R.string.trail_opacity), trail.opacityPercent,
            TrailLimits.OPACITY_MIN, TrailLimits.OPACITY_MAX, layouts::setTrailOpacity,
        )
    }
}

private fun applyMode(mode: TrailMode, layouts: LayoutController) {
    layouts.setTrailRainbow(mode == TrailMode.RAINBOW)
    if (mode != TrailMode.RAINBOW) layouts.setTrailFollow(mode == TrailMode.THEME)
}
