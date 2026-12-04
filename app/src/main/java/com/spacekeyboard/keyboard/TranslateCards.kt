package com.spacekeyboard.keyboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.TranslateRoute

private val RouteRadius = 28.dp
private val CardRadius = 24.dp

@Composable
internal fun TranslateRouteCard(
    route: TranslateRoute,
    consent: Boolean,
    askedWithoutConsent: Boolean,
    onDevice: () -> Unit,
    onAi: () -> Unit,
    onConsent: () -> Unit,
) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val device = route == TranslateRoute.DEVICE
    val rim = Brush.linearGradient(
        0f to colors.accentB.copy(alpha = 0.55f),
        0.4f to colors.accentA.copy(alpha = 0.25f),
        0.7f to colors.onSurface.copy(alpha = 0.08f),
        1f to colors.onSurface.copy(alpha = 0.08f),
    )
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(RouteRadius)).background(rim).padding(1.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RouteRadius - 1.dp))
                .background(colors.surface)
                .background(look.card),
        ) {
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ArtStage(R.string.preview_cd_translate) { TranslateArt() }
                RouteHeader(device)
                RouteSwitch(device, consent, onDevice, onAi)
                RouteNote(device, consent, askedWithoutConsent)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
            ConsentRow(consent, onConsent)
        }
    }
}

@Composable
private fun RouteHeader(device: Boolean) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(20.dp)).background(look.primary),
            contentAlignment = Alignment.Center,
        ) {
            TranslateGlyphView(if (device) TranslateGlyph.PHONE else TranslateGlyph.SPARKLE, look.onPrimary, size = 28.dp)
        }
        Column(Modifier.weight(1f)) {
            SpaceText(
                text = stringResource(R.string.settings_translate_route_title),
                style = SpaceTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = colors.onSurfaceVariant,
            )
            SpaceText(
                text = stringResource(if (device) R.string.settings_translate_route_device else R.string.settings_translate_route_ai),
                style = SpaceTheme.typography.display.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
            )
        }
    }
}

@Composable
private fun RouteSwitch(device: Boolean, consent: Boolean, onDevice: () -> Unit, onAi: () -> Unit) {
    val colors = SpaceTheme.colors
    val track = if (colors.isDark) Color.Black.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.07f)
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(track).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        RouteOption(R.string.settings_translate_route_device, device, locked = false, onClick = onDevice, modifier = Modifier.weight(1f))
        RouteOption(R.string.settings_translate_route_ai, !device, locked = !consent, onClick = onAi, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RouteOption(label: Int, selected: Boolean, locked: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = SpaceTheme.colors
    val ink = if (selected) colors.onPrimary else colors.onSurface.copy(alpha = 0.88f)
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.primary else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (locked) SpaceIconView(SpaceIcon.LOCK, ink, size = 15.dp)
        SpaceText(
            text = stringResource(label),
            style = SpaceTheme.typography.body.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            color = ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun RouteNote(device: Boolean, consent: Boolean, askedWithoutConsent: Boolean) {
    val colors = SpaceTheme.colors
    val needs = askedWithoutConsent && !consent
    val text = when {
        needs -> R.string.settings_translate_route_needs_consent
        device -> R.string.settings_translate_route_note_device
        else -> R.string.settings_translate_route_note_ai
    }
    SpaceText(
        text = stringResource(text),
        style = SpaceTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 22.sp),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = if (needs) colors.warning else colors.onSurfaceVariant,
    )
}

@Composable
private fun ConsentRow(consent: Boolean, onOpen: () -> Unit) {
    val colors = SpaceTheme.colors
    val tone = if (consent) colors.success else colors.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !consent, role = Role.Button, onClick = onOpen)
            .heightIn(min = 56.dp)
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceText(
            text = stringResource(R.string.settings_translate_consent_title),
            style = SpaceTheme.typography.body.copy(fontSize = 14.5.sp, fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (consent) SpaceIconView(SpaceIcon.CHECK, tone, size = 16.dp)
            SpaceText(
                text = stringResource(if (consent) R.string.settings_translate_consent_state_on else R.string.settings_translate_consent_state_off),
                style = SpaceTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = tone,
            )
        }
    }
}

@Composable
internal fun TranslateWifiCard(wifiOnly: Boolean, onChange: (Boolean) -> Unit) {
    val note = if (wifiOnly) R.string.settings_translate_models_wifi_on else R.string.settings_translate_models_wifi_off
    LookCard(Modifier.fillMaxWidth(), radius = CardRadius) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = wifiOnly, role = Role.Switch, onValueChange = onChange)
                .heightIn(min = 64.dp)
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SpaceText(
                    text = stringResource(R.string.settings_translate_models_wifi),
                    style = SpaceTheme.typography.body.copy(fontSize = 14.5.sp, fontWeight = FontWeight.Medium),
                )
                SpaceText(
                    text = stringResource(note),
                    style = SpaceTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 19.sp),
                    color = SpaceTheme.colors.onSurfaceVariant,
                )
            }
            PillSwitch(wifiOnly)
        }
    }
}

private val SwitchWidth = 52.dp
private val SwitchHeight = 30.dp
private val ThumbSize = 24.dp
private val ThumbTravel = 22.dp

@Composable
internal fun PillSwitch(checked: Boolean) {
    val colors = SpaceTheme.colors
    val track by animateColorAsState(if (checked) colors.primary else colors.onSurface.copy(alpha = 0.22f), label = "pillTrack")
    val shift by animateDpAsState(if (checked) ThumbTravel else 0.dp, label = "pillThumb")
    Box(Modifier.size(SwitchWidth, SwitchHeight).clip(CircleShape).background(track).padding(3.dp)) {
        Box(Modifier.offset(x = shift).size(ThumbSize).background(Color.White, CircleShape))
    }
}

@Composable
internal fun TranslateWithdraw(asking: Boolean, onAsk: () -> Unit, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val colors = SpaceTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (asking) {
            SpaceText(
                text = stringResource(R.string.settings_translate_withdraw_note),
                style = SpaceTheme.typography.body.copy(fontSize = 13.5.sp, lineHeight = 22.sp),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WithdrawButton(R.string.settings_translate_withdraw, colors.error, colors.error.copy(alpha = 0.12f), colors.error.copy(alpha = 0.5f), onConfirm, Modifier.weight(1f))
                WithdrawButton(R.string.settings_translate_keep, colors.onSurface, colors.onSurface.copy(alpha = 0.06f), colors.onSurface.copy(alpha = 0.16f), onCancel, Modifier.weight(1f))
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, colors.error.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
                    .clickable(role = Role.Button, onClick = onAsk),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpaceIconView(SpaceIcon.TRASH, colors.error, size = 20.dp)
                SpaceText(
                    text = stringResource(R.string.settings_translate_withdraw),
                    style = SpaceTheme.typography.body.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.error,
                )
            }
        }
    }
}

@Composable
internal fun WithdrawButton(label: Int, ink: Color, fill: Color, edge: Color, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, edge, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SpaceText(
            text = stringResource(label),
            style = SpaceTheme.typography.body.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold),
            color = ink,
            maxLines = 1,
        )
    }
}
