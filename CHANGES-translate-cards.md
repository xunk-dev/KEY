# Translate settings screen: model B (language cards)

The Settings > Translate screen now looks like model B of "شاشة الترجمة: نموذجان" (language cards).

## Layout (top to bottom)

- Round back button and the title (`ScreenFrame(roundBack = true)`). The long intro paragraph is gone; its content lives in the "How does translation work?" sheet.
- **Route card** (`TranslateCards.kt`): gradient rim, a big badge (phone / sparkle) with the current route in large letters, a two-way switch "On device | AI" (lock icon on AI while there is no consent), a one-line note, and the AI agreement state (check + "Agreed" / "Not agreed yet"). Tapping AI without consent shows the "agree first" note in the warning colour, as before.
- **Wi-Fi card**: title, one-line note that follows the switch, round pill switch (whole row is tappable).
- **Language models** (`TranslateModelsSection.kt`, `TranslateTiles.kt`): title, "About 30 MB per language", a count pill ("No languages" / "1 downloaded" / "N downloaded"), then a 3-column grid of cards. The 18 main languages (`TranslateLanguages.strong`) are always cards; any other language becomes a card once it is on the phone. Card states: Download, progress bar, Downloaded (green), "Tap to delete" (red, 4 s), Try again (red), Removing.
- English note under the grid while English is missing.
- Dashed **Other languages (N)** button opens a bottom sheet (`TranslateLangSheet.kt`): search field, one row per language with a round Download / Try again button, status line and progress bar. Hidden when every language is already a card.
- **How does translation work?** row opens a sheet with three points: on device, AI, downloads (`TranslateSheets.kt`).
- **Withdraw consent** (only with consent): button, then an in-place confirmation with Withdraw / Keep.

## What did not change

- All download logic: `OnDeviceModels` snapshot, notification permission asked once, Wi-Fi only, the 4 s remove confirmation, retry, reload on a failed model list, the slow / waiting-for-Wi-Fi messages (short form on the card, full sentence in the list row and for TalkBack).
- `TranslatePrefsStore` API, `MainActivity` route, and `TranslateScreen(onBack)` signature.

## Notes

- Colours come from `SpaceTheme` / `look` (like clipboard design B), so the screen follows the chosen look; in Galaxy it matches the model's purple palette.
- The few icons the shared set lacks (phone, sparkle, download, retry, info) are drawn from model B's own SVG paths in `TranslateGlyphs.kt`.
- Strings: new ones in `values` and `values-ar`. Removed as unused: `settings_translate_intro`, `settings_translate_consent_on`, `settings_translate_consent_off`, `settings_translate_models_size`, `settings_translate_models_remove`, `settings_translate_models_confirm`, `settings_translate_models_retry`.
- Not compiled here (no Android SDK).
