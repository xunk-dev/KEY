package com.spacekeyboard.keyboard.designsystem.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y
import com.spacekeyboard.keyboard.designsystem.theme.SpaceShapes
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.theme.GlassIntensity

private const val NEUTRAL_ALPHA = 0.96f
private const val GLASS_DARK_ALPHA = 0.10f
private const val GLASS_LIGHT_ALPHA = 0.55f
private const val RIM_TOP_DARK = 0.34f
private const val RIM_BOTTOM_DARK = 0.10f
private const val RIM_TOP_LIGHT = 0.16f
private const val RIM_BOTTOM_LIGHT = 0.08f

@Composable
fun glassFill(): Color {
    val colors = SpaceTheme.colors
    val solid = shouldDisableGlass(LocalContext.current, SpaceTheme.glassIntensity, LocalSystemA11y.current.reduceTransparency)
    return when {
        solid || colors.neutral -> colors.containerHigh
        colors.isDark -> Color.White.copy(alpha = GLASS_DARK_ALPHA)
        else -> Color.White.copy(alpha = GLASS_LIGHT_ALPHA)
    }
}

@Composable
fun glassEdge(): Brush {
    val colors = SpaceTheme.colors
    val rim = if (colors.isDark) Color.White else colors.onSurface
    val top = if (colors.isDark) RIM_TOP_DARK else RIM_TOP_LIGHT
    val bottom = if (colors.isDark) RIM_BOTTOM_DARK else RIM_BOTTOM_LIGHT
    return Brush.verticalGradient(listOf(rim.copy(alpha = top), rim.copy(alpha = bottom)))
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = SpaceShapes.lg,
    intensity: GlassIntensity = SpaceTheme.glassIntensity,
    glow: Color = Color.Unspecified,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val disabled = shouldDisableGlass(context, intensity, LocalSystemA11y.current.reduceTransparency)
    val solid = disabled || intensity == GlassIntensity.Off
    val colors = SpaceTheme.colors
    val dark = colors.isDark
    val base = if (dark) colors.containerHigh else colors.surface
    val fill = if (solid) base else if (colors.neutral) base.copy(alpha = NEUTRAL_ALPHA) else glassFill()
    val rimColor = if (dark) Color.White else colors.onSurface
    val rimScale = if (colors.neutral) 1.2f else if (dark) 1f else 0.7f
    val border = rimColor.copy(alpha = glassBorderAlpha(if (solid) GlassIntensity.Off else intensity) * rimScale)
    val glowing = glow != Color.Unspecified
    val glowTone = if (colors.neutral) rimColor else glow
    val edge: Brush = if (glowing) {
        Brush.verticalGradient(listOf(rimColor.copy(alpha = if (dark) 0.18f else 0.10f), glowTone.copy(alpha = if (dark) 0.24f else 0.38f)))
    } else {
        if (solid) SolidColor(border) else glassEdge()
    }
    Box(
        modifier = modifier
            .then(if (glowing) Modifier.spaceGlow(glow, { if (dark) 0.18f else 0.10f }, 12.dp) else Modifier)
            .then(if (dark) Modifier else Modifier.shadow(10.dp, shape, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.18f)))
            .clip(shape)
            .background(fill)
            .border(1.dp, edge, shape),
        content = content
    )
}
