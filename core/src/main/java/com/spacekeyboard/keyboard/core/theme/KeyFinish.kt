package com.spacekeyboard.keyboard.core.theme

enum class KeyFinish(val id: String) {
    GLASS("glass"),
    FLAT("flat"),
    SOFT("soft"),
    PAPER("paper"),
    MECHANICAL("mechanical"),
    NEON("neon"),
    ;

    companion object {
        val default: KeyFinish = GLASS

        fun byId(id: String?): KeyFinish = entries.firstOrNull { it.id == id } ?: default
    }
}
