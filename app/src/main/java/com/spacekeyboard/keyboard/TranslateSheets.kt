package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.TranslatePolicy
import com.spacekeyboard.keyboard.translate.R as TranslateR

private val SheetRadius = 28.dp
private val BadgeRadius = 12.dp
private const val TALL_SHEET = 0.78f
private const val CAPPED_SHEET = 0.86f

@Composable
internal fun TranslateSheet(
    title: String,
    onClose: () -> Unit,
    fill: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SpaceTheme.colors
    val none = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(topStart = SheetRadius, topEnd = SheetRadius)
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(interactionSource = none, indication = null, onClick = onClose),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val frame = if (fill) Modifier.fillMaxHeight(TALL_SHEET) else Modifier.heightIn(max = maxHeight * CAPPED_SHEET)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(frame)
                    .clip(shape)
                    .background(colors.surface)
                    .border(1.dp, colors.outline, shape)
                    .clickable(interactionSource = none, indication = null, onClick = {})
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .background(colors.onSurface.copy(alpha = 0.25f), RoundedCornerShape(2.dp)),
                )
                SheetHeader(title, onClose)
                content()
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    val close = stringResource(R.string.settings_translate_close)
    Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(
            text = title,
            style = SpaceTheme.typography.title.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.onSurface.copy(alpha = 0.07f))
                .clickable(role = Role.Button, onClick = onClose)
                .semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) {
            SpaceIconView(SpaceIcon.CLOSE, colors.onSurface, size = 18.dp)
        }
    }
}

@Composable
internal fun TranslateHowRow(onOpen: () -> Unit) {
    val colors = SpaceTheme.colors
    LookCard(Modifier.fillMaxWidth(), radius = 22.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clickable(role = Role.Button, onClick = onOpen)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BadgeBox { TranslateGlyphView(TranslateGlyph.INFO, colors.primary) }
            SpaceText(
                text = stringResource(R.string.settings_translate_how_title),
                style = SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
            )
            SpaceIconView(SpaceIcon.CHEVRON, colors.onSurfaceVariant, size = 20.dp)
        }
    }
}

@Composable
internal fun TranslateHowSheet(onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    val points = listOf(
        TranslateGlyph.PHONE to R.string.settings_translate_route_note_device,
        TranslateGlyph.SPARKLE to R.string.settings_translate_how_ai,
        TranslateGlyph.DOWNLOAD to R.string.settings_translate_models_note,
    )
    TranslateSheet(stringResource(R.string.settings_translate_how_title), onClose) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            points.forEachIndexed { index, (glyph, text) ->
                if (index > 0) Box(Modifier.fillMaxWidth().padding(start = 50.dp).height(1.dp).background(colors.divider))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    BadgeBox { TranslateGlyphView(glyph, colors.primary) }
                    SpaceText(
                        text = stringResource(text),
                        style = SpaceTheme.typography.body.copy(fontSize = 14.sp, lineHeight = 24.sp),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(BadgeRadius))
            .background(SpaceTheme.colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
internal fun TranslateConsentSheet(onAgree: () -> Unit, onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    TranslateSheet(stringResource(TranslateR.string.translate_consent_title), onClose) {
        SpaceText(
            text = stringResource(TranslateR.string.translate_consent_body, TranslatePolicy.MAX_TEXT),
            style = SpaceTheme.typography.body.copy(fontSize = 14.sp, lineHeight = 24.sp),
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
        )
        Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WithdrawButton(TranslateR.string.translate_agree, colors.onPrimary, colors.primary, colors.primary, onAgree, Modifier.weight(1f))
            WithdrawButton(TranslateR.string.translate_not_now, colors.onSurface, colors.onSurface.copy(alpha = 0.06f), colors.onSurface.copy(alpha = 0.16f), onClose, Modifier.weight(1f))
        }
    }
}
