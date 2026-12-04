package com.spacekeyboard.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.layout.DimLimits
import com.spacekeyboard.keyboard.core.layout.DimPrefs
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

internal fun dimOverlayAlpha(dim: DimPrefs): Float = (1f - dim.sanitized().brightness).coerceIn(0f, 1f)

internal fun Modifier.dimOverlay(alpha: Float): Modifier =
    if (alpha <= 0f) this else drawWithContent {
        drawContent()
        drawRect(Color.Black.copy(alpha = alpha))
    }

@Composable
internal fun DimCard(layouts: LayoutController) {
    val level = rememberLayoutSnapshot(layouts).prefs.dim.levelPercent
    CustomCard {
        CardHeader(stringResource(R.string.cz_dim_title), { layouts.setDimLevel(DimLimits.LEVEL_DEFAULT) })
        ValueSlider(stringResource(R.string.cz_dim_label), level, DimLimits.LEVEL_MIN, DimLimits.LEVEL_MAX, layouts::setDimLevel)
        Hint(R.string.cz_dim_note)
    }
}
