package com.multiplywise.app.domain

import kotlin.random.Random

enum class QuestionFormat {
    MIXED,
    MULTIPLE_CHOICE,
    DIRECT_ANSWER,
    MISSING_FACTOR,
    TRUE_FALSE,
    WORD_PROBLEM,
}

data class Question(
    val fact: Fact,
    val format: QuestionFormat,
    val choices: List<Int> = emptyList(),
    val shownResult: Int? = null,
    val statementIsCorrect: Boolean? = null,
    val missingFirstFactor: Boolean = false,
    val wordProblemKind: Int = 0,
) {
    val answer: Int get() = fact.product

    fun isCorrect(numberAnswer: Int? = null, booleanAnswer: Boolean? = null): Boolean = when (format) {
        QuestionFormat.TRUE_FALSE -> booleanAnswer != null && booleanAnswer == statementIsCorrect
        QuestionFormat.MISSING_FACTOR -> numberAnswer == if (missingFirstFactor) fact.first else fact.second
        else -> numberAnswer == answer
    }
}

/**
 * Pure, seeded-random-friendly question generation. The caller owns the seen-key set so a
 * short session can avoid repeating a commutative fact while still allowing later reviews.
 */
class QuestionGenerator(private val random: Random = Random.Default) {
    fun next(
        candidates: List<Fact>,
        requestedFormat: QuestionFormat = QuestionFormat.MIXED,
        seenFactKeys: Set<String> = emptySet(),
    ): Question {
        require(candidates.isNotEmpty()) { "At least one fact is required" }
        val uniqueFacts = candidates.map(Fact::canonical).distinctBy(Fact::key)
        val unseen = uniqueFacts.filterNot { it.key in seenFactKeys }
        val fact = (unseen.ifEmpty { uniqueFacts })[random.nextInt(unseen.ifEmpty { uniqueFacts }.size)]
        return forFact(fact, requestedFormat)
    }

    fun forFact(fact: Fact, requestedFormat: QuestionFormat = QuestionFormat.MIXED): Question {
        val format = if (requestedFormat == QuestionFormat.MIXED) {
            MIXED_FORMATS[random.nextInt(MIXED_FORMATS.size)]
        } else {
            requestedFormat
        }
        val hasZeroFactor = fact.first == 0 || fact.second == 0
        val usableFormat = when {
            hasZeroFactor && format == QuestionFormat.MISSING_FACTOR -> QuestionFormat.DIRECT_ANSWER
            hasZeroFactor && format == QuestionFormat.WORD_PROBLEM -> QuestionFormat.DIRECT_ANSWER
            else -> format
        }

        return when (usableFormat) {
            QuestionFormat.MULTIPLE_CHOICE -> Question(
                fact = fact,
                format = usableFormat,
                choices = createChoices(fact),
            )
            QuestionFormat.MISSING_FACTOR -> Question(
                fact = fact,
                format = usableFormat,
                missingFirstFactor = random.nextBoolean(),
            )
            QuestionFormat.TRUE_FALSE -> {
                val isTrue = random.nextBoolean()
                Question(
                    fact = fact,
                    format = usableFormat,
                    shownResult = if (isTrue) fact.product else distractorValues(fact).first(),
                    statementIsCorrect = isTrue,
                )
            }
            QuestionFormat.WORD_PROBLEM -> Question(
                fact = fact,
                format = usableFormat,
                wordProblemKind = random.nextInt(WORD_PROBLEM_COUNT),
            )
            QuestionFormat.DIRECT_ANSWER -> Question(fact = fact, format = usableFormat)
            QuestionFormat.MIXED -> error("MIXED is resolved before constructing a question")
        }
    }

    private fun createChoices(fact: Fact): List<Int> {
        val distractors = distractorValues(fact).shuffled(random).take(3)
        check(distractors.size == 3 && fact.product !in distractors)
        return (distractors + fact.product).shuffled(random)
    }

    private fun distractorValues(fact: Fact): List<Int> {
        val answer = fact.product
        val candidates = linkedSetOf(
            answer - 1,
            answer + 1,
            fact.first * (fact.second + 1),
            fact.first * (fact.second - 1).coerceAtLeast(0),
            fact.second * (fact.first + 1),
            fact.second * (fact.first - 1).coerceAtLeast(0),
            fact.first + fact.second,
            answer + fact.first.coerceAtLeast(1),
            answer + fact.second.coerceAtLeast(1),
        )
        candidates.remove(answer)
        candidates.removeAll { it < 0 }

        var offset = 2
        while (candidates.size < 3) {
            val lower = answer - offset
            val upper = answer + offset
            if (lower >= 0 && lower != answer) candidates.add(lower)
            if (upper != answer) candidates.add(upper)
            offset += 1
        }
        return candidates.take(3)
    }

    companion object {
        const val WORD_PROBLEM_COUNT = 3
        private val MIXED_FORMATS = listOf(
            QuestionFormat.DIRECT_ANSWER,
            QuestionFormat.MULTIPLE_CHOICE,
            QuestionFormat.MISSING_FACTOR,
            QuestionFormat.TRUE_FALSE,
            QuestionFormat.WORD_PROBLEM,
        )
    }
}
