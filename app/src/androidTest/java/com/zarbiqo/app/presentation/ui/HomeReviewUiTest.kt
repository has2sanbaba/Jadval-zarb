package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.CurriculumCatalog
import com.zarbiqo.app.domain.SkillProgress
import com.zarbiqo.app.presentation.AppUiState
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeReviewUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeKeepsModelPreviewAndRoutesAnUnlockedDueSkillToReview() {
        val preferences = AppPreferences()
        val dueLesson = CurriculumCatalog.lessons.first()
        val state = AppUiState(
            preferences = preferences,
            progress = emptyMap(),
            skills = mapOf(dueLesson.id to SkillProgress(attempts = 1, incorrect = 1, dueAtMillis = 0L)),
        )
        val reviewRequested = AtomicBoolean(false)

        composeRule.setContent {
            ZarbiqoTheme(preferences.themeMode, preferences.presentationStyle) {
                HomeScreen(
                    state = state,
                    onStartLesson = {},
                    onContinueLearning = {},
                    onStartPractice = {},
                    onActivities = {},
                    onReview = {},
                    onReviewSkills = { reviewRequested.set(true) },
                    onDiagnostic = {},
                    onSkipDiagnostic = {},
                    onTable = {},
                    onFlashcards = {},
                    onMemory = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_model_preview").assertExists()
        composeRule.onNodeWithTag("home_primary_action").performClick()
        assertTrue(reviewRequested.get())
    }

    @Test
    fun homeProgressMetricsWrapAtCompactWidth() {
        val preferences = AppPreferences()
        val state = AppUiState(preferences = preferences, progress = emptyMap())

        composeRule.setContent {
            Box(Modifier.width(400.dp)) {
                ZarbiqoTheme(preferences.themeMode, preferences.presentationStyle) {
                    HomeScreen(
                        state = state,
                        onStartLesson = {},
                        onContinueLearning = {},
                        onStartPractice = {},
                        onActivities = {},
                        onReview = {},
                        onReviewSkills = {},
                        onDiagnostic = {},
                        onSkipDiagnostic = {},
                        onTable = {},
                        onFlashcards = {},
                        onMemory = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("home_progress_compact").assertExists()
        composeRule.onNodeWithTag("home_progress_wide").assertDoesNotExist()
    }
}
