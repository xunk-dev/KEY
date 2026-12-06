package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val COFFEE = "M4 9h12v5a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5V9ZM16 10h1.5a2.5 2.5 0 0 1 0 5H16M8 3v2M12 3v2"
private const val PICTURE = "M4 5h16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1ZM3 16l5-5 4 4 3-3 6 6M15.5 9h.01"
private const val CLIPBOARD = "M8 5H6a1 1 0 0 0-1 1v14a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V6a1 1 0 0 0-1-1h-2M9 3h6v4H9Z"

@Composable
internal fun SugArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Pill(Glass.Fill2, 10f, 14f, 4f) {
            PvText(stringResource(R.string.preview_sug_typed), 15f)
            Box(Modifier.blink().size(2.dp, 15.dp).background(Glass.Acc))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            TextPill(stringResource(R.string.preview_sug_a), 13f, Glass.Acc, Glass.OnAcc, 9f, 9f, 3f, Modifier.glow())
            TextPill(stringResource(R.string.preview_sug_b), 13f, Glass.Fill2, Glass.Fg, 9f, 9f, 3f)
            TextPill(stringResource(R.string.preview_sug_c), 13f, Glass.Fill2, Glass.Fg, 9f, 9f, 3f)
        }
    }
}

@Composable
internal fun EmoArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        PvText(stringResource(R.string.preview_coffee), 20f)
        Box(
            modifier = Modifier.pop().size(42.dp).clip(RoundedCornerShape(14.dp)).background(Glass.Acc),
            contentAlignment = Alignment.Center,
        ) { SvgPath(COFFEE, Ink(Glass.OnAcc, 1.9f), 24f) }
    }
}

@Composable
internal fun AppArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(stringResource(R.string.preview_app_messages), stringResource(R.string.preview_reply_messages), 9f, 8f, 12f)
        AppCard(stringResource(R.string.preview_app_mail), stringResource(R.string.preview_reply_mail), 9f, 8f, 12f)
    }
}

@Composable
internal fun CopyArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        PvText(stringResource(R.string.preview_copy_label), 12f, color = Glass.Mute)
        Pill(Glass.Acc, 12f, 12f, 6f, Modifier.glow()) {
            SvgPath(CLIPBOARD, Ink(Glass.OnAcc, 2f), 16f)
            Box(Modifier.size(7.dp))
            PvText(stringResource(R.string.preview_copy_paste), 14f, color = Glass.OnAcc)
        }
    }
}

@Composable
internal fun OtpArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        PvText(stringResource(R.string.preview_otp_label), 12f, color = Glass.Mute)
        Pill(Glass.Acc, 12f, 16f, 5f, Modifier.glow()) {
            PvText(
                text = stringResource(R.string.preview_otp_code),
                size = 20f,
                color = Glass.OnAcc,
                weight = FontWeight.Bold,
                tune = { it.copy(letterSpacing = 3f.sp) },
            )
        }
    }
}

@Composable
internal fun ImgArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        PvText(stringResource(R.string.preview_img_label), 12f, color = Glass.Mute)
        Pill(Glass.Acc, 12f, 12f, 6f, Modifier.glow()) {
            SvgPath(PICTURE, Ink(Glass.OnAcc, 1.9f), 18f)
            Box(Modifier.size(7.dp))
            PvText(stringResource(R.string.preview_img_paste), 14f, color = Glass.OnAcc)
        }
    }
}
