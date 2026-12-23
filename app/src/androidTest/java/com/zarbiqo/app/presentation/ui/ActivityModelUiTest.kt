package com.zarbiqo.app.presentation.ui

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.presentation.ActivitySession
import com.zarbiqo.app.presentation.AppUiState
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

        composeRule.onNodeWithTag("strategy_choice_split").assertIsSelected()
        composeRule.onNodeWithTag("strategy_choice_equation").assertTextContains("(10 + 9) × 6")
        composeRule.onNodeWithTag("strategy_choice_compensation").performClick().assertIsSelected()
        composeRule.onNodeWithTag("strategy_choice_equation").assertTextContains("20 × 6 − 6 = 114")
    }

    @Test
    fun hundredsActivityLabelsTheHundredsPerGroupAndTheTotal() {
        val state = AppUiState(preferences = AppPreferences(), progress = emptyMap())
        composeRule.setContent {
            ZarbiqoTheme(state.preferences.themeMode, state.preferences.presentationStyle) {
                LearningActivityScreen(
                    state = state,
                    session = ActivitySession(activityId = "hundreds-place-value-explorer", taskIndex = 2),
                    onHint = {},
                    onAnswer = {},
                    onAdvance = {},
                    onBackToActivities = {},
                    onRestart = {},
                )
            }
        }

        composeRule.onNodeWithTag("activity_hundred_groups")
            .assertTextContains("12 groups of 3 hundreds = 36 hundreds = 3600.")
    }
}
