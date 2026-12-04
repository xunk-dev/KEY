package com.spacekeyboard.keyboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.suggest.SuggestionStore
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val EXPORT_FILE = "space-keyboard-dictionary.txt"
private val TEXT_TYPES = arrayOf("text/plain", "application/octet-stream")

@Composable
internal fun DictionaryFilesCard(store: SuggestionStore, state: DictionaryState) {
    val context = LocalContext.current
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) state.say(DictionaryFiles.write(context, uri, store))
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            state.say(DictionaryFiles.read(context, uri, store))
            state.reload()
        }
    }
    val emptyText = stringResource(R.string.dictionary_export_empty)
    LookCard(Modifier.fillMaxWidth(), radius = 24.dp) {
        Column {
            FileRow(SpaceIcon.IMPORT, R.string.dictionary_import) { importer.launch(TEXT_TYPES) }
            Box(Modifier.fillMaxWidth().padding(start = 68.dp).height(1.dp).background(SpaceTheme.colors.divider))
            FileRow(SpaceIcon.EXPORT, R.string.dictionary_export) {
                if (store.words().isEmpty()) state.say(emptyText) else exporter.launch(EXPORT_FILE)
            }
        }
    }
}

@Composable
private fun FileRow(icon: SpaceIcon, title: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(60.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AutoFixTile(icon)
        SpaceText(stringResource(title), SpaceTheme.typography.body, Modifier.weight(1f))
    }
}
