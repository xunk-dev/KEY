# Settings home redesign (grouped cards)

Follows the approved HTML (keyboard-settings-ios26). The dock is untouched.

- `GroupListBody` (SettingsGroupPages.kt): two glass cards (first 3 groups, then the rest) with inset dividers, instead of one pill per group.
- `GroupTile` (GlassSurface.kt): solid 42 dp gradient tile with a white icon, replacing the outlined badge on this list. Detail pages keep `GroupBadge`.
- Counts use plurals (new `plurals.xml`, en + ar): "خيار واحد / خياران / ٣-١٠ خيارات / ١١+ خيارًا".
- `SettingsHeader` (SettingsSearchBar.kt): back button, big "الإعدادات" title (hidden while searching), full-width 48 dp search pill. It still slides away on scroll.

Not compiled here (no Gradle). Build and run `scripts/check-all.sh`.

## Pinned top bar on scroll

As in the HTML: the back button stays pinned, a small "الإعدادات" title fades in beside it and the bar gets a soft dark gradient once the header has slid away. The big title and the search field still slide away on scroll and come back on scroll up (`SettingsHeader` now takes `hidden`). Detail pages (`GroupHeader`) are unchanged.

## Features & Tools page (cards = true groups)

Same language as the home list: one glass card with inset dividers instead of one pill per feature (`GroupDetailBody`), solid 42 dp colour tiles per feature (`featureColors` in SettingsFeatures.kt), and a header with the group tile and a large title. The back button is pinned and a small title fades in on scroll (`GroupHeader` now takes `hidden`; the pinned bar is shared as `SettingsTopBar`). Other group pages get the new header too; their rows are unchanged.
