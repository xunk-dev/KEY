package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.autofix.AutoFixLevel
import com.spacekeyboard.keyboard.autofix.AutoFixPrefsStore
import com.spacekeyboard.keyboard.autofix.ErrorModel
import com.spacekeyboard.keyboard.autofix.Learned
import com.spacekeyboard.keyboard.autofix.LearnedView
import com.spacekeyboard.keyboard.autofix.ModelStore
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.motion.Reveal

@Composable
fun AutoFixScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { AutoFixPrefsStore(context) }
    val store = remember { ModelStore(context) }
    var config by remember { mutableStateOf(prefs.config()) }
    var learned by remember { mutableStateOf(loadLearned(store, config.level)) }
    var teaching by remember { mutableStateOf(false) }
    var explaining by remember { mutableStateOf(false) }
    ScreenFrame(R.string.autofix_title, onBack, roundBack = true) {
        AutoFixStatusCard(config.enabled) { prefs.setEnabled(it); config = prefs.config() }
        Reveal(config.enabled) {
            AutoFixSettingsCard(
                config = config,
                onLive = { prefs.setLive(it); config = prefs.config() },
                onWords = { prefs.setWords(it); config = prefs.config() },
                onLevel = { prefs.setLevel(it); config = prefs.config(); learned = loadLearned(store, it) },
            )
        }
        AutoFixLearnedCard(learned, onAdd = { teaching = true }) { forget(store, prefs, it); learned = loadLearned(store, config.level) }
        AutoFixHowRow { explaining = true }
        WipeAction(R.string.autofix_wipe, R.string.autofix_wipe_ask, R.string.autofix_wipe_yes, R.string.autofix_wipe_no) {
            store.clear(); prefs.bumpEpoch(); learned = emptyList()
        }
    }
    if (teaching) {
        AutoFixTeachSheet(onClose = { teaching = false }) { wrong, right ->
            teach(store, prefs, wrong, right)
            learned = loadLearned(store, config.level)
            teaching = false
        }
    }
    if (explaining) AutoFixHowSheet { explaining = false }
}

private fun loadLearned(store: ModelStore, level: AutoFixLevel): List<Learned> = LearnedView.list(store.load(), level)

private fun forget(store: ModelStore, prefs: AutoFixPrefsStore, item: Learned) {
    val model = store.load()
    LearnedView.forget(model, item)
    store.save(model)
    prefs.bumpEpoch()
}

private fun teach(store: ModelStore, prefs: AutoFixPrefsStore, wrong: String, right: String) {
    val model = store.load()
    if (!model.teachWord(wrong, right, ErrorModel.dayOf(System.currentTimeMillis()))) return
    store.save(model)
    prefs.bumpEpoch()
}

@Composable
internal fun AutoFixNote(res: Int) {
    SpaceText(stringResource(res), SpaceTheme.typography.bodySmall, Modifier.fillMaxWidth(), color = SpaceTheme.colors.onSurfaceVariant)
}
