package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.images.ImageFilter
import com.spacekeyboard.keyboard.images.ImageItem
import com.spacekeyboard.keyboard.images.SelectionHeader
import com.spacekeyboard.keyboard.images.countOf
import com.spacekeyboard.keyboard.images.R as ImagesR

private class FilterOption(val filter: ImageFilter, val icon: SpaceIcon, val label: Int)

private val filters = listOf(
    FilterOption(ImageFilter.ALL, SpaceIcon.FILTER_ALL, ImagesR.string.images_filter_all),
    FilterOption(ImageFilter.GIF, SpaceIcon.FILTER_GIF, ImagesR.string.images_filter_gif),
    FilterOption(ImageFilter.STICKER, SpaceIcon.FILTER_STICKER, ImagesR.string.images_filter_stickers),
)

internal fun LazyGridScope.libraryItems(state: ImagesState, shown: List<ImageItem>) {
    if (state.items.isEmpty()) return
    item(key = "controls", span = { GridItemSpan(maxLineSpan) }) { LibraryControls(state, shown) }
    if (shown.isEmpty()) {
        item(key = "none", span = { GridItemSpan(maxLineSpan) }) {
            SpaceText(
                text = stringResource(ImagesR.string.images_empty_filtered),
                style = SpaceTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 12.dp),
                color = SpaceTheme.colors.onSurfaceVariant,
            )
        }
        return
    }
    itemsIndexed(shown, key = { _, item -> item.id }) { index, item -> ImageCell(state, item, index, shown.size) }
}

@Composable
private fun LibraryControls(state: ImagesState, shown: List<ImageItem>) {
    if (state.selecting) SelectingRow(state, shown) else FilterRow(state)
}

@Composable
private fun FilterRow(state: ImagesState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEach { option ->
                val text = stringResource(option.label) + " " + localNumber(state.items.countOf(option.filter))
                FilterPill(text, option.icon, state.filter == option.filter) { state.filter = option.filter }
            }
        }
        TextAction(stringResource(R.string.select_action), SpaceIcon.CHECK) { state.startSelecting() }
    }
}

@Composable
private fun SelectingRow(state: ImagesState, shown: List<ImageItem>) {
    val header = SelectionHeader.of(state.selection.count)
    val text = when (header) {
        SelectionHeader.Prompt -> stringResource(R.string.images_select_prompt)
        is SelectionHeader.Count -> pluralText(R.plurals.images_selected_count, header.count)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(text, SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), Modifier.weight(1f))
        TextAction(stringResource(R.string.select_all_action), null) { state.selectAll(shown) }
        TextAction(stringResource(R.string.cancel_action), null) { state.cancel() }
    }
}

@Composable
private fun FilterPill(text: String, icon: SpaceIcon, selected: Boolean, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val shape = RoundedCornerShape(14.dp)
    val paint = if (selected) Modifier.background(look.primary) else Modifier.background(look.field).border(1.dp, colors.outline, shape)
    val ink = if (selected) look.onPrimary else colors.onSurface
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(shape)
            .then(paint)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(icon, ink, size = 18.dp)
        SpaceText(text, SpaceTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = ink, maxLines = 1)
    }
}

@Composable
internal fun TextAction(text: String, icon: SpaceIcon?, onClick: () -> Unit) {
    val tone = SpaceTheme.colors.primary
    Row(
        modifier = Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) SpaceIconView(icon, tone, size = 18.dp)
        SpaceText(text, SpaceTheme.typography.titleSmall, color = tone, maxLines = 1)
    }
}
