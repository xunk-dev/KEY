package com.spacekeyboard.keyboard.dock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
internal class DockPalette(
    val container: Color,
    val border: Color,
    val idle: Color,
    val selected: Color,
    val auroraStart: Color,
    val auroraMid: Color,
    val auroraEnd: Color,
    val glow: Color,
    val sheenTop: Color,
    val sheenBottom: Color,
    val rimTop: Color,
    val rimBottom: Color,
    val pill: Color,
    val pillRimTop: Color,
    val pillRim: Color,
)

private val AuroraDockPalette = DockPalette(
    container = Color(0x701C173E),
    border = Color(0x29FFFFFF),
    idle = Color(0xFFCFC8EA),
    selected = Color.White,
    auroraStart = Color(0xFFFF7AC8),
    auroraMid = Color(0xFF8B7CFF),
    auroraEnd = Color(0xFF4FC3FF),
    glow = Color(0x808B7CFF),
    sheenTop = Color(0x26FFFFFF),
    sheenBottom = Color(0x0AFFFFFF),
    rimTop = Color(0x6BFFFFFF),
    rimBottom = Color(0x29FFFFFF),
    pill = Color(0x21FFFFFF),
    pillRimTop = Color(0x4DFFFFFF),
    pillRim = Color(0x3DFFFFFF),
)

@Composable
internal fun rememberDockPalette(): DockPalette = AuroraDockPalette
