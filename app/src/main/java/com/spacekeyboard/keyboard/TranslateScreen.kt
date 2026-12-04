package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.translate.TranslatePrefsStore
import com.spacekeyboard.keyboard.translate.TranslateRoute

private class TranslateScreenState(private val store: TranslatePrefsStore) {
    var route by mutableStateOf(store.route())
        private set
    var consent by mutableStateOf(store.consent())
        private set
    var wifiOnly by mutableStateOf(store.modelsWifiOnly())
        private set
    var askedWithoutConsent by mutableStateOf(false)
        private set
    var withdrawing by mutableStateOf(false)
    var reading by mutableStateOf(false)
        private set

    fun chooseDevice() = choose(TranslateRoute.DEVICE)

    fun chooseAi() {
        if (consent) choose(TranslateRoute.AI) else askConsent()
    }

    fun askConsent() {
        if (!consent) reading = true
    }

    fun agree() {
        store.grantConsent()
        consent = store.consent()
        route = store.route()
        askedWithoutConsent = false
        reading = false
    }

    fun decline() {
        reading = false
        askedWithoutConsent = true
    }

    fun changeWifiOnly(value: Boolean) {
        wifiOnly = value
        store.setModelsWifiOnly(value)
    }

    fun withdraw() {
        store.withdrawConsent()
        consent = store.consent()
        route = store.route()
        askedWithoutConsent = false
        withdrawing = false
    }

    private fun choose(next: TranslateRoute) {
        store.setRoute(next)
        route = store.route()
        askedWithoutConsent = false
    }
}

@Composable
fun TranslateScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val state = remember(context) { TranslateScreenState(TranslatePrefsStore(context)) }
    var how by remember { mutableStateOf(false) }
    ScreenFrame(R.string.settings_translate_title, onBack, roundBack = true) {
        TranslateRouteCard(
            route = state.route,
            consent = state.consent,
            askedWithoutConsent = state.askedWithoutConsent,
            onDevice = state::chooseDevice,
            onAi = state::chooseAi,
            onConsent = state::askConsent,
        )
        TranslateWifiCard(state.wifiOnly, state::changeWifiOnly)
        TranslateModelsSection(state.wifiOnly)
        TranslateHowRow { how = true }
        Reveal(state.consent) {
            TranslateWithdraw(
                asking = state.withdrawing,
                onAsk = { state.withdrawing = true },
                onCancel = { state.withdrawing = false },
                onConfirm = state::withdraw,
            )
        }
    }
    if (how) TranslateHowSheet { how = false }
    if (state.reading) TranslateConsentSheet(onAgree = state::agree, onClose = state::decline)
}

@Composable
internal fun TranslateNote(res: Int) {
    SpaceText(stringResource(res), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
}
