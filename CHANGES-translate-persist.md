# Translate capsule survives emoji / symbols / clipboard

Bug: with the translate capsule open, tapping the emoji key (or symbols, faces, art, clipboard, images) closed the capsule, and what you picked went into the text field instead of the translation.

## Cause

- `PanelToggles.closeOthers` always called `translate.close()`.
- `PanelDeck.onOtherChanged` closed translate whenever emoji or clipboard opened, closed the symbols panel on every translate update, and closed images while translate was open.
- Emoji, symbols and clipboard inserted straight into the input connection, never into the capsule.

## Fix

- `PanelToggles`: `closeOthers(keep, keepTranslate)`. Emoji, symbols, faces, art, images and clipboard keep translate. Decorate (works on the field text), shortcuts and calculator (replace the keys) still close it.
- `PanelDeck.onOtherChanged`: translate is no longer an "overlay". It only closes next to decorate. The symbols panel closes only for real overlays.
- `SearchKeyRouter.insert / erase`: while the capsule is open (and not on the consent view) emoji, symbols, faces, art and clipboard picks, and their delete buttons, go into the capsule. Wired in `SpaceInputService` (`insertText`, `eraseText`) and `ImeEmojiActions` (`redirect`, `redirectDelete`). Nothing is sent to macro recording when the capsule takes the text.

## Related gaps

- `TranslateState.backspace` used one code point, so ZWJ emoji, skin tones and flags left broken pieces. It now uses `GraphemeTail`.
- `TranslateState.type` could cut a surrogate pair at the length limit. Fixed (`capped`).
- The capsule's source preview cut the last 48 chars in the middle of an emoji. Fixed (`shownTail`).
- Tests: two new cases in `TranslateStateTest`. Not compiled here.
