package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

internal class HowPoint(val icon: SpaceIcon, val title: Int, val body: Int, val args: List<Any> = emptyList())

@Composable
internal fun HowRow(title: Int, onOpen: () -> Unit, height: Dp = 60.dp, radius: Dp = 24.dp, tile: Dp = 40.dp) {
    LookCard(Modifier.fillMaxWidth(), radius = radius) {
        Row(
            modifier = Modifier.fillMaxWidth().height(height).clickable(role = Role.Button, onClick = onOpen).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AutoFixTile(SpaceIcon.INFO, size = tile)
            SpaceText(stringResource(title), SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), Modifier.weight(1f))
            SpaceIconView(SpaceIcon.CHEVRON, SpaceTheme.colors.onSurfaceVariant, size = 20.dp)
        }
    }
}

@Composable
internal fun HowSheet(title: Int, points: List<HowPoint>, onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    AutoFixSheet(onClose) {
        SheetTitle(title, onClose)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            points.forEachIndexed { index, point ->
                if (index > 0) Box(Modifier.fillMaxWidth().padding(start = 50.dp).height(1.dp).background(colors.divider))
                PointRow(point)
            }
        }
    }
}

@Composable
private fun PointRow(point: HowPoint) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
        AutoFixTile(point.icon, size = 36.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SpaceText(stringResource(point.title), SpaceTheme.typography.body.copy(fontWeight = FontWeight.SemiBold))
            SpaceText(stringResource(point.body, *point.args.toTypedArray()), SpaceTheme.typography.body, color = SpaceTheme.colors.onSurfaceVariant)
        }
    }
}
