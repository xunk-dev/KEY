# Settings screens audit

Checked: Arabic/English string parity in every module (all keys match), undefined R.string references (none), Arabic plurals (all six quantities present), hard-coded text in the app module (none), touch targets in the settings controls.

Fixed:
- Long hints were cut with "..." and nothing said they could be opened (the OTP-notification hint ended mid-sentence). GlassControls.HintText now shows "Show more" / "Show less" (hint_more, hint_less in values and values-ar) when the text is cut, and stays plain when it fits.
- Touch targets under 48dp raised to 48dp: back button (46), search clear button (28, the visible circle stays 28 inside a 48 hit area), quick-search chips (36), glass chips and buttons (44), sheet close button (46), customize undo button (46).
- LevelRow and ValueSlider: the slider fraction is clamped to 0..1 and no longer divides by zero when min equals max, so a stored value outside the range cannot push the thumb off the track.
- Not compiled here (no Gradle or Android SDK).
