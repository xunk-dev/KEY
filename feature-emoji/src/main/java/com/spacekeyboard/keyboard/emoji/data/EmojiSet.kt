package com.spacekeyboard.keyboard.emoji.data

import com.spacekeyboard.keyboard.emoji.R

enum class EmojiSet(val id: String, val labelRes: Int, val licenseRes: Int, val asset: String?) {
    NOTO("noto", R.string.emoji_set_noto, R.string.emoji_set_noto_license, "emoji/NotoColorEmoji.ttf"),
    SYSTEM("system", R.string.emoji_set_system, R.string.emoji_set_system_license, null);

    companion object {
        fun byId(id: String?): EmojiSet = entries.firstOrNull { it.id == id } ?: NOTO
    }
}
