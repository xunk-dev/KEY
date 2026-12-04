package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefsStore
import com.spacekeyboard.keyboard.core.layout.LayoutCatalog
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.ime.VoicePrefs

private val FeaturesColor = Color(0xFFFB923C)
private val SuggestColor = Color(0xFFA78BFA)
private val TypingColor = Color(0xFF60A5FA)
private val LanguageColor = Color(0xFF34D399)
private val TouchColor = Color(0xFFF472B6)
private val PrivacyColor = Color(0xFF2DD4BF)
private val LibraryColor = Color(0xFFFBBF24)
private val HiddenLanguages = setOf("fa")

@Composable
internal fun settingGroups(env: SettingsEnv): List<SettingGroup> = listOf(
    SettingGroup(R.string.settings_group_features, FeaturesColor, SpaceIcon.SET_FEATURES, featureItems(env), cards = true),
    SettingGroup(R.string.settings_group_suggest, SuggestColor, SpaceIcon.SET_SUGGEST, suggestItems(env)),
    SettingGroup(R.string.settings_typing_title, TypingColor, SpaceIcon.SET_TYPING, typingItems(env)),
    SettingGroup(R.string.settings_group_language, LanguageColor, SpaceIcon.SET_LANGUAGE, languageItems(env)),
    SettingGroup(R.string.settings_touch_title, TouchColor, SpaceIcon.SET_TOUCH, touchItems(env)),
    SettingGroup(R.string.settings_group_privacy, PrivacyColor, SpaceIcon.SET_PRIVACY, privacyItems(env), plain = true),
    SettingGroup(R.string.settings_group_library, LibraryColor, SpaceIcon.SET_LIBRARY, libraryItems(env)),
)

@Composable
private fun suggestItems(env: SettingsEnv): List<SettingItem> {
    val context = LocalContext.current
    val store = remember(context) { KeyboardPrefsStore(context) }
    val typing = env.prefs.typing
    val layouts = env.layouts
    val access = rememberNotificationAccess()
    val otpHint = if (typing.otpNotifications && !access) R.string.typing_otp_access_missing else R.string.typing_otp_notifications_hint
    return listOf(
        toggleItem(R.string.typing_suggestions, typing.suggestions, null, PreviewKind.SUG, layouts::setSuggestions),
        toggleItem(R.string.typing_emoji_suggestions, typing.emojiSuggestions, null, PreviewKind.EMO, layouts::setEmojiSuggestions),
        toggleItem(R.string.typing_app_suggestions, typing.appSuggestions, null, PreviewKind.APP, layouts::setAppSuggestions),
        toggleItem(R.string.typing_copy_offers, typing.copyOffers, null, PreviewKind.COPY) { store.setCopyOffers(it) },
        toggleItem(R.string.typing_image_suggestions, typing.imageSuggestions, null, PreviewKind.IMG) { store.setImageSuggestions(it) },
        toggleItem(R.string.typing_otp_offers, typing.otpOffers, null, PreviewKind.OTP) { store.setOtpOffers(it) },
        toggleItem(R.string.typing_otp_notifications, typing.otpNotifications, otpHint) { store.setOtpNotifications(it) },
        navItem(R.string.typing_otp_access_open) { openNotificationAccess(context) },
    )
}

@Composable
private fun typingItems(env: SettingsEnv): List<SettingItem> {
    val typing = env.prefs.typing
    val layouts = env.layouts
    return listOf(
        toggleItem(R.string.typing_double_space, typing.doubleSpace, null, PreviewKind.DSP, layouts::setDoubleSpace),
        toggleItem(R.string.typing_auto_capitalize, typing.autoCapitalize, null, PreviewKind.CAP, layouts::setAutoCapitalize),
        toggleItem(R.string.typing_spell_fix, typing.spellFix, null, PreviewKind.SPELL, layouts::setSpellFix),
        toggleItem(R.string.typing_convert, typing.convertOffers, null, PreviewKind.CONV, layouts::setConvertOffers),
        toggleItem(R.string.typing_touch_assist, typing.touchAssist, null, PreviewKind.ASSIST, layouts::setTouchAssist),
        toggleItem(R.string.typing_glide, typing.glide, null, PreviewKind.GLIDE, layouts::setGlide),
        toggleItem(R.string.typing_hardware_keys, typing.hardwareKeys, null, PreviewKind.HW, layouts::setHardwareKeys),
    )
}

@Composable
private fun languageItems(env: SettingsEnv): List<SettingItem> {
    val context = LocalContext.current
    val store = remember(context) { KeyboardPrefsStore(context) }
    val typing = env.prefs.typing
    val extra = LayoutCatalog.entries.filter { it.id in LayoutCatalog.optional && it.id !in HiddenLanguages }
    val languages = extra.map { entry ->
        toggleItem(entry.nameRes, entry.id in env.prefs.languages, null, if (entry.id == "az") PreviewKind.ARZ else null) { env.layouts.setLanguageEnabled(entry.id, it) }
    }
    return listOf(
        toggleItem(R.string.typing_auto_language, typing.autoLanguage, null, PreviewKind.LANG) { store.setAutoLanguage(it) },
        toggleItem(R.string.typing_remember_language, typing.rememberLanguage, null, PreviewKind.REM, env.layouts::setRememberLanguage),
    ) + languages + voiceItem()
}

private fun voiceItem() = SettingItem(R.string.section_voice) { title -> VoiceDialectRow(title) }
