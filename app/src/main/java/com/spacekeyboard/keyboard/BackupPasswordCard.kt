package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun BackupPasswordCard(
    password: String,
    repeat: String,
    shown: Boolean,
    onPassword: (String) -> Unit,
    onRepeat: (String) -> Unit,
    onShown: (Boolean) -> Unit,
) {
    LookCard(Modifier.fillMaxWidth(), radius = 22.dp) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SpaceText(
                text = stringResource(R.string.backup_password_title),
                style = SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() },
            )
            BackupPasswordField(R.string.backup_password_label, password, shown, ImeAction.Next, onPassword) {
                EyeButton(shown, onShown)
            }
            if (BackupView.showRepeat(password)) {
                BackupPasswordField(R.string.backup_password_repeat, repeat, shown, ImeAction.Done, onRepeat)
            }
        }
    }
}

@Composable
private fun EyeButton(shown: Boolean, onShown: (Boolean) -> Unit) {
    val label = stringResource(R.string.backup_password_show)
    val tint = if (shown) SpaceTheme.colors.primary else SpaceTheme.colors.onSurfaceVariant
    Box(
        modifier = Modifier
            .size(EyeSize)
            .clip(CircleShape)
            .toggleable(value = shown, role = Role.Switch, onValueChange = onShown)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(SpaceIcon.EYE, tint, size = 20.dp)
    }
}
