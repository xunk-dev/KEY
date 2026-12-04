# Text shortcuts screen redesign

Same language as Images and Clipboard: round header, one LookCard, one accent, 44dp targets, no emoji.

- Card 1 (LookCard 26): ArtStage 130dp that previews what you are typing live: the shortcut with a blinking caret, a down arrow, and the expansion in an accent pill (single line, cut at 24 characters). Before you type it shows the latest saved shortcut; with nothing at all, dashed placeholders. reduceMotion is honoured by the shared motions.
- Same card: the two fields, a row of variable chips ({date} {time} {day} {clipboard}, from `ShortcutVars.NAMES`) that append the token to the text, and a 52dp Add button. The button is dimmed until `ShortcutStore.check` is OK; a red line shows only when the 100 limit is reached.
- Folded row "How shortcuts work" opening the shared bottom sheet (expand on space / not in password, email, web fields / variables). The old note is split into the first two points.
- Saved list: one card, newest first. Each row has the shortcut as an accent chip, the text (2 lines), and a bin button (error colour, 44dp). Tapping a row loads it into the fields to edit (saving overwrites the same shortcut). Deleting shows the bottom toast with Undo for 5 seconds.
- Refactors: `HowRow` / `HowSheet` (HowSheet.kt) shared by Images and Shortcuts; `UndoToast(text, onUndo)` now takes its text; `images_undo` renamed `undo_action`; `Modifier.dashed` internal.
- Strings (en + ar): shortcuts_art_cd, shortcuts_vars_label, shortcuts_full, shortcuts_deleted, shortcuts_how_*; removed shortcuts_note.
- Notes: Undo re-adds the shortcut at the end of the store (the list shows newest first, so it returns to the top). Not compiled here (no Gradle / Android SDK).

Files: ShortcutsScreen, ShortcutsForm, ShortcutsArt, ShortcutsList, HowSheet, ImagesHow, ImagesBars, ImagesScreen, ImagesArt, res strings (en + ar).
- Trigger field drops spaces as you type (matches the label and the live preview).
