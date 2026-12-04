# Symbols page: bottom row no longer changes size, calculator key added

Problem: the letters page has six bottom keys (symbols, numpad, comma, space, period, Enter) but the symbols page had five (the numpad key was missing). The space bar grew from about 432 px to 547 px and comma and period moved left when switching pages.

- layout_sym.json: the bottom row now has the same six keys with the same weights as en/az (ABC, numpad, comma, space 4.1144, period, Enter). The numpad key (id sym_back, action SYMBOLS) is back in its place and goes to the numbers page.
- layout_sym.json: the key that used to be the numpad key at the start of the row above the bottom row is now the calculator key (id calc, action CALCULATOR).
- core/KeyAction: new CALCULATOR. ime: icon (SpaceIcon.CALCULATOR in the accent colour), chip skin, fires on touch-down, spoken label (a11y_calculator, en and ar), and PanelToggles.showCalculator() as its action.
- core/PageRows.alignBottom: for every language the symbols page copies the bottom row widths of the active letters layout (first, second, comma, period, Enter; space takes the rest) (the rows above are not touched, so letter cards keep one size). This keeps Arabic (0.946 weights) and the other layouts identical across pages too. Keys are matched by position, so a key re-assigned in key settings does not break it.
- ime/LayoutController.build calls alignBottom for the symbols page.
- Test: SymbolsBottomRowTest.
- Not compiled here (no Android SDK). Widths were checked with a Python port: shares match for ar, ar_ten, ar_ios, ar_plain, en, az, fa (fa keeps one extra key on the letters page, so its space bar is wider by that key).

# Icon size in every language

- ime/KeyIcons: new `fittedIconSize`. The icon size now follows the row height only (0.48 of it); the key width limits it only at 0.92 of the smaller side. Before it was 0.62, which cut the icons of the narrow Arabic bottom keys (about 82 px wide) to 51 px while English drew them at 74 px.
- Test: IconSizeTest.
- Not fixable by code: letter cards are 97 px wide in English (10 columns) and 87 px in Arabic (11 columns). The Arabic style "10 keys" (ar_ten) has 97 px cards like English.

# Arabic symbols page on the same grid as the Arabic letters

Problem: the symbols page has 10 columns, Arabic letters have 11. After the bottom row copied the Arabic widths, its keys no longer lined up with the 10 wide columns above, and the cards were 97 px on the symbols page against 87 px on the letters page.

- core/PageRows.matchColumns: when the letters row has more keys than the symbols row, extra symbols are added (digits row: ؟ with @ and ? on hold; then _ ; | ; \ and ÷) and every key takes the weight of the key in the same place on the letters page. Arabic (ar, ar_ios) gets 11 columns on every row, with delete 14% and a calculator key as wide as a letter key. ar_ten gets one extra key in the row above the bottom row. English keeps its 10 columns (rows with spacers and layouts with fewer columns are skipped).
- ime/LayoutController.build: symbols page = symbols, then matchColumns, then alignBottom.
- Tests added to SymbolsBottomRowTest.
- Not changed: fa, ar_plain and ar_pair keep the earlier behaviour (their letters rows differ by more than the extra symbols cover).

# Same letter card width in English and Arabic

Cause (checked in KeyboardGeometry): widths are only weight / row total, with no per-language factor. English rows have 10 columns and Arabic 11, so cards were 97 px against 87 px.

- core/LayoutSpec: `columns()` and `widthFactor()`. A layout whose first row has 10 columns (English, az, ar_ten, the English symbols page) is drawn at 10/11 of the width, centred, so its cell is exactly an Arabic cell. 11-column layouts, Persian (12) and the big-key styles (ar_plain, ar_pair, numbers page, edit page) keep the full width.
- core/KeyboardGeometry + GeometryInput.columnFactor: narrows the area in normal mode. The first and last key of every row keep touch areas out to the screen edge, so the side margins stay tappable.
- ime/KeyboardPlacement passes the factor (1 in the layout editor).
- Test: CardWidthTest.
- Left as is: Enter and delete stay 14% of the row, so they are 126 px in English and 140 px in Arabic.
