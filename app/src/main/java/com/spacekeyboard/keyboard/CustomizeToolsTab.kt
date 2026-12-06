package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.layout.DigitsMode
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.BarToolPicker
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

@Composable
internal fun ToolsTab(layouts: LayoutController, onMore: (MoreSettings) -> Unit) {
    val prefs = rememberLayoutSnapshot(layouts).prefs
    CustomCard {
        CardHeader(stringResource(R.string.editor_toolbar), layouts::resetToolbar, help = R.string.cz_tools_hint)
        BarToolPicker(layouts)
        SpaceText(stringResource(R.string.typing_number_row), SpaceTheme.typography.titleSmall)
        SegmentedChoice(DigitsMode.entries, prefs.typing.digits, { it.labelRes }, layouts::setDigitsMode)
    }
    MoreSettingsButton(MoreSettings.TYPING, onMore)
}
