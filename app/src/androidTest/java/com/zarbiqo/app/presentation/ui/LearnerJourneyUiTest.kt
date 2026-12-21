package com.zarbiqo.app.presentation.ui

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
import com.zarbiqo.app.domain.QuestionFormat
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
    fun learnerCompletesTheConceptLessonPracticesAndSeesSavedProgress() {
        prepareFreshEnglishLearner()
        val viewModel = learningViewModel()

        composeRule.onNodeWithTag("home_primary_action").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_0").assertExists()
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.onNodeWithTag("lesson_start_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_0").assertExists()
        composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_1").assertExists()
        composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_2").assertExists()
        composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_step_3").assertExists()
        composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()

        repeat(10) {
            answerCurrentQuestionCorrectly(viewModel)
            composeRule.onNodeWithTag("practice_feedback_correct").assertExists()
            composeRule.onNodeWithTag("practice_next").performScrollTo().performClick()
        }

        composeRule.onNodeWithTag("practice_complete_action").assertExists()
        composeRule.onNodeWithTag("practice_complete_done").performScrollTo().performClick()
        composeRule.onNodeWithTag("nav_progress").performClick()
        composeRule.onNodeWithTag("progress_practice").assertExists()
        composeRule.onNodeWithText("Answers recorded").assertExists()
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
    fun diagnosticSuggestsAGentleLessonAndKeepsAllLevelsAvailable() {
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
        assertEquals(2, viewModel.state.value.lessonLevel)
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
