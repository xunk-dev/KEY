# Customize: duplicated options moved to an "Other settings" sheet

- Options that already live in Settings are no longer repeated in Customize. Each tab that had them now shows an "Other settings" button (MoreSettingsButton, CustomizeMore.kt) that opens a GlassSheet with the same rows Settings uses.
- The sheet takes its rows from the Settings groups (suggestGroup, typingGroup, languageGroup, touchGroup in SettingsGroups.kt). Settings and the sheet share one definition, so they cannot drift apart.
- Tools: removed the typing options card and the suggestions switch. The sheet shows Typing and Suggestions. Toolbar order and number row stay (not in Settings).
- Touch: removed vibration, strength and key bubble. The sheet shows the Touch group. The tab keeps its note and the button.
- Sound: removed sound switch and volume. The sheet shows the Touch group. Custom sound file stays.
- Clicks: preset grid stays (it has the space sounds Settings does not). Button added.
- Keys: button added; the sheet shows the Language group (languages, auto language, voice dialect).
- Style, Colors, Trail, Shape, Font and Order have no counterpart in Settings, so they have no button.
- CustomizeScreen now takes the EmojiController (SettingsEnv needs it). Removed CustomizeTypingCard.kt and the string cz_typing_title. New strings: cz_more_settings, cz_more_hint (en, ar).
- Not compiled here (no Android SDK). Build, open each tab and check the sheet. check-lines, check-comments, check-function-lines and check-strings pass.

## Shorter text, help behind a "?" button
- New HelpButton (round "?" with a 48 dp hit area) in CustomizeParts.kt. Tapping it opens or closes the explanation under it. CardHeader takes `help`, TitleWithHelp does the same for plain section titles, MoreSettingsButton takes `help`.
- Moved behind "?": font note, dimming note, reset-all note, keys hint, toolbar hint, Arabic arrangement hint, touch note, sound volume note, custom sound hint, background hint.
- Shortened (still shown): follow-system note, clicks hint, live and video background notes, keys hint (now includes the gray dot line).
- Removed: cz_more_hint, cz_keys_used. New: cz_help (en, ar).
- Not compiled here. Check the "?" state in RTL and with large font.

## Style tab: shorter
- Background: the big empty preview (16:7) is gone. It only appears when a background is set or being imported, as a 64 dp strip. The live keyboard below already shows the result.
- Follow-system and animated background use CompactSwitch (CustomizeParts.kt); the follow-system note sits behind "?".
- Theme tiles 72 dp -> 64 dp.
- Not compiled here.

## Second pass: shorter pages by design
- Header and tab bar are unchanged (tabs stay at the bottom, above the keyboard).
- ValueSlider and ColorSliders are inline (label, slider, value on one 48 dp row).
- TileStrip (CustomizeCompact.kt): themes, fonts, key finishes and Arabic arrangements scroll sideways in one row instead of 2-3 rows.
- ToggleChip: follow-system and animated background are two chips in one row.
- MoreToggle: dimming and reset-all sit under a collapsed "More options" row (Shape tab).
- Style: wallpaper title and the two pick buttons share one row; no big empty preview.
- Colors: slot chips are one 44 dp row; hex and reset share a row; swatches are one scrolling row.
- Trail: preview 56 dp; the show switch moved into the card header.
- Not compiled here. Check horizontal strips in RTL and the top tab pill on a narrow phone.

## Third pass: remaining tabs
- Tools: toolbar grid is 4 columns (was 3), so 3 rows instead of 4; the number-row switch is inside the same card. gridTarget tests updated for 4 columns.
- Keys: the second header is gone; its reset sits at the end of the key chips row.
- Trail: custom colour uses swatch row plus inline hue/saturation/brightness sliders instead of the tall colour wheel card.
- Clicks: preset tiles 48 dp (was 54).
- Not compiled here.

## Fourth pass: after reading Android and Material guidance
- Touch targets: colour swatches were 34 dp, now 48 dp hit areas with a 32 dp dot; toolbar cells 44 -> 48 dp; colour slot chips 44 -> 48 dp.
- Spacing: gaps between neighbouring targets are 8 dp (strips, grids, chip rows, toolbar).
- Collapsed rows state what is inside: "Other settings" buttons show their group names, the Shape "More options" row shows "Dimming, Reset everything" (Android settings guidance asks for hidden titles as subtext).
- Not compiled here.

## Fifth pass: merged controls
- Font tab: Bold and Italic are 48 dp B / I toggles on the same row as the letter-size slider (small A to large A, as in Apple's slider guidance). Saves about 56 dp.
- Expanded/collapsed state is announced for the "?" button and the "More options" row (same idea as Material's split button sample).
- Not compiled here.
