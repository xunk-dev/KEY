# Tools tab: guided lesson on the keyboard itself

- CoachOverlay (BAR): the keys are dimmed and the toolbar is lit. A lesson card sits on the dimmed keys with two steps ("press and hold a button" -> "drag it to its spot"); the active step follows the finger animation. The card swallows touches on the keys; the lit bar stays touchable so the person arranges on the real keyboard. "Got it" dismisses.
- CoachState: when the bar order really changes, the card shows a short "Nice!" (1.1 s) before closing, then marks the lesson seen.
- CoachStrip: no text strip above the preview for the bar lesson any more (it pushed the layout around). The "How does it work?" replay chip stays.
- BarFlash.kt (new): in the Tools tab, whenever a tool is added/removed or the bar is reordered, the bar glows for 0.9 s so the person sees where the change landed.
- Strings: coach_bar_step_hold, coach_bar_step_drag, coach_bar_try, coach_bar_success (en + ar).
- Not compiled here (no Android SDK). Build and check on a device.

## Round 2

- Keys tab gets the same on-keyboard lesson: keys lit, one dimmed line on the bar above ("touch a key and drag it onto another"), and a "Nice! The keys swapped." confirmation. Only the compare lesson keeps the old text strip.
- Coach.success (nullable) says which lessons confirm; strings coach_keys_short / coach_keys_success.
- Tools picker: the counter now says what to do ("3/6 on the bar. Tap a tool to add it.") and, when full, why the other tools are faded and how to make room. Strings bar_picker_count / bar_picker_full in the ime module (en + ar).
- Not compiled here.

## Round 3: whole-Customize review

- CustomizeTabBar: the side that still has hidden tabs fades out (RTL aware), so it is obvious the 11 tabs scroll.
- Customize remembers the last tab used (CoachStore.lastCustomizeTab / saveCustomizeTab) instead of always opening on Style.
- Undo gives feedback: the header title turns into "Change undone" (accent colour, polite live region) for 1.4 s. New string cz_undone (en + ar). CustomizeHeader gets an `undone` parameter.
- Not compiled here.

## Round 4

- Header: the round back button is gone (it did the same as "Done"; system back still works). Its room now holds a "Reset all" button (broom icon) that opens a confirm strip under the header, reachable from every tab. ResetAllCard stays in the Shape tab. ConfirmReset is now internal.
- Undo was already multi-step (20). The undo button now shows a badge with how many steps are left. PrefsUndo.depth (new) exposes it.
- Compare lesson: after the first run a permanent chip "Tip: press and hold the keyboard to compare" stays above the preview (coach_compare_hint, en + ar).
- CustomizeHeader signature: (depth, undone, onUndo, onReset, onDone).
- Not compiled here.

## Round 5: Settings list (from the approved mockup)

- Settings list is grouped in three bands with small coloured titles: Typing and input (Typing, Suggestions, Language, Touch), Features, Your data (Privacy, Dictionary and backup). Data now sits in its own card, apart from typing. SettingGroup gets `band` and `summary`; SettingsBand (new enum) names the bands; GroupListBody renders one glass card per band (the old "first 3 / the rest" split is gone).
- Second line of a row shows the current state instead of "N options": "5 of 7 on", the enabled languages, "Vibration · Sound", "6 tools on the bar". Privacy and Dictionary keep the option count (no single state to show).
- One colour per band (violet, orange, teal) instead of one per group.
- Header: the page title shares the row with the back button (SettingsTopBar `pinned`); the big title row is gone. Search is a glass icon button at the end of that row; tapping it opens the field (focused, keyboard up). The field closes again when it is empty and loses focus (e.g. on scroll). Typing a query or the quick chips behave as before.
- Dock: the two round buttons get a short label under them ("Try", "Customize"); the bar is re-centred on the circles and ContentReserve grows by 12 dp (DockMetrics.FabLabelRise).
- Glass cards, blur and transparency are untouched (GlassCard, glassFill, DockGlass).
- Dictionary and backup stay one row (the group is one screen today).
- Not compiled here.
