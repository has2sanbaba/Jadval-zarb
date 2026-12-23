package com.zarbiqo.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FactProgressTest {
    @Test
    fun successfulAttemptsCreateSpacedReviewEvidence() {
        val t0 = 1_000_000L
        val first = FactProgress().recordAttempt(wasCorrect = true, usedHint = false, nowMillis = t0)
        assertEquals(1, first.attempts)
        assertEquals(1, first.correct)
        assertEquals(0, first.incorrect)
        assertEquals(1, first.reviewBox)
        assertEquals(t0 + FactProgress.INTERVALS_MILLIS[1], first.dueAtMillis)
        assertEquals(1, first.successfulSessions)

        val tooSoon = first.recordAttempt(wasCorrect = true, usedHint = true, nowMillis = t0 + 60_000)
        assertEquals(1, tooSoon.successfulSessions)
        assertEquals(1, tooSoon.hintsUsed)

        val spaced = tooSoon.recordAttempt(
            wasCorrect = true,
            usedHint = false,
            nowMillis = t0 + FactProgress.MIN_EVIDENCE_GAP_MILLIS,
        )
        assertEquals(2, spaced.successfulSessions)
        assertEquals(3, spaced.reviewBox)
        assertEquals(LearningStatus.PRACTICING, spaced.status(t0 + FactProgress.MIN_EVIDENCE_GAP_MILLIS))
    }

    @Test
    fun hintedCorrectAnswersNeverCountAsIndependentMasteryEvidence() {
        val start = 1_000_000L
        var progress = FactProgress().recordAttempt(wasCorrect = true, usedHint = true, nowMillis = start)
        assertEquals(0, progress.successfulSessions)
        assertNull(progress.lastEvidenceAtMillis)

        progress = progress.recordAttempt(
            wasCorrect = true,
            usedHint = true,
            nowMillis = start + FactProgress.MIN_EVIDENCE_GAP_MILLIS,
        )
        assertEquals(0, progress.successfulSessions)
        assertNull(progress.lastEvidenceAtMillis)

        progress = progress.recordAttempt(
            wasCorrect = true,
            usedHint = false,
            nowMillis = start + 2L * FactProgress.MIN_EVIDENCE_GAP_MILLIS,
        )
        assertEquals(1, progress.successfulSessions)
        assertEquals(start + 2L * FactProgress.MIN_EVIDENCE_GAP_MILLIS, progress.lastEvidenceAtMillis)
    }

    @Test
    fun incorrectAttemptResetsTheReviewBoxAndSchedulesGentleRetry() {
        val now = 50_000L
        val before = FactProgress(
            attempts = 4,
            correct = 4,
            reviewBox = 4,
            dueAtMillis = now,
            lastPracticedAtMillis = now - 10_000L,
            successfulSessions = 1,
            lastEvidenceAtMillis = now - 10_000L,
        )
        val updated = before.recordAttempt(wasCorrect = false, usedHint = true, nowMillis = now)

        assertEquals(5, updated.attempts)
        assertEquals(4, updated.correct)
        assertEquals(1, updated.incorrect)
        assertEquals(1, updated.hintsUsed)
        assertEquals(0, updated.reviewBox)
        assertEquals(now + 15L * 60L * 1000L, updated.dueAtMillis)
        assertEquals(now, updated.lastPracticedAtMillis)
        assertEquals(LearningStatus.LEARNING, updated.status(now))
        assertEquals(LearningStatus.NEEDS_REVIEW, updated.status(updated.dueAtMillis))
    }

    @Test
    fun masteryNeedsAccuracyAndSeparatedSuccessfulSessions() {
        val start = 10_000L
        var progress = FactProgress()
        repeat(5) { index ->
            progress = progress.recordAttempt(
                wasCorrect = true,
                usedHint = false,
                nowMillis = start + index * FactProgress.MIN_EVIDENCE_GAP_MILLIS,
            )
        }
        assertTrue(progress.isMastered)
        assertEquals(5, progress.successfulSessions)
        assertEquals(LearningStatus.MASTERED, progress.status(start + 5 * FactProgress.MIN_EVIDENCE_GAP_MILLIS))
        assertEquals(
            "A mastered fact can become due for another review.",
            LearningStatus.NEEDS_REVIEW,
            progress.status(progress.dueAtMillis),
        )

        val oneError = progress.recordAttempt(
            wasCorrect = false,
            usedHint = false,
            nowMillis = progress.dueAtMillis,
        )
        assertTrue(oneError.isMastered)
        val withErrors = oneError.recordAttempt(
            wasCorrect = false,
            usedHint = false,
            nowMillis = oneError.dueAtMillis,
        )
        assertFalse(withErrors.accuracy >= 0.8)
        assertFalse(withErrors.isMastered)
    }

    @Test
    fun statsCountAccuracyMasteryAndDueReviewsConsistently() {
        val now = 5_000_000L
        var mastered = FactProgress()
        repeat(5) { index ->
            mastered = mastered.recordAttempt(
                wasCorrect = true,
                usedHint = false,
                nowMillis = now + index * FactProgress.MIN_EVIDENCE_GAP_MILLIS,
            )
        }
        val due = FactProgress().recordAttempt(wasCorrect = false, usedHint = false, nowMillis = now - 1)
        val stats = LearningStats.from(
            records = mapOf("1_2" to mastered, "2_3" to due),
            nowMillis = now + 5 * FactProgress.MIN_EVIDENCE_GAP_MILLIS,
            maxFactor = 12,
        )
        assertEquals(6, stats.attempts)
        assertEquals(5, stats.correct)
        assertEquals(83, stats.accuracyPercent)
        assertEquals(1, stats.masteredFacts)
        assertEquals(1, stats.dueFacts)
        assertEquals(2, stats.recordedFacts)
        assertEquals(91, stats.totalFactFamilies)
    }
}
