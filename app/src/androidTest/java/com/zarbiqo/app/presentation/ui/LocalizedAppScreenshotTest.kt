package com.zarbiqo.app.presentation.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.zarbiqo.app.MainActivity
import com.zarbiqo.app.presentation.LearningViewModel
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Captures genuine emulator renders of the running app into the target app's private cache for CI. */
class LocalizedAppScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun captureEnglishAndPersianLearningAndMemoryScreens() {
        val welcome = composeRule.onNodeWithTag("welcome_begin")
        val welcomeIsVisible = try {
            welcome.assertExists()
            true
        } catch (_: AssertionError) {
            false
        }
        if (welcomeIsVisible) welcome.performScrollTo().performClick()

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_language_en").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_theme_light").performScrollTo().performClick()
        returnToHomeIfOnSettings()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Play. Practice. Master.").assertExists()
        composeRule.onNodeWithText("Zarbiqo").assertExists()
        capture("home-en.png")
        captureThemeScreens("en")
        captureLearningScreens("en")

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_language_fa").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_theme_light").performScrollTo().performClick()
        returnToHomeIfOnSettings()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("بازی کن، تمرین کن، مسلط شو.").assertExists()
        composeRule.onNodeWithText("زربی‌کو").assertExists()
        capture("home-fa.png")
        captureThemeScreens("fa")
        captureLearningScreens("fa")
    }

    private fun captureThemeScreens(language: String) {
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_theme_dark").performScrollTo().performClick()
        capture("settings-dark-$language.png")
        composeRule.onNodeWithTag("settings_theme_system").performScrollTo().performClick()
        capture("settings-system-$language.png")
        composeRule.onNodeWithTag("settings_theme_light").performScrollTo().performClick()
        composeRule.onNodeWithTag("back_button").performClick()
    }

    private fun captureLearningScreens(language: String) {
        val viewModel = ViewModelProvider(composeRule.activity)[LearningViewModel::class.java]
        val expectedHomeDescription = if (language == "fa") {
            "سه گروهِ مساوی داریم و در هر گروه چهار چیز است؛ روی‌هم دوازده چیز می‌شود."
        } else {
            "Three equal groups, with four objects in each group, make twelve altogether."
        }
        val homeDescription = composeRule.onNodeWithTag("home_model_preview")
            .fetchSemanticsNode()
            .config[SemanticsProperties.ContentDescription]
            .joinToString()
        assertTrue(
            "Home model accessibility copy is localized for $language",
            homeDescription.contains(expectedHomeDescription),
        )

        composeRule.onNodeWithTag("home_memory_button").performScrollTo().performClick()
        val game = requireNotNull(viewModel.state.value.memoryGame)
        val equation = game.cards.first { it.showsEquation }
        val product = game.cards.first { !it.showsEquation && it.fact.key == equation.fact.key }
        composeRule.onNodeWithTag("memory_card_${equation.id}").performScrollTo().performClick()
        composeRule.onNodeWithTag("memory_card_${product.id}").performScrollTo().performClick()
        capture("memory-$language.png")
        composeRule.onNodeWithTag("back_button").performClick()

        composeRule.onNodeWithTag("nav_learn").performClick()
        composeRule.onNodeWithTag("lesson_start_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("lesson_model_panel").assertExists()
        composeRule.onNodeWithTag("activity_model_visual").assertExists()
        val expectedModelTitle = if (language == "fa") "ایده را با یک مدل ببین" else "See the idea in a model"
        composeRule.onNodeWithText(expectedModelTitle).assertExists()
        capture("lesson-equal-groups-$language.png")
        repeat(3) { composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick() }
        capture("lesson-skill-check-$language.png")
        composeRule.onNodeWithTag("lesson_next").performScrollTo().performClick()
        capture("activity-equal-groups-$language.png")
        composeRule.onNodeWithTag("back_button").performClick()
        composeRule.onNodeWithTag("back_button").performClick()
        composeRule.onNodeWithTag("nav_home").performClick()
    }

    private fun returnToHomeIfOnSettings() {
        val settingsVisible = try {
            composeRule.onNodeWithTag("settings_theme_dark").assertExists()
            true
        } catch (_: AssertionError) {
            false
        }
        if (settingsVisible) composeRule.onNodeWithTag("back_button").performClick()
    }

    private fun capture(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = context.cacheDir
        assertTrue(
            "Could not create screenshot cache: ${directory.absolutePath}",
            directory.mkdirs() || directory.isDirectory,
        )
        assertTrue("Screenshot cache is not writable: ${directory.absolutePath}", directory.canWrite())
        val destination = File(directory, name)
        if (destination.exists()) assertTrue(destination.delete())
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.waitForIdle()
        assertTrue("Failed to capture ${destination.absolutePath}", device.takeScreenshot(destination))
        assertTrue("Screenshot is empty: ${destination.absolutePath}", destination.length() > 0L)
    }
}
