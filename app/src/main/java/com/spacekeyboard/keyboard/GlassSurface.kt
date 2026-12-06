package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

internal object Glass {
    val Bg = Color(0xFF0D0A1F)
    val OrbPink = Color(0xFFDB2777)
    val OrbViolet = Color(0xFF7C3AED)
    val OrbBlue = Color(0xFF2563EB)
    val Fg = Color(0xFFF5F0FF)
    val Mute = Color(0xFFB8ABDB)
    val Note = Color(0xFFCFC4EA)
    val PlateNote = Color(0xFFE3DBF5)
    val Fill = Color.White.copy(alpha = 0.09f)
    val Fill2 = Color.White.copy(alpha = 0.16f)
    val Line = Color.White.copy(alpha = 0.18f)
    val Hi = Color.White.copy(alpha = 0.32f)
    val Acc = Color(0xFFC9A8FF)
    val Acc2 = Color(0xFF8E6CF0)
    val OnAcc = Color(0xFF1C1038)
    val Dim = Color.White.copy(alpha = 0.13f)
    val Edge = Color.Black.copy(alpha = 0.4f)
    val BadgeInk = Color(0xFF16112B)
    val Mark = Color(0xFF6B4FD8)
}

internal object GlassType {
    val RowTitle = 16.sp
    val Note = 14.sp
    val Section = 13.sp
    val Button = 15.sp
    val CardTitle = 17.sp
    val Caption = 12.sp
}

@Composable
internal fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val radius = 28.dp
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Glass.Fill)
            .drawBehind {
                val inset = radius.toPx()
                drawLine(Glass.Hi, Offset(inset, 0.5.dp.toPx()), Offset(size.width - inset, 0.5.dp.toPx()), 1.dp.toPx())
            }
            .border(1.dp, Glass.Line, shape)
            .padding(start = 14.dp, end = 14.dp, bottom = 4.dp),
        content = content,
    )
}

@Composable
internal fun GroupTile(icon: SpaceIcon, color: Color) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(lerp(color, Color.White, 0.12f), lerp(color, Color.Black, 0.22f)))),
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(icon, Color.White, size = 22.dp)
    }
}

@Composable
internal fun SectionHeader(group: SettingGroup) {
    BasicText(
        text = stringResource(group.title),
        modifier = Modifier.padding(start = 6.dp, top = 12.dp, bottom = 10.dp).semantics { heading() },
        style = SpaceTheme.typography.titleSmall.copy(color = Glass.Fg, fontSize = GlassType.CardTitle, fontWeight = FontWeight.Bold),
    )
}

@Composable
internal fun SubHeading(title: Int) {
    BasicText(
        text = stringResource(title),
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp).semantics { heading() },
        style = SpaceTheme.typography.label.copy(color = Glass.Acc, fontSize = GlassType.Section, fontWeight = FontWeight.Bold),
    )
}
