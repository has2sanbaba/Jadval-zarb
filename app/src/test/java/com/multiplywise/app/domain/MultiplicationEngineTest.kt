package com.multiplywise.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiplicationEngineTest {
    @Test
    fun fullSupportedTableIsCorrectAndSymmetric() {
        for (maxFactor in 0..MultiplicationEngine.EXPANDED_MAX_FACTOR) {
            val table = MultiplicationEngine.table(maxFactor)
            assertEquals(maxFactor + 1, table.size)
            table.forEachIndexed { first, row ->
                assertEquals(maxFactor + 1, row.size)
                row.forEachIndexed { second, product ->
                    assertEquals(first * second, product)
                    assertEquals(product, table[second][first])
                }
            }
        }
    }

    @Test
    fun supportedFactFamiliesAreCanonicalAndUnique() {
        for (maxFactor in 0..MultiplicationEngine.EXPANDED_MAX_FACTOR) {
            val families = MultiplicationEngine.factFamilies(maxFactor)
            val expectedSize = (maxFactor + 1) * (maxFactor + 2) / 2
            assertEquals(expectedSize, families.size)
            assertEquals(families.size, families.map(Fact::key).distinct().size)
            assertTrue(families.all { it.first <= it.second })
        }
    }

    @Test
    fun productValidatesBothFactors() {
        assertEquals(56, MultiplicationEngine.product(7, 8))
        assertEquals(400, MultiplicationEngine.product(20, 20))
        assertThrows<IllegalArgumentException> { MultiplicationEngine.product(-1, 2) }
        assertThrows<IllegalArgumentException> { MultiplicationEngine.product(2, 21) }
    }

    @Test
    fun missingFactorFindsEverySupportedNonzeroFactor() {
        for (known in 1..MultiplicationEngine.EXPANDED_MAX_FACTOR) {
            for (missing in 0..MultiplicationEngine.EXPANDED_MAX_FACTOR) {
                assertEquals(
                    "known=$known missing=$missing",
                    missing,
                    MultiplicationEngine.missingFactor(known * missing, known),
                )
            }
        }
        assertNull(MultiplicationEngine.missingFactor(0, 0))
        assertNull(MultiplicationEngine.missingFactor(1, 0))
        assertNull(MultiplicationEngine.missingFactor(7, 3))
        assertNull(MultiplicationEngine.missingFactor(21, 2))
    }

    @Test
    fun decompositionPreservesTheProductForSupportedAddends() {
        for (factor in 0..MultiplicationEngine.EXPANDED_MAX_FACTOR) {
            for (addend in 0..MultiplicationEngine.EXPANDED_MAX_FACTOR) {
                val (tens, ones) = MultiplicationEngine.decompose(factor, addend)
                assertEquals(factor * addend, tens + ones)
                assertEquals(factor * (addend / 10 * 10), tens)
                assertEquals(factor * (addend % 10), ones)
            }
        }
    }

    @Test
    fun numberFormattingHonorsLanguageAndExplicitStyle() {
        assertEquals("408", NumberFormatter.format(408, "en", NumberStyle.AUTOMATIC))
        assertEquals("۴۰۸", NumberFormatter.format(408, "fa", NumberStyle.AUTOMATIC))
        assertEquals("408", NumberFormatter.format(408, "fa", NumberStyle.LATIN))
        assertEquals("۴۰۸", NumberFormatter.format(408, "en", NumberStyle.PERSIAN))
    }

    @Test
    fun answerParsingAcceptsThreeDigitSetsAndRejectsOtherText() {
        assertEquals("123", AnswerNormalizer.normalizeDigits("۱۲٣"))
        assertEquals(123, AnswerNormalizer.parseNonNegativeInt(" ۱۲٣ "))
        assertEquals(408, AnswerNormalizer.parseNonNegativeInt("٤٠٨"))
        assertNull(AnswerNormalizer.parseNonNegativeInt(""))
        assertNull(AnswerNormalizer.parseNonNegativeInt("-4"))
        assertNull(AnswerNormalizer.parseNonNegativeInt("4×2"))
        assertNull(AnswerNormalizer.parseNonNegativeInt("2147483648"))
    }

    private inline fun <reified T : Throwable> assertThrows(block: () -> Unit) {
        try {
            block()
            throw AssertionError("Expected ${T::class.java.simpleName}")
        } catch (error: Throwable) {
            if (error !is T) throw error
        }
    }
}
