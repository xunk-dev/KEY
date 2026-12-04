package com.spacekeyboard.keyboard.core.layout

import com.spacekeyboard.keyboard.core.theme.ColorMath
import com.spacekeyboard.keyboard.core.theme.Hsv

object TrailLimits {
    const val WIDTH_MIN = 40
    const val WIDTH_MAX = 240
    const val WIDTH_DEFAULT = 100
    const val OPACITY_MIN = 20
    const val OPACITY_MAX = 100
    const val OPACITY_DEFAULT = 78
    const val BASE_WIDTH_DP = 5f
    const val DEFAULT_COLOR = 0xFF5BC8FF.toInt()
    const val RAINBOW_STEP_DEG = 7f
}

data class TrailPrefs(
    val show: Boolean = true,
    val followTheme: Boolean = true,
    val color: Int = TrailLimits.DEFAULT_COLOR,
    val rainbow: Boolean = false,
    val widthPercent: Int = TrailLimits.WIDTH_DEFAULT,
    val opacityPercent: Int = TrailLimits.OPACITY_DEFAULT,
) {
    fun widthDp(): Float = TrailLimits.BASE_WIDTH_DP * widthPercent / 100f

    fun alpha(): Int = (opacityPercent * 255 / 100).coerceIn(0, 255)

    fun solid(glow: Int): Int = ColorMath.opaque(if (followTheme) glow else color)

    fun rainbowAt(step: Int): Int = rainbowColor(step)

    fun sanitized(): TrailPrefs = copy(
        color = ColorMath.opaque(color),
        widthPercent = widthPercent.coerceIn(TrailLimits.WIDTH_MIN, TrailLimits.WIDTH_MAX),
        opacityPercent = opacityPercent.coerceIn(TrailLimits.OPACITY_MIN, TrailLimits.OPACITY_MAX),
    )

    companion object {
        fun rainbowColor(step: Int): Int = Hsv((step * TrailLimits.RAINBOW_STEP_DEG) % 360f, 0.85f, 1f).toArgb()
    }
}
