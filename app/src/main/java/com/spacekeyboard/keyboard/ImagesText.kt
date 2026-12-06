package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
internal fun pluralText(id: Int, quantity: Int): String =
    LocalContext.current.resources.getQuantityString(id, quantity, quantity)

internal fun localNumber(value: Int): String = String.format(Locale.getDefault(), "%d", value)
