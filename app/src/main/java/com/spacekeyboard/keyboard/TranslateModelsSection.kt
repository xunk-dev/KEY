package com.spacekeyboard.keyboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.ModelStatus
import com.spacekeyboard.keyboard.translate.ModelsSnapshot
import com.spacekeyboard.keyboard.translate.OnDeviceModels
import com.spacekeyboard.keyboard.translate.TranslateLanguages
import com.spacekeyboard.keyboard.translate.TranslatePrefsStore
import kotlinx.coroutines.delay

private const val CONFIRM_MS = 4_000L
private const val TICK_MS = 2_000L
private const val ENGLISH = "en"

@Composable
private fun rememberModels(): ModelsSnapshot {
    var snapshot by remember { mutableStateOf(OnDeviceModels.snapshot) }
    DisposableEffect(Unit) {
        val subscription = OnDeviceModels.subscribe { snapshot = it }
        onDispose { subscription.close() }
    }
    return snapshot
}

@Composable
private fun rememberNotificationAsker(store: TranslatePrefsStore): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    return {
        val needed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needed && !store.notifyAsked()) {
            store.setNotifyAsked()
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun ModelsEffects(busy: Boolean, confirming: String?, onTick: () -> Unit, onExpire: () -> Unit) {
    DisposableEffect(Unit) {
        OnDeviceModels.screenVisible = true
        onDispose { OnDeviceModels.screenVisible = false }
    }
    LaunchedEffect(Unit) { OnDeviceModels.refresh() }
    LaunchedEffect(busy) {
        while (busy) {
            onTick()
            delay(TICK_MS)
        }
    }
    LaunchedEffect(confirming) {
        if (confirming != null) {
            delay(CONFIRM_MS)
            onExpire()
        }
    }
}

@Composable
internal fun TranslateModelsSection(wifiOnly: Boolean) {
    val context = LocalContext.current
    val store = remember(context) { TranslatePrefsStore(context) }
    var confirming by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var langs by remember { mutableStateOf(false) }
    OnDeviceModels.attach(context)
    val snapshot = rememberModels()
    val busy = snapshot.status.values.any { it is ModelStatus.Downloading }
    val askNotifications = rememberNotificationAsker(store)
    ModelsEffects(busy, confirming, { now = System.currentTimeMillis() }) { confirming = null }
    val locale = LocalConfiguration.current.locales.get(0)
    val act: (ModelAction) -> Unit = { action ->
        confirming = handleModelAction(action, confirming, wifiOnly, askNotifications)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ModelsHeader(snapshot)
        ModelsBody(snapshot, wifiOnly, now, confirming, locale, act) { langs = true }
    }
    if (langs) TranslateLangSheet(snapshot, wifiOnly, now, locale, act) { langs = false }
}

private fun handleModelAction(action: ModelAction, confirming: String?, wifiOnly: Boolean, askNotifications: () -> Unit): String? =
    when (action) {
        is ModelAction.Get -> {
            askNotifications()
            OnDeviceModels.download(action.code, wifiOnly)
            null
        }
        is ModelAction.Remove -> if (confirming == action.code) {
            OnDeviceModels.remove(action.code)
            null
        } else {
            action.code
        }
        is ModelAction.Retry -> {
            askNotifications()
            OnDeviceModels.dismissFailure(action.code)
            OnDeviceModels.download(action.code, wifiOnly)
            confirming
        }
        ModelAction.Reload -> {
            OnDeviceModels.refresh()
            confirming
        }
    }

internal sealed interface ModelAction {
    data class Get(val code: String) : ModelAction
    data class Remove(val code: String) : ModelAction
    data class Retry(val code: String) : ModelAction
    data object Reload : ModelAction
}

internal fun ModelsSnapshot.isOn(code: String): Boolean = isInstalled(code) || code in removing

@Composable
private fun ModelsHeader(snapshot: ModelsSnapshot) {
    val colors = SpaceTheme.colors
    val count = if (snapshot.installed == null) null else OnDeviceModels.languages().count { snapshot.isOn(it) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SpaceText(
                text = stringResource(R.string.settings_translate_models_title),
                style = SpaceTheme.typography.title.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            )
            SpaceText(
                text = stringResource(R.string.settings_translate_models_sub),
                style = SpaceTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = colors.onSurfaceVariant,
            )
        }
        if (count != null) {
            SpaceText(
                text = countLabel(count),
                style = SpaceTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.clip(CircleShape).background(colors.primaryContainer).padding(horizontal = 12.dp, vertical = 5.dp),
                color = colors.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun countLabel(count: Int): String = when (count) {
    0 -> stringResource(R.string.settings_translate_models_count_none)
    1 -> stringResource(R.string.settings_translate_models_count_one)
    else -> stringResource(R.string.settings_translate_models_count_many, count)
}

@Composable
private fun ModelsBody(
    snapshot: ModelsSnapshot,
    wifiOnly: Boolean,
    now: Long,
    confirming: String?,
    locale: java.util.Locale,
    act: (ModelAction) -> Unit,
    onMore: () -> Unit,
) {
    val colors = SpaceTheme.colors
    when {
        snapshot.installed == null && snapshot.loadFailed -> {
            TranslateNote(R.string.settings_translate_models_load_failed)
            DashedButton(stringResource(R.string.settings_translate_models_reload), null) { act(ModelAction.Reload) }
        }
        snapshot.installed == null -> TranslateNote(R.string.settings_translate_models_loading)
        else -> {
            val all = OnDeviceModels.languages()
            val cards = all.filter { TranslateLanguages.isStrong(it) || snapshot.isOn(it) }
            val more = all.count { !TranslateLanguages.isStrong(it) && !snapshot.isOn(it) }
            TileGrid(cards, snapshot, wifiOnly, now, confirming, locale, act)
            if (ENGLISH in all && !snapshot.isInstalled(ENGLISH)) {
                SpaceText(
                    text = stringResource(R.string.settings_translate_models_english_note),
                    style = SpaceTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 20.sp),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = colors.onSurfaceVariant,
                )
            }
            if (more > 0) DashedButton(stringResource(R.string.settings_translate_models_more, more), true, onMore)
        }
    }
}
