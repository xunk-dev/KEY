package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon

internal enum class CustomizeTab(val icon: SpaceIcon, val label: Int) {
    STYLE(SpaceIcon.THEME, R.string.ctab_style),
    COLORS(SpaceIcon.OPACITY, R.string.ctab_colors),
    TRAIL(SpaceIcon.TRAIL, R.string.ctab_trail),
    SHAPE(SpaceIcon.RESIZE, R.string.ctab_shape),
    FONT(SpaceIcon.FONT, R.string.ctab_font),
    ORDER(SpaceIcon.ORDER, R.string.ctab_order),
    KEYS(SpaceIcon.KEYS, R.string.ctab_keys),
    TOOLS(SpaceIcon.TOOLS, R.string.ctab_tools),
    TOUCH(SpaceIcon.VIBRATE, R.string.ctab_touch),
    SOUND(SpaceIcon.SOUND, R.string.ctab_sound),
    CLICKS(SpaceIcon.NOTE, R.string.ctab_clicks),
}
