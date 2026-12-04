package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

internal fun resetTypingOptions(layouts: LayoutController) {
    layouts.setAutoCapitalize(true)
    layouts.setDoubleSpace(true)
    layouts.setTouchAssist(true)
    layouts.setGlide(true)
}

@Composable
internal fun TypingCard(layouts: LayoutController) {
    val typing = rememberLayoutSnapshot(layouts).prefs.typing
    CustomCard {
        CardHeader(stringResource(R.string.cz_typing_title), { resetTypingOptions(layouts) })
        SwitchRow(stringResource(R.string.typing_auto_capitalize), typing.autoCapitalize, layouts::setAutoCapitalize)
        SwitchRow(stringResource(R.string.typing_double_space), typing.doubleSpace, layouts::setDoubleSpace)
        SwitchRow(stringResource(R.string.typing_touch_assist), typing.touchAssist, layouts::setTouchAssist)
        SwitchRow(stringResource(R.string.typing_glide), typing.glide, layouts::setGlide)
    }
}
