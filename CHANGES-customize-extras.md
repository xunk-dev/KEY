# Customize extras

## Done
- Key finish card (Shape tab, CustomizeFinishCard.kt): 3-column tiles with a mini keyboard drawn from finishSwatch in the current theme colors. Reset returns to Glass. Tests: KeyFinishTest, FinishSkinsTest, finish cases in KeyboardPrefsStoreTest.
- Dimming card (CustomizeDimCard.kt): slider LEVEL_MIN..LEVEL_MAX with reset. The preview draws a black overlay of alpha 1 - brightness (dimOverlayAlpha, tested). There is no "brighten" option in the code (light_* keys are only cleared).
- Hex input in Colors (HexInput.kt, CustomizeHexRow.kt): HexPill moved next to a field. parse / sanitize / format are pure and tested. A value applies only at 6 valid digits; leaving the field with fewer restores the current value.
- Undo (core/undo: UndoStack, PrefsSnapshot, PrefsUndo; export() and import() on KeyboardPrefsStore and ThemeStore; rememberPrefsUndo; button in CustomizeHeader). Limit 20 steps, changes within 800 ms of the previous one merge. Not covered: wallpaper and click sound (separate stores). Any change in the two stores counts, including ones made by the keyboard itself.
- Hold-to-compare: a long press on the preview (not on the Keys tab, where a long press drags) shows the default look and releases back on lift. The pure defaultComparison (CustomizeCompare.kt) gives ThemeChoice() with its palette, the current motion and no wallpaper, and the layout snapshot with KeyboardPrefs() that keeps only language, languages, orders, keyFns, typing and arabicStyle. KeyboardView.pin and ThemedFrame.pin freeze their snapshots (the subscriptions ignore changes while pinned and the live state is rendered again on release). KeyboardPreview takes `frozen` and calls pin in update; CustomizePreview also drops the dim overlay while held because the overlay is not part of the view. Detection is holdToCompare: a pointerInput on PointerEventPass.Initial that consumes nothing, with LocalViewConfiguration.current.longPressTimeoutMillis. Tests: CustomizeCompareTest.
- Typing options card in Tools (CustomizeTypingCard.kt): four SwitchRow (auto-capitalize, double space, smart touch, glide) read from prefs.typing, and a reset that sets all four to true. New string: cz_typing_title (en and ar). Test: CustomizeTypingTest (the four defaults are true, which is what the reset relies on).
- Theme motion switch (StyleTab, follow-system card): SwitchRow with animated_backgrounds reads choice.animated and calls theme.setAnimated.

## Not verified
- Nothing was compiled or run (no Android SDK, no kotlinc). Only bash scripts/check-all.sh was run.
- The unit tests were checked by hand only.
- The preview overlay over AndroidView and the finish tile drawing were not seen on a device.
- Hold-to-compare was never run: the Initial-pass detection over AndroidView, the preview height changing while held (key size and height return to 100), the wallpaper being decoded again on release, and a key long press popup starting before the pin took effect.
- Compare also hides the wallpaper, the dim overlay, trail, feedback, toolbar and bar layout settings (they return to the default while held).
