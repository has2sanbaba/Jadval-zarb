package com.zarbiqo.app.presentation.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.zarbiqo.app.MainActivity
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Captures genuine emulator renders of the running app into the target app's private cache for CI. */
class LocalizedAppScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun captureEnglishAndPersianHomeScreens() {
        val welcome = composeRule.onNodeWithTag("welcome_begin")
        val welcomeIsVisible = try {
            welcome.assertExists()
            true
        } catch (_: AssertionError) {
            false
        }
        if (welcomeIsVisible) welcome.performClick()

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_language_en").performClick()
        composeRule.waitForIdle()
        returnToHomeIfOnSettings()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Play. Practice. Master.").assertExists()
        composeRule.onNodeWithText("Zarbiqo").assertExists()
        capture("home-en.png")

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_language_fa").performClick()
        composeRule.waitForIdle()
        returnToHomeIfOnSettings()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("بازی کن، تمرین کن، مسلط شو.").assertExists()
        composeRule.onNodeWithText("زربی‌کو").assertExists()
        capture("home-fa.png")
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
