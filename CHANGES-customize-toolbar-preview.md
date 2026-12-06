# Customize: the top bar is shown in the live preview

Cause: the Customize preview drew only the keys (KeyboardView). The top bar (tools, emoji, translate, clipboard, globe, languages) was never drawn there, and the Tools tab edited the old prefs.toolbar list that the real keyboard does not read. Changes made there had no visible effect.

- ime/ToolbarPreview.kt (new): display-only top bar built from the same ToolbarBar, button faces, frame and height as the real keyboard. Every button is inert (no panel, clipboard or emoji opens). It reads prefs.bar(), so it follows the real arrangement and the current theme. Hold-to-compare shows the default bar.
- ime/ToolbarBar.kt: new `editable` parameter (default true). When false the buttons cannot be lifted or dragged.
- ime/ToolbarContent.kt: toolsFrame is internal so the preview draws the same pill.
- ime/TileGlyphs.kt (new): icon and title for each ShortcutTile.
- ime/BarToolPicker.kt (new): 4-column grid of all tools; tap adds the tool to the bar or takes it off (max 6, counter shown). Writes BarArrangement through layouts.setBar, the same store the keyboard reads.
- app/KeyboardPreview: `toolbar` and `toolbarEditable` parameters (default off, other screens unchanged); the bar is the first child of the themed frame, so it shares the keyboard background.
- app/CustomizeScreen: the preview shows the bar on every tab; on the Tools tab the bar can be rearranged by long press and drag (hold-to-compare is off there so the two long presses do not clash). Removed the unused `dragging` state.
- app/CustomizeToolsTab: old 12-cell drag grid replaced by BarToolPicker; reset now clears the real bar (resetToolbar already removed BAR). gridTarget and its tests removed.
- Strings: cz_tools_hint rewritten (en, ar).
- Not compiled here (no Android SDK). Checks run: check-lines, check-comments, check-function-lines, check-strings all pass. Build and look at the Tools tab on a device.

## Coach marks on the live keyboard

The drag gestures (move a bar button, swap keys, hold to compare) had no hint. Now the preview shows a tip for the current tab:

- CoachOverlay: dims the preview, cuts a lit hole around the thing to use (bar on Tools, keys on Keys, whole keyboard elsewhere) and animates a finger (press, then drag; hold only for compare). It does not take touches, so the user arranges on the keyboard itself right away.
- CoachStrip: one line of text with "Got it" above the preview. After the tip is seen, Tools and Keys keep a small "How does it work?" link to replay it.
- CoachState: the tip ends by itself on the first real action (bar rearranged, keys swapped, compare held) or on "Got it". Seen state is stored per tip in the space_app prefs (CoachStore).
- ime: previewToolbarPx() so the overlay knows where the bar ends.
- Strings: coach_done, coach_help, coach_bar, coach_keys, coach_compare (en, ar).
- Not compiled here.
