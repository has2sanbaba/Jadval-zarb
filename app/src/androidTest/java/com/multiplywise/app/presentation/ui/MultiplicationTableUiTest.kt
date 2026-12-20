package com.multiplywise.app.presentation.ui

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.multiplywise.app.domain.AppPreferences
import com.multiplywise.app.domain.Fact
import com.multiplywise.app.domain.PresentationStyle
import com.multiplywise.app.domain.ThemeMode
import com.multiplywise.app.presentation.AppUiState
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MultiplicationTableUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tappingTableCellSelectsItsFact() {
        var selectedFact: Fact? = null
        composeRule.setContent {
            MultiplyWiseTheme(ThemeMode.LIGHT, PresentationStyle.FOCUSED) {
                MultiplicationTableScreen(
                    state = AppUiState(
                        preferences = AppPreferences(onboardingComplete = true),
                        progress = emptyMap(),
                    ),
                    onSelectFact = { selectedFact = it },
                    onPracticeGroup = {},
                    modifier = Modifier,
                )
            }
        }

        composeRule.onNodeWithTag("table_cell_4_3").assertHasClickAction().performClick()
        composeRule.runOnIdle { assertEquals(Fact(3, 4), selectedFact) }
    }

    @Test
    fun persianTableExposesTranslatedCellDescriptionsInRtlLayout() {
        composeRule.setContent {
            val baseContext = LocalContext.current
            val baseConfiguration = LocalConfiguration.current
            val persianConfiguration = remember(baseConfiguration) {
                Configuration(baseConfiguration).apply {
                    setLocale(Locale.forLanguageTag("fa"))
                    setLayoutDirection(Locale.forLanguageTag("fa"))
                }
            }
            val persianContext = remember(baseContext, persianConfiguration) {
                baseContext.createConfigurationContext(persianConfiguration)
            }
            CompositionLocalProvider(
                LocalContext provides persianContext,
                LocalConfiguration provides persianConfiguration,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MultiplyWiseTheme(ThemeMode.LIGHT, PresentationStyle.FOCUSED) {
                    MultiplicationTableScreen(
                        state = AppUiState(
                            preferences = AppPreferences(languageCode = "fa", onboardingComplete = true),
                            progress = emptyMap(),
                        ),
                        onSelectFact = {},
                        onPracticeGroup = {},
                        modifier = Modifier,
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("۴ ضربدر ۳، حاصل‌ضرب ۱۲، تازه").assertExists()
        composeRule.onNodeWithTag("table_cell_4_3").assertHasClickAction()
    }
}
