# Privacy settings redesign + privacy notes as a sheet

Privacy settings (Settings > Privacy) stay a normal group page with the new design:
incognito card, clear-data tiles, "More options" row (opens a sheet), forget-everything button.

The privacy notes screen (Home > Privacy) is now a bottom sheet over the screen it was opened from.

Files
- GlassSheet.kt: sheet shell and PrivacyCard
- PrivacyIncognito.kt, PrivacyClear.kt, PrivacyMore.kt: the settings cards and the More options sheet
- PrivacyScreen.kt: PrivacyNotesSheet
- SettingsClear.kt: data only
- SettingGroup.plain: group items render as separate cards instead of one glass card

## Language screen
- Persian toggle hidden for now (HiddenLanguages in SettingsGroups.kt); its saved state is kept.
- Voice typing is a row showing the chosen dialect; tapping opens a sheet (VoiceSheet.kt) with a shorter hint.
- Typing screen: external keyboard label no longer mentions Persian (text only).
- Suggestions: image-paste toggle is back in this group, right after the verification-codes toggle, so the two notification options are last. It shares the same setting as the Images screen.
