package com.multiplywise.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PracticePlannerTest {
    @Test
    fun dueReviewTakesPriorityOverNewFacts() {
        val now = 10_000_000L
        val dueFact = Fact(2, 7)
        val newFact = Fact(3, 8)
        val dueProgress = FactProgress().recordAttempt(
            wasCorrect = false,
            usedHint = false,
            nowMillis = now - 60L * 60L * 1000L,
        )

        val selected = PracticePlanner.nextFact(
            candidates = listOf(newFact, dueFact),
            progress = mapOf(dueFact.key to dueProgress),
            nowMillis = now,
            random = Random(1),
        )
        assertEquals(dueFact.key, selected.key)
    }

    @Test
    fun unseenFactsAreSelectedBeforeNonDueStrugglingFacts() {
        val now = 3_000_000L
        val struggling = Fact(2, 5)
        val unseen = Fact(4, 9)
        val progress = FactProgress().recordAttempt(false, false, now)

        val selected = PracticePlanner.nextFact(
            candidates = listOf(struggling, unseen),
            progress = mapOf(struggling.key to progress),
            nowMillis = now,
            random = Random(12),
        )
        assertEquals(unseen.key, selected.key)
    }

    @Test
    fun seenFactsAreSkippedUntilNoUnseenCandidateRemains() {
        val first = Fact(3, 4)
        val second = Fact(5, 8)
        val generator = Random(4)
        val selected = PracticePlanner.nextFact(
            candidates = listOf(first, second),
            progress = emptyMap(),
            nowMillis = 1L,
            seenFactKeys = setOf(first.key),
            random = generator,
        )
        assertEquals(second.key, selected.key)

        val allSeen = PracticePlanner.nextFact(
            candidates = listOf(first, second),
            progress = emptyMap(),
            nowMillis = 1L,
            seenFactKeys = setOf(first.key, second.key),
            random = Random(4),
        )
        assertTrue(allSeen.key == first.key || allSeen.key == second.key)
    }

    @Test
    fun commutativeDuplicatesAreCollapsedAndSeededChoiceIsRepeatable() {
        val candidates = listOf(Fact(4, 7), Fact(7, 4), Fact(3, 9))
        val first = PracticePlanner.nextFact(candidates, emptyMap(), 100L, random = Random(42))
        val second = PracticePlanner.nextFact(candidates, emptyMap(), 100L, random = Random(42))
        assertEquals(first, second)
    }

    @Test
    fun masteredCandidatesRemainAValidFallbackWhenThereIsNoNewOrDueFact() {
        val start = 100_000L
        var mastered = FactProgress()
        repeat(5) { index ->
            mastered = mastered.recordAttempt(
                wasCorrect = true,
                usedHint = false,
                nowMillis = start + index * FactProgress.MIN_EVIDENCE_GAP_MILLIS,
            )
        }
        val fact = Fact(6, 9)
        assertEquals(
            fact.key,
            PracticePlanner.nextFact(
                candidates = listOf(fact),
                progress = mapOf(fact.key to mastered),
                nowMillis = start + 5 * FactProgress.MIN_EVIDENCE_GAP_MILLIS,
                random = Random(0),
            ).key,
        )
    }
}
