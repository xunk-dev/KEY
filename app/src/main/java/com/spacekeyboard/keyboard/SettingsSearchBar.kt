package com.spacekeyboard.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import com.spacekeyboard.keyboard.designsystem.glass.glassEdge
import com.spacekeyboard.keyboard.designsystem.glass.glassFill
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import java.text.NumberFormat

internal class SearchBarState(
    val query: String,
    val onQuery: (String) -> Unit,
    val focused: Boolean,
    val onFocus: (Boolean) -> Unit,
    val focus: FocusRequester,
)

private val QuickTerms = listOf(
    R.string.search_quick_sound,
    R.string.search_quick_vibrate,
    R.string.search_quick_language,
    R.string.search_quick_privacy,
    R.string.search_quick_copy,
)

internal val BarHeight = 58.dp
private const val BAR_SHADE = 0.85f

@Composable
internal fun SettingsHeader(search: SearchBarState, count: Int, onBack: () -> Unit, hidden: Boolean, modifier: Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    var armed by remember(open) { mutableStateOf(false) }
    val showField = open || search.focused || search.query.isNotBlank()
    LaunchedEffect(open) { if (open) search.focus.requestFocus() }
    LaunchedEffect(search.focused) {
        if (open) {
            if (search.focused) armed = true else if (armed && search.query.isBlank()) open = false
        }
    }
    val shade by animateFloatAsState(if (hidden) 1f else 0f, tween(200), label = "settingsBar")
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = BarHeight, bottom = 6.dp)
                .slideAway(hidden),
        ) {
            if (showField) {
                Spacer(Modifier.height(4.dp))
                GlassSearchField(search, Modifier.fillMaxWidth())
            }
            when {
                search.query.isNotBlank() -> ResultCount(count)
                search.focused -> QuickSearch(search)
            }
        }
        SettingsTopBar(stringResource(R.string.dock_settings), shade, onBack, pinned = true) {
            if (!showField) GlassIconButton(SpaceIcon.SEARCH, stringResource(R.string.search_hint)) { open = true } else Spacer(Modifier.size(48.dp))
        }
    }
}

@Composable
private fun GlassIconButton(icon: SpaceIcon, label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(glassFill())
            .border(1.dp, glassEdge(), CircleShape)
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(icon, SpaceTheme.colors.onSurface, size = 20.dp)
    }
}

@Composable
internal fun pageTitleStyle(): TextStyle =
    SpaceTheme.typography.title.copy(color = SpaceTheme.colors.onSurface, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Start)

@Composable
internal fun SettingsTopBar(title: String, shade: Float, onBack: () -> Unit, pinned: Boolean = false, trailing: (@Composable () -> Unit)? = null) {
    val canvas = (SpaceTheme.look.canvas as? SolidColor)?.value ?: SpaceTheme.colors.background
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(canvas.copy(alpha = BAR_SHADE * shade), Color.Transparent)))
            }
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassBackButton(onBack)
        BasicText(
            text = title,
            modifier = Modifier
                .weight(1f)
                .then(if (pinned) Modifier.padding(horizontal = 12.dp).semantics { heading() } else Modifier.graphicsLayer { alpha = shade }),
            style = if (pinned) {
                pageTitleStyle()
            } else {
                SpaceTheme.typography.titleSmall.copy(
                    color = SpaceTheme.colors.onSurface,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            },
        )
        if (trailing != null) trailing() else Spacer(Modifier.size(48.dp))
    }
}

@Composable
private fun ResultCount(count: Int) {
    val text = if (count == 0) stringResource(R.string.search_count_none) else stringResource(R.string.search_count, NumberFormat.getInstance().format(count))
    BasicText(
        text = text,
        modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 10.dp),
        style = SpaceTheme.typography.bodySmall.copy(color = SpaceTheme.colors.onSurfaceVariant, fontSize = 14.sp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickSearch(search: SearchBarState) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QuickTerms.forEach { res ->
            val term = stringResource(res)
            QuickButton(term) {
                search.onQuery(term)
                search.focus.requestFocus()
            }
        }
    }
}

@Composable
private fun QuickButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(glassFill())
            .border(1.dp, glassEdge(), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = SpaceTheme.typography.label.copy(color = SpaceTheme.colors.onSurface, fontSize = 14.sp))
    }
}

@Composable
internal fun GlassBackButton(onBack: () -> Unit) {
    val label = stringResource(R.string.themes_back)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(glassFill())
            .border(1.dp, glassEdge(), CircleShape)
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onBack),
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(SpaceIcon.CHEVRON, SpaceTheme.colors.onSurface, Modifier.graphicsLayer { scaleX = -1f }, size = 20.dp)
    }
}

@Composable
private fun GlassSearchField(search: SearchBarState, modifier: Modifier) {
    val hint = stringResource(R.string.search_hint)
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(glassFill())
            .border(1.dp, if (search.focused) SolidColor(SpaceTheme.colors.primary) else glassEdge(), shape)
            .tapToFocus(search.focus)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(SpaceIcon.SEARCH, if (search.focused) SpaceTheme.colors.primary else SpaceTheme.colors.onSurfaceVariant, size = 18.dp)
        SearchInput(search, hint, Modifier.weight(1f))
        if (search.query.isNotEmpty()) ClearSearchButton { search.onQuery("") }
    }
}

@Composable
private fun SearchInput(search: SearchBarState, hint: String, modifier: Modifier) {
    BasicTextField(
        value = search.query,
        onValueChange = search.onQuery,
        singleLine = true,
        textStyle = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurface, fontSize = 15.sp),
        cursorBrush = SolidColor(SpaceTheme.colors.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        decorationBox = { inner ->
            if (search.query.isEmpty()) BasicText(hint, style = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurfaceVariant, fontSize = 15.sp))
            inner()
        },
        modifier = modifier
            .focusRequester(search.focus)
            .onFocusChanged { search.onFocus(it.isFocused) }
            .semantics { contentDescription = hint },
    )
}

@Composable
private fun ClearSearchButton(onClear: () -> Unit) {
    val label = stringResource(R.string.search_clear)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onClear),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(glassFill()), contentAlignment = Alignment.Center) {
            SpaceIconView(SpaceIcon.CLOSE, SpaceTheme.colors.onSurface, size = 14.dp)
        }
    }
}
