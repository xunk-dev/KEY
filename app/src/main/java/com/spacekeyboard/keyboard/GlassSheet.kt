package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.motion.LocalSheetDismiss
import com.spacekeyboard.keyboard.designsystem.motion.SheetDialog
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val SheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
private const val SHEET_MAX = 0.92f

@Composable
internal fun GlassSheet(title: Int, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val none = remember { MutableInteractionSource() }
    SheetDialog(onClosed = onClose, scrim = Color.Black.copy(alpha = 0.6f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight * SHEET_MAX)
                .clip(SheetShape)
                .sheetBackdrop()
                .border(1.dp, Glass.Line, SheetShape)
                .clickable(interactionSource = none, indication = null, onClick = {})
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 10.dp),
        ) {
            SheetHandle()
            SheetHeader(title, onClose)
            SheetBody(content)
        }
    }
}

@Composable
private fun ColumnScope.SheetBody(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

private fun Modifier.sheetBackdrop(): Modifier = drawBehind {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1A1436), Color(0xFF110D28))))
    glow(Glass.OrbPink.copy(alpha = 0.30f), Offset(40.dp.toPx(), 10.dp.toPx()), 240.dp.toPx())
    glow(Glass.OrbViolet.copy(alpha = 0.26f), Offset(size.width, size.height * 0.7f), 260.dp.toPx())
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.glow(color: Color, center: Offset, radius: Float) {
    drawCircle(Brush.radialGradient(listOf(color, Color.Transparent), center, radius), radius, center)
}

@Composable
private fun ColumnScope.SheetHandle() {
    Box(Modifier.align(Alignment.CenterHorizontally).size(width = 40.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(Glass.Hi))
}

@Composable
private fun SheetHeader(title: Int, onClose: () -> Unit) {
    val close = stringResource(R.string.autofix_close)
    val leave = LocalSheetDismiss.current ?: onClose
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText(
            text = stringResource(title),
            modifier = Modifier.weight(1f).semantics { heading() },
            style = SpaceTheme.typography.title.copy(color = Glass.Fg, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold),
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Glass.Fill2)
                .border(1.dp, Glass.Line, CircleShape)
                .clickable(role = Role.Button, onClick = leave)
                .semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) { SpaceIconView(SpaceIcon.CLOSE, Glass.Fg, size = 18.dp) }
    }
}

@Composable
internal fun PrivacyCard(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    padding: Dp = 14.dp,
    gap: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier.fillMaxWidth().clip(shape).background(Glass.Fill).border(1.dp, Glass.Line, shape).padding(padding),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}
