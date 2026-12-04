package com.spacekeyboard.keyboard

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import com.spacekeyboard.keyboard.designsystem.glass.glassEdge
import com.spacekeyboard.keyboard.designsystem.glass.glassFill
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val SELECTED_FILL = 0.12f

@Composable
internal fun CustomizeTabBar(selected: CustomizeTab, onSelect: (CustomizeTab) -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(shape)
            .background(glassFill())
            .border(1.dp, glassEdge(), shape)
            .horizontalScroll(rememberScrollState())
            .padding(3.dp)
            .semantics { contentDescription = "" },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        CustomizeTab.entries.forEach { TabItem(it, it == selected, onSelect) }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun TabItem(tab: CustomizeTab, selected: Boolean, onSelect: (CustomizeTab) -> Unit) {
    val colors = SpaceTheme.colors
    val ink = if (selected) colors.onSurface else colors.onSurfaceVariant
    val shape = RoundedCornerShape(percent = 50)
    val requester = remember { BringIntoViewRequester() }
    val name = stringResource(tab.label)
    LaunchedEffect(selected) { if (selected) requester.bringIntoView() }
    Row(
        modifier = Modifier
            .bringIntoViewRequester(requester)
            .height(40.dp)
            .widthIn(min = 40.dp)
            .clip(shape)
            .background(if (selected) colors.onSurface.copy(alpha = SELECTED_FILL) else Color.Transparent)
            .border(1.dp, if (selected) colors.outline else Color.Transparent, shape)
            .selectable(selected = selected, role = Role.Tab) { onSelect(tab) }
            .semantics { contentDescription = name }
            .animateContentSize()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(tab.icon, ink, size = 20.dp)
        if (selected) SpaceText(name, SpaceTheme.typography.label, color = ink, maxLines = 1)
    }
}
