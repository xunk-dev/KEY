# Customize: 11 tabs (source: the customize HTML prototype)

## What changed
- CustomizeTab: 5 tabs -> 11: Style, Colors, Trail, Shape, Font, Order, Keys, Tools, Touch, Sound, Clicks.
- CustomizeTabBar (new file): scrolls sideways; only the selected tab shows its label and grows (animateContentSize); the selected tab is brought into view. Unselected tabs keep a content description.
- CustomizeChrome: one-row header (back, title, Done) instead of a big title under the row.
- CustomizeParts (new): CustomCard, CardHeader + ResetPill (a reset in every card header instead of wide buttons at the bottom), SegmentedChoice, ChoiceTile, TileGrid, Hint.
- Style: 4 theme tiles in one row with a mini keyboard, wallpaper, follow-system. Colors: slot tabs, hex code pill, 16 preset swatches, sliders. Trail: live preview and one choice (theme color / custom / rainbow).
- Shape: mode tiles and a Dimensions card. Font: six fonts drawn in their real face, bold, italic, letter size. Order: mini keyboards painted with the current theme colors and font (they were fixed light gray).
- Keys: bottom-row functions as a 4-column icon grid. Choosing a function that another key already has swaps the two keys (before, both keys ended with the same function). A gray dot marks used functions.
- Tools: toolbar buttons are a 3-column grid (long press, then drag; moves the item to the cell under the finger, RTL aware). 12 items fit one screen instead of a 12-row list.
- Touch / Sound / Clicks: split from one long tab. Clicks shows calm or space presets as a 2-column grid and plays the preview.
- ColorEditor: the sliders are now ColorSliders (no card) so the Colors card can hold them; ColorEditor still wraps them for the old screen.

## Gaps in the HTML that are fixed here
- Its Shape reset did nothing; here it resets key size, height, one-hand width, split gap and float width (not the mode).
- It had no reset for Touch or Sound; both have one.
- It showed only two sliders in Shape; the mode-specific sliders (one-hand width, split gap, float width) stay.
- It had four letter layouts; the app has five (plain is kept).
- Its sound default was on; the app default (off) is kept.
- Its keys tab let two keys share a function; swapping fixes that.
- Colors use SpaceTheme and the theme palette, not fixed hex values, so all looks work.

## Removed
- KeyFnSection, TrailSection (screen part), ClickPresetSection, old CustomizeTabs.kt, SizeTab, ModeTile. TrailPreview stays (internal).

## Not done
- Not compiled here (no Android SDK). Build, run CustomizeTabTest and bash scripts/check-all.sh.
- ToolbarEditor (vertical list) stays for LayoutEditorScreen.
- Hold-to-compare, undo, per-key width are still not in this step.
