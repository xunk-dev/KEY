# Swipe trail: color wheel, rainbow, thickness, opacity, on/off

Customize > Colors has a new "Swipe trail" card under the theme colors.

- Show the trail while swiping: switch. Off hides the line only; typing by swiping still works (that switch stays in Typing).
- Use the theme color: on by default (old look). Off shows a color wheel (hue by angle, strength by distance), a brightness slider and nine quick swatches.
- Rainbow trail: the line changes hue along the stroke.
- Thickness 40-240% (100% = 5 dp) and opacity 20-100% (default 78%, same as before).
- Live preview, and a Reset the trail button.

## Code

- core: `TrailPrefs`, `TrailLimits`; `KeyboardPrefs.trail`; `KeyboardPrefsStore` keys `trail_*`, setters, `resetTrail`, also cleared by `resetAll`.
- ime: `GlideTrail.draw(canvas, palette, TrailPrefs)`. Rainbow is drawn inside one layer so the joints do not show darker beads. `LayoutController` setters.
- app: `ColorWheel.kt` (`ColorWheelPicker`), `TrailSection.kt`, `ColorsTab(theme, layouts)`, strings en and ar.
- Tests: `TrailPrefsTest`, and `trailDefaultsRoundTripsClampsAndResets` in `KeyboardPrefsStoreTest`. Not compiled here.
