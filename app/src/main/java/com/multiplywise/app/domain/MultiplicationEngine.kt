package com.multiplywise.app.domain

/** Pure mathematical rules, deliberately independent from Android and Compose. */
object MultiplicationEngine {
    const val DEFAULT_MAX_FACTOR = 12
    const val EXPANDED_MAX_FACTOR = 20

    fun product(first: Int, second: Int, maxFactor: Int = EXPANDED_MAX_FACTOR): Int {
        require(first in 0..maxFactor) { "First factor must be in 0..$maxFactor" }
        require(second in 0..maxFactor) { "Second factor must be in 0..$maxFactor" }
        return first * second
    }

    /** Returns the unique missing factor when it is identifiable within the selected range. */
    fun missingFactor(product: Int, knownFactor: Int, maxFactor: Int = EXPANDED_MAX_FACTOR): Int? {
        require(product >= 0) { "Product must be non-negative" }
        require(knownFactor in 0..maxFactor) { "Known factor must be in 0..$maxFactor" }
        if (knownFactor == 0) return if (product == 0) null else null
        if (product % knownFactor != 0) return null
        return (product / knownFactor).takeIf { it in 0..maxFactor }
    }

    fun table(maxFactor: Int = DEFAULT_MAX_FACTOR): List<List<Int>> {
        require(maxFactor in 0..EXPANDED_MAX_FACTOR)
        return (0..maxFactor).map { row ->
            (0..maxFactor).map { column -> row * column }
        }
    }

    fun factFamilies(maxFactor: Int = DEFAULT_MAX_FACTOR): List<Fact> {
        require(maxFactor in 0..EXPANDED_MAX_FACTOR)
        return buildList {
            for (first in 0..maxFactor) {
                for (second in first..maxFactor) add(Fact(first, second))
            }
        }
    }

    fun decompose(factor: Int, addend: Int): Pair<Int, Int> {
        require(factor >= 0)
        require(addend in 0..EXPANDED_MAX_FACTOR)
        val tens = addend / 10 * 10
        val ones = addend % 10
        return (factor * tens) to (factor * ones)
    }
}
