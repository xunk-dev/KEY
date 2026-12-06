package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.theme.ThemeController

internal fun resetEverything(resetLayouts: () -> Unit, resetColors: () -> Unit) {
    resetLayouts()
    resetColors()
}

@Composable
internal fun ResetAllCard(theme: ThemeController, layouts: LayoutController) {
    CustomCard {
        CardHeader(stringResource(R.string.cz_reset_all_title), help = R.string.cz_reset_all_note)
        DangerConfirm(
            action = R.string.cz_reset_all_button,
            ask = R.string.cz_reset_all_confirm,
            yes = R.string.cz_reset_all_yes,
            no = R.string.cz_reset_all_cancel,
        ) { resetEverything(layouts::resetAll, theme::resetColors) }
    }
}

@Composable
internal fun ConfirmReset(onConfirm: () -> Unit, onCancel: () -> Unit) {
    ConfirmPanel(R.string.cz_reset_all_confirm, R.string.cz_reset_all_yes, R.string.cz_reset_all_cancel, onYes = onConfirm, onNo = onCancel)
}
