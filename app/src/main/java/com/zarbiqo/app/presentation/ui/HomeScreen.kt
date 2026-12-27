package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.CurriculumCatalog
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
    onReviewSkills: () -> Unit,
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
    val dueSkills = CurriculumCatalog.lessons.count { lesson ->
        CurriculumCatalog.stageUnlocked(lesson.stage, state.skills) &&
            state.skills[lesson.id]?.let { it.attempts > 0 && it.dueAtMillis <= now } == true
    }
    val isNewLearner = attempts == 0 && state.skills.values.none { it.attempts > 0 }
    val needsReview = stats.dueFacts > 0 || dueSkills > 0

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
            if (isNewLearner) HomeEqualGroupsPreview(state)
            if (stats.dueFacts > 0) {
                Text(
                    text = stringResource(R.string.home_due_count, formatNumber(state, stats.dueFacts)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            val primaryLabel = when {
                isNewLearner -> stringResource(R.string.action_start_learning)
                dueSkills > 0 -> stringResource(R.string.activities_review_due, formatNumber(state, dueSkills))
                stats.dueFacts > 0 -> stringResource(R.string.action_review)
                else -> stringResource(R.string.action_continue)
            }
            PrimaryAction(
                label = primaryLabel,
                onClick = when {
                    isNewLearner -> onStartLesson
                    dueSkills > 0 -> onReviewSkills
                    stats.dueFacts > 0 -> onReview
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
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 420.dp) {
                    Column(
                        modifier = Modifier.testTag("home_progress_compact"),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                            StatValue(formatNumber(state, stats.attempts), stringResource(R.string.progress_attempts), Modifier.weight(1f))
                            StatValue("${formatNumber(state, stats.accuracyPercent)}%", stringResource(R.string.progress_accuracy), Modifier.weight(1f))
                        }
                        StatValue(formatNumber(state, stats.masteredFacts), stringResource(R.string.progress_mastered))
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxWidth().testTag("home_progress_wide"),
                    ) {
                        StatValue(formatNumber(state, stats.attempts), stringResource(R.string.progress_attempts), Modifier.weight(1f))
                        StatValue("${formatNumber(state, stats.accuracyPercent)}%", stringResource(R.string.progress_accuracy), Modifier.weight(1f))
                        StatValue(formatNumber(state, stats.masteredFacts), stringResource(R.string.progress_mastered), Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeEqualGroupsPreview(state: AppUiState) {
    val description = stringResource(R.string.home_model_accessibility)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .testTag("home_model_preview")
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.home_model_caption), style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(3) { group ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (group == 1) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.primaryContainer,
                        )
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    repeat(4) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    }
                }
            }
        }
        EquationDisplay(
            equation = "${formatNumber(state, 4)} + ${formatNumber(state, 4)} + " +
                "${formatNumber(state, 4)} = ${formatNumber(state, 12)}",
        )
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
