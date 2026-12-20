package com.multiplywise.app.domain

/** A multiplication fact. The canonical key treats a × b and b × a as one learned fact. */
data class Fact(val first: Int, val second: Int) {
    init {
        require(first >= 0) { "Factors must be non-negative" }
        require(second >= 0) { "Factors must be non-negative" }
    }

    val product: Int get() = first * second
    val key: String get() = "${minOf(first, second)}_${maxOf(first, second)}"
    val canonical: Fact get() = if (first <= second) this else Fact(second, first)

    companion object {
        fun parseKey(value: String): Fact? {
            val parts = value.split('_')
            if (parts.size != 2) return null
            val first = parts[0].toIntOrNull() ?: return null
            val second = parts[1].toIntOrNull() ?: return null
            if (first < 0 || second < 0) return null
            return Fact(first, second).canonical
        }
    }
}
