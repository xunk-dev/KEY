# Unified page header + liquid-glass surfaces on all settings screens

## Header
One header for every settings page that has a back action: round glass back button and the title beside it in one row (the style of the Clipboard screen). No text "back" link, no icon next to any page or section title.

- `RoundHeader` (ScreenFrame.kt) is the single header. `ScreenFrame` uses it whenever `onBack` exists. Affects Look, Keyboard colours, Emoji, Layout editor, Clipboard, Translate, Auto-fix, Shortcuts, Images, Dictionary, Backup, Decorate (its private header was removed).
- `GroupHeader` (group pages): group tile next to the title removed.
- `SectionHeader` (search results): badge removed. `EmojiSectionHeader`: icon parameter removed. `GroupBadge` and `BackLink` deleted.
- `GroupTile`: the bright line over the icon removed.

## Liquid glass (translucent instead of solid)
- New `glassFill()` and `glassEdge()` (designsystem/glass/GlassSurface.kt): 10% white fill on dark, 55% white on light, plus a rim that is bright at the top and fades towards the bottom. They fall back to the solid container colour when the system "reduce transparency" setting is on, when glass is off, or in the neutral themes.
- `GlassSurface` now uses them. It was 86% opaque; this removes the solid grey bars in Emoji (skin tone, recents, licences) and every other `GlassSurface`.
- Back button, search field and clear button, Customize undo button and tab bar, clipboard status button and step buttons, shortcut variable chips: solid `containerHigh` replaced by `glassFill()` and `glassEdge()`.
- Emoji set card, selected state: 70% to 45% opacity.
- Dock: container fill from 60% to 44%. It already used a blurred backdrop.
- Left solid on purpose: sheets and menus, toasts, keycap toggles, trim waveform editors, where legibility matters more.

Checks run here: `scripts/check-all.sh` passes. Not compiled (no Gradle): run `./gradlew :app:assembleDebug`.
