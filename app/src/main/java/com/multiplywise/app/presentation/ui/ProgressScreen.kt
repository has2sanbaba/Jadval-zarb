package com.multiplywise.app.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.multiplywise.app.R
import com.multiplywise.app.domain.Fact
import com.multiplywise.app.domain.FactProgress
import com.multiplywise.app.domain.LearningStats
import com.multiplywise.app.domain.LearningStatus
import com.multiplywise.app.presentation.AppUiState

@Composable
internal fun ProgressScreen(
    state: AppUiState,
    onReview: () -> Unit,
    onPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = System.currentTimeMillis()
    val stats = LearningStats.from(state.progress, now, state.preferences.maxFactor)
    val records = state.progress.mapNotNull { (key, progress) ->
        Fact.parseKey(key)?.let { it to progress }
    }.sortedWith(
        compareByDescending<Pair<Fact, FactProgress>> { it.second.dueAtMillis <= now }
            .thenBy { it.second.accuracy }
            .thenByDescending { it.second.incorrect },
    )

    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.progress_title),
            subtitle = stringResource(R.string.progress_subtitle),
        )

        if (stats.attempts == 0) {
            LearningCard {
                Text(stringResource(R.string.empty_state_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.progress_no_facts),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PrimaryAction(
                label = stringResource(R.string.action_start_learning),
                onClick = onPractice,
                modifier = Modifier.testTag("progress_start"),
            )
        } else {
            LearningCard {
                Text(
                    stringResource(
                        R.string.progress_of_facts,
                        formatNumber(state, stats.recordedFacts),
                        formatNumber(state, stats.totalFactFamilies),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                ProgressLine(
                    progress = stats.recordedFacts.toFloat() / stats.totalFactFamilies.coerceAtLeast(1),
                    label = stringResource(R.string.progress_status_hint),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    StatValue(
                        formatNumber(state, stats.attempts),
                        stringResource(R.string.progress_attempts),
                        Modifier.weight(1f),
                    )
                    StatValue(
                        "${formatNumber(state, stats.accuracyPercent)}%",
                        stringResource(R.string.progress_accuracy),
                        Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    StatValue(
                        formatNumber(state, stats.masteredFacts),
                        stringResource(R.string.progress_mastered),
                        Modifier.weight(1f),
                    )
                    StatValue(
                        formatNumber(state, stats.dueFacts),
                        stringResource(R.string.progress_due),
                        Modifier.weight(1f),
                    )
                }
            }

            if (stats.dueFacts > 0) {
                LearningCard {
                    Text(stringResource(R.string.practice_review_due), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.home_due_count, formatNumber(state, stats.dueFacts)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrimaryAction(
                        label = stringResource(R.string.action_review),
                        onClick = onReview,
                        modifier = Modifier.testTag("progress_review_due"),
                    )
                }
            }

            LearningCard {
                Text(stringResource(R.string.progress_difficult), style = MaterialTheme.typography.titleLarge)
                val needsReview = records.filter { it.second.dueAtMillis <= now }
                if (needsReview.isEmpty()) {
                    Text(
                        stringResource(R.string.progress_no_difficult),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    needsReview.take(15).forEach { (fact, progress) ->
                        FactProgressRow(state, fact, progress, now)
                    }
                }
            }

            LearningCard {
                Text(stringResource(R.string.home_progress_card), style = MaterialTheme.typography.titleLarge)
                if (stats.attempts >= 1) {
                    Text(stringResource(R.string.achievement_first_steps), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.achievement_first_steps_body), style = MaterialTheme.typography.bodyMedium)
                }
                if (stats.attempts >= 10) {
                    Text(stringResource(R.string.achievement_practice_return), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.achievement_practice_return_body), style = MaterialTheme.typography.bodyMedium)
                }
                if (stats.masteredFacts > 0) {
                    Text(stringResource(R.string.achievement_mastery), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.achievement_mastery_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        SecondaryAction(
            label = stringResource(R.string.action_start_practice),
            onClick = onPractice,
            modifier = Modifier.testTag("progress_practice"),
        )
    }
}

@Composable
private fun FactProgressRow(
    state: AppUiState,
    fact: Fact,
    progress: FactProgress,
    now: Long,
) {
    LearningCard {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(
                equationText(state, fact),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(statusResource(progress, now)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Text(
            stringResource(
                R.string.progress_fact_summary,
                formatNumber(state, progress.correct),
                formatNumber(state, progress.attempts),
                formatNumber(state, progress.accuracyPercent),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun statusResource(progress: FactProgress, now: Long): Int = when (progress.status(now)) {
    LearningStatus.NEW -> R.string.state_new
    LearningStatus.LEARNING -> R.string.state_learning
    LearningStatus.PRACTICING -> R.string.state_practicing
    LearningStatus.NEEDS_REVIEW -> R.string.state_needs_review
    LearningStatus.MASTERED -> R.string.state_mastered
}
