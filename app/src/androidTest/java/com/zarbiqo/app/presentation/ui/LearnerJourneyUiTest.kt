package com.zarbiqo.app.presentation.ui

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.zarbiqo.app.MainActivity
import com.zarbiqo.app.presentation.LearningViewModel
import com.zarbiqo.app.domain.ActivityCatalog
import com.zarbiqo.app.domain.ActivityEngine
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.QuestionFormat
import com.zarbiqo.app.presentation.ActivitySession
import com.zarbiqo.app.presentation.AppUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LearnerJourneyUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigationSwitchesBetweenBottomBarAndRailAtTheWideBreakpoint() {
        prepareFreshEnglishLearner()
        val screenWidthDp = composeRule.activity.resources.configuration.screenWidthDp
        if (screenWidthDp >= 600) {
            composeRule.onNodeWithTag("side_navigation").assertExists()
            composeRule.onNodeWithTag("bottom_navigation").assertDoesNotExist()
        } else {
            composeRule.onNodeWithTag("bottom_navigation").assertExists()
            composeRule.onNodeWithTag("side_navigation").assertDoesNotExist()
        }
    }

    @Test
    fun learnerBuildsEqualGroupsCompletesAnInteractiveSkillCheckAndSeesProgress() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()

        composeRule.onNodeWithTag("home_primary_action").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_0").assertExists()
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.onNodeWithTag("lesson_start_0").performScrollTo().performClick()
        repeat(3) { step ->
            composeRule.onNodeWithTag("lesson_step_$step").assertExists()
            composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()
        }
        composeRule.onNodeWithTag("lesson_step_3").assertExists()
        composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()
        assertEquals("equal-groups-builder", viewModel.state.value.activitySession?.activityId)

        val activity = requireNotNull(ActivityCatalog.get("equal-groups-builder"))
        repeat(activity.challenges.size) {
            val session = requireNotNull(viewModel.state.value.activitySession)
            val task = ActivityEngine.task(activity.id, session.taskIndex)
            if (activity.id == "equal-groups-builder") {
                repeat(task.challenge.first) {
                    composeRule.onNodeWithTag("activity_groups_increase").performScrollTo().performClick()
                }
                repeat(task.challenge.second) {
                    composeRule.onNodeWithTag("activity_items_increase").performScrollTo().performClick()
                }
                composeRule.onNodeWithText(
                    "${task.challenge.first} groups of ${task.challenge.second} = ${task.correctAnswer} objects",
                ).assertExists()
            }
            val answerIndex = task.choices.indexOf(task.correctAnswer)
            assertTrue(answerIndex >= 0)
            composeRule.onNodeWithTag("activity_answer_${answerIndex}_${activity.id}")
                .performScrollTo().performClick()
            composeRule.onNodeWithTag("activity_feedback").assertExists()
            composeRule.onNodeWithTag("activity_next").performScrollTo().performClick()
        }

        composeRule.onNodeWithText("Activity complete").assertExists()
        assertEquals(4, viewModel.state.value.skills.getValue("equal-groups").attempts)
        assertTrue(viewModel.state.value.progress.isNotEmpty())
        composeRule.onNodeWithTag("activity_complete_library").performScrollTo().performClick()
        composeRule.onNodeWithText("Interactive learning activities").assertExists()
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_step_3").assertExists()
        viewModel.openProgress()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("progress_activities").assertExists()
        composeRule.onNodeWithTag("skill_progress_equal-groups").assertExists()
    }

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

        composeRule.onNodeWithTag("strategy_choice_equation").assertExists()
        composeRule.onNodeWithTag("strategy_choice_split").assertIsSelected()
        composeRule.onNodeWithTag("strategy_choice_compensation").performClick()
        composeRule.onNodeWithTag("strategy_choice_compensation").assertIsSelected()
        composeRule.onNodeWithTag("strategy_choice_equation").assertExists()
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

        composeRule.onNodeWithTag("activity_hundred_groups").assertExists()
    }

    @Test
    fun gentleTimerStaysLockedUntilFoundationsAndAccuracyAreEstablished() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()
        composeRule.onNodeWithTag("nav_practice").performClick()
        composeRule.onNodeWithTag("practice_start_timed").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("practice_start").performScrollTo().performClick()
        repeat(10) {
            answerCurrentQuestionCorrectly(viewModel)
            composeRule.onNodeWithTag("practice_next").performScrollTo().performClick()
        }

        assertTrue(viewModel.state.value.progress.values.sumOf { it.attempts } >= 10)
        assertTrue(viewModel.state.value.progress.values.sumOf { it.correct } >= 10)
        viewModel.openPracticeHub()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_start_timed").performScrollTo().assertIsNotEnabled()
        assertTrue("Ordinary untimed practice remains available", nodeExists("practice_start"))
        assertTrue(viewModel.state.value.practiceSession == null)
    }

    @Test
    fun directAnswerCanBeSubmittedFromTheKeyboardIme() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()

        composeRule.onNodeWithTag("nav_practice").performClick()
        composeRule.onNodeWithTag("practice_format_direct_answer").performScrollTo().performClick()
        composeRule.onNodeWithTag("practice_start").performScrollTo().performClick()
        val question = requireNotNull(viewModel.state.value.practiceSession).question
        assertEquals(QuestionFormat.DIRECT_ANSWER, question.format)
        composeRule.onNodeWithTag("practice_answer").performScrollTo().performTextInput(question.fact.product.toString())
        composeRule.onNodeWithTag("practice_answer").performImeAction()
        composeRule.waitForIdle()

        assertFalse("The answer field should leave composition after a correct submission", nodeExists("practice_answer"))
        composeRule.onNodeWithTag("practice_feedback_correct").assertExists()
        composeRule.onNodeWithTag("practice_next").assertExists()
    }

    @Test
    fun aboutRouteReturnsToSettingsWithBackNavigation() {
        prepareFreshEnglishLearner()
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_about").performScrollTo().performClick()
        composeRule.onNodeWithText("About Zarbiqo").assertExists()
        composeRule.onNodeWithText("Privacy by design").assertExists()
        composeRule.onNodeWithTag("back_button").performClick()
        composeRule.onNodeWithTag("settings_theme_system").assertExists()
    }

    @Test
    fun flashcardsRevealRateAndCompleteAFullTenCardSet() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()
        composeRule.onNodeWithTag("home_flashcards_button").performScrollTo().performClick()

        repeat(10) {
            composeRule.onNodeWithTag("flashcard_reveal").performScrollTo().performClick()
            composeRule.onNodeWithTag("flashcard_remembered").performScrollTo().performClick()
        }

        assertTrue(requireNotNull(viewModel.state.value.flashcard).completed)
        composeRule.onNodeWithTag("flashcards_complete").assertExists()
    }

    @Test
    fun deleteProgressDialogCanCancelOrConfirmWithoutChangingPreferences() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()
        composeRule.onNodeWithTag("nav_practice").performClick()
        composeRule.onNodeWithTag("practice_format_direct_answer").performScrollTo().performClick()
        composeRule.onNodeWithTag("practice_start").performScrollTo().performClick()
        val question = requireNotNull(viewModel.state.value.practiceSession).question
        composeRule.onNodeWithTag("practice_answer").performScrollTo().performTextInput(question.fact.product.toString())
        composeRule.onNodeWithTag("practice_answer").performImeAction()
        composeRule.onNodeWithTag("practice_feedback_correct").assertExists()
        assertTrue(viewModel.state.value.progress.isNotEmpty())

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_delete_progress").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_cancel_delete").performClick()
        assertTrue(viewModel.state.value.progress.isNotEmpty())
        composeRule.onNodeWithTag("settings_deleted_message").assertDoesNotExist()

        composeRule.onNodeWithTag("settings_delete_progress").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_confirm_delete").performClick()
        assertTrue(viewModel.state.value.progress.isEmpty())
        composeRule.onNodeWithTag("settings_deleted_message").assertExists()
        assertEquals("en", viewModel.state.value.preferences.languageCode)
    }

    @Test
    fun diagnosticSuggestsANextStepButMasteryStillGatesLaterStages() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()

        composeRule.onNodeWithTag("quick_check_button").performScrollTo().performClick()
        repeat(5) {
            answerCurrentQuestionCorrectly(viewModel)
            composeRule.onNodeWithTag("practice_next").performScrollTo().performClick()
        }

        val completed = requireNotNull(viewModel.state.value.practiceSession)
        assertTrue(completed.completed)
        assertEquals(2, completed.recommendedLessonLevel)
        composeRule.onNodeWithTag("diagnostic_recommended_lesson").assertExists()
        composeRule.onNodeWithTag("diagnostic_all_levels").assertExists()
        composeRule.onNodeWithTag("diagnostic_retake").assertExists()

        composeRule.onNodeWithTag("diagnostic_recommended_lesson").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_0").assertExists()
        assertEquals(0, viewModel.state.value.lessonLevel)
        viewModel.openLearningPath()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lesson_start_1").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun memoryGameSupportsMismatchRecoveryAndCompletingEveryPair() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()

        composeRule.onNodeWithTag("home_memory_button").performScrollTo().performClick()
        val firstGame = requireNotNull(viewModel.state.value.memoryGame)
        val equations = firstGame.cards.filter { it.showsEquation }
        val products = firstGame.cards.filterNot { it.showsEquation }
        val firstEquation = equations.first()
        val mismatchedProduct = products.first { it.fact.key != firstEquation.fact.key }
        composeRule.onNodeWithTag("memory_card_${firstEquation.id}").performScrollTo().performClick()
        composeRule.onNodeWithTag("memory_card_${mismatchedProduct.id}").performScrollTo().performClick()
        composeRule.onNodeWithTag("memory_continue").assertExists()
        composeRule.onNodeWithTag("memory_continue").performScrollTo().performClick()

        equations.forEach { equation ->
            val currentGame = requireNotNull(viewModel.state.value.memoryGame)
            if (!currentGame.cards.first { it.id == equation.id }.matched) {
                val product = currentGame.cards.first {
                    !it.showsEquation && it.fact.key == equation.fact.key
                }
                composeRule.onNodeWithTag("memory_card_${equation.id}").performScrollTo().performClick()
                composeRule.onNodeWithTag("memory_card_${product.id}").performScrollTo().performClick()
            }
        }

        composeRule.onNodeWithTag("memory_play_again").assertExists()
        assertEquals(4, viewModel.state.value.memoryGame?.matchedPairs)
    }

    private fun prepareFreshEnglishLearner() {
        if (nodeExists("welcome_begin")) {
            if (!isSelected("welcome_language_en")) {
                composeRule.onNodeWithTag("welcome_language_en").performScrollTo().performClick()
                composeRule.waitForIdle()
            }
            composeRule.onNodeWithTag("welcome_begin").performScrollTo().performClick()
        } else {
            composeRule.onNodeWithTag("settings_button").performClick()
            if (!isSelected("settings_language_en")) {
                composeRule.onNodeWithTag("settings_language_en").performClick()
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("settings_theme_system").assertExists()
            }
            composeRule.onNodeWithTag("back_button").performClick()
        }

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_delete_progress").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_confirm_delete").performClick()
        composeRule.onNodeWithTag("back_button").performClick()
        composeRule.onNodeWithTag("home_primary_action").assertExists()
    }

    private fun answerCurrentQuestionCorrectly(viewModel: LearningViewModel) {
        composeRule.waitForIdle()
        val question = requireNotNull(viewModel.state.value.practiceSession).question
        when (question.format) {
            QuestionFormat.MULTIPLE_CHOICE -> {
                val correctIndex = question.choices.indexOf(question.fact.product)
                assertTrue("The correct answer should be one of the choices", correctIndex >= 0)
                composeRule.onNodeWithTag("practice_choice_$correctIndex").performScrollTo().performClick()
            }
            QuestionFormat.TRUE_FALSE -> {
                val answerTag = if (question.statementIsCorrect == true) "practice_true" else "practice_false"
                composeRule.onNodeWithTag(answerTag).performClick()
            }
            else -> {
                val answer = if (question.format == QuestionFormat.MISSING_FACTOR) {
                    if (question.missingFirstFactor) question.fact.first else question.fact.second
                } else {
                    question.fact.product
                }
                val answerField = composeRule.onNodeWithTag("practice_answer")
                answerField.performScrollTo().performTextInput(answer.toString())
                answerField.performImeAction()
            }
        }
        composeRule.waitForIdle()
    }

    private fun learningViewModel(): LearningViewModel =
        ViewModelProvider(composeRule.activity)[LearningViewModel::class.java]

    private fun isSelected(tag: String): Boolean = try {
        composeRule.onNodeWithTag(tag).assertIsSelected()
        true
    } catch (_: AssertionError) {
        false
    }

    private fun nodeExists(tag: String): Boolean = try {
        composeRule.onNodeWithTag(tag).assertExists()
        true
    } catch (_: AssertionError) {
        false
    }
}
