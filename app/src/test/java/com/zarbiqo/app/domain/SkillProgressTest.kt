package com.zarbiqo.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillProgressTest {
    @Test
    fun masteryRequiresAccuracyAttemptsAndSeparatedIndependentEvidence() {
        val start = 1_000L
        var progress = SkillProgress()
        progress = progress.recordAttempt(wasCorrect = true, usedHint = false, nowMillis = start)
        repeat(3) { progress = progress.recordAttempt(wasCorrect = true, usedHint = false, nowMillis = start + 1L) }
        assertEquals(1, progress.successfulSessions)
        assertFalse(progress.isMastered)

        progress = progress.recordAttempt(
            wasCorrect = true,
            usedHint = false,
            nowMillis = start + SkillProgress.MIN_EVIDENCE_GAP_MILLIS,
        )
        assertEquals(2, progress.successfulSessions)
        assertFalse(progress.isMastered)
        progress = progress.recordAttempt(
            wasCorrect = true,
            usedHint = false,
            nowMillis = start + 2L * SkillProgress.MIN_EVIDENCE_GAP_MILLIS,
        )
        assertEquals(3, progress.successfulSessions)
        assertTrue(progress.isMastered)
        assertEquals(100, progress.accuracyPercent)
    }

    @Test
    fun aHintCanSupportAccuracyButDoesNotCountAsIndependentMasteryEvidence() {
        var progress = SkillProgress()
        progress = progress.recordAttempt(wasCorrect = true, usedHint = true, nowMillis = 1_000L)
        assertEquals(1, progress.correct)
        assertEquals(1, progress.hintsUsed)
        assertEquals(0, progress.successfulSessions)

        progress = progress.recordAttempt(
            wasCorrect = true,
            usedHint = false,
            nowMillis = 1_000L + SkillProgress.MIN_EVIDENCE_GAP_MILLIS,
        )
        assertEquals(1, progress.successfulSessions)
    }

    @Test
    fun wrongAnswerResetsReviewBoxAndSchedulesAnEarlyRevisit() {
        val now = 8_000_000L
        val started = SkillProgress().recordAttempt(true, false, now)
        val wrong = started.recordAttempt(false, false, now + 1_000L)
        assertEquals(2, wrong.attempts)
        assertEquals(1, wrong.incorrect)
        assertEquals(0, wrong.reviewBox)
        assertEquals(now + 1_000L + SkillProgress.INCORRECT_RETRY_MILLIS, wrong.dueAtMillis)
        assertEquals(SkillStatus.NEEDS_REVIEW, wrong.status(wrong.dueAtMillis))
        assertEquals(SkillStatus.LEARNING, wrong.status(wrong.dueAtMillis - 1L))
    }

    @Test
    fun masteryAlsoRequiresEightyPercentAccuracy() {
        val t = 20_000L
        var progress = SkillProgress()
        progress = progress.recordAttempt(false, false, t)
        progress = progress.recordAttempt(true, false, t + 1L)
        progress = progress.recordAttempt(true, false, t + SkillProgress.MIN_EVIDENCE_GAP_MILLIS)
        progress = progress.recordAttempt(true, false, t + 2L * SkillProgress.MIN_EVIDENCE_GAP_MILLIS)
        progress = progress.recordAttempt(true, false, t + 3L * SkillProgress.MIN_EVIDENCE_GAP_MILLIS)
        assertEquals(80, progress.accuracyPercent)
        assertTrue(progress.isMastered)

        val lowerAccuracy = progress.recordAttempt(false, false, t + 4L * SkillProgress.MIN_EVIDENCE_GAP_MILLIS)
        assertEquals(67, lowerAccuracy.accuracyPercent)
        assertFalse(lowerAccuracy.isMastered)
    }

    @Test
    fun timestampAndCounterOverflowAreRejectedWithoutWrapping() {
        assertThrows(ArithmeticException::class.java) {
            SkillProgress().recordAttempt(wasCorrect = true, usedHint = false, nowMillis = Long.MAX_VALUE)
        }
        val maxed = SkillProgress(
            attempts = Int.MAX_VALUE,
            correct = Int.MAX_VALUE,
            successfulSessions = Int.MAX_VALUE,
        )
        assertThrows(ArithmeticException::class.java) {
            maxed.recordAttempt(wasCorrect = true, usedHint = false, nowMillis = 1_000L)
        }
    }

    @Test
    fun skillReviewPlannerPrefersDueSkillsThenNewSkills() {
        val now = 10_000L
        val due = SkillProgress().recordAttempt(false, false, now)
        val progress = mapOf(
            "new" to SkillProgress(),
            "due" to due,
            "later" to SkillProgress().recordAttempt(true, false, now),
        )
        assertEquals("due", SkillReviewPlanner.nextSkill(listOf("new", "due", "later"), progress, due.dueAtMillis))
        assertEquals("new", SkillReviewPlanner.nextSkill(listOf("new", "later"), progress, now))
        assertEquals("later", SkillReviewPlanner.nextSkill(listOf("later"), progress, now))
        assertEquals(null, SkillReviewPlanner.nextSkill(emptyList(), progress, now))
    }
}
