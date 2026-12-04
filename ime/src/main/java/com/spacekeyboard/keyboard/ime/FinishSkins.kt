package com.spacekeyboard.keyboard.ime

import com.spacekeyboard.keyboard.core.theme.ColorMath
import com.spacekeyboard.keyboard.core.theme.KeyFinish
import com.spacekeyboard.keyboard.core.theme.KeyStyle
import com.spacekeyboard.keyboard.core.theme.ThemePalette

internal object FinishSkins {
    private const val NONE = 0
    private const val LIGHT_INK = 0xFFF4F6FF.toInt()
    private const val DARK_INK = 0xFF10131A.toInt()
    private const val FLAT_RADIUS = 8f
    private const val SOFT_RADIUS = 18f
    private const val PAPER_RADIUS = 6f
    private const val CAP_RADIUS = 5f
    private const val NEON_RADIUS = 12f
    private const val CAP_LIFT = 0.08f
    private const val CAP_SINK = 0.2f

    fun of(finish: KeyFinish, style: KeyStyle, role: KeyRole, p: ThemePalette, lit: Boolean): KeySkin = when (finish) {
        KeyFinish.GLASS -> KeySkins.of(style, role, p, lit)
        KeyFinish.FLAT -> flat(role, p, lit)
        KeyFinish.SOFT -> soft(role, p, lit)
        KeyFinish.PAPER -> paper(role, p, lit)
        KeyFinish.MECHANICAL -> mechanical(role, p, lit)
        KeyFinish.NEON -> neon(role, p, lit)
    }

    private fun ink(fill: Int, vararg wanted: Int): Int =
        ColorMath.readableOn(fill, wanted.toList() + listOf(DARK_INK, LIGHT_INK))

    private fun pressed(p: ThemePalette, radius: Float, pill: Boolean, border: Int = NONE, halo: Boolean = false) =
        KeySkin(p.keyPressed, border, NONE, p.keyTextPressed, radius, pill, halo)

    private fun primaryInk(p: ThemePalette) = ink(p.glow, DARK_INK)

    private fun flat(role: KeyRole, p: ThemePalette, lit: Boolean): KeySkin {
        if (lit) return pressed(p, FLAT_RADIUS, false)
        val fill = when (role) {
            KeyRole.LETTER -> p.keyFill
            KeyRole.FUNCTION -> ColorMath.mix(p.keyFill, p.background, 0.35f)
            KeyRole.QUIET -> ColorMath.mix(p.keyFill, p.background, 0.5f)
            KeyRole.CHIP -> ColorMath.mix(p.keyFill, p.background, 0.6f)
            KeyRole.PRIMARY -> p.glow
        }
        val wanted = when (role) {
            KeyRole.PRIMARY -> primaryInk(p)
            KeyRole.CHIP -> p.glow
            else -> p.keyText
        }
        return KeySkin(fill, NONE, NONE, ink(fill, wanted, p.keyText), FLAT_RADIUS, false, false)
    }

    private fun soft(role: KeyRole, p: ThemePalette, lit: Boolean): KeySkin {
        val pill = role == KeyRole.PRIMARY || role == KeyRole.QUIET
        if (lit) return pressed(p, SOFT_RADIUS, pill)
        val shadow = ColorMath.withAlpha(ColorMath.mix(p.background, ColorMath.BLACK, 0.55f), 0.45f)
        val fill = when (role) {
            KeyRole.LETTER -> ColorMath.mix(p.keyFill, p.background, 0.15f)
            KeyRole.FUNCTION -> ColorMath.mix(p.keyFill, p.glow, 0.14f)
            KeyRole.QUIET -> ColorMath.mix(p.keyFill, p.background, 0.3f)
            KeyRole.CHIP -> ColorMath.mix(p.keyFill, p.background, 0.4f)
            KeyRole.PRIMARY -> p.glow
        }
        val wanted = if (role == KeyRole.PRIMARY) primaryInk(p) else if (role == KeyRole.CHIP) p.glow else p.keyText
        val edge = if (role == KeyRole.CHIP) ColorMath.withAlpha(p.glow, 0.35f) else NONE
        return KeySkin(fill, edge, if (role == KeyRole.CHIP) NONE else shadow, ink(fill, wanted, p.keyText), SOFT_RADIUS, pill, false)
    }

    private fun paper(role: KeyRole, p: ThemePalette, lit: Boolean): KeySkin {
        val edge = ColorMath.withAlpha(p.border, 0.55f)
        if (lit) return pressed(p, PAPER_RADIUS, false, edge)
        val lower = ColorMath.withAlpha(ColorMath.mix(p.border, p.background, 0.3f), 0.9f)
        return when (role) {
            KeyRole.PRIMARY -> KeySkin(p.glow, NONE, ColorMath.mix(p.glow, ColorMath.BLACK, 0.3f), primaryInk(p), PAPER_RADIUS, false, false)
            KeyRole.CHIP -> KeySkin(p.keyFill, ColorMath.withAlpha(p.glow, 0.6f), lower, ink(p.keyFill, p.glow, p.keyText), PAPER_RADIUS, false, false)
            KeyRole.FUNCTION -> {
                val fill = ColorMath.mix(p.keyFill, p.border, 0.25f)
                KeySkin(fill, edge, lower, ink(fill, p.keyText), PAPER_RADIUS, false, false)
            }
            else -> KeySkin(p.keyFill, edge, lower, p.keyText, PAPER_RADIUS, false, false)
        }
    }

    private fun mechanical(role: KeyRole, p: ThemePalette, lit: Boolean): KeySkin {
        val rim = ColorMath.withAlpha(ColorMath.mix(p.background, ColorMath.BLACK, 0.6f), 0.9f)
        if (lit) return pressed(p, CAP_RADIUS, false, rim)
        val base = when (role) {
            KeyRole.LETTER -> p.keyFill
            KeyRole.FUNCTION -> ColorMath.mix(p.keyFill, p.background, 0.3f)
            KeyRole.QUIET -> ColorMath.mix(p.keyFill, p.background, 0.2f)
            KeyRole.CHIP -> ColorMath.mix(p.keyFill, p.background, 0.5f)
            KeyRole.PRIMARY -> p.glow
        }
        val lift = if (role == KeyRole.PRIMARY) 0f else CAP_LIFT
        val gradient = KeyGradient(ColorMath.mix(base, ColorMath.WHITE, lift), ColorMath.mix(base, ColorMath.BLACK, CAP_SINK), false)
        val wanted = if (role == KeyRole.PRIMARY) primaryInk(p) else if (role == KeyRole.CHIP) p.glow else p.keyText
        val drop = ColorMath.withAlpha(ColorMath.BLACK, 0.5f)
        return KeySkin(gradient.to, rim, drop, inkOnBoth(gradient, wanted, p.keyText), CAP_RADIUS, false, false, gradient = gradient)
    }

    private fun inkOnBoth(gradient: KeyGradient, vararg wanted: Int): Int {
        val pool = wanted.toList() + listOf(DARK_INK, LIGHT_INK)
        val both = pool.firstOrNull {
            ColorMath.contrast(it, gradient.from) >= ColorMath.TEXT_MINIMUM && ColorMath.contrast(it, gradient.to) >= ColorMath.TEXT_MINIMUM
        }
        return both ?: ink(gradient.to, *wanted)
    }

    private fun neon(role: KeyRole, p: ThemePalette, lit: Boolean): KeySkin {
        val ring = ColorMath.withAlpha(p.glow, 0.9f)
        if (lit) return pressed(p, NEON_RADIUS, false, ring, halo = true)
        if (role == KeyRole.PRIMARY) return KeySkin(p.glow, ring, NONE, primaryInk(p), NEON_RADIUS, false, true)
        val depth = if (role == KeyRole.CHIP) 0.2f else 0.35f
        val fill = ColorMath.mix(p.background, p.keyFill, depth)
        val edge = if (role == KeyRole.CHIP) ColorMath.withAlpha(p.glow, 0.55f) else ring
        return KeySkin(fill, edge, NONE, ink(fill, p.glow, p.keyText), NEON_RADIUS, false, false)
    }
}
