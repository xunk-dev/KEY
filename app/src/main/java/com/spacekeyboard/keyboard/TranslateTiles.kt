package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.ModelFailure
import com.spacekeyboard.keyboard.translate.ModelStatus
import com.spacekeyboard.keyboard.translate.ModelsSnapshot
import com.spacekeyboard.keyboard.translate.OnDeviceModels
import com.spacekeyboard.keyboard.translate.TranslateLanguages
import java.util.Locale

private const val COLUMNS = 3
private val TileRadius = 18.dp

private enum class TileState { IDLE, DOWNLOADING, REMOVING, INSTALLED, CONFIRM, FAILED }

private fun tileState(code: String, snapshot: ModelsSnapshot, confirming: Boolean): TileState {
    val status = snapshot.status[code]
    return when {
        code in snapshot.removing -> TileState.REMOVING
        status is ModelStatus.Downloading -> TileState.DOWNLOADING
        status is ModelStatus.Failed -> TileState.FAILED
        snapshot.isInstalled(code) && confirming -> TileState.CONFIRM
        snapshot.isInstalled(code) -> TileState.INSTALLED
        else -> TileState.IDLE
    }
}

@Composable
internal fun TileGrid(
    codes: List<String>,
    snapshot: ModelsSnapshot,
    wifiOnly: Boolean,
    now: Long,
    confirming: String?,
    locale: Locale,
    act: (ModelAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        codes.chunked(COLUMNS).forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                line.forEach { code ->
                    LanguageTile(
                        code = code,
                        name = TranslateLanguages.displayName(code, locale),
                        snapshot = snapshot,
                        wifiOnly = wifiOnly,
                        now = now,
                        confirming = confirming == code,
                        act = act,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                repeat(COLUMNS - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun LanguageTile(
    code: String,
    name: String,
    snapshot: ModelsSnapshot,
    wifiOnly: Boolean,
    now: Long,
    confirming: Boolean,
    act: (ModelAction) -> Unit,
    modifier: Modifier,
) {
    val colors = SpaceTheme.colors
    val status = snapshot.status[code]
    val state = tileState(code, snapshot, confirming)
    val action: ModelAction? = when (state) {
        TileState.REMOVING, TileState.DOWNLOADING -> null
        TileState.FAILED -> ModelAction.Retry(code)
        TileState.INSTALLED, TileState.CONFIRM -> ModelAction.Remove(code)
        TileState.IDLE -> ModelAction.Get(code)
    }
    val (edge, fill) = when (state) {
        TileState.INSTALLED -> colors.success.copy(alpha = 0.45f) to colors.success.copy(alpha = 0.08f)
        TileState.CONFIRM -> colors.error.copy(alpha = 0.6f) to colors.error.copy(alpha = 0.12f)
        TileState.FAILED -> colors.error.copy(alpha = 0.5f) to colors.onSurface.copy(alpha = 0.05f)
        TileState.DOWNLOADING, TileState.REMOVING -> colors.primary.copy(alpha = 0.45f) to colors.onSurface.copy(alpha = 0.05f)
        TileState.IDLE -> colors.onSurface.copy(alpha = 0.10f) to colors.onSurface.copy(alpha = 0.05f)
    }
    val spoken = tileSpokenState(state, status, now, wifiOnly)
    val label = stringResource(R.string.settings_translate_models_tile_label, name, spoken)
    val shape = RoundedCornerShape(TileRadius)
    Column(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, edge, shape)
            .clickable(enabled = action != null, role = Role.Button) { action?.let(act) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .clearAndSetSemantics { contentDescription = label },
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            SpaceText(
                text = name,
                style = SpaceTheme.typography.body.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
            )
            Spacer(Modifier.height(8.dp))
            TileStatus(state, status, now, wifiOnly)
        }
    }
}

@Composable
private fun tileSpokenState(state: TileState, status: ModelStatus?, now: Long, wifiOnly: Boolean): String = when (state) {
    TileState.IDLE -> stringResource(R.string.settings_translate_models_get)
    TileState.DOWNLOADING -> downloadingText(now - (status as ModelStatus.Downloading).since, wifiOnly)
    TileState.REMOVING -> stringResource(R.string.settings_translate_models_removing)
    TileState.INSTALLED -> stringResource(R.string.settings_translate_models_installed)
    TileState.CONFIRM -> stringResource(R.string.settings_translate_models_tile_remove)
    TileState.FAILED -> failureText((status as ModelStatus.Failed).reason)
}

@Composable
private fun TileStatus(state: TileState, status: ModelStatus?, now: Long, wifiOnly: Boolean) {
    val colors = SpaceTheme.colors
    when (state) {
        TileState.IDLE -> StatusLine(
            glyph = { TranslateGlyphView(TranslateGlyph.DOWNLOAD, colors.onSurfaceVariant, size = 14.dp, pen = 2f) },
            text = stringResource(R.string.settings_translate_models_get),
            ink = colors.onSurfaceVariant,
            bold = false,
        )
        TileState.DOWNLOADING -> BarLine(tileDownloadingText((status as ModelStatus.Downloading).since, now, wifiOnly))
        TileState.REMOVING -> BarLine(stringResource(R.string.settings_translate_models_removing))
        TileState.INSTALLED -> StatusLine(
            glyph = { SpaceIconView(SpaceIcon.CHECK, colors.success, size = 14.dp) },
            text = stringResource(R.string.settings_translate_models_installed),
            ink = colors.success,
            bold = true,
        )
        TileState.CONFIRM -> StatusLine(
            glyph = { TranslateGlyphView(TranslateGlyph.TRASH_SMALL, colors.error, size = 14.dp, pen = 2f) },
            text = stringResource(R.string.settings_translate_models_tile_remove),
            ink = colors.error,
            bold = true,
        )
        TileState.FAILED -> StatusLine(
            glyph = { TranslateGlyphView(TranslateGlyph.RETRY, colors.error, size = 14.dp, pen = 2f) },
            text = shortFailure((status as ModelStatus.Failed).reason),
            ink = colors.error,
            bold = true,
        )
    }
}

@Composable
private fun StatusLine(glyph: @Composable () -> Unit, text: String, ink: Color, bold: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        glyph()
        SpaceText(
            text = text,
            style = SpaceTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal),
            color = ink,
        )
    }
}

@Composable
private fun BarLine(text: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SpaceText(
            text = text,
            style = SpaceTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = SpaceTheme.colors.onSurfaceVariant,
        )
        IndeterminateBar()
    }
}

@Composable
private fun tileDownloadingText(since: Long, now: Long, wifiOnly: Boolean): String = when {
    now - since < OnDeviceModels.SLOW_AFTER_MS -> stringResource(R.string.settings_translate_models_tile_downloading)
    wifiOnly -> stringResource(R.string.settings_translate_models_tile_wifi)
    else -> stringResource(R.string.settings_translate_models_tile_slow)
}

@Composable
private fun shortFailure(reason: ModelFailure): String = stringResource(
    when (reason) {
        ModelFailure.NETWORK -> R.string.settings_translate_models_tile_fail_network
        ModelFailure.STORAGE -> R.string.settings_translate_models_tile_fail_storage
        ModelFailure.OTHER -> R.string.settings_translate_models_tile_fail_other
    },
)
