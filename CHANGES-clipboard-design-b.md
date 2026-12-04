# Clipboard screen: design B (compact)

- Header: round back button and the title on one line (new `RoundHeader` in ScreenFrame, opt-in with `roundBack = true`; other screens are unchanged).
- Status card: a ring with the clipboard icon, the state (On / Off) and one button to start or stop the history. The ring is a visual state indicator (filled when on).
- Settings card: "keep the clipboard open after pasting" with a note that follows the switch (uses the app's KeyToggle), then "locked sections stay open for" as a 4 x 2 grid.
- New durations: 30 minutes, 3 hours and Custom. Custom shows a stepper (5 min steps, 1 h steps, 1..999) and a Minutes / Hours switch. Stored in ClipPrefsStore (window_custom_value, window_custom_hours) and read by the keyboard clipboard through ClipSession.custom, so the keyboard honours it.
- "How we protect your texts" is one row that opens a bottom sheet with three points (local + encrypted merged, 24 hours, password managers).
- Delete: red outlined pill; still asks once before deleting.
- Colours come from the theme (primary, containers, error), so it follows every look.
- Not in design B, so removed from the screen: the intro paragraph, the "nothing is saved while off" point, the toolbar note. The tab-order block now shows only when the order was changed (to offer "Restore default order").
- ClipboardPoints.kt is no longer used by the screen; delete it if you do not need it.
- Tests: ClipCustomWindowTest (new). Existing tests compile unchanged (withSettings and isOpen keep their old call shapes).
- Not compiled here (no Gradle or Android SDK).

Files
- app: ClipboardScreen.kt, ClipStatusCard.kt (new), ClipSettingsCard.kt (new), ClipProtect.kt (new), ClipWipeButton.kt (new), ScreenFrame.kt, res/values + values-ar (strings, plurals)
- feature-clipboard: ClipFilter.kt (UnlockWindow + CustomSpan), ClipSession.kt, ClipPrefsStore.kt, ClipboardController.kt, test/ClipCustomWindowTest.kt
