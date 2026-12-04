package com.spacekeyboard.keyboard

import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.spacekeyboard.keyboard.core.layout.SlotRef
import com.spacekeyboard.keyboard.ime.KeyboardView
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.LayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.ThemeSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemedFrame

@Composable
fun KeyboardPreview(
    theme: ThemeController,
    layouts: LayoutController,
    fixedLayoutId: String? = null,
    editing: Boolean = false,
    onSwap: (SlotRef, SlotRef) -> Unit = { _, _ -> },
    onDragging: (Boolean) -> Unit = {},
    shape: Shape = RoundedCornerShape(16.dp),
    frozen: Pair<ThemeSnapshot, LayoutSnapshot>? = null,
) {
    val keys = remember { arrayOfNulls<KeyboardView>(1) }
    AndroidView(
        modifier = Modifier.fillMaxWidth().clip(shape),
        factory = { context ->
            ThemedFrame(context, theme, idlePause = false).apply {
                val view = KeyboardView(context, theme, layouts, fixedLayoutId, editing, onSwap, onDragging = onDragging)
                keys[0] = view
                addView(view, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            }
        },
        update = { frame ->
            frame.pin(frozen?.first)
            keys[0]?.pin(frozen)
        },
    )
}
