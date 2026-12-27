package com.zarbiqo.app.presentation.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.zarbiqo.app.domain.ActivityCatalog
import com.zarbiqo.app.domain.ActivityEngine
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.CurriculumCatalog
import com.zarbiqo.app.presentation.ActivitySession
import com.zarbiqo.app.presentation.AppUiState
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Focused composable tests use the Compose test host, not MainActivity's existing content. */
class ActivityModelUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun strategyChoiceCanSwitchBetweenDistributiveAndCompensationModels() {
        val state = AppUiState(preferences = AppPreferences(), progress = emptyMap())
        composeRule.setContent {
            ZarbiqoTheme(state.preferences.themeMode, state.preferences.presentationStyle) {
                LearningActivityScreen(
                    state = state,
                    session = ActivitySession(activityId = "strategy-choice-challenge"),
                    onHint = {},
                    onAnswer = {},
                    onAdvance = {},
                    onBackToActivities = {},
                    onRestart = {},
                )
            }
        }

        val equation = composeRule.onNodeWithTag("strategy_choice_equation")
        composeRule.onNodeWithTag("strategy_choice_split").assertIsSelected()
        val splitEquation = equation.fetchSemanticsNode().config[SemanticsProperties.Text]
        composeRule.onNodeWithTag("strategy_choice_compensation").performClick().assertIsSelected()
        val compensationEquation = equation.fetchSemanticsNode().config[SemanticsProperties.Text]
        assertNotEquals(splitEquation, compensationEquation)
    }

    @Test
    fun hundredsActivityHidesTheResultUntilAChoiceThenExplainsPlaceValue() {
        val state = AppUiState(preferences = AppPreferences(), progress = emptyMap())
        val task = ActivityEngine.task("hundreds-place-value-explorer", 2)
        val session = mutableStateOf(ActivitySession(activityId = "hundreds-place-value-explorer", taskIndex = 2))
        composeRule.setContent {
            ZarbiqoTheme(state.preferences.themeMode, state.preferences.presentationStyle) {
                LearningActivityScreen(
                    state = state,
                    session = session.value,
                    onHint = {},
                    onAnswer = { answer ->
                        session.value = session.value.copy(selectedAnswer = answer, wasCorrect = answer == task.correctAnswer)
                    },
                    onAdvance = {},
                    onBackToActivities = {},
                    onRestart = {},
                )
            }
        }

        composeRule.onNodeWithTag("activity_hundred_groups")
            .assertTextContains("12 groups of 3 hundreds = ? hundreds = ?.")
        val correctChoice = task.choices.indexOf(task.correctAnswer)
        composeRule.onNodeWithTag("activity_answer_${correctChoice}_hundreds-place-value-explorer")
            .performScrollTo().performClick()
        composeRule.onNodeWithTag("activity_hundred_groups")
            .assertTextContains("12 groups of 3 hundreds = 36 hundreds = 3600.")
        composeRule.onNodeWithTag("activity_solution").assertExists()
    }

    @Test
    fun everyCatalogActivityRendersItsMappedVisualModel() {
        val state = AppUiState(preferences = AppPreferences(), progress = emptyMap())
        val session = mutableStateOf(ActivitySession(activityId = ActivityCatalog.activities.first().id))
        composeRule.setContent {
            ZarbiqoTheme(state.preferences.themeMode, state.preferences.presentationStyle) {
                LearningActivityScreen(
                    state = state,
                    session = session.value,
                    onHint = {},
                    onAnswer = {},
                    onAdvance = {},
                    onBackToActivities = {},
                    onRestart = {},
                )
            }
        }

        ActivityCatalog.activities.forEach { activity ->
            composeRule.runOnIdle { session.value = ActivitySession(activityId = activity.id) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("activity_model_visual").assertExists()
        }
    }

    @Test
    fun everyLessonRendersItsOwnMappedModelAndHandsOnRoute() {
        val preferences = AppPreferences()
        val uiState = mutableStateOf(AppUiState(preferences = preferences, progress = emptyMap()))
        composeRule.setContent {
            ZarbiqoTheme(preferences.themeMode, preferences.presentationStyle) {
                CurriculumLessonScreen(
                    state = uiState.value,
                    onPrevious = {},
                    onNext = {},
                    onOpenActivity = {},
                    onOpenActivities = {},
                )
            }
        }

        CurriculumCatalog.lessons.forEach { lesson ->
            composeRule.runOnIdle {
                uiState.value = uiState.value.copy(lessonLevel = lesson.stage, lessonStep = lesson.step)
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("lesson_model_panel").assertExists()
            composeRule.onNodeWithTag("activity_model_visual").assertExists()
            composeRule.onNodeWithTag("lesson_model_try_activity").assertExists()
        }
    }

    @Test
    fun nineMethodsLessonPreviewUsesTheLessonExampleMultiplier() {
        val preferences = AppPreferences()
        val state = mutableStateOf(
            AppUiState(preferences = preferences, progress = emptyMap(), lessonLevel = 2, lessonStep = 2),
        )
        composeRule.setContent {
            ZarbiqoTheme(preferences.themeMode, preferences.presentationStyle) {
                CurriculumLessonScreen(
                    state = state.value,
                    onPrevious = {},
                    onNext = {},
                    onOpenActivity = {},
                    onOpenActivities = {},
                )
            }
        }

        composeRule.onNodeWithTag("activity_fingers_formula")
            .assertTextContains("3 tens + 6 ones = 36")
    }

    @Test
    fun partialProductTilesRevealOnePlaceValueTermAtATime() {
        val state = AppUiState(preferences = AppPreferences(), progress = emptyMap())
        val session = mutableStateOf(ActivitySession(activityId = "partial-products-grid"))
        composeRule.setContent {
            ZarbiqoTheme(state.preferences.themeMode, state.preferences.presentationStyle) {
                LearningActivityScreen(
                    state = state,
                    session = session.value,
                    onHint = {},
                    onAnswer = {},
                    onAdvance = {},
                    onBackToActivities = {},
                    onRestart = {},
                )
            }
        }

        val partialProduct = composeRule.onNodeWithTag("partial_product_0")
        partialProduct.assertTextContains("10 × 20 = ?")
        val promptDescription = partialProduct.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()
        assertTrue(promptDescription.contains("Tap to reveal"))

        partialProduct.performScrollTo().performClick().assertTextContains("10 × 20 = 200")
        val revealedDescription = partialProduct.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()
        assertNotEquals(promptDescription, revealedDescription)
        assertTrue(revealedDescription.contains("200"))
    }
}
