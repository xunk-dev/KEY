package com.spacekeyboard.keyboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.decorate.DecorCategory
import com.spacekeyboard.keyboard.decorate.DecorController
import com.spacekeyboard.keyboard.decorate.DecorStyle
import com.spacekeyboard.keyboard.decorate.Language
import com.spacekeyboard.keyboard.decorate.ScriptLanguage
import com.spacekeyboard.keyboard.decorate.rememberDecorSnapshot
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.theme.lookBackdrop
import com.spacekeyboard.keyboard.designsystem.theme.spaceMaxWidth
import com.spacekeyboard.keyboard.dock.dockContentPadding

private val CardShape = RoundedCornerShape(20.dp)
private val ControlHeight = 56.dp

@Composable
fun DecorateScreen(controller: DecorController, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val state = rememberDecorSnapshot(controller)
    var sample by remember { mutableStateOf("") }
    val written = remember(sample) { ScriptLanguage.of(sample) }
    SyncDecorLanguage(controller, written)
    var category by remember(state.language) { mutableStateOf(DecorCategory.ALL) }
    val shown = sample.ifEmpty { if (state.language == Language.EN) "Space" else "فضاء" }
    val styles = if (state.favoritesOnly) state.styles else state.styles.filter { category.matches(it) }
    AppTheme {
        LazyColumn(
            modifier = Modifier.fillMaxSize().lookBackdrop().systemBarsPadding().spaceMaxWidth(),
            contentPadding = dockContentPadding(SpaceTheme.look.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { RoundHeader(R.string.decorate_title, onBack) }
            item { DecorStage(shown, state.styles, state.active) }
            item { InputRow(sample, { sample = it }, state.language, controller::setLanguage) }
            item {
                FilterTabs(
                    categories = DecorCategory.forLanguage(state.language),
                    selected = category,
                    favoritesOnly = state.favoritesOnly,
                    onCategory = {
                        if (state.favoritesOnly) controller.toggleFavoritesOnly()
                        category = it
                    },
                    onFavorites = { if (!state.favoritesOnly) controller.toggleFavoritesOnly() },
                )
            }
            if (styles.isEmpty() && state.favoritesOnly) {
                item { FootNote(R.string.decorate_empty_favorites, 8.dp) }
            }
            items(styles, key = { it.id }) { style ->
                StyleCard(style, shown, style.id in state.favorites, style.id == state.active, controller)
            }
            item { FootNote(R.string.decorate_note, 4.dp) }
        }
    }
}

@Composable
private fun SyncDecorLanguage(controller: DecorController, written: Language?) {
    val appIsArabic = LocalConfiguration.current.locales[0]?.language == "ar"
    LaunchedEffect(Unit) { controller.setLanguage(if (appIsArabic) Language.AR else Language.EN) }
    LaunchedEffect(written) { written?.let(controller::setLanguage) }
}

@Composable
private fun FootNote(res: Int, vertical: Dp) {
    SpaceText(
        stringResource(res),
        SpaceTheme.typography.bodySmall,
        color = SpaceTheme.colors.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = vertical),
    )
}

@Composable
private fun InputRow(value: String, onChange: (String) -> Unit, language: Language, onLanguage: (Language) -> Unit) {
    val focus = remember { FocusRequester() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { ToolField(Modifier.tapToFocus(focus)) { SampleInput(value, onChange, focus) } }
        LanguageButton(language, onLanguage)
    }
}

@Composable
private fun SampleInput(value: String, onChange: (String) -> Unit, focus: FocusRequester) {
    Box(Modifier.fillMaxWidth().heightIn(min = ControlHeight).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) {
            SpaceText(stringResource(R.string.decorate_hint), SpaceTheme.typography.body, color = SpaceTheme.colors.onSurfaceVariant)
        }
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurface),
            cursorBrush = SolidColor(SpaceTheme.colors.primary),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
    }
}

@Composable
private fun FilterTabs(
    categories: List<DecorCategory>,
    selected: DecorCategory,
    favoritesOnly: Boolean,
    onCategory: (DecorCategory) -> Unit,
    onFavorites: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { category ->
            IconTab(categoryIcon(category), stringResource(categoryLabel(category)), !favoritesOnly && category == selected, Modifier.weight(1f)) {
                onCategory(category)
            }
        }
        IconTab(SpaceIcon.SYM_STARS, stringResource(R.string.decorate_cat_favorites), favoritesOnly, Modifier.weight(1f), onFavorites)
    }
}

@Composable
private fun IconTab(icon: SpaceIcon, label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else look.card)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else look.cardEdge, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(icon, if (selected) colors.primary else colors.onSurfaceVariant, size = 24.dp)
    }
}

@Composable
private fun StyleCard(style: DecorStyle, sample: String, favorite: Boolean, active: Boolean, controller: DecorController) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val fill = if (active) colors.primaryContainer.copy(alpha = 0.55f) else look.card
    val edge = if (active) colors.primary else look.cardEdge
    val preview = stringResource(R.string.decorate_style_desc, sample)
    val favoriteLabel = stringResource(R.string.decorate_favorite_desc)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(CardShape)
            .background(fill)
            .border(if (active) 1.5.dp else look.cardEdgeWidth, edge, CardShape)
            .selectable(selected = active, role = Role.RadioButton) { controller.toggleActive(style.id) }
            .padding(start = 18.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f).padding(vertical = 12.dp), contentAlignment = Alignment.CenterStart) {
            SpaceText(
                style.apply(sample),
                SpaceTheme.typography.title,
                modifier = Modifier.semantics { contentDescription = preview },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (active) SpaceIconView(SpaceIcon.CHECK, colors.primary, size = 20.dp)
        SpaceIconView(
            if (favorite) SpaceIcon.STAR_FILLED else SpaceIcon.STAR,
            if (favorite) colors.primary else colors.onSurfaceVariant,
            Modifier.semantics { contentDescription = favoriteLabel }
                .clickable(role = Role.Button) { controller.toggleFavorite(style.id) }.minTouchTarget(),
            24.dp,
        )
    }
}

private fun categoryLabel(category: DecorCategory): Int = when (category) {
    DecorCategory.ALL -> R.string.decorate_cat_all
    DecorCategory.FONTS -> R.string.decorate_cat_fonts
    DecorCategory.FRAMES -> R.string.decorate_cat_frames
    DecorCategory.MARKS -> R.string.decorate_cat_marks
    DecorCategory.STRETCH -> R.string.decorate_cat_stretch
}

private fun categoryIcon(category: DecorCategory): SpaceIcon = when (category) {
    DecorCategory.ALL -> SpaceIcon.FILTER_ALL
    DecorCategory.FONTS -> SpaceIcon.DECOR_FONTS
    DecorCategory.FRAMES -> SpaceIcon.SYM_FRAMES
    DecorCategory.MARKS -> SpaceIcon.DECOR_MARKS
    DecorCategory.STRETCH -> SpaceIcon.DECOR_STRETCH
}
