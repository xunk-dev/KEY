# Learn from my mistakes: design B

- Header: round back button + title (`roundBack = true`).
- Status card: the "wrong word -> right word" drawing from the typing previews (`SpellArt`, scaled, dimmed when off), the state in big letters and the app's KeyToggle as the real switch (Role.Switch on the whole row).
- Settings card: live and word-end switches with icon tiles, then sensitivity as three options that each show their strength (1-3 bars). The one-line hint follows the selection.
- "What it has learned": count chip, Add button, one row per item (icon by kind, status dot, small forget button).
- Manual teaching: Add opens a bottom sheet with two fields (misspelled word, correction). `ErrorModel.teachWord` stores the word at full strength (`TEACH_STRENGTH = 4`, the highest threshold) so every sensitivity applies it at once. Whole words only, 3 characters or more, no spaces.
- "How it works and your privacy": one row that opens a sheet (3 steps, the key-line note, privacy). The intro, example card and the repeated undo sentences are gone from the screen.
- "Forget everything" is last, red, asks once. `WipeAction` is now shared with the clipboard screen.
- New icons in the set: INFO, CARET, SPACE_BAR, SLIDERS, LINES, TARGET.
- Removed: AutoFixExample.kt, AutoFixLearnedList.kt and the strings only they used. Added strings and the `autofix_teach_min` plural (en + ar).
- Tests: TeachTest (new).
- Not compiled here (no Gradle or Android SDK).
