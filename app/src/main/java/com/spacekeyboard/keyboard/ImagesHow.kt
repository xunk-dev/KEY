package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.images.ImagePolicy

private const val BYTES_PER_MB = 1024L * 1024L

private val points = listOf(
    HowPoint(SpaceIcon.KEYS, R.string.images_how_keys_title, R.string.images_how_keys_body),
    HowPoint(SpaceIcon.LOCK, R.string.images_how_lock_title, R.string.images_how_lock_body),
    HowPoint(SpaceIcon.FILTER_GIF, R.string.images_how_motion_title, R.string.images_how_motion_body, listOf((ImagePolicy.MAX_GIF_BYTES / BYTES_PER_MB).toInt())),
    HowPoint(
        SpaceIcon.STORAGE,
        R.string.images_how_limit_title,
        R.string.images_how_limit_body,
        listOf(ImagePolicy.LIMIT, (ImagePolicy.MAX_TOTAL_BYTES / BYTES_PER_MB).toInt()),
    ),
)

@Composable
internal fun ImagesHowRow(onOpen: () -> Unit) = HowRow(R.string.images_how_title, onOpen)

@Composable
internal fun ImagesHowSheet(onClose: () -> Unit) = HowSheet(R.string.images_how_title, points, onClose)
