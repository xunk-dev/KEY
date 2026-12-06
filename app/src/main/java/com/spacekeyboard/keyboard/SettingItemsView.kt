package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.motion.RevealEach
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val DependentIndent = 18.dp
private val DependentRail = 2.dp
private const val DEPENDENT_OFF_ALPHA = 0.4f

internal typealias ItemTitle = @Composable (SettingItem) -> AnnotatedString

@Composable
internal fun plainTitle(): ItemTitle = { AnnotatedString(stringResource(it.label)) }

@Composable
internal fun SettingRuns(items: List<SettingItem>, inset: Dp = 0.dp, title: ItemTitle = plainTitle()) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items.runs().forEach { run ->
            key(run.section ?: run.items.first().label) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    run.section?.let { SubHeading(it) }
                    GlassCard(Modifier.fillMaxWidth()) { RevealItems(run.items, inset, title) }
                }
            }
        }
    }
}

@Composable
internal fun RevealItems(items: List<SettingItem>, inset: Dp, title: ItemTitle) {
    RevealEach(items, { it.label }) { position, item ->
        Column {
            if (position > 0 && item.dependsOn == null) GroupDivider(inset)
            SettingItemView(item, title(item))
        }
    }
}

@Composable
internal fun ColumnScope.PlainItems(items: List<SettingItem>, inset: Dp, title: ItemTitle) {
    items.forEachIndexed { position, item ->
        key(item.label) {
            if (position > 0 && item.dependsOn == null) GroupDivider(inset)
            SettingItemView(item, title(item))
        }
    }
}

@Composable
internal fun SettingItemView(item: SettingItem, title: AnnotatedString) {
    val parent = item.dependsOn
    if (parent == null) {
        item.body(title)
        return
    }
    DependentRow(title.text, parent, item.active) { item.body(title) }
}

@Composable
private fun DependentRow(name: String, parent: Int, active: Boolean, content: @Composable () -> Unit) {
    val rail = Glass.Acc2.copy(alpha = if (active) 0.8f else 0.4f)
    val requires = stringResource(R.string.settings_requires, stringResource(parent))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - DependentRail.toPx() else 0f
                drawLine(rail, Offset(x + DependentRail.toPx() / 2, 4.dp.toPx()), Offset(x + DependentRail.toPx() / 2, size.height - 4.dp.toPx()), DependentRail.toPx())
            }
            .padding(start = DependentIndent),
    ) {
        if (active) {
            content()
            return@Column
        }
        Box(Modifier.clearAndSetSemantics { contentDescription = "$name. $requires"; disabled() }) {
            Box(Modifier.alpha(DEPENDENT_OFF_ALPHA)) { content() }
            Box(
                Modifier.matchParentSize().pointerInput(Unit) {
                    awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
                },
            )
        }
        BasicText(
            text = requires,
            modifier = Modifier.padding(bottom = 8.dp).clearAndSetSemantics { },
            style = SpaceTheme.typography.bodySmall.copy(color = Glass.Note, fontSize = GlassType.Note),
        )
    }
}
