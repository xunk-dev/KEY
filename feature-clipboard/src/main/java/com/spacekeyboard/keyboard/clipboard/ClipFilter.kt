package com.spacekeyboard.keyboard.clipboard

enum class UnlockWindow(val id: String, val millis: Long) {
    EVERY_TIME("every", 0),
    ONE_MINUTE("1m", 60_000L),
    FIVE_MINUTES("5m", 300_000L),
    FIFTEEN_MINUTES("15m", 900_000L),
    THIRTY_MINUTES("30m", 1_800_000L),
    ONE_HOUR("1h", 3_600_000L),
    THREE_HOURS("3h", 10_800_000L),
    CUSTOM("custom", 0);

    fun span(custom: CustomSpan = CustomSpan.DEFAULT): Long = if (this == CUSTOM) custom.millis else millis

    fun isOpen(unlockedAt: Long?, now: Long, custom: CustomSpan = CustomSpan.DEFAULT): Boolean {
        val span = span(custom)
        return unlockedAt != null && span > 0 && now >= unlockedAt && now - unlockedAt < span
    }

    companion object {
        fun byId(id: String?): UnlockWindow = entries.firstOrNull { it.id == id } ?: EVERY_TIME
    }
}

data class CustomSpan(val value: Int, val hours: Boolean) {
    val millis: Long get() = value * (if (hours) HOUR else MINUTE)
    val step: Int get() = if (hours) 1 else 5

    fun less(): CustomSpan = copy(value = (value - step).coerceAtLeast(MIN))
    fun more(): CustomSpan = copy(value = (value + step).coerceAtMost(MAX))
    fun inHours(on: Boolean): CustomSpan = copy(hours = on)

    companion object {
        const val MIN = 1
        const val MAX = 999
        private const val MINUTE = 60_000L
        private const val HOUR = 3_600_000L
        val DEFAULT = CustomSpan(45, false)

        fun of(value: Int, hours: Boolean): CustomSpan = CustomSpan(value.coerceIn(MIN, MAX), hours)
    }
}

object ClipFilter {
    fun shouldRecord(enabled: Boolean, markedSensitive: Boolean, text: String): Boolean =
        enabled && !markedSensitive && text.isNotBlank() && text.length <= ClipPolicy.MAX_TEXT
}
