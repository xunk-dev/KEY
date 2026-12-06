package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.ModelStatus
import com.spacekeyboard.keyboard.translate.ModelsSnapshot
import com.spacekeyboard.keyboard.translate.OnDeviceModels
import com.spacekeyboard.keyboard.translate.TranslateLanguages
import java.util.Locale

@Composable
internal fun TranslateLangSheet(
    snapshot: ModelsSnapshot,
    wifiOnly: Boolean,
    now: Long,
    locale: Locale,
    act: (ModelAction) -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val named = remember(locale) {
        OnDeviceModels.languages()
            .filter { !TranslateLanguages.isStrong(it) }
            .map { it to TranslateLanguages.displayName(it, locale) }
    }
    val q = query.trim()
    val rows = named.filter { (code, name) ->
        !snapshot.isOn(code) && (q.isEmpty() || name.contains(q, ignoreCase = true) || code == q.lowercase())
    }
    TranslateSheet(stringResource(R.string.settings_translate_langs_title), onClose, fill = true) {
        LanguageSearchField(query) { query = it }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(rows, key = { it.first }) { (code, name) -> LanguageRow(code, name, snapshot, wifiOnly, now, act) }
            if (rows.isEmpty()) item { EmptyRow() }
        }
    }
}

@Composable
private fun LanguageSearchField(query: String, onChange: (String) -> Unit) {
    val colors = SpaceTheme.colors
    val hint = stringResource(R.string.settings_translate_langs_search)
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .height(48.dp)
            .clip(shape)
            .background(colors.onSurface.copy(alpha = 0.06f))
            .border(1.dp, colors.onSurface.copy(alpha = 0.12f), shape)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(SpaceIcon.SEARCH, colors.onSurfaceVariant, size = 18.dp)
        BasicTextField(
            value = query,
            onValueChange = onChange,
            singleLine = true,
            textStyle = SpaceTheme.typography.body.copy(fontSize = 14.5.sp, color = colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier.weight(1f).semantics { contentDescription = hint },
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        SpaceText(hint, SpaceTheme.typography.body.copy(fontSize = 14.5.sp), color = colors.onSurfaceVariant)
                    }
                    field()
                }
            },
        )
    }
}

@Composable
private fun LanguageRow(
    code: String,
    name: String,
    snapshot: ModelsSnapshot,
    wifiOnly: Boolean,
    now: Long,
    act: (ModelAction) -> Unit,
) {
    val colors = SpaceTheme.colors
    val status = snapshot.status[code]
    val downloading = status is ModelStatus.Downloading
    val failed = status is ModelStatus.Failed
    val (sub, tone) = when (status) {
        is ModelStatus.Downloading -> downloadingText(now - status.since, wifiOnly) to colors.onSurfaceVariant
        is ModelStatus.Failed -> failureText(status.reason) to colors.error
        null -> "" to colors.onSurfaceVariant
    }
    Column(Modifier.fillMaxWidth().padding(start = 4.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                SpaceText(name, SpaceTheme.typography.body.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium))
                if (sub.isNotEmpty()) {
                    SpaceText(sub, SpaceTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp), color = tone)
                }
            }
            when {
                downloading -> Unit
                failed -> RoundAction(
                    glyph = TranslateGlyph.RETRY,
                    ink = colors.error,
                    edge = colors.error.copy(alpha = 0.5f),
                    fill = Color.Transparent,
                    label = stringResource(R.string.settings_translate_models_retry_named, name),
                ) { act(ModelAction.Retry(code)) }
                else -> RoundAction(
                    glyph = TranslateGlyph.DOWNLOAD,
                    ink = colors.onSurface,
                    edge = colors.onSurface.copy(alpha = 0.16f),
                    fill = colors.onSurface.copy(alpha = 0.06f),
                    label = stringResource(R.string.settings_translate_models_get_named, name),
                ) { act(ModelAction.Get(code)) }
            }
        }
        if (downloading) IndeterminateBar(Modifier.padding(bottom = 12.dp))
    }
}

@Composable
private fun RoundAction(
    glyph: TranslateGlyph,
    ink: Color,
    edge: Color,
    fill: Color,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(fill)
            .border(1.dp, edge, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        TranslateGlyphView(glyph, ink, size = 20.dp)
    }
}

@Composable
private fun EmptyRow() {
    val colors = SpaceTheme.colors
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
        SpaceText(
            text = stringResource(R.string.settings_translate_langs_none),
            style = SpaceTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
            modifier = Modifier.padding(vertical = 16.dp),
            color = colors.onSurfaceVariant,
        )
    }
}
