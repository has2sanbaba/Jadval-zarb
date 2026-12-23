package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.LearningStats
import com.zarbiqo.app.presentation.AppUiState

@Composable
internal fun HomeScreen(
    state: AppUiState,
    onStartLesson: () -> Unit,
    onContinueLearning: () -> Unit,
    onStartPractice: () -> Unit,
    onActivities: () -> Unit,
    onReview: () -> Unit,
    onDiagnostic: () -> Unit,
    onSkipDiagnostic: () -> Unit,
    onTable: () -> Unit,
    onFlashcards: () -> Unit,
    onMemory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = System.currentTimeMillis()
    val stats = LearningStats.from(state.progress, now, state.preferences.maxFactor)
    val attempts = stats.attempts
    val isNewLearner = attempts == 0
    val needsReview = stats.dueFacts > 0

    PageContent(modifier = modifier) {
        LearningCard {
            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            SectionTitle(
                title = stringResource(R.string.home_title),
                subtitle = stringResource(R.string.home_subtitle),
            )
        }

        LearningCard {
            Text(stringResource(R.string.home_recommendation_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    when {
                        isNewLearner -> R.string.home_begin_title
                        needsReview -> R.string.home_review_title
                        else -> R.string.home_continue_title
                    },
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(
                    when {
                        isNewLearner -> R.string.home_begin_body
                        needsReview -> R.string.home_review_body
                        else -> R.string.lesson_level_body
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (needsReview) {
                Text(
                    text = stringResource(R.string.home_due_count, formatNumber(state, stats.dueFacts)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            PrimaryAction(
                label = stringResource(
                    when {
                        isNewLearner -> R.string.action_start_learning
                        needsReview -> R.string.action_review
                        else -> R.string.action_continue
                    },
                ),
                onClick = when {
                    isNewLearner -> onStartLesson
                    needsReview -> onReview
                    else -> onContinueLearning
                },
                modifier = Modifier.testTag("home_primary_action"),
            )
        }

        LearningCard {
            Text(stringResource(R.string.home_quick_check), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.home_quick_check_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryAction(
                label = stringResource(R.string.diagnostic_start),
                onClick = onDiagnostic,
                modifier = Modifier.testTag("quick_check_button"),
            )
            SecondaryAction(
                label = stringResource(R.string.diagnostic_skip),
                onClick = onSkipDiagnostic,
                modifier = Modifier.testTag("quick_check_skip"),
            )
        }

        Text(stringResource(R.string.home_explore), style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(ZarbiqoTokens.controlSpacing), modifier = Modifier.fillMaxWidth()) {
            QuickActionCard(
                title = stringResource(R.string.home_explore_table),
                symbol = "▦",
                onClick = onTable,
                modifier = Modifier.weight(1f).testTag("home_table_button"),
            )
            QuickActionCard(
                title = stringResource(R.string.nav_practice),
                symbol = "×",
                onClick = onStartPractice,
                modifier = Modifier.weight(1f).testTag("home_practice_button"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(ZarbiqoTokens.controlSpacing), modifier = Modifier.fillMaxWidth()) {
            QuickActionCard(
                title = stringResource(R.string.home_flashcards),
                symbol = "▤",
                onClick = onFlashcards,
                modifier = Modifier.weight(1f).testTag("home_flashcards_button"),
            )
            QuickActionCard(
                title = stringResource(R.string.home_memory),
                symbol = "◇",
                onClick = onMemory,
                modifier = Modifier.weight(1f).testTag("home_memory_button"),
            )
        }
        SecondaryAction(
            label = stringResource(R.string.home_activities),
            onClick = onActivities,
            modifier = Modifier.testTag("home_activities"),
        )

        LearningCard {
            Text(stringResource(R.string.home_progress_card), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
                StatValue(formatNumber(state, stats.attempts), stringResource(R.string.progress_attempts), Modifier.weight(1f))
                StatValue("${formatNumber(state, stats.accuracyPercent)}%", stringResource(R.string.progress_accuracy), Modifier.weight(1f))
                StatValue(formatNumber(state, stats.masteredFacts), stringResource(R.string.progress_mastered), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(minHeight = ZarbiqoTokens.quickActionMinHeight)
            .clickable(role = Role.Button, onClick = onClick),
        shape = ZarbiqoTokens.cardShape(LocalFriendlyPresentation.current),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
    ) {
        Column(
            modifier = Modifier.padding(ZarbiqoTokens.compactCardPadding),
            verticalArrangement = Arrangement.spacedBy(ZarbiqoTokens.cardSpacing),
        ) {
            Text(symbol, fontSize = 25.sp, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
    }
}
