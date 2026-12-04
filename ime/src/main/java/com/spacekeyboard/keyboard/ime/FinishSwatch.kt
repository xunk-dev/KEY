package com.spacekeyboard.keyboard.ime

import com.spacekeyboard.keyboard.core.theme.KeyFinish
import com.spacekeyboard.keyboard.core.theme.KeyStyle
import com.spacekeyboard.keyboard.core.theme.ThemePalette

class FinishSwatch(
    val fill: Int,
    val gradientFrom: Int?,
    val border: Int,
    val shadow: Int,
    val radiusDp: Float,
    val pill: Boolean,
    val halo: Boolean,
)

fun finishSwatch(finish: KeyFinish, palette: ThemePalette, enter: Boolean): FinishSwatch {
    val role = if (enter) KeyRole.PRIMARY else KeyRole.LETTER
    val skin = FinishSkins.of(finish, KeyStyle.GLASS, role, palette, false)
    return FinishSwatch(skin.fill, skin.gradient?.from, skin.border, skin.shadow, skin.radiusDp, skin.pill, skin.halo)
}
