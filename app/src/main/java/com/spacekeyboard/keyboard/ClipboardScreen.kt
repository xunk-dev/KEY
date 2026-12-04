package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.clipboard.ClipPrefsStore
import com.spacekeyboard.keyboard.clipboard.ClipStoreFactory
import com.spacekeyboard.keyboard.clipboard.ClipTabOrder
import com.spacekeyboard.keyboard.designsystem.components.SpaceButton
import com.spacekeyboard.keyboard.designsystem.components.SpaceSectionTitle
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

@Composable
fun ClipboardScreen(layouts: LayoutController, onBack: () -> Unit) {
    val context = LocalContext.current
    val keepOpen = rememberLayoutSnapshot(layouts).prefs.feedback.clipKeepOpen
    val store = remember { ClipPrefsStore(context) }
    var enabled by remember { mutableStateOf(store.enabled()) }
    var window by remember { mutableStateOf(store.window()) }
    var custom by remember { mutableStateOf(store.customSpan()) }
    var order by remember { mutableStateOf(store.tabOrder()) }
    var sheet by remember { mutableStateOf(false) }
    ScreenFrame(R.string.clipboard_title, onBack, roundBack = true) {
        ClipStatusCard(enabled) { value ->
            store.setEnabled(value)
            enabled = value
        }
        ClipSettingsCard(
            keepOpen = keepOpen,
            onKeepOpen = layouts::setClipKeepOpen,
            window = window,
            custom = custom,
            onWindow = {
                store.setWindow(it)
                window = it
            },
            onCustom = {
                store.setCustomSpan(it)
                custom = it
            },
        )
        if (order != ClipTabOrder.DEFAULT) {
            TabOrderReset {
                store.resetTabOrder()
                order = store.tabOrder()
            }
        }
        ClipProtectRow { sheet = true }
        ClipWipeButton { ClipStoreFactory.wipe(context); store.requestWipe() }
    }
    if (sheet) ClipProtectSheet { sheet = false }
}

@Composable
private fun TabOrderReset(onReset: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SpaceSectionTitle(stringResource(R.string.clipboard_tabs_title))
        SpaceText(stringResource(R.string.clipboard_tabs_note), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
        SpaceButton(stringResource(R.string.clipboard_tabs_reset), onReset)
    }
}
