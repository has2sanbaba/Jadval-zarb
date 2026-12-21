package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.PresentationStyle
import com.zarbiqo.app.domain.ThemeMode
import com.zarbiqo.app.presentation.AppUiState
import com.zarbiqo.app.presentation.Destination
import com.zarbiqo.app.presentation.MemoryCard
import com.zarbiqo.app.presentation.MemoryGameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MemoryGameUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun compactPhoneUsesReadableTwoColumnCardsAndHidesEquationAnswer() {
        setMemoryGameContent(width = 320.dp, height = 720.dp, fontScale = 1f)

        composeRule.onNodeWithTag("memory_card_0").assertWidthIsAtLeast(112.dp)
        composeRule.onNodeWithTag("memory_card_0").assertHeightIsAtLeast(88.dp)
        composeRule.onNodeWithText("3 × 4 = ?").assertExists()
        composeRule.onNodeWithText("12", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Fact 3 times 4, product hidden").assertExists()

        val firstTop = composeRule.onNodeWithTag("memory_card_0").fetchSemanticsNode().boundsInRoot.top
        val secondTop = composeRule.onNodeWithTag("memory_card_1").fetchSemanticsNode().boundsInRoot.top
        val thirdTop = composeRule.onNodeWithTag("memory_card_2").fetchSemanticsNode().boundsInRoot.top
        assertEquals("First two cards should share a row on a compact viewport", firstTop, secondTop, 0.5f)
        assertTrue("The third card should wrap to the next row", thirdTop > firstTop)
    }

    @Test
    fun wideViewportUsesFourColumnsAndCardsGrowForLargeText() {
        setMemoryGameContent(width = 720.dp, height = 960.dp, fontScale = 2f, firstFact = Fact(12, 11))

        val firstTop = composeRule.onNodeWithTag("memory_card_0").fetchSemanticsNode().boundsInRoot.top
        for (cardId in 1..3) {
            val cardTop = composeRule.onNodeWithTag("memory_card_$cardId").fetchSemanticsNode().boundsInRoot.top
            assertEquals("The first four cards should share a row on a wide viewport", firstTop, cardTop, 0.5f)
        }
        val fifthTop = composeRule.onNodeWithTag("memory_card_4").fetchSemanticsNode().boundsInRoot.top
        assertTrue("The fifth card should start the next row", fifthTop > firstTop)
        composeRule.onNodeWithTag("memory_card_0").assertWidthIsAtLeast(112.dp)
        // The equation wraps at 2x text scale; allow small density rounding while proving growth past 88 dp.
        composeRule.onNodeWithTag("memory_card_0").assertHeightIsAtLeast(90.dp)
        composeRule.onNodeWithText("132", useUnmergedTree = true).assertDoesNotExist()
    }

    private fun setMemoryGameContent(
        width: androidx.compose.ui.unit.Dp,
        height: androidx.compose.ui.unit.Dp,
        fontScale: Float,
        firstFact: Fact = Fact(3, 4),
    ) {
        val cards = listOf(
            MemoryCard(id = 0, fact = firstFact, showsEquation = true, faceUp = true),
            MemoryCard(id = 1, fact = firstFact, showsEquation = false),
            MemoryCard(id = 2, fact = Fact(2, 6), showsEquation = true),
            MemoryCard(id = 3, fact = Fact(2, 6), showsEquation = false),
            MemoryCard(id = 4, fact = Fact(3, 5), showsEquation = true),
            MemoryCard(id = 5, fact = Fact(3, 5), showsEquation = false),
            MemoryCard(id = 6, fact = Fact(4, 4), showsEquation = true),
            MemoryCard(id = 7, fact = Fact(4, 4), showsEquation = false),
        )
        val state = AppUiState(
            preferences = AppPreferences(
                languageCode = "en",
                themeMode = ThemeMode.LIGHT,
                onboardingComplete = true,
            ),
            progress = emptyMap(),
            destination = Destination.MEMORY_GAME,
            memoryGame = MemoryGameState(cards = cards, selectedCardIds = listOf(0)),
        )
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density = density.density, fontScale = fontScale)) {
                Box(Modifier.requiredSize(width = width, height = height)) {
                    ZarbiqoTheme(ThemeMode.LIGHT, PresentationStyle.FOCUSED) {
                        MemoryGameScreen(
                            state = state,
                            onSelectCard = {},
                            onContinue = {},
                            onRestart = {},
                            onReturnToPractice = {},
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }
}
