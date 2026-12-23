package com.zarbiqo.app.domain

/** A single product in the cross-products of two place-value decompositions. */
data class PartialProduct(
    val firstPart: Int,
    val secondPart: Int,
    val product: Long,
)

data class WrittenMultiplicationRow(
    val digit: Int,
    val placeValue: Int,
    val partialProduct: Long,
)

data class WrittenMultiplicationTrace(
    val first: Int,
    val second: Int,
    val rows: List<WrittenMultiplicationRow>,
    val result: Long,
)

data class ElevenMultiplicationTrace(
    val number: Int,
    val leftDigit: Int,
    val digitSum: Int,
    val middleDigit: Int,
    val carry: Int,
    val result: Int,
)

data class CompensationTrace(
    val factor: Int,
    val friendlyFactor: Int,
    val otherFactor: Int,
    val friendlyProduct: Long,
    /** Positive means add the missing amount; negative means remove the extra amount. */
    val correction: Long,
    val result: Long,
)

data class IntersectionDiagonal(
    val place: Int,
    val intersections: Int,
    val incomingCarry: Int,
    val total: Int,
    val digit: Int,
    val outgoingCarry: Int,
)

data class LineIntersectionTrace(
    val first: Int,
    val second: Int,
    val diagonals: List<IntersectionDiagonal>,
    val result: Int,
)

/** Pure mathematical rules, deliberately independent from Android and Compose. */
object MultiplicationEngine {
    const val DEFAULT_MAX_FACTOR = 12
    const val EXPANDED_MAX_FACTOR = 20

    fun product(first: Int, second: Int, maxFactor: Int = EXPANDED_MAX_FACTOR): Int {
        require(first in 0..maxFactor) { "First factor must be in 0..$maxFactor" }
        require(second in 0..maxFactor) { "Second factor must be in 0..$maxFactor" }
        return first * second
    }

    /** Checked whole-number multiplication for curriculum methods beyond the fact-table range. */
    fun wholeNumberProduct(first: Int, second: Int): Long {
        require(first >= 0) { "First factor must be non-negative" }
        require(second >= 0) { "Second factor must be non-negative" }
        return first.toLong() * second.toLong()
    }

    fun multiplyByFive(value: Int): Long {
        require(value >= 0)
        val tenGroups = wholeNumberProduct(value, 10)
        check(tenGroups % 2L == 0L)
        return tenGroups / 2L
    }

    fun multiplyByNine(value: Int): Long {
        require(value >= 0)
        return wholeNumberProduct(value, 10) - value
    }

    fun multiplyByTwelve(value: Int): Long {
        require(value >= 0)
        return wholeNumberProduct(value, 10) + wholeNumberProduct(value, 2)
    }

    /** Returns the unique missing factor when it is identifiable within the selected range. */
    fun missingFactor(product: Int, knownFactor: Int, maxFactor: Int = EXPANDED_MAX_FACTOR): Int? {
        require(product >= 0) { "Product must be non-negative" }
        require(knownFactor in 0..maxFactor) { "Known factor must be in 0..$maxFactor" }
        if (knownFactor == 0) return null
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

    /** Splits an addend into tens and ones and returns their partial products. */
    fun decompose(factor: Int, addend: Int): Pair<Int, Int> {
        require(factor >= 0)
        require(addend in 0..EXPANDED_MAX_FACTOR)
        val tens = addend / 10 * 10
        val ones = addend % 10
        return checkedIntMultiply(factor, tens) to checkedIntMultiply(factor, ones)
    }

    fun placeValueParts(value: Int): List<Int> {
        require(value >= 0)
        if (value == 0) return listOf(0)
        val parts = mutableListOf<Int>()
        var remaining = value
        var place = 1
        while (remaining > 0) {
            val digit = remaining % 10
            parts += checkedIntMultiply(digit, place)
            remaining /= 10
            if (remaining > 0) place = checkedIntMultiply(place, 10)
        }
        return parts.asReversed()
    }

    /** All tens/ones or larger place-value cross-products, including zero-valued places. */
    fun partialProducts(first: Int, second: Int): List<PartialProduct> {
        require(first >= 0 && second >= 0)
        return placeValueParts(first).flatMap { firstPart ->
            placeValueParts(second).map { secondPart ->
                PartialProduct(firstPart, secondPart, wholeNumberProduct(firstPart, secondPart))
            }
        }
    }

    /** Long multiplication rows for each digit of the multiplier, from ones upward. */
    fun writtenMultiplication(first: Int, second: Int): WrittenMultiplicationTrace {
        require(first >= 0 && second >= 0)
        val rows = mutableListOf<WrittenMultiplicationRow>()
        var remaining = second
        var placeValue = 1
        if (remaining == 0) {
            rows += WrittenMultiplicationRow(digit = 0, placeValue = 1, partialProduct = 0L)
        } else {
            while (remaining > 0) {
                val digit = remaining % 10
                rows += WrittenMultiplicationRow(
                    digit = digit,
                    placeValue = placeValue,
                    partialProduct = checkedLongMultiply(wholeNumberProduct(first, digit), placeValue.toLong()),
                )
                remaining /= 10
                if (remaining > 0) placeValue = checkedIntMultiply(placeValue, 10)
            }
        }
        return WrittenMultiplicationTrace(first, second, rows, wholeNumberProduct(first, second))
    }

    /** The two-digit ×11 pattern, with the middle-place carry made explicit. */
    fun multiplyByEleven(twoDigitNumber: Int): ElevenMultiplicationTrace {
        require(twoDigitNumber in 10..99) { "The shortcut is for two-digit whole numbers" }
        val left = twoDigitNumber / 10
        val right = twoDigitNumber % 10
        val sum = left + right
        return ElevenMultiplicationTrace(
            number = twoDigitNumber,
            leftDigit = left,
            digitSum = sum,
            middleDigit = sum % 10,
            carry = sum / 10,
            result = twoDigitNumber * 11,
        )
    }

    /** Rounds one factor to a user-chosen friendly number and corrects the difference. */
    fun compensate(factor: Int, otherFactor: Int, friendlyFactor: Int): CompensationTrace {
        require(factor >= 0 && otherFactor >= 0 && friendlyFactor >= 0)
        val base = wholeNumberProduct(friendlyFactor, otherFactor)
        val correction = (factor.toLong() - friendlyFactor.toLong()) * otherFactor
        val result = base + correction
        check(result == wholeNumberProduct(factor, otherFactor))
        return CompensationTrace(factor, friendlyFactor, otherFactor, base, correction, result)
    }

    /** Equal jumps, including the starting point at zero. */
    fun numberLine(jumpSize: Int, jumpCount: Int): List<Int> {
        require(jumpSize >= 0 && jumpCount >= 0)
        return (0..jumpCount).map { step -> checkedIntMultiply(jumpSize, step) }
    }

    /** Values after each successive doubling; the first item is the starting amount. */
    fun doublingChain(start: Long, doublings: Int): List<Long> {
        require(start >= 0L)
        require(doublings in 0..16)
        return buildList {
            var current = start
            add(current)
            repeat(doublings) {
                current = checkedLongMultiply(current, 2L)
                add(current)
            }
        }
    }

    /** Line-intersection place-value groups for two-digit factors, including carries. */
    fun lineIntersection(twoDigitFirst: Int, twoDigitSecond: Int): LineIntersectionTrace {
        require(twoDigitFirst in 10..99 && twoDigitSecond in 10..99) {
            "Line intersection is an optional two-digit exploration"
        }
        val firstTens = twoDigitFirst / 10
        val firstOnes = twoDigitFirst % 10
        val secondTens = twoDigitSecond / 10
        val secondOnes = twoDigitSecond % 10
        val raw = listOf(
            firstOnes * secondOnes,
            firstTens * secondOnes + firstOnes * secondTens,
            firstTens * secondTens,
        )
        var carry = 0
        val diagonals = raw.mapIndexed { place, intersections ->
            val total = intersections + carry
            val digit = total % 10
            val nextCarry = total / 10
            IntersectionDiagonal(place, intersections, carry, total, digit, nextCarry).also {
                carry = nextCarry
            }
        }
        val digits = diagonals.asReversed().joinToString("") { it.digit.toString() }
        val result = (carry.toString() + digits).toInt()
        check(result == twoDigitFirst * twoDigitSecond)
        return LineIntersectionTrace(twoDigitFirst, twoDigitSecond, diagonals, result)
    }

    /** Checked arithmetic implemented without Java 8 Math APIs unavailable on Android API 21–23. */
    private fun checkedIntMultiply(first: Int, second: Int): Int {
        val product = first.toLong() * second.toLong()
        if (product !in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) {
            throw ArithmeticException("integer overflow")
        }
        return product.toInt()
    }

    private fun checkedLongMultiply(first: Long, second: Long): Long {
        require(first >= 0L && second >= 0L)
        if (first != 0L && second > Long.MAX_VALUE / first) {
            throw ArithmeticException("long overflow")
        }
        return first * second
    }
}
