package com.zarbiqo.app.presentation.ui

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.zarbiqo.app.MainActivity
import org.junit.Rule
import org.junit.Test

class SettingsLifecycleUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun selectedThemeAndLanguageRemainVisibleAfterActivityRecreation() {
        val welcome = composeRule.onNodeWithTag("welcome_begin")
        val welcomeIsVisible = try {
            welcome.assertExists()
            true
        } catch (_: AssertionError) {
            false
        }
        if (welcomeIsVisible) welcome.performScrollTo().performClick()

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_theme_light").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_theme_light").assertIsSelected()
        composeRule.onNodeWithTag("settings_theme_system").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_theme_system").assertIsSelected()
        composeRule.onNodeWithTag("settings_theme_dark").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_theme_dark").assertIsSelected()

        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        openSettingsIfNeeded()
        composeRule.onNodeWithTag("settings_theme_dark").assertIsSelected()

        composeRule.onNodeWithTag("settings_language_fa").performClick()
        composeRule.waitForIdle()
        openSettingsIfNeeded()
        composeRule.onNodeWithTag("settings_language_fa").assertIsSelected()

        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        openSettingsIfNeeded()
        composeRule.onNodeWithTag("settings_language_fa").assertIsSelected()
        composeRule.onNodeWithTag("settings_theme_dark").assertIsSelected()
    }

    private fun openSettingsIfNeeded() {
        val settingsVisible = try {
            composeRule.onNodeWithTag("settings_theme_dark").assertExists()
            true
        } catch (_: AssertionError) {
            false
        }
        if (!settingsVisible) composeRule.onNodeWithTag("settings_button").performClick()
    }
}
