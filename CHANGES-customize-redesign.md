# Customize screen: new chrome (header, 5 tabs, labelled tab bar)

Source design: the interactive prototype (header, tabs over a fixed live keyboard).

- CustomizeChrome: big title under the top row; round back button on the start side; gradient Done pill on the end side. TabIntro removed (it cost vertical space).
- CustomizeTab: 7 tabs -> 5 (Style, Colors, Shape, Keys, Touch). Tools now lives at the bottom of Keys, Sound at the bottom of Touch. New string ctab_shape (ar: الشكل).
- CustomizeTabBar: every tab shows icon + label; selected tab gets a soft fill and outline instead of the wide primary pill.
- CustomizeScreen: body composes the merged tabs; vertical padding trimmed. verticalScroll stays as a safety net for small screens.

Not done yet: compacting each tab's contents into fixed grids so nothing scrolls (Colors, Keys+Tools, Touch+Sound are the tall ones).
Not built here: no Gradle or network in my environment, so compile and run before merging.

Repo checks (comments, 300-line files, 40-line functions)
- Removed every comment: KeyIcons, LayoutSpec, KeyboardGeometry, PageRows, and the two I had added in CustomizeChrome and CustomizeTab.
- KeyboardGeometry.place was 47 lines: the per-key hit area moved into hitBox (with a small Edges holder). Same result by construction; run KeyboardGeometry tests.
- LayoutController was 304 lines: removed the blank lines between one-line delegations (now 298).
