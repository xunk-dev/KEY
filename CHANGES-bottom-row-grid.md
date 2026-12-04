# Bottom row on the same grid as the rows above

Problem: symbols and 123 were drawn as small squares (shorter than their neighbours), comma and period were narrow slits, the row started 12 dp inside the screen edge, and the symbols / numbers keys were icons that looked like a calculator and a dial pad.

- core/res/raw layouts (en, az, ar, ar_ios, ar_ten, fa, ar_plain, ar_pair, sym): every bottom-row key now starts and ends on a column edge of the row above. Symbols sits under the first key (shift), 123 under the next letter, comma and period are one letter wide, Enter sits under Delete, the space bar takes what is left. ar_pair aligns to the pair dividers.
- Symbols page: ABC is as wide as the 123 key above it, comma and period are one key wide, the space bar covers the five middle keys.
- Icons stay icons (numbers key keeps the keypad icon, back-to-letters keeps the keyboard icon). Only the symbols icon changed: the old one looked like a calculator (+ - x /); the new SpaceIcon.SYMBOLS is a rounded frame with # % ? ! inside.
- designsystem/icons: new `Thin` icon part (pen 1.25 instead of 2) so four glyphs stay readable inside the frame; supported by both SpaceIconCanvas and SpaceIconView. SpaceIcon.SYMBOLS is shared, so the toolbar, the emoji hub tab and the shake settings get the new icon too.
- ime/KeyPainter: the symbols, numbers and back-to-letters icons are drawn in the theme accent colour (skin.accent) instead of the letter ink. skin.accent already falls back to the ink when the accent has less than 3:1 contrast on the key, so it stays readable on every theme.
- ime/KeyPainter: no more squares or circles. Symbols, 123 and Enter fill their cell like every other key. Enter keeps the pill look only on the glass style.
- ime/KeyboardPlacement: edge inset is 0 on every page, so the bottom row lines up with the rows above. Touch areas were already reaching the edge.
- Test: BottomRowAlignmentTest.
- Not changed on purpose: the microphone and ruler inside the space bar (the toolbar has no voice tile yet), the red accent colour (comes from the theme).
- Not compiled here (no Gradle or Android SDK).
