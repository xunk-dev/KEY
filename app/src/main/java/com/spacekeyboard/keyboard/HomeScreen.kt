package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.KeyboardStatus
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.motion.depthAuto
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun HomeScreen(status: KeyboardStatus, onEnable: () -> Unit, onPick: () -> Unit) {
    ScreenFrame(R.string.app_name, onBack = null, header = { HomeHeader(status) }) {
        HomeHero(status, onEnable, onPick, Modifier.depthAuto())
    }
}

@Composable
internal fun SampleField(value: String, onChange: (String) -> Unit) {
    val look = SpaceTheme.look
    val hint = stringResource(R.string.sample_hint)
    val focus = remember { FocusRequester() }
    LookCard(
        modifier = Modifier.fillMaxWidth().tapToFocus(focus),
        radius = look.fieldRadius,
        fill = look.field,
        edge = look.fieldEdge,
        edgeWidth = look.fieldEdgeWidth,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            textStyle = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurface),
            cursorBrush = SolidColor(SpaceTheme.colors.primary),
            decorationBox = { inner ->
                if (value.isEmpty()) SpaceText(hint, SpaceTheme.typography.body, color = SpaceTheme.colors.onSurfaceVariant)
                inner()
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .focusRequester(focus),
        )
    }
}
