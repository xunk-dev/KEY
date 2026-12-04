# Preview drawings on the Decorate, Translate and Clipboard screens

- New shared ArtStage (the 120 dp stage with the scaled drawing and a content description). The Learn-from-my-mistakes card now uses it instead of its private SpellStage.
- Clipboard: the status ring is replaced by a drawing of copied rows (one pinned, one locked); it dims when the history is off. The label, the state and the start/stop button stay.
- Translate: a stage at the top of the route card with a sentence and its translation.
- Decorate: a new card above the input. It shows the typed sample (or the default word) turned into the active style (or the first one), so it is live.
- New strings (en + ar): preview_translate_from, preview_translate_to, preview_cd_decor, preview_cd_translate, preview_cd_clip.
- clipboard_status_on and clipboard_status_off are no longer used; remove them if lint complains.
- DecorateScreen.kt gets one more line (it was already over 300 lines and its function over 40).
- Removed the KDoc in ClipStatusCard.kt (it failed check-comments.sh).
- Not compiled or run on a device (no Gradle or Android SDK).

Files
- app: ArtStage.kt (new), ScreenArts.kt (new), AutoFixStatusCard.kt, ClipStatusCard.kt, TranslateCards.kt, DecorateScreen.kt, res/values + values-ar (strings)
