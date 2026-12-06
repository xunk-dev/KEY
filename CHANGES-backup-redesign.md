# Backup and restore screen redesign

- Order: round header, status card, learned-words row, password card, folded "How backups work" row, restore row last (no red).
- Status card (LookCard 22/10): ArtStage 104dp with two phone outlines (34x56) and a file (48x40) sliding between them (3.6s, fades at both ends). The file icon becomes a lock and glows while the password is not empty. reduceMotion: file centered, still. Then the message line (liveRegion kept; errors use the error color, success the primary color) and the 48dp save button (same export flow as before).
- Learned words: flat card (20) with one row, `ToggleRow` (new, shared) with `KeyToggle`; the whole row is a switch. `ImagesSettingCard` now uses `ToggleRow` with the same sizes as before.
- Password card: title, then the field with the small label on top and a 30dp input. Field is about 56dp tall (was about 72dp in the html maths): the 44dp eye button sits at the end of the field, centered vertically between label and input, so it no longer stretches the row. Eye is `SpaceIcon.EYE`, no background, primary tint while shown, toggleable with the existing `backup_password_show` description.
- Real masking (`PasswordVisualTransformation`), password keyboard, autocorrect off, LTR text aligned to the label side, IME Next on the first field and Done on the repeat field.
- Repeat field: same shape, blank space of the eye width so the text lines up; shown only when the password is not empty (`BackupView.showRepeat`) and cleared when the password becomes empty.
- Old "show password" row removed. Long note folded into a bottom sheet (4 points: what is saved, the password, if you lose it, restoring). `backup_note` and `backup_password_note` removed from both languages.
- Shared components got optional parameters with unchanged defaults: `ScreenFrame(gap)`, `PrimaryAction(height)`, `HowRow(height, radius, tile)`.
- Icons: `SpaceIcon.EYE` (path from the preview) and `SpaceIcon.FILE`.
- Strings (values + values-ar): `backup_art_cd`, `backup_how_title`, `backup_how_{file,lock,lost,restore}_{title,body}`.
- Pure helpers: `BackupView.isError(message)` and `BackupView.showRepeat(password)`. `BackupRules`, `BackupFiles`, `BackupFeatureChecks`, `ConfirmAction`, `SwitchRow`, `SettingsCard` are untouched.
- Tests: `BackupViewTest` (error/success classification, repeat visibility). `BackupRulesTest` unchanged.
- Not compiled or run here (no Gradle / Android SDK).

Files
- app: BackupScreen, BackupStatusCard, BackupArt, BackupPasswordCard, BackupPasswordField, BackupHow, BackupView, ToggleRow, ImagesSettingCard, ScreenFrame, PrimaryAction, HowSheet, res (strings, en + ar); PasswordSection removed
- designsystem: SpaceIcon, SpaceIconsSettings
- tests: app BackupViewTest
