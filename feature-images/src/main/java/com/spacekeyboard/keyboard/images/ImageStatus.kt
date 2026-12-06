package com.spacekeyboard.keyboard.images

enum class ImageStatus {
    EMPTY,
    NORMAL,
    NEAR_LIMIT,
    FULL;

    companion object {
        const val NEAR = 10

        fun of(count: Int, limit: Int = ImagePolicy.LIMIT): ImageStatus = when {
            count <= 0 -> EMPTY
            count >= limit -> FULL
            limit - count <= NEAR -> NEAR_LIMIT
            else -> NORMAL
        }

        fun remaining(count: Int, limit: Int = ImagePolicy.LIMIT): Int = (limit - count).coerceAtLeast(0)
    }
}

sealed interface SelectionHeader {
    data object Prompt : SelectionHeader

    data class Count(val count: Int) : SelectionHeader

    companion object {
        fun of(selected: Int): SelectionHeader = if (selected <= 0) Prompt else Count(selected)
    }
}

enum class PluralCategory { ZERO, ONE, TWO, FEW, MANY, OTHER }

object ArabicPlural {
    fun category(n: Int): PluralCategory {
        val count = if (n < 0) -n else n
        val tail = count % 100
        return when {
            count == 0 -> PluralCategory.ZERO
            count == 1 -> PluralCategory.ONE
            count == 2 -> PluralCategory.TWO
            tail in 3..10 -> PluralCategory.FEW
            tail in 11..99 -> PluralCategory.MANY
            else -> PluralCategory.OTHER
        }
    }
}

fun List<ImageItem>.countOf(filter: ImageFilter): Int = count { filter.accepts(it) }

class ImageSelection private constructor(val ids: Set<String>) {
    constructor() : this(emptySet())

    val count: Int get() = ids.size

    fun has(id: String): Boolean = id in ids

    fun toggle(id: String): ImageSelection = ImageSelection(if (id in ids) ids - id else ids + id)

    fun addAll(shown: List<ImageItem>): ImageSelection = ImageSelection(ids + shown.map { it.id })

    fun within(items: List<ImageItem>): ImageSelection {
        val alive = items.mapTo(HashSet()) { it.id }
        return ImageSelection(ids.filterTo(LinkedHashSet()) { it in alive })
    }
}
