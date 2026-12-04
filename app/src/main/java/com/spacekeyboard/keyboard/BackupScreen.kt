package com.spacekeyboard.keyboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun BackupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var includeWords by rememberSaveable { mutableStateOf(false) }
    var password by rememberSaveable { mutableStateOf("") }
    var repeat by rememberSaveable { mutableStateOf("") }
    var shown by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf(0) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) message = BackupFiles.write(context, uri, includeWords, password.toCharArray())
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) message = BackupFiles.read(context, uri, password.toCharArray())
    }
    ScreenFrame(R.string.backup_title, onBack, roundBack = true, gap = 10.dp) {
        BackupStatusCard(password.isNotEmpty(), message) {
            val problem = BackupRules.exportProblem(password, repeat)
            message = problem ?: 0
            if (problem == null) exporter.launch(BACKUP_FILE)
        }
        BackupWordsCard(includeWords) { includeWords = it }
        BackupPasswordCard(
            password = password,
            repeat = repeat,
            shown = shown,
            onPassword = {
                password = it
                if (!BackupView.showRepeat(it)) repeat = ""
            },
            onRepeat = { repeat = it },
            onShown = { shown = it },
        )
        BackupHowRow { sheet = true }
        BackupImportRow { importer.launch(BACKUP_TYPES) }
        if (sheet) BackupHowSheet { sheet = false }
    }
}

@Composable
private fun BackupWordsCard(includeWords: Boolean, onChange: (Boolean) -> Unit) {
    LookCard(Modifier.fillMaxWidth(), radius = 20.dp) {
        ToggleRow(
            SpaceIcon.CLIPBOARD,
            stringResource(R.string.backup_words),
            stringResource(R.string.backup_words_note),
            includeWords,
            onChange,
            compact = true,
        )
    }
}

@Composable
private fun BackupImportRow(onClick: () -> Unit) {
    LookCard(Modifier.fillMaxWidth(), radius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AutoFixTile(SpaceIcon.IMPORT, size = 36.dp)
            SpaceText(stringResource(R.string.backup_import), SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium), Modifier.weight(1f))
        }
    }
}

private const val BACKUP_FILE = "space-keyboard-backup.json"
private val BACKUP_TYPES = arrayOf("application/json", "text/plain", "application/octet-stream")
