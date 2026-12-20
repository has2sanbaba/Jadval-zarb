package com.multiplywise.app.presentation.ui

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.multiplywise.app.MainActivity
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
        if (welcomeIsVisible) welcome.performClick()

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("settings_theme_dark").performClick()
        composeRule.onNodeWithTag("settings_theme_dark").assertIsSelected()

        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        openSettingsIfNeeded()
        composeRule.onNodeWithTag("settings_theme_dark").assertIsSelected()

        composeRule.onNodeWithTag("settings_language_fa").performClick()
        composeRule.waitForIdle()
        openSettingsIfNeeded()
        composeRule.onNodeWithTag("settings_language_fa").assertIsSelected()
        composeRule.onNodeWithText("تنظیمات").assertExists()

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
