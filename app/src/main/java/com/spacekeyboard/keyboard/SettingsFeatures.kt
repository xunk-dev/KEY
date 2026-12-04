package com.spacekeyboard.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val featureScreens = listOf(
    R.string.action_emoji to Screen.EMOJI,
    R.string.action_decorate to Screen.DECORATE,
    R.string.action_clipboard to Screen.CLIPBOARD,
    R.string.action_translate to Screen.TRANSLATE,
    R.string.action_autofix to Screen.AUTOFIX,
    R.string.action_images to Screen.IMAGES,
    R.string.action_shortcuts to Screen.SHORTCUTS,
    R.string.action_setup to Screen.SETUP,
)

private val featureColors = mapOf(
    Screen.EMOJI to Color(0xFFFBBF24),
    Screen.DECORATE to Color(0xFFA78BFA),
    Screen.CLIPBOARD to Color(0xFF60A5FA),
    Screen.TRANSLATE to Color(0xFF34D399),
    Screen.AUTOFIX to Color(0xFFF472B6),
    Screen.IMAGES to Color(0xFF2DD4BF),
    Screen.SHORTCUTS to Color(0xFFFB923C),
    Screen.SETUP to Color(0xFF94A3B8),
)

internal fun featureItems(env: SettingsEnv): List<SettingItem> = featureScreens.map { (label, screen) ->
    SettingItem(label) { title -> FeatureCard(title, screen) { env.onOpen(screen) } }
}

@Composable
private fun FeatureCard(title: AnnotatedString, screen: Screen, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupTile(screen.icon(), featureColors.getValue(screen))
        BasicText(
            text = title,
            modifier = Modifier.weight(1f),
            style = SpaceTheme.typography.titleSmall.copy(color = Glass.Fg, fontSize = 17.sp, fontWeight = FontWeight.Bold),
        )
        SpaceIconView(SpaceIcon.CHEVRON, Glass.Mute, size = 20.dp)
    }
}
