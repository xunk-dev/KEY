# Personal dictionary screen redesign

- Header: round back + title. Card 1 (LookCard 26): ArtStage 130dp showing the keyboard suggestion strip fed by the query and the saved words (middle suggestion lit; typed text with a caret; dashed slots when empty; the typed word alone when nothing matches). Then the add/search field, a one line notice (live region, primary or error) and the 52dp Add button (dimmed while the field is empty). The field drops spaces as you type.
- Files card: import / export as two 60dp rows (new icons `SpaceIcon.IMPORT`, `SpaceIcon.EXPORT`).
- Folded row "How the dictionary works" + sheet (HowRow / HowSheet). The two long notes became four points; the import limit reads `WordStats.MAX_IMPORT`.
- Words are chips (FlowRow, 44dp) with the count line above (existing `dictionary_count`). "Select" mode: header with a plural count, Select all (within the search), Cancel; fixed bottom bar "Delete (N)" replaces the dock; Undo toast for 5 seconds. Words are removed from the store (which blocks relearning) only after the timer, on leaving the screen, or on the next delete. Tapping a chip does nothing outside selection mode.
- Shared: `PendingBatch<T>` (core/undo, pure, tested) now backs both dictionary and images (`PendingRemoval` is a thin subclass); `PrimaryAction` replaces three copies of the filled button; generic strings select_action / select_all_action / cancel_action / delete_selected_action; `TextAction` internal.
- Strings (en + ar): dictionary_art_cd, dictionary_how_*, dictionary_select_prompt, plurals dictionary_selected_count / dictionary_deleted_toast. Removed dictionary_note, dictionary_files_note.
- Tests: PendingBatchTest (core), ImagesPluralsTest now also checks the dictionary plurals.
- Not compiled or run here (no Gradle / Android SDK).
