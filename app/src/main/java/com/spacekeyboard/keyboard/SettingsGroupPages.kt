package com.spacekeyboard.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.dock.LocalDockInset
import com.spacekeyboard.keyboard.designsystem.motion.RevealEach

private val TileSize = 42.dp
private val TileGap = 14.dp

internal val TileInset = TileSize + TileGap

@Composable
internal fun GroupListBody(groups: List<SettingGroup>, scroll: ScrollState, header: Dp, onPick: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(start = 16.dp, end = 16.dp, top = header + 6.dp, bottom = LocalDockInset.current + 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val byBand = groups.withIndex().groupBy { it.value.band }
        SettingsBand.entries.forEach { band ->
            val entries = byBand[band].orEmpty()
            if (entries.isNotEmpty()) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BandTitle(stringResource(band.title), entries.first().value.color)
                    GroupCard(entries, onPick)
                }
            }
        }
    }
}

@Composable
private fun BandTitle(text: String, color: Color) {
    BasicText(
        text = text,
        modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
        style = SpaceTheme.typography.label.copy(color = color, fontSize = GlassType.Section, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun GroupCard(entries: List<IndexedValue<SettingGroup>>, onPick: (Int) -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        entries.forEachIndexed { position, entry ->
            if (position > 0) GroupDivider()
            GroupEntry(entry.value) { onPick(entry.index) }
        }
    }
}

@Composable
internal fun GroupDivider(inset: Dp = TileInset) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = inset)
            .height(1.dp)
            .background(SpaceTheme.colors.outline),
    )
}

@Composable
private fun GroupEntry(group: SettingGroup, onClick: () -> Unit) {
    val count = group.items.size
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(TileGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupTile(group.icon, group.color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            BasicText(
                text = stringResource(group.title),
                style = SpaceTheme.typography.titleSmall.copy(color = SpaceTheme.colors.onSurface, fontSize = GlassType.CardTitle, fontWeight = FontWeight.Bold),
            )
            BasicText(
                text = group.summary?.invoke() ?: LocalContext.current.resources.getQuantityString(R.plurals.settings_group_options, count, count),
                style = SpaceTheme.typography.bodySmall.copy(color = SpaceTheme.colors.onSurfaceVariant, fontSize = GlassType.Note),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SpaceIconView(SpaceIcon.CHEVRON, SpaceTheme.colors.onSurfaceVariant, size = 20.dp)
    }
}

@Composable
internal fun GroupHeader(group: SettingGroup, onBack: () -> Unit, hidden: Boolean, modifier: Modifier) {
    val shade by animateFloatAsState(if (hidden) 1f else 0f, tween(200), label = "groupBar")
    val title = stringResource(group.title)
    Box(modifier.fillMaxWidth()) {
        BasicText(
            text = title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, top = BarHeight, bottom = 12.dp)
                .slideAway(hidden)
                .semantics { heading() },
            style = SpaceTheme.typography.title.copy(color = SpaceTheme.colors.onSurface, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold),
        )
        SettingsTopBar(title, shade, onBack)
    }
}

@Composable
internal fun GroupDetailBody(group: SettingGroup, scroll: ScrollState, header: Dp) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(start = 16.dp, end = 16.dp, top = header + 6.dp, bottom = LocalDockInset.current + 40.dp),
    ) {
        if (group.plain) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                group.items.runs().forEach { run ->
                    key(run.section ?: run.items.first().label) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            run.section?.let { SubHeading(it) }
                            RevealEach(run.items, { it.label }) { _, item -> item.body(AnnotatedString(stringResource(item.label))) }
                        }
                    }
                }
            }
        } else {
            SettingRuns(group.items, inset = if (group.cards) TileInset else 0.dp)
        }
    }
}
