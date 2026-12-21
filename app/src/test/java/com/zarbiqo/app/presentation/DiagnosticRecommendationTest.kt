package com.zarbiqo.app.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class DiagnosticRecommendationTest {
    @Test
    fun mapsFiveQuestionResultsToGentleStartingLevelsWithoutLockingPath() {
        assertEquals(0, diagnosticSuggestedLessonLevel(0))
        assertEquals(0, diagnosticSuggestedLessonLevel(1))
        assertEquals(1, diagnosticSuggestedLessonLevel(2))
        assertEquals(1, diagnosticSuggestedLessonLevel(3))
        assertEquals(2, diagnosticSuggestedLessonLevel(4))
        assertEquals(2, diagnosticSuggestedLessonLevel(5))
    }

    @Test
    fun clampsUnexpectedCountsToTheDiagnosticRange() {
        assertEquals(0, diagnosticSuggestedLessonLevel(-3))
        assertEquals(2, diagnosticSuggestedLessonLevel(8))
    }
}
