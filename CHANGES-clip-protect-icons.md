# Line icons instead of emoji and text symbols

- "How we protect your texts" uses SVG line icons (PHONE, TIMER, KEY) through AutoFixTile (36 dp, so the divider offset stays the same). KIND_PHONE is a call handset, so it was not reused.
- Decorate favourite star: STAR / STAR_FILLED (new) instead of the text stars.
- Translate language list: the pin uses SpaceIcon.PIN and the selected language shows SpaceIcon.CHECK instead of the text check.
- Arabic strings no longer contain symbols: translate_preview_ai now matches the English wording, autofix_hint_undo says "حذف للتراجع".
- The "delete" key and the "rail_flip" key have an empty label, like the space key. Their icons were already drawn from the action.
- Removed ClipboardPoints.kt (unused since design B) and the KDoc in ClipProtect.kt.
- Left as is on purpose: Macro.preview() marks (used only by tests, the macro panel already draws icons), decoration frames and arrows or dots inside sentences.
- Not compiled or run on a device (no Gradle or Android SDK).

Files
- designsystem: SpaceIcon.kt, SpaceIconsClip.kt (+ PHONE, TIMER, KEY, STAR, STAR_FILLED)
- app: ClipProtect.kt, DecorateScreen.kt
- feature-translate: ui/TranslateMenus.kt, res/values-ar/strings.xml
- ime: res/values-ar/strings.xml
- core: layout/LayoutSpec.kt, layout/KeyboardGeometry.kt
