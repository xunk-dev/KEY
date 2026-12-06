package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceSectionTitle
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.glass.GlassSurface
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.emoji.data.EmojiSet
import com.spacekeyboard.keyboard.emoji.data.EmojiTypefaces
import com.spacekeyboard.keyboard.emoji.model.SkinTone
import com.spacekeyboard.keyboard.emoji.rememberEmojiSnapshot
import com.spacekeyboard.keyboard.emoji.ui.EmojiGlyph

private const val WAVING_HAND = 0x1F44B
private const val HEART_EYES = 0x1F60D
private const val GRINNING = 0x1F600
private const val MAX_FIXED_CARDS = 3

fun emojiOf(vararg codePoints: Int): String = codePoints.joinToString("") { String(Character.toChars(it)) }

@Composable
fun EmojiScreen(controller: EmojiController, onBack: () -> Unit) {
    val state = rememberEmojiSnapshot(controller)
    val context = LocalContext.current
    val typeface = remember(state.set) { EmojiTypefaces.load(context, state.set) }
    ScreenFrame(R.string.emoji_title, onBack) {
        Note(R.string.emoji_sub)
        EmojiSectionHeader(R.string.emoji_style_title)
        StyleRow(state.set, state.tone, controller::setSet)
        EmojiSectionHeader(R.string.emoji_tone_title)
        ToneRow(state.tone, controller::setTone)
        RecentsSection(state.recents, typeface, controller::clearRecents)
        LicenseRow()
    }
}

@Composable
internal fun EmojiSectionHeader(title: Int, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceSectionTitle(stringResource(title))
        trailing()
    }
}

@Composable
private fun Note(res: Int) {
    SpaceText(stringResource(res), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
}

@Composable
private fun StyleRow(current: EmojiSet, tone: SkinTone, onSelect: (EmojiSet) -> Unit) {
    val scrolls = EmojiSet.entries.size > MAX_FIXED_CARDS
    Row(
        modifier = Modifier.fillMaxWidth().then(if (scrolls) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        EmojiSet.entries.forEach { set ->
            val size = if (scrolls) Modifier.width(120.dp) else Modifier.weight(1f)
            SetCard(set, set == current, tone, size) { onSelect(set) }
        }
    }
}

@Composable
private fun SetCard(set: EmojiSet, selected: Boolean, tone: SkinTone, modifier: Modifier, onSelect: () -> Unit) {
    val context = LocalContext.current
    val typeface = remember(set) { EmojiTypefaces.load(context, set) }
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(26.dp)
    val hand = remember(tone) { emojiOf(WAVING_HAND) + if (tone == SkinTone.NONE) "" else emojiOf(tone.modifier) }
    val fill = if (selected) colors.primaryContainer.copy(alpha = 0.45f) else SpaceTheme.look.card
    val edge = if (selected) colors.primary else colors.outline.copy(alpha = 0.6f)
    Box(
        modifier = modifier
            .heightIn(min = 118.dp)
            .clip(shape)
            .background(fill)
            .border(if (selected) 1.5.dp else 1.dp, edge, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 28.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                EmojiGlyph(emojiOf(HEART_EYES), typeface, 24.dp)
                EmojiGlyph(emojiOf(GRINNING), typeface, 24.dp)
                EmojiGlyph(hand, typeface, 24.dp)
            }
            SpaceText(stringResource(set.labelRes), SpaceTheme.typography.titleSmall, maxLines = 2)
            SpaceText(stringResource(set.licenseRes), SpaceTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        if (selected) {
            Box(
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(22.dp).clip(CircleShape).background(colors.primary),
                contentAlignment = Alignment.Center,
            ) { SpaceIconView(SpaceIcon.CHECK, colors.onPrimary, size = 14.dp) }
        }
    }
}

@Composable
private fun LicenseRow() {
    var open by remember { mutableStateOf(false) }
    val colors = SpaceTheme.colors
    GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(28.dp)) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button) { open = !open }.padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpaceIconView(SpaceIcon.PRIVACY, colors.accentA, size = 24.dp)
                SpaceText(stringResource(R.string.emoji_license_row), SpaceTheme.typography.titleSmall, Modifier.weight(1f))
                SpaceIconView(SpaceIcon.CHEVRON, colors.onSurfaceVariant, Modifier.rotate(if (open) 90f else 0f), 20.dp)
            }
            if (open) {
                Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Note(R.string.emoji_other_apps)
                    Note(R.string.emoji_license)
                }
            }
        }
    }
}
