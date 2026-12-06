package com.spacekeyboard.keyboard.designsystem.icons

internal val SettingsIconParts: Map<SpaceIcon, List<IconPart>> = mapOf(
    SpaceIcon.SET_SUGGEST to listOf(
        p("M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8Z"),
        p("M19 16l.7 2 2 .7-2 .7-.7 2-.7-2-2-.7 2-.7Z"),
    ),
    SpaceIcon.SET_TYPING to listOf(
        box(3f, 6f, 18f, 12f, 3.5f),
        dot(7.5f, 10f, 0.6f),
        dot(12f, 10f, 0.6f),
        dot(16.5f, 10f, 0.6f),
        p("M8 14.2h8"),
    ),
    SpaceIcon.SET_LANGUAGE to listOf(
        p("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM3 12h18"),
        p("M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18"),
    ),
    SpaceIcon.SET_TOUCH to listOf(
        p("M9 4h6a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H9a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1ZM4 9v6M20 9v6M1.5 11v2M22.5 11v2"),
    ),
    SpaceIcon.SET_PRIVACY to listOf(
        p("M12 3a6 6 0 0 0-6 6v11l2.2-1.6L10.4 20 12 18.5 13.6 20l2.2-1.6L18 20V9a6 6 0 0 0-6-6Z"),
        p("M9.5 10h.01M14.5 10h.01"),
    ),
    SpaceIcon.SET_LIBRARY to listOf(
        p("M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3V4Z"),
        p("M5 17a3 3 0 0 1 3-3h11"),
    ),
    SpaceIcon.SET_FEATURES to listOf(
        box(4f, 4f, 7f, 7f, 2f),
        box(13f, 4f, 7f, 7f, 2f),
        box(4f, 13f, 7f, 7f, 2f),
        box(13f, 13f, 7f, 7f, 2f),
    ),
    SpaceIcon.INFO to listOf(
        ring(12f, 12f, 9f),
        p("M12 11v5"),
        dot(12f, 7.9f, 0.9f),
    ),
    SpaceIcon.CARET to listOf(
        p("M9 4h6M12 4v16M9 20h6"),
    ),
    SpaceIcon.SPACE_BAR to listOf(
        p("M4 11v5h16v-5"),
    ),
    SpaceIcon.SLIDERS to listOf(
        p("M4 8h10M18 8h2M4 16h2M10 16h10"),
        ring(16f, 8f, 2f),
        ring(8f, 16f, 2f),
    ),
    SpaceIcon.LINES to listOf(
        p("M4 7h16M4 12h10M4 17h13"),
    ),
    SpaceIcon.TARGET to listOf(
        ring(12f, 12f, 8f),
        ring(12f, 12f, 3f),
    ),
    SpaceIcon.STORAGE to listOf(
        p("M4 7c0-1.7 3.6-3 8-3s8 1.3 8 3-3.6 3-8 3-8-1.3-8-3ZM4 7v5c0 1.7 3.6 3 8 3s8-1.3 8-3V7M4 12v5c0 1.7 3.6 3 8 3s8-1.3 8-3v-5"),
    ),
    SpaceIcon.IMPORT to listOf(
        p("M12 4v11M7 10l5 5 5-5M5 20h14"),
    ),
    SpaceIcon.EXPORT to listOf(
        p("M12 15V4M7 9l5-5 5 5M5 20h14"),
    ),
    SpaceIcon.EYE to listOf(
        p("M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12ZM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z"),
    ),
    SpaceIcon.FILE to listOf(
        p("M6 3h8l4 4v14H6ZM14 3v4h4M9 13h6M9 17h6"),
    ),
    SpaceIcon.TRAIL to listOf(
        p("M3 17c4-9 7 4 10-4s5-7 8-6"),
        dot(21.0f, 7.0f, 1.4f),
    ),
    SpaceIcon.FONT to listOf(
        p("M4 19 9.5 5 15 19M6.3 14h6.4"),
        p("M20 19v-6a2.6 2.6 0 0 0-5.2 0"),
    ),
    SpaceIcon.ORDER to listOf(
        p("M7 4v16M7 4 4 7M7 4l3 3M17 20V4M17 20l-3-3M17 20l3-3"),
    ),
    SpaceIcon.NOTE to listOf(
        p("M9 18V6l11-2v12"),
        ring(6.5f, 18.0f, 2.5f),
        ring(17.5f, 16.0f, 2.5f),
    ),
)
