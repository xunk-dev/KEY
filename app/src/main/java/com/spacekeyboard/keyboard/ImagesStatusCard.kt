package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.images.ImagePolicy
import com.spacekeyboard.keyboard.images.ImageStatus

private const val FULL_ALPHA = 0.4f

@Composable
internal fun ImagesStatusCard(items: Int, onAdd: () -> Unit) {
    val status = ImageStatus.of(items)
    val filled = status != ImageStatus.EMPTY
    LookCard(Modifier.fillMaxWidth(), radius = 26.dp) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArtStage(if (filled) R.string.images_art_cd else R.string.images_art_empty_cd, height = 140.dp) { ImagesArt(filled) }
            StatusLine(status, items)
            PrimaryAction(stringResource(R.string.images_add_button), SpaceIcon.ADD, onAdd, dim = status == ImageStatus.FULL)
        }
    }
}

@Composable
private fun StatusLine(status: ImageStatus, items: Int) {
    val colors = SpaceTheme.colors
    val (text, tone) = when (status) {
        ImageStatus.EMPTY -> stringResource(R.string.images_status_empty) to colors.onSurfaceVariant
        ImageStatus.NEAR_LIMIT -> pluralText(R.plurals.images_status_near, ImageStatus.remaining(items)) to colors.warning
        ImageStatus.FULL -> stringResource(R.string.images_status_full, ImagePolicy.LIMIT) to colors.error
        ImageStatus.NORMAL -> return
    }
    SpaceText(text, SpaceTheme.typography.bodySmall, Modifier.padding(horizontal = 6.dp), color = tone)
}
