# Dock sizes and the image-paste preview

- Suggestions screen: "Suggest pasting the copied image" now has a preview picture like the other rows (PreviewKind.IMG, ImgArt: "Copied image" label + a "Paste image" chip with a picture icon). Strings added in values and values-ar. SettingsPreviewsTest count 21 -> 22.
- Floating dock (dock/DockMetrics): sized from Material / Android guidance.
  - Touch targets at least 48dp, 8dp between them (Android accessibility help).
  - Round buttons 56 -> 48dp (Material default FAB is 56dp, mini 40dp; 48dp is the minimum target), icons 24dp.
  - Bar 64 -> 56dp (Material bottom navigation height), inner padding 4dp so each tab is a 48dp-tall target. Tab icon 22 -> 24dp.
  - Side margin 14 -> 16dp. Content reserve above the dock goes from 84dp to 76dp.
  - DockTabItem: IconLift 9 -> 8dp, LabelBottom 8 -> 4dp so icon and label fit the 48dp inner height.
- Not compiled here (no Gradle or Android SDK).
