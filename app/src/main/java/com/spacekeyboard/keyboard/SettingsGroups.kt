package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefsStore
import com.spacekeyboard.keyboard.core.layout.LayoutCatalog
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.ime.VoicePrefs

internal val FeaturesColor = Color(0xFFFB923C)
private val WritingColor = Color(0xFFA78BFA)
private val DataColor = Color(0xFF2DD4BF)
private val SuggestColor = WritingColor
private val TypingColor = WritingColor
private val LanguageColor = WritingColor
private val TouchColor = WritingColor
private val PrivacyColor = DataColor
private val LibraryColor = DataColor
private val HiddenLanguages = setOf("fa")
private const val TYPING_SWITCHES = 7
private const val SUGGEST_SWITCHES = 7

@Composable
internal fun settingGroups(env: SettingsEnv): List<SettingGroup> = listOf(
    typingGroup(env),
    suggestGroup(env),
    languageGroup(env),
    touchGroup(env),
    SettingGroup(
        R.string.settings_group_features, FeaturesColor, SpaceIcon.SET_FEATURES, featureItems(env), cards = true,
        band = SettingsBand.FEATURES,
        summary = { stringResource(R.string.settings_sum_bar, env.prefs.bar().movableCount) },
    ),
    SettingGroup(R.string.settings_group_privacy, PrivacyColor, SpaceIcon.SET_PRIVACY, privacyItems(env), plain = true, band = SettingsBand.DATA),
    SettingGroup(R.string.settings_group_library, LibraryColor, SpaceIcon.SET_LIBRARY, libraryItems(env), band = SettingsBand.DATA),
)

@Composable
internal fun suggestGroup(env: SettingsEnv): SettingGroup {
    val t = env.prefs.typing
    val on = listOf(t.suggestions, t.emojiSuggestions, t.appSuggestions, t.copyOffers, t.imageSuggestions, t.otpOffers, t.otpNotifications).count { it }
    return SettingGroup(
        R.string.settings_group_suggest, SuggestColor, SpaceIcon.SET_SUGGEST, suggestItems(env),
        summary = { stringResource(R.string.settings_sum_on, on, SUGGEST_SWITCHES) },
    )
}

@Composable
internal fun typingGroup(env: SettingsEnv): SettingGroup {
    val t = env.prefs.typing
    val on = listOf(t.doubleSpace, t.autoCapitalize, t.spellFix, t.convertOffers, t.touchAssist, t.glide, t.hardwareKeys).count { it }
    return SettingGroup(
        R.string.settings_typing_title, TypingColor, SpaceIcon.SET_TYPING, typingItems(env),
        summary = { stringResource(R.string.settings_sum_on, on, TYPING_SWITCHES) },
    )
}

@Composable
internal fun languageGroup(env: SettingsEnv): SettingGroup {
    val names = env.prefs.languages.joinToString(" · ") { LayoutCatalog.title(it) }
    return SettingGroup(R.string.settings_group_language, LanguageColor, SpaceIcon.SET_LANGUAGE, languageItems(env), summary = { names })
}

@Composable
internal fun touchGroup(env: SettingsEnv): SettingGroup {
    val feedback = env.prefs.feedback
    return SettingGroup(
        R.string.settings_touch_title, TouchColor, SpaceIcon.SET_TOUCH, touchItems(env),
        summary = {
            listOfNotNull(
                if (feedback.vibrate) stringResource(R.string.settings_sum_vibrate) else null,
                if (feedback.sound) stringResource(R.string.settings_sum_sound) else null,
            ).joinToString(" · ").ifEmpty { stringResource(R.string.settings_sum_feedback_off) }
        },
    )
}

@Composable
private fun suggestItems(env: SettingsEnv): List<SettingItem> {
    val context = LocalContext.current
    val store = remember(context) { KeyboardPrefsStore(context) }
    val typing = env.prefs.typing
    val layouts = env.layouts
    val access = rememberNotificationAccess()
    val missing = typing.otpNotifications && !access
    val words = listOf(
        toggleItem(R.string.typing_suggestions, typing.suggestions, null, PreviewKind.SUG, layouts::setSuggestions),
        toggleItem(R.string.typing_emoji_suggestions, typing.emojiSuggestions, null, PreviewKind.EMO, layouts::setEmojiSuggestions),
        toggleItem(R.string.typing_app_suggestions, typing.appSuggestions, null, PreviewKind.APP, layouts::setAppSuggestions),
    )
    val smart = listOf(
        toggleItem(R.string.typing_copy_offers, typing.copyOffers, null, PreviewKind.COPY) { store.setCopyOffers(it) },
        toggleItem(R.string.typing_image_suggestions, typing.imageSuggestions, null, PreviewKind.IMG) { store.setImageSuggestions(it) },
        toggleItem(R.string.typing_otp_offers, typing.otpOffers, null, PreviewKind.OTP) { store.setOtpOffers(it) },
        if (missing) alertToggleItem(R.string.typing_otp_notifications, typing.otpNotifications, R.string.typing_otp_access_missing) { store.setOtpNotifications(it) }
        else toggleItem(R.string.typing_otp_notifications, typing.otpNotifications, R.string.typing_otp_notifications_hint) { store.setOtpNotifications(it) },
        navItem(R.string.typing_otp_access_open) { openNotificationAccess(context) },
    )
    return words.under(R.string.settings_section_words) + smart.under(R.string.settings_section_smart)
}

@Composable
private fun typingItems(env: SettingsEnv): List<SettingItem> {
    val typing = env.prefs.typing
    val layouts = env.layouts
    val auto = listOf(
        toggleItem(R.string.typing_double_space, typing.doubleSpace, null, PreviewKind.DSP, layouts::setDoubleSpace),
        toggleItem(R.string.typing_auto_capitalize, typing.autoCapitalize, null, PreviewKind.CAP, layouts::setAutoCapitalize),
        toggleItem(R.string.typing_spell_fix, typing.spellFix, null, PreviewKind.SPELL, layouts::setSpellFix),
        toggleItem(R.string.typing_convert, typing.convertOffers, null, PreviewKind.CONV, layouts::setConvertOffers),
    )
    val input = listOf(
        toggleItem(R.string.typing_touch_assist, typing.touchAssist, null, PreviewKind.ASSIST, layouts::setTouchAssist),
        toggleItem(R.string.typing_glide, typing.glide, null, PreviewKind.GLIDE, layouts::setGlide),
        toggleItem(R.string.typing_hardware_keys, typing.hardwareKeys, null, PreviewKind.HW, layouts::setHardwareKeys),
    )
    return auto.under(R.string.settings_section_auto) + input.under(R.string.settings_section_input)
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
    val choose = listOf(
        toggleItem(R.string.typing_auto_language, typing.autoLanguage, null, PreviewKind.LANG) { store.setAutoLanguage(it) },
        toggleItem(R.string.typing_remember_language, typing.rememberLanguage, null, PreviewKind.REM, env.layouts::setRememberLanguage),
    )
    return choose.under(R.string.settings_section_choose) +
        languages.under(R.string.settings_section_extra_languages) +
        voiceItem().under(R.string.settings_section_voice)
}

private fun voiceItem() = SettingItem(R.string.section_voice) { title -> VoiceDialectRow(title) }
