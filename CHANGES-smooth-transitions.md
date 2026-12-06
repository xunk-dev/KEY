# Smoother screen transitions

Causes found in the code:
- Screen change (DepthMotion): 140 ms delay + 700 ms enter + 420 ms exit, scale 0.88 to 1.12, and an 8 px RenderEffect blur on BOTH full screens while they overlap. The blur is an extra full-screen render pass per frame, and the long overlap kept two heavy screens alive for about 0.85 s.
- Items staggered in up to 755 ms after the screen started (ITEM_BASE 260, step 55, 9 steps), so content seemed to arrive late.
- DockHost recorded the whole screen into a layer on every draw (drawing it twice) even when the dock was hidden, a sheet was open, the keyboard was up, or blur was unsupported (Android below 12) and nothing used the layer.
- Dock glass: three 30 dp blurs plus a 10-pass soft shadow per frame.
- Rows (RevealMotion) and sheets (SheetMotion) also blurred while animating.

Changes:
- DepthMotion: OUT 180 ms, IN 340 ms, delay 50 ms, scale 0.96 / 1.04, BLUR_PX 0 (blur off; set above 0 to bring it back), item delay 40 ms + 28 ms per item, 6 steps (208 ms at most). DepthMotionTest values updated.
- RevealMotion.BLUR_PX and SheetMotion.BLUR_PX set to 0.
- recordBackdrop takes `enabled`; DockHost records only while the dock is shown, no sheet or keyboard is up, blur is supported and transparency reduction is off.
- DockMetrics.BlurRadius 30 -> 18 dp; DockGlass shadow 10 -> 6 passes (same look).
- Not compiled or run here (no Gradle, no device), so the gain is not measured. If it still drops frames, check with a release build and "Profile GPU rendering".
