package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.designsystem.theme.lookBackdrop
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.motion.DepthCounter
import com.spacekeyboard.keyboard.designsystem.motion.LocalDepthCounter
import com.spacekeyboard.keyboard.designsystem.motion.depthAuto
import com.spacekeyboard.keyboard.dock.LocalDockInset
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.theme.spaceMaxWidth

@Composable
internal fun ScreenFrame(
    title: Int,
    onBack: (() -> Unit)?,
    scrollable: Boolean = true,
    roundBack: Boolean = false,
    fixedHeight: Boolean = false,
    gap: Dp = 16.dp,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onBack != null) BackHandler(onBack = onBack)
    val scroll = rememberScrollState()
    val depth = remember { DepthCounter() }
    LaunchedEffect(Unit) { depth.close() }
    AppTheme {
      CompositionLocalProvider(LocalDepthCounter provides depth) {
        val look = SpaceTheme.look
        Column(
            modifier = Modifier
                .fillMaxSize()
                .lookBackdrop()
                .systemBarsPadding()
                .then(if (fixedHeight) Modifier else Modifier.verticalScroll(scroll, enabled = scrollable))
                .padding(bottom = LocalDockInset.current)
                .spaceMaxWidth()
                .padding(look.screenPadding),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (header != null) {
                Box(Modifier.depthAuto()) { header() }
            } else if (onBack != null) {
                RoundHeader(title, onBack, Modifier.depthAuto())
            } else {
                SpaceText(stringResource(title), SpaceTheme.typography.display, Modifier.depthAuto().semantics { heading() })
            }
            content()
        }
      }
    }
}

@Composable
internal fun RoundHeader(title: Int, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        GlassBackButton(onBack)
        SpaceText(
            text = stringResource(title),
            style = SpaceTheme.typography.display.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
internal fun BodyText(res: Int) {
    SpaceText(stringResource(res), SpaceTheme.typography.body, color = SpaceTheme.colors.onSurfaceVariant)
}

internal fun Modifier.minTouchTarget(): Modifier = sizeIn(minWidth = 48.dp, minHeight = 48.dp).wrapContentSize(Alignment.Center)
