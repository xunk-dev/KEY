package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon

private val backupPoints = listOf(
    HowPoint(SpaceIcon.FILE, R.string.backup_how_file_title, R.string.backup_how_file_body),
    HowPoint(SpaceIcon.LOCK, R.string.backup_how_lock_title, R.string.backup_how_lock_body),
    HowPoint(SpaceIcon.KEYS, R.string.backup_how_lost_title, R.string.backup_how_lost_body),
    HowPoint(SpaceIcon.IMPORT, R.string.backup_how_restore_title, R.string.backup_how_restore_body),
)

@Composable
internal fun BackupHowRow(onOpen: () -> Unit) = HowRow(R.string.backup_how_title, onOpen, height = 56.dp, radius = 20.dp, tile = 36.dp)

@Composable
internal fun BackupHowSheet(onClose: () -> Unit) = HowSheet(R.string.backup_how_title, backupPoints, onClose)
