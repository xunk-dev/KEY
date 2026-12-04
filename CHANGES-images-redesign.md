# Images screen redesign

- Header: round back button + title (ScreenFrame roundBack, new `fixedHeight` option so a lazy grid can fill the screen; default unchanged for other screens).
- Status card (LookCard 26/12): ArtStage 140dp. With images: three tiles (image / GIF / sticker) lit in turn (glow + 1.1 scale, 2s each), DownArrow, then a 104x40 bubble with the picked kind. Empty: dashed tiles, larger accent middle with ADD (rise + glow). reduceMotion: static, middle tile lit.
- Status line only when empty / 10 or fewer left (warning, Arabic plural) / full (error). No counter, no ring. Add button 52dp, 0.4 alpha when full, tap shows `images_full` toast.
- Setting card: real KeyToggle for `imageSuggestions` (moved out of Settings > Suggestions; `PreviewKind.IMG`, `ImgArt`, `preview_cd_img`, `preview_img_paste` removed; preview test count 22 -> 21).
- Folded "How images work and your privacy" row + bottom sheet (4 points; limits read from `ImagePolicy`). `AutoFixSheet` / `SheetTitle` are now internal. `images_disclosure` removed.
- Library: filter pills with counts (All / GIF / Stickers) + Select; 3-column grid, GIF badge, no x button. Selection mode: header with count (plural), Select all (within filter), Cancel; circle marks, 3dp inner accent border; fixed bottom bar "Delete (N)" replaces the dock (`HideDockWhile`, new in DockInset/DockHost).
- Undo: `PendingRemoval` (pure, feature-images). Files are deleted after 5s, on leaving the screen, or on the next delete. Toast with Undo (44dp). "Delete all" uses WipeAction, no undo, hidden while selecting. `ConfirmAction` is untouched.
- Fixes: `ImageThumb(crop)` / `AnimatedThumb(crop)` (photos + GIF crop, stickers fit, default false so the keyboard panel is unchanged); `images_full` now mentions both limits (200 images or 150 MB); no "x" glyph.
- Icons: `SpaceIcon.STORAGE`.
- Tests: ImageStatusTest, ImagePendingTest (feature-images), ImagesPluralsTest (app, checks the six Arabic plural categories in plurals.xml), SettingsPreviewsTest updated.
- Not compiled or run here (no Gradle / Android SDK).

Files
- app: ImagesScreen, ImagesState, ImagesArt, ImagesStatusCard, ImagesSettingCard, ImagesHow, ImagesLibrary, ImagesCell, ImagesBars, ImagesText, ArtStage, AutoFixSheets, ScreenFrame, MainActivity, SettingsGroups, SettingsPreviews(1), dock/DockHost, dock/DockInset, res (strings + plurals, en + ar)
- designsystem: SpaceIcon, SpaceIconsSettings
- feature-images: ImageStatus, ImagePending, ImagePickActivity, ui/ImageThumb, ui/AnimatedThumb, res strings, tests
