# Customize: keyboard at the bottom, settings header like Customize

- DockRoutes: showsDock() is false for CUSTOMIZE, so the floating bottom buttons no longer appear there. Back and Done return Home.
- CustomizeScreen: no dock inset; the live keyboard preview is full width and sits flush at the bottom (top corners rounded). KeyboardPreview gets a shape parameter (default unchanged).
- GlassBackButton (SettingsSearchBar.kt) is now the one round back button (46 dp, containerHigh, outline) used by Customize and Settings.
- SettingsHeader: the big title uses the same display style as Customize; header and list padding 16 dp; search field, quick chips and group rows use SpaceTheme colors instead of fixed Glass colors; the screen background is lookBackdrop() (glassBackdrop removed).
- Not compiled here (no Android SDK). Build and check on a device.

## Dock: liquid indicator (concept 2)

- DockIndicator.kt (new): one glass blob behind the tabs. Its two edges are animated separately: the edge facing the new tab uses a fast spring and the other edge a slow one, so the blob stretches toward the target and then catches up. RTL aware, snaps when reduce-motion is on, hidden when no bar tab is selected.
- DockTabItem: icon only when idle. The selected icon rises 9 dp and pops 5%; its label fades and slides up under it. No per-tab pill any more.
- DockBar draws the indicator; DockHeight 56 -> 64 dp; DockHost and the preview center the round buttons against the taller bar. Removed PillFromScale, GrowDamping, GrowStiffness, SelectedWeight.
- Tuning: LEAD_* / TRAIL_* in DockIndicator.kt, IconLift / LabelRise / LabelBottom in DockTabItem.kt.
- Not compiled here.
