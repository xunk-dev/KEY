package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.images.ImageItem
import com.spacekeyboard.keyboard.images.ImageKind
import com.spacekeyboard.keyboard.images.ui.ImageThumb
import com.spacekeyboard.keyboard.images.R as ImagesR

private const val EDGE_ALPHA = 0.35f
private const val SHADE_ALPHA = 0.18f
private const val BADGE_ALPHA = 0.8f
private const val MARK_SCRIM = 0.35f
private val CellRadius = 16.dp

@Composable
internal fun ImageCell(state: ImagesState, item: ImageItem, index: Int, total: Int) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(CellRadius)
    val selecting = state.selecting
    val chosen = selecting && state.selection.has(item.id)
    val sticker = item.kind == ImageKind.STICKER
    val label = stringResource(ImagesR.string.images_item_desc, stringResource(kindLabel(item.kind)), index + 1, total)
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(if (sticker) colors.container else Color.Transparent)
            .border(1.dp, colors.outline.copy(alpha = EDGE_ALPHA), shape)
            .semantics { contentDescription = label; selected = chosen }
            .clickable(role = Role.Button) { if (selecting) state.toggle(item.id) else state.begin(item.id) },
    ) {
        ImageThumb(state.store, item, Modifier.fillMaxSize().padding(if (sticker) 6.dp else 0.dp), crop = !sticker)
        if (item.kind == ImageKind.GIF) GifBadge(Modifier.align(Alignment.BottomStart).padding(4.dp))
        if (chosen) Box(Modifier.matchParentSize().background(colors.primary.copy(alpha = SHADE_ALPHA)).border(3.dp, colors.primary, shape))
        if (selecting) SelectMark(chosen, Modifier.align(Alignment.TopEnd).padding(6.dp))
    }
}

private fun kindLabel(kind: ImageKind): Int = when (kind) {
    ImageKind.GIF -> ImagesR.string.images_label_gif
    ImageKind.STICKER -> ImagesR.string.images_label_sticker
    ImageKind.PHOTO -> ImagesR.string.images_label
}

@Composable
private fun GifBadge(modifier: Modifier) {
    val colors = SpaceTheme.colors
    SpaceText(
        text = stringResource(ImagesR.string.images_filter_gif),
        style = SpaceTheme.typography.bodySmall,
        color = colors.onSurface,
        modifier = modifier.clip(RoundedCornerShape(6.dp)).background(colors.containerHigh.copy(alpha = BADGE_ALPHA)).padding(horizontal = 5.dp),
    )
}

@Composable
private fun SelectMark(chosen: Boolean, modifier: Modifier) {
    val look = SpaceTheme.look
    val colors = SpaceTheme.colors
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (chosen) colors.primary else Color.Black.copy(alpha = MARK_SCRIM))
            .border(2.dp, if (chosen) colors.primary else Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (chosen) SpaceIconView(SpaceIcon.CHECK, look.onPrimary, size = 14.dp)
    }
}
