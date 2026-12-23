package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.CurriculumCatalog
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.LearningStats
import com.zarbiqo.app.domain.LearningStatus
import com.zarbiqo.app.domain.SkillProgress
import com.zarbiqo.app.domain.SkillStatus
import com.zarbiqo.app.presentation.AppUiState

@Composable
internal fun ProgressScreen(
    state: AppUiState,
    onReview: () -> Unit,
    onReviewSkills: () -> Unit,
    onPractice: () -> Unit,
    onActivities: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = System.currentTimeMillis()
    val stats = LearningStats.from(state.progress, now, state.preferences.maxFactor)
    val skillDue = CurriculumCatalog.lessons.count { lesson ->
        CurriculumCatalog.stageUnlocked(lesson.stage, state.skills) &&
            state.skills[lesson.id]?.let { it.attempts > 0 && it.dueAtMillis <= now } == true
    }
    val skillMastered = state.skills.values.count { it.isMastered }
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

        if (stats.attempts == 0 && state.skills.isEmpty()) {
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
        LearningCard {
            Text(stringResource(R.string.progress_skills_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(
                    R.string.progress_skill_counts,
                    formatNumber(state, skillMastered),
                    formatNumber(state, CurriculumCatalog.lessons.size),
                    formatNumber(state, skillDue),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ProgressLine(
                progress = skillMastered.toFloat() / CurriculumCatalog.lessons.size.coerceAtLeast(1),
                label = stringResource(R.string.curriculum_mastery_rule),
            )
            CurriculumCatalog.stages.forEach { stage ->
                Text(
                    formatNumerals(state, stage.title.forLanguage(state.preferences.languageCode)),
                    style = MaterialTheme.typography.titleMedium,
                )
                stage.lessonIds.forEach { id ->
                    val lesson = CurriculumCatalog.lessons.first { it.id == id }
                    val record = state.skills[id] ?: SkillProgress()
                    val status = skillStatusResource(record.status(now))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().testTag("skill_progress_$id"),
                    ) {
                        Text(
                            formatNumerals(state, lesson.title.forLanguage(state.preferences.languageCode)),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            stringResource(status),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (record.isMastered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Text(
                        stringResource(
                            R.string.activity_skill_attempts,
                            formatNumber(state, record.attempts),
                            formatNumber(state, record.accuracyPercent),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (skillDue > 0) {
                PrimaryAction(
                    label = stringResource(R.string.activities_review_due, formatNumber(state, skillDue)),
                    onClick = onReviewSkills,
                    modifier = Modifier.testTag("progress_review_skills"),
                )
            }
        }
        PrimaryAction(
            label = stringResource(R.string.activities_open_library),
            onClick = onActivities,
            modifier = Modifier.testTag("progress_activities"),
        )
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

private fun skillStatusResource(status: SkillStatus): Int = when (status) {
    SkillStatus.NEW -> R.string.state_new
    SkillStatus.LEARNING -> R.string.state_learning
    SkillStatus.PRACTICING -> R.string.state_practicing
    SkillStatus.NEEDS_REVIEW -> R.string.state_needs_review
    SkillStatus.MASTERED -> R.string.state_mastered
}
