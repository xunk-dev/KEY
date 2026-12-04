package com.spacekeyboard.keyboard.dock

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private const val STROKE_WIDTH = 1.7f

private fun circle(cx: Float, cy: Float, r: Float): String =
    "M${cx - r} ${cy}A$r $r 0 1 1 ${cx + r} ${cy}A$r $r 0 1 1 ${cx - r} ${cy}Z"

private fun rr(x: Float, y: Float, w: Float, h: Float, r: Float): String =
    "M${x + r} ${y}H${x + w - r}A$r $r 0 0 1 ${x + w} ${y + r}V${y + h - r}A$r $r 0 0 1 ${x + w - r} ${y + h}" +
        "H${x + r}A$r $r 0 0 1 $x ${y + h - r}V${y + r}A$r $r 0 0 1 ${x + r} ${y}Z"

private fun strokeIcon(name: String, vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    paths.forEach { data ->
        builder.addPath(
            PathParser().parsePathString(data).toNodes(),
            stroke = SolidColor(Color.White),
            strokeLineWidth = STROKE_WIDTH,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

private fun homeIcon() = strokeIcon(
    "dock_home",
    "M4 11.2L12 4l8 7.2V19a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 19z",
    "M9 16.6h6",
)

private fun customizeIcon() = strokeIcon(
    "dock_customize",
    "M12 3a9 9 0 1 0 0 18c1.1 0 1.8-.9 1.5-1.9-.3-1 .4-2.1 1.5-2.1H17a4 4 0 0 0 4-4c0-5-4-10-9-10z",
    "M7.5 11h.01M10 7.5h.01M14.5 7.5h.01M17 11h.01",
)

private fun settingsIcon() = strokeIcon(
    "dock_settings",
    circle(12f, 12f, 6.6f),
    circle(12f, 12f, 2.4f),
    "M12 2.8v2.2M12 19v2.2M2.8 12H5M19 12h2.2M5.5 5.5l1.5 1.5M17 17l1.5 1.5M5.5 18.5L7 17M17 7l1.5-1.5",
)

internal fun tryIcon() = strokeIcon(
    "dock_try",
    rr(4f, 3f, 16f, 4.5f, 2.2f),
    rr(2f, 10f, 20f, 10.5f, 3.2f),
    "M6.5 14h.01M10 14h.01M14 14h.01M17.5 14h.01M8 17.4h8",
)

internal fun customizeCircleIcon() = customizeIcon()

internal fun dockIcon(tab: DockTab): ImageVector = when (tab) {
    DockTab.HOME -> homeIcon()
    DockTab.CUSTOMIZE -> customizeIcon()
    DockTab.SETTINGS -> settingsIcon()
}
