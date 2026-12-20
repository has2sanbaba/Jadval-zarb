package com.multiplywise.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuestionGeneratorTest {
    @Test
    fun everySupportedFactProducesValidMultipleChoiceDistractors() {
        for (fact in MultiplicationEngine.factFamilies(MultiplicationEngine.EXPANDED_MAX_FACTOR)) {
            val question = QuestionGenerator(Random(101)).forFact(fact, QuestionFormat.MULTIPLE_CHOICE)
            assertEquals(QuestionFormat.MULTIPLE_CHOICE, question.format)
            assertEquals(4, question.choices.size)
            assertEquals(4, question.choices.distinct().size)
            assertTrue(question.choices.all { it >= 0 })
            assertTrue(question.choices.contains(fact.product))
            assertTrue(question.isCorrect(numberAnswer = fact.product))
            assertFalse(question.isCorrect(numberAnswer = question.choices.first { it != fact.product }))
        }
    }

    @Test
    fun missingFactorQuestionsUseTheSelectedMissingOperand() {
        val fact = Fact(4, 7)
        repeat(30) { seed ->
            val question = QuestionGenerator(Random(seed)).forFact(fact, QuestionFormat.MISSING_FACTOR)
            assertEquals(QuestionFormat.MISSING_FACTOR, question.format)
            val answer = if (question.missingFirstFactor) fact.first else fact.second
            val other = if (question.missingFirstFactor) fact.second else fact.first
            assertTrue(question.isCorrect(numberAnswer = answer))
            assertFalse(question.isCorrect(numberAnswer = other))
        }
    }

    @Test
    fun ambiguousZeroMissingFactorsAndZeroWordProblemsFallBackToDirectAnswers() {
        for (fact in listOf(Fact(0, 0), Fact(0, 7))) {
            val missing = QuestionGenerator(Random(1)).forFact(fact, QuestionFormat.MISSING_FACTOR)
            assertEquals(QuestionFormat.DIRECT_ANSWER, missing.format)
            assertTrue(missing.isCorrect(numberAnswer = fact.product))

            val word = QuestionGenerator(Random(2)).forFact(fact, QuestionFormat.WORD_PROBLEM)
            assertEquals(QuestionFormat.DIRECT_ANSWER, word.format)
            assertTrue(word.isCorrect(numberAnswer = fact.product))
        }
    }

    @Test
    fun trueFalseStatementsAlwaysHaveAnAccurateKey() {
        for (fact in MultiplicationEngine.factFamilies(20)) {
            repeat(4) { seed ->
                val question = QuestionGenerator(Random(seed)).forFact(fact, QuestionFormat.TRUE_FALSE)
                assertNotNull(question.shownResult)
                assertNotNull(question.statementIsCorrect)
                val truth = question.statementIsCorrect!!
                assertEquals(truth, question.shownResult == fact.product)
                assertTrue(question.isCorrect(booleanAnswer = truth))
                assertFalse(question.isCorrect(booleanAnswer = !truth))
            }
        }
    }

    @Test
    fun seededGeneratorsReproduceQuestionSequencesAndRespectSeenFacts() {
        val candidates = listOf(Fact(2, 3), Fact(3, 2), Fact(4, 5), Fact(6, 7))
        val firstRun = QuestionGenerator(Random(2026))
        val secondRun = QuestionGenerator(Random(2026))
        repeat(12) {
            assertEquals(
                firstRun.next(candidates, QuestionFormat.MIXED),
                secondRun.next(candidates, QuestionFormat.MIXED),
            )
        }

        val unseenOnly = QuestionGenerator(Random(9)).next(
            candidates = candidates,
            requestedFormat = QuestionFormat.DIRECT_ANSWER,
            seenFactKeys = setOf(Fact(2, 3).key),
        )
        assertEquals(Fact(4, 5).key, unseenOnly.fact.key)
        assertNotEquals(Fact(2, 3).key, unseenOnly.fact.key)
    }

    @Test
    fun mixedFormatNeverReturnsTheUnresolvedMixedMarker() {
        val generator = QuestionGenerator(Random(7))
        repeat(500) {
            val question = generator.forFact(Fact(7, 8), QuestionFormat.MIXED)
            assertTrue(question.format in QuestionFormat.entries.filterNot { it == QuestionFormat.MIXED })
        }
    }
}
