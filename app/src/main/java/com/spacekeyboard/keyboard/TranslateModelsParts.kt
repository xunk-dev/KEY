package com.spacekeyboard.keyboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.ModelFailure
import com.spacekeyboard.keyboard.translate.OnDeviceModels

@Composable
internal fun DashedButton(label: String, showSearch: Boolean?, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val edge = colors.primary.copy(alpha = 0.4f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                val pen = 1.dp.toPx()
                drawRoundRect(
                    color = edge,
                    topLeft = Offset(pen / 2, pen / 2),
                    size = Size(size.width - pen, size.height - pen),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(
                        width = pen,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showSearch == true) {
            SpaceIconView(SpaceIcon.SEARCH, colors.primary, size = 20.dp)
        }
        SpaceText(
            text = label,
            style = SpaceTheme.typography.body.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f),
            color = colors.primary,
        )
        if (showSearch == true) {
            SpaceIconView(SpaceIcon.CHEVRON, colors.onSurfaceVariant, size = 20.dp)
        }
    }
}

@Composable
internal fun downloadingText(elapsedMs: Long, wifiOnly: Boolean): String = when {
    elapsedMs < OnDeviceModels.SLOW_AFTER_MS -> stringResource(R.string.settings_translate_models_downloading)
    wifiOnly -> stringResource(R.string.settings_translate_models_waiting_wifi)
    else -> stringResource(R.string.settings_translate_models_slow)
}

@Composable
internal fun failureText(reason: ModelFailure): String = stringResource(
    when (reason) {
        ModelFailure.NETWORK -> R.string.settings_translate_models_fail_network
        ModelFailure.STORAGE -> R.string.settings_translate_models_fail_storage
        ModelFailure.OTHER -> R.string.settings_translate_models_fail_other
    },
)

@Composable
internal fun IndeterminateBar(modifier: Modifier = Modifier) {
    val track = SpaceTheme.colors.onSurface.copy(alpha = 0.12f)
    val fill = SpaceTheme.colors.primary
    val shift by rememberInfiniteTransition(label = "models").animateFloat(
        initialValue = -0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_200, easing = LinearEasing), RepeatMode.Restart),
        label = "shift",
    )
    Column(
        modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(track).drawBehind {
            val width = size.width * 0.35f
            drawRect(fill, Offset(size.width * shift, 0f), Size(width, size.height))
        },
    ) {}
}
