package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable

@Composable
internal fun ClipWipeButton(onWipe: () -> Unit) {
    WipeAction(R.string.clipboard_wipe, R.string.clipboard_wipe_ask, R.string.clipboard_wipe_yes, R.string.clipboard_wipe_no, onWipe)
}

@Composable
internal fun WipeAction(label: Int, ask: Int, yes: Int, no: Int, onWipe: () -> Unit) {
    DangerConfirm(action = label, ask = ask, yes = yes, no = no, onConfirm = onWipe)
}
