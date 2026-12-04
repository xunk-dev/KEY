package com.spacekeyboard.keyboard.ime

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.spacekeyboard.keyboard.core.theme.ColorMath

private const val LIGHT_BACKGROUND = 0.5

fun darkBarIconsOn(background: Int): Boolean = ColorMath.luminance(background) > LIGHT_BACKGROUND

@Composable
fun ApplyPaletteBars(background: Int) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, view)
        val dark = darkBarIconsOn(background)
        controller.isAppearanceLightStatusBars = dark
        controller.isAppearanceLightNavigationBars = dark
        window.setBackgroundDrawable(ColorDrawable(background))
    }
}
