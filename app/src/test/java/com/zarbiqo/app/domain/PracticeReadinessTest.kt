package com.zarbiqo.app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeReadinessTest {
    @Test
    fun optionalTimerNeedsUntimedAccuracyAndMasteryOfEveryFoundationSkill() {
        val facts = mapOf(
            "3_4" to FactProgress(attempts = 10, correct = 8, incorrect = 2),
        )
        val mastered = SkillProgress(
            attempts = 5,
            correct = 5,
            reviewBox = 3,
            dueAtMillis = 2_000_000L,
            lastPracticedAtMillis = 1_000_000L,
            successfulSessions = 3,
            lastEvidenceAtMillis = 900_000L,
        )
        val foundation = CurriculumCatalog.stages.first().lessonIds.associateWith { mastered }

        assertFalse(PracticeReadiness.canStartTimedPractice(facts, emptyMap()))
        assertFalse(PracticeReadiness.canStartTimedPractice(
            mapOf("3_4" to FactProgress(attempts = 9, correct = 9)),
            foundation,
        ))
        assertFalse(PracticeReadiness.canStartTimedPractice(
            mapOf("3_4" to FactProgress(attempts = 10, correct = 7, incorrect = 3)),
            foundation,
        ))
        assertFalse(PracticeReadiness.canStartTimedPractice(
            facts,
            foundation - CurriculumCatalog.stages.first().lessonIds.first(),
        ))
        assertTrue(PracticeReadiness.canStartTimedPractice(facts, foundation))
    }
}
