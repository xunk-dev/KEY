# Depth Z navigation (approved from motion-lab)

Going deeper or sideways, the old screen recedes (scale 1 to 0.88, fades, blur 8) and the new one comes
forward (scale 1.12 to 1, fades in, blur 10 to 0). Going back, the axis reverses: the old screen flies
toward the viewer and the new one rises from behind. Items then rise into place on a spring.

- designsystem/motion/DepthMotion.kt (new): DepthMotion (all numbers), DepthContent (AnimatedContent
  with Z transition and blur), depthItem(index), DepthCounter, depthAuto().
- app/MainActivity: Content() now runs through DepthContent. `open()` sets forward, `close()` sets
  backward. The Privacy sheet keeps showing over its origin screen, so it does not trigger a transition.
- app/ScreenFrame: opens a DepthCounter; the header takes position 0 (RoundHeader got a `modifier` param).
- designsystem/components/LookCard: takes the next position automatically (top to bottom). Cards nested
  in a card and cards that appear after the first pass (a toggle revealing a section) stay still.
- Timing: new screen 700ms (delay 140, Quint), old screen 420ms, items 260ms + 55ms per step (max 9
  steps), spring(0.6, 380), 28dp rise, scale 0.94 to 1.
- reduceMotion: a plain 160ms fade, no blur, no item motion.
- Blur uses RenderEffect, so only API 31+; API 24-30 get scale and fade without blur.
- Customize screen has its own layout (not ScreenFrame): it gets the Z transition but not the item rise.
- Tests: DepthMotionTest (delays, cap, counter).
- Not compiled or run here (no Gradle or Android SDK). Run: ./gradlew :designsystem:test :app:assembleDebug

# Reveal: options that open when a switch is turned on

Same motion language as Depth Z. The block opens downward on a spring (0.82, 380), rises out of the row above
it, grows from 0.94 and sharpens from a 6px blur; entries that appear together open 70ms apart. Closing is
shorter (260ms, fade 150ms). Nothing is placed when closed, so a parent with spacedBy leaves no gap.

- designsystem/motion/RevealMotion.kt (new): `Reveal(visible) { }` for one block, `RevealEach(items, keyOf)`
  for a list whose entries come and go (keeps removed entries on screen until their close ends).
- Settings > any group page (Touch: vibrate strength, key sound volume + sound type, shake action + sensitivity,
  and every other switch-dependent item) now goes through RevealEach in `GroupDetailBody`.
  Search results (SettingsScreen) stay as they were, so typing in the search box does not animate.
- Reveal used in: FeedbackSection (vibrate strength, sound volume), SoundTab (sound-off note), TrailSection
  (whole trail block, follow-theme switch, colour wheel), WallpaperSection (controls, hint), ClipSettingsCard
  (custom stepper), AutoFixScreen (settings card), TranslateScreen (withdraw row).
- A block that is already visible when its screen opens does not animate; only later changes do.
- reduceMotion: 120ms fade in, 100ms fade out, no resize, no blur.
- Tests: RevealBookTest (first list still, 70ms steps, removed entry keeps its place, drop rules, re-add).
- Not compiled or run here.

# Motion pass 2: keyboard panels, lists, sheets, Home

Same language as Depth Z and Reveal, applied to what was still abrupt.

- Keyboard panels (ime/PanelDeck.kt, designsystem/motion/PanelMotion.kt new): emoji, clipboard, symbols, decor,
  translate, images, shortcuts, calculator, dim and the macro bar are Views shown and hidden by PanelDeck. A panel
  that opens comes forward (1.06 to 1, fading in, 300ms, Quint); the toolbar and keys that return when a panel
  closes rise from behind (0.94 to 1). No delay (the old view is already gone), no blur (RenderEffect over a full
  keyboard is not worth it). The first pass after attach/reset only places the views. reduceMotion: 120ms fade.
- Lists that gain and lose entries:
  - Dictionary words (DictionaryLibrary): RevealEach; a deleted word folds in place, Undo opens it again. Typing in
    the filter box does not animate (`RevealEach(animate = false)`).
  - Learned words (AutoFixLearnedList) and macros (MacroPanel): RevealEach keyed by content / macro id.
  - Keyboard clipboard (ClipBody, a LazyColumn): `revealItem()` (animateItem on the Reveal spring): a new item fades in
    and the rows below glide down, a deleted one fades out.
  - RevealEach: new `animate` parameter; a list that arrives late staggers at most 8 steps (560ms), so row 30 is not
    2s behind. Existing call sites are unchanged.
- Bottom sheets (designsystem/motion/SheetMotion.kt new): `SheetDialog` holds the sheet in a Dialog and plays one
  motion in and out: rises on spring(0.82, 380), grows from 0.96 at its bottom edge, sharpens from a 6px blur, scrim
  fades in 300ms; closing 260ms. AutoFixSheet (so HowSheet and the other AutoFix sheets) and GlassSheet use it, and
  TrySheet uses the same SheetMotion values. Close buttons go through `LocalSheetDismiss`, so the button, the scrim
  and Back all leave with the exit motion. Before, the two Dialog sheets had no motion at all.
  Not moved yet: ClipProtect, TranslateSheets, SoundTrimSheet, WallpaperTrimSheet (each has its own Dialog).
- Customize screen: unchanged, it already gets the Z transition without the item rise (it does not use ScreenFrame).
- Home: HomeScreen only drew the background, and HomeHeader/HomeHero were not called anywhere. HomeScreen now takes
  (status, onEnable, onPick) and draws them inside ScreenFrame (new `header` slot), so the header and hero rise in
  after the Z transition. HomeHero got a `modifier` parameter. MainActivity passes status, openInputSettings and
  showPicker for HOME and for PRIVACY (which shows Home under its sheet).
  HomeEntries.homeGroups (the Look / Tools / Help groups) is also not used by any screen; it was not wired.
- Tests: RevealBookTest (stagger cap, animate = false, animation resumes).
- Not compiled or run here (no Gradle or Android SDK). Run: ./gradlew :designsystem:test :app:assembleDebug
