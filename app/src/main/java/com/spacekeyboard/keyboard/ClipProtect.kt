package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

private val SheetRadius = 28.dp
private val BadgeRadius = 12.dp
private val points = listOf(
    SpaceIcon.PHONE to R.string.clipboard_protect_local,
    SpaceIcon.TIMER to R.string.clipboard_point_expiry,
    SpaceIcon.KEY to R.string.clipboard_point_sensitive,
)

@Composable
internal fun ClipProtectRow(onOpen: () -> Unit) {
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
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(BadgeRadius)).background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                SpaceIconView(SpaceIcon.LOCK, colors.primary, size = 20.dp)
            }
            SpaceText(
                text = stringResource(R.string.clipboard_protect_title),
                style = SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
            )
            SpaceIconView(SpaceIcon.CHEVRON, colors.onSurfaceVariant, size = 20.dp)
        }
    }
}

@Composable
internal fun ClipProtectSheet(onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    val none = remember { MutableInteractionSource() }
    val sheet = RoundedCornerShape(topStart = SheetRadius, topEnd = SheetRadius)
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(interactionSource = none, indication = null, onClick = onClose),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sheet)
                    .background(colors.surface)
                    .border(1.dp, colors.outline, sheet)
                    .clickable(interactionSource = none, indication = null, onClick = {})
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp)
                        .size(width = 40.dp, height = 4.dp)
                        .background(colors.onSurface.copy(alpha = 0.25f), RoundedCornerShape(2.dp)),
                )
                SheetHeader(onClose)
                points.forEachIndexed { index, (icon, text) ->
                    if (index > 0) Box(Modifier.fillMaxWidth().padding(start = 50.dp).height(1.dp).background(colors.divider))
                    PointRow(icon, text)
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    val close = stringResource(R.string.clipboard_close)
    Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(
            text = stringResource(R.string.clipboard_protect_title),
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
private fun PointRow(icon: SpaceIcon, text: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AutoFixTile(icon, size = 36.dp)
        SpaceText(stringResource(text), SpaceTheme.typography.body, Modifier.weight(1f))
    }
}
