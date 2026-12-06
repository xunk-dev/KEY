# Settings inner pages (not compiled: no Android SDK here, code reviewed by reading only)

## 1. Sub-sections on group pages
- `SettingItem` gained `section` (heading above its glass card), `dependsOn` and `active`. Existing `SettingItem(label) { ... }` calls still compile.
- New `SettingItem.under(section)`, `List<SettingItem>.under(section)`, `SettingItem.needs(parentLabel, active)` and `List.runs()` (SettingsModel.kt).
- Sections: Suggestions = Words and emoji | Smart offers. Typing = Automatic while typing | Input methods. Language = Choosing the language | More languages | Voice.
  Touch = Vibration | Sound | Key preview | Shake. Privacy = (incognito, more) | Danger zone. Dictionary and backup = (two rows) | Help.
- New shared renderer `SettingItemsView.kt` (`SettingRuns`, `PlainItems`, `SettingItemView`). Used by the group page, the search results and `MoreSettingsSheet`, so the sheet gets the same sections. `typingGroup/suggestGroup/languageGroup/touchGroup` keep their signatures.

## 2. Dependent rows
- Vibration strength, sound volume, sound type, shake action and shake sensitivity are always listed. While their parent is off they are dimmed (alpha 0.4), take no touch, are read by TalkBack as one text line, and show "Needs "X" to be on".
- Dependent rows are indented with a thin rail (start side, RTL aware). Search now finds them even when the parent is off, because `filterGroups` sees them.
- Vibration strength is still hidden on devices that cannot scale it (a hardware fact, not a setting).

## 3. One switch, one type ladder
- `KeyToggle` (themed) now calls `GlassKeyToggle`, so `ToggleRow`, `SwitchRow`, `HeaderToggle`, and the autofix/clipboard cards all use one switch. `PowerKey` is removed; incognito uses `GlassKeyToggle` inside a 48dp-tall `toggleable`.
- `GlassType` (GlassSurface.kt): RowTitle 16, Note 14, Section 13, Button 15, CardTitle 17, Caption 12. Literal sizes replaced in Glass*, SettingsFeatures, SettingsGroupPages, Privacy*, VoiceSheet. Page titles (22/28sp) and the search bar are left as they are.

## 4. Dividers
- `glassDivider()` is deleted. No divider before the first row and none before a dependent row. One `GroupDivider(inset)`: inset by the icon where rows have one (features, privacy "more" sheet), full width where they do not.

## 5. Hints
- `HintText` touch target is at least 48dp when it can expand. `alertToggleItem` / `ToggleRow(alert = true)` never cut the hint: the missing-permission text of OTP notifications is shown in full, in the main text colour.

## 6. Delete confirmation
- `ConfirmPanel` (question, red confirm, cancel) and `DangerConfirm` (button that opens it, with `resetKey`) in PrivacyClear.kt. Used by: clear data, forget learned, the "more" sheet rows, clipboard, images, auto-correct, and the reset-all card and strip in Customize. `GlassConfirm`, the clipboard `DangerPill` and the Customize `PillButton` are gone.
- Privacy page order: incognito, more, then "Danger zone" (clear data, forget learned). New label `privacy_wipe_learned` replaces the vague "Forget everything" on that page. The auto-correct screen keeps its own label and the same component.

## 7. Feature screens
- `RoundHeader` (used by every `ScreenFrame` with a back button) uses the same title style as the settings header (`pageTitleStyle()`, 26sp). The unused `roundBack` parameter is removed. `onBack = null` remains only for Home and onboarding, which are roots.
- Feature rows all use the features colour. "Setup guide" moved out of Features into the dictionary and backup group under "Help".
- `LibrarySection.kt` had no callers: deleted with its unused strings (`library_*`, `action_themes`, `themes_follow_note`).

## 8. Contrast (worst case: backdrop orb at full strength under the surface)
- `Glass.Mute` on a card: 4.0:1 (fails 4.5). On the lighter plate of `GlassBlock`: 2.9:1. Toggle "off" label: 3.9:1. Away from the orbs it is 7+:1.
- Added `Glass.Note` (#CFC4EA, 5.2:1 on a card, 5.0:1 on the off key) and `Glass.PlateNote` (#E3DBF5, 4.5:1 on the plate). Used for hints, level titles, plate titles, the toggle label, privacy notes, the dependent "needs" line and the voice sheet text. `Glass.Mute` stays for icons and large text.
- Not touched: tiny labels inside the preview illustrations (decorative, hidden from accessibility).

## Also fixed
- `SettingsGroupPages.kt` used `Color` without importing it.
- All comments and KDoc removed from the project (check-comments.sh: OK). check-lines, check-function-lines and check-strings pass.

## Tests
- `SettingItemRunsTest` (grouping and dependency helpers).
