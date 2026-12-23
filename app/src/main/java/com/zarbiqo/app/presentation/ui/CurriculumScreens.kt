package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.ActivityCatalog
import com.zarbiqo.app.domain.ActivityEngine
import com.zarbiqo.app.domain.ActivityTask
import com.zarbiqo.app.domain.BilingualText
import com.zarbiqo.app.domain.CurriculumCatalog
import com.zarbiqo.app.domain.IntersectionDiagonal
import com.zarbiqo.app.domain.LearningActivity
import com.zarbiqo.app.domain.LessonModel
import com.zarbiqo.app.domain.MultiplicationEngine
import com.zarbiqo.app.domain.SkillProgress
import com.zarbiqo.app.domain.SkillStatus
import com.zarbiqo.app.presentation.ActivitySession
import com.zarbiqo.app.presentation.AppUiState

@Composable
internal fun CurriculumLearningPathScreen(
    state: AppUiState,
    onOpenLesson: (Int) -> Unit,
    onOpenActivities: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.learning_path_title),
            subtitle = stringResource(R.string.curriculum_path_subtitle),
        )
        LearningCard {
            Text(stringResource(R.string.curriculum_progress_explainer), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.curriculum_mastery_rule),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        CurriculumCatalog.stages.forEach { stage ->
            val unlocked = CurriculumCatalog.stageUnlocked(stage.number, state.skills)
            val mastered = CurriculumCatalog.masteredCount(stage.number, state.skills)
            val lessonCount = stage.lessonIds.size
            LearningCard(modifier = Modifier.testTag("learning_level_${stage.number}")) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                    Text(
                        formatNumber(state, stage.number + 1),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            formatNumerals(state, stage.title.forLanguage(state.preferences.languageCode)),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            formatNumerals(state, stage.objective.forLanguage(state.preferences.languageCode)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                ProgressLine(
                    progress = mastered.toFloat() / lessonCount.coerceAtLeast(1),
                    label = stringResource(
                        R.string.curriculum_stage_progress,
                        formatNumber(state, mastered),
                        formatNumber(state, lessonCount),
                    ),
                )
                Text(
                    stringResource(if (unlocked) R.string.curriculum_stage_open else R.string.curriculum_stage_locked),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PrimaryAction(
                    label = stringResource(if (unlocked) R.string.lesson_open else R.string.curriculum_stage_locked_button),
                    onClick = { onOpenLesson(stage.number) },
                    enabled = unlocked,
                    modifier = Modifier.testTag("lesson_start_${stage.number}"),
                )
            }
        }
        PrimaryAction(
            label = stringResource(R.string.activities_open_library),
            onClick = onOpenActivities,
            modifier = Modifier.testTag("learning_path_activities"),
        )
    }
}

@Composable
internal fun CurriculumLessonScreen(
    state: AppUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenActivities: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stage = state.lessonLevel.coerceIn(CurriculumCatalog.stages.indices)
    val step = state.lessonStep.coerceIn(0, CurriculumCatalog.LESSONS_PER_STAGE - 1)
    val lesson = CurriculumCatalog.lesson(stage, step)
    val progress = state.skills[lesson.id]
    val stageTitle = CurriculumCatalog.stages[stage].title.forLanguage(state.preferences.languageCode)

    PageContent(modifier = modifier) {
        SectionTitle(
            title = formatNumerals(state, lesson.title.forLanguage(state.preferences.languageCode)),
            modifier = Modifier.testTag("lesson_step_$step"),
            subtitle = stringResource(
                R.string.curriculum_lesson_step,
                formatNumber(state, stage + 1),
                formatNumerals(state, stageTitle),
                formatNumber(state, step + 1),
                formatNumber(state, CurriculumCatalog.LESSONS_PER_STAGE),
            ),
        )
        ProgressLine(
            progress = (step + 1).toFloat() / CurriculumCatalog.LESSONS_PER_STAGE,
            label = stringResource(R.string.curriculum_skill_objective),
        )
        LearningCard {
            Text(stringResource(R.string.curriculum_objective), style = MaterialTheme.typography.titleMedium)
            Text(
                formatNumerals(state, lesson.objective.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(R.string.curriculum_concept), style = MaterialTheme.typography.titleMedium)
            Text(
                formatNumerals(state, lesson.explanation.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyLarge,
            )
            EquationDisplay(
                equation = formatNumerals(state, lesson.workedExample.forLanguage(state.preferences.languageCode)),
                accessibilityLabel = formatNumerals(state, lesson.workedExample.forLanguage(state.preferences.languageCode)),
            )
            Text(stringResource(R.string.curriculum_connects), style = MaterialTheme.typography.titleSmall)
            Text(
                formatNumerals(state, lesson.connectsTo.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SkillStatusCardText(state = state, skillId = lesson.id, progress = progress)
        }
        LearningCard {
            Text(stringResource(R.string.curriculum_misconception_title), style = MaterialTheme.typography.titleMedium)
            Text(
                formatNumerals(state, lesson.commonMistake.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Text(stringResource(R.string.curriculum_correction_title), style = MaterialTheme.typography.titleMedium)
            Text(
                formatNumerals(state, lesson.correction.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (lesson.optionalExtension) {
                Text(
                    stringResource(R.string.activity_optional_notice),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryAction(
                label = stringResource(R.string.action_previous),
                onClick = onPrevious,
                enabled = step > 0,
                modifier = Modifier.weight(1f).testTag("lesson_previous"),
            )
            PrimaryAction(
                label = stringResource(if (step < CurriculumCatalog.LESSONS_PER_STAGE - 1) R.string.action_next else R.string.lesson_practice_this),
                onClick = if (step < CurriculumCatalog.LESSONS_PER_STAGE - 1) onNext else onOpenActivity,
                modifier = Modifier.weight(1f).testTag("lesson_next"),
            )
        }
        SecondaryAction(
            label = stringResource(R.string.activities_open_library),
            onClick = onOpenActivities,
            modifier = Modifier.testTag("lesson_activity"),
        )
    }
}

@Composable
internal fun ActivityHubScreen(
    state: AppUiState,
    onOpenActivity: (String) -> Unit,
    onReviewSkills: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = System.currentTimeMillis()
    val dueSkills = state.skills.filter { (id, progress) ->
        val lesson = CurriculumCatalog.lessons.firstOrNull { it.id == id }
        lesson != null && CurriculumCatalog.stageUnlocked(lesson.stage, state.skills) &&
            progress.attempts > 0 && progress.dueAtMillis <= now
    }.size
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.activities_title),
            subtitle = stringResource(R.string.activities_subtitle),
        )
        LearningCard {
            Text(stringResource(R.string.curriculum_mastery_rule), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.curriculum_review_rule),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryAction(
                label = stringResource(R.string.activities_review_due, formatNumber(state, dueSkills)),
                onClick = onReviewSkills,
                enabled = dueSkills > 0,
                modifier = Modifier.testTag("activities_review_due"),
            )
        }
        CurriculumCatalog.stages.forEach { stage ->
            val stageActivities = ActivityCatalog.activities.filter { activity ->
                CurriculumCatalog.lessons.first { it.id == activity.lessonId }.stage == stage.number
            }
            LearningCard {
                Text(
                    formatNumerals(state, stage.title.forLanguage(state.preferences.languageCode)),
                    style = MaterialTheme.typography.titleLarge,
                )
                stageActivities.forEach { activity ->
                    ActivityCard(
                        state = state,
                        activity = activity,
                        onOpen = { onOpenActivity(activity.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(
    state: AppUiState,
    activity: LearningActivity,
    onOpen: () -> Unit,
) {
    val lesson = CurriculumCatalog.lessons.first { it.id == activity.lessonId }
    val unlocked = CurriculumCatalog.stageUnlocked(lesson.stage, state.skills)
    val skill = state.skills[activity.lessonId]
    LearningCard(modifier = Modifier.testTag("activity_${activity.id}")) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                formatNumerals(state, activity.title.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            if (activity.optionalExtension) {
                Text(stringResource(R.string.activity_optional_badge), style = MaterialTheme.typography.labelMedium)
            }
        }
        Text(
            formatNumerals(state, activity.objective.forLanguage(state.preferences.languageCode)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SkillStatusCardText(state = state, skillId = activity.lessonId, progress = skill)
        SecondaryAction(
            label = stringResource(if (unlocked) R.string.activity_start else R.string.curriculum_stage_locked_button),
            onClick = onOpen,
            enabled = unlocked,
            modifier = Modifier.testTag("activity_start_${activity.id}"),
        )
    }
}

@Composable
internal fun LearningActivityScreen(
    state: AppUiState,
    session: ActivitySession?,
    onHint: () -> Unit,
    onAnswer: (Long) -> Unit,
    onAdvance: () -> Unit,
    onBackToActivities: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (session == null) {
        PageContent(modifier = modifier) {
            LearningCard { Text(stringResource(R.string.activities_no_session)) }
            PrimaryAction(stringResource(R.string.activities_open_library), onBackToActivities)
        }
        return
    }
    val activity = ActivityCatalog.get(session.activityId)
    if (activity == null) {
        PageContent(modifier = modifier) {
            LearningCard { Text(stringResource(R.string.activities_no_session)) }
            PrimaryAction(stringResource(R.string.activities_open_library), onBackToActivities)
        }
        return
    }
    val lesson = CurriculumCatalog.lessons.first { it.id == activity.lessonId }
    val task = ActivityEngine.task(activity.id, session.taskIndex)
    val total = activity.challenges.size
    val progress = state.skills[activity.lessonId]

    PageContent(modifier = modifier) {
        SectionTitle(
            title = formatNumerals(state, activity.title.forLanguage(state.preferences.languageCode)),
            subtitle = stringResource(
                R.string.activity_task_number,
                formatNumber(state, session.taskIndex + 1),
                formatNumber(state, total),
            ),
        )
        if (!session.completed) {
            ProgressLine(
                progress = (session.taskIndex + 1).toFloat() / total,
                label = stringResource(R.string.activity_progress_label),
            )
            LearningCard {
                Text(
                    formatNumerals(state, task.prompt.forLanguage(state.preferences.languageCode)),
                    style = MaterialTheme.typography.titleLarge,
                )
                EquationDisplay(
                    equation = "${formatNumber(state, task.challenge.first)} × ${formatNumber(state, task.challenge.second)} = ?",
                    accessibilityLabel = stringResource(
                        R.string.practice_equation_accessibility,
                        formatNumber(state, task.challenge.first),
                        formatNumber(state, task.challenge.second),
                    ),
                )
            }
            ActivityModelVisual(state = state, task = task, taskIndex = session.taskIndex)
            LearningCard {
                if (session.hintRevealed) {
                    Text(
                        formatNumerals(state, task.hint.forLanguage(state.preferences.languageCode)),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("activity_hint"),
                    )
                }
                Text(stringResource(R.string.activity_choose_answer), style = MaterialTheme.typography.titleMedium)
                task.choices.forEachIndexed { index, choice ->
                    val selected = session.selectedAnswer == choice
                    val isCorrectChoice = choice == task.correctAnswer
                    val answered = session.selectedAnswer != null
                    val containerColor = when {
                        answered && isCorrectChoice -> MaterialTheme.colorScheme.primaryContainer
                        answered && selected && session.wasCorrect != true -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                    val contentColor = when {
                        answered && isCorrectChoice -> MaterialTheme.colorScheme.onPrimaryContainer
                        answered && selected && session.wasCorrect != true -> MaterialTheme.colorScheme.onErrorContainer
                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Button(
                        onClick = { onAnswer(choice) },
                        enabled = !answered,
                        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 52.dp)
                            .testTag("activity_answer_${index}_${task.activity.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = containerColor,
                            contentColor = contentColor,
                            disabledContainerColor = containerColor,
                            disabledContentColor = contentColor,
                        ),
                    ) {
                        Text(formatNumberLong(state, choice), style = MaterialTheme.typography.titleLarge)
                    }
                }
                if (session.selectedAnswer == null) {
                    TextButton(onClick = onHint, modifier = Modifier.testTag("activity_hint_button")) {
                        Text(stringResource(R.string.action_show_hint))
                    }
                } else {
                    Text(
                        stringResource(
                            if (session.wasCorrect == true) {
                                if (session.hintUsed) R.string.activity_feedback_correct_hint else R.string.activity_feedback_correct
                            } else R.string.activity_feedback_incorrect
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (session.wasCorrect == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("activity_feedback"),
                    )
                    if (session.wasCorrect != true) {
                        Text(
                            stringResource(R.string.practice_correct_answer, formatNumberLong(state, task.correctAnswer)),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            formatNumerals(state, task.solution.forLanguage(state.preferences.languageCode)),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            stringResource(R.string.curriculum_misconception_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            formatNumerals(state, lesson.commonMistake.forLanguage(state.preferences.languageCode)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            formatNumerals(state, lesson.correction.forLanguage(state.preferences.languageCode)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PrimaryAction(
                        label = stringResource(if (session.taskIndex + 1 < total) R.string.action_next_question else R.string.action_finish),
                        onClick = onAdvance,
                        modifier = Modifier.testTag("activity_next"),
                    )
                }
            }
        } else {
            LearningCard {
                Text(stringResource(R.string.activity_complete_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(
                        R.string.activity_complete_summary,
                        formatNumber(state, session.correctCount),
                        formatNumber(state, total),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    stringResource(R.string.activity_mastery_reminder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SkillStatusCardText(state = state, skillId = activity.lessonId, progress = progress)
                PrimaryAction(
                    label = stringResource(R.string.activities_open_library),
                    onClick = onBackToActivities,
                    modifier = Modifier.testTag("activity_complete_library"),
                )
                SecondaryAction(
                    label = stringResource(R.string.activity_try_again),
                    onClick = onRestart,
                    modifier = Modifier.testTag("activity_complete_again"),
                )
            }
        }
    }
}

@Composable
private fun SkillStatusCardText(state: AppUiState, skillId: String, progress: SkillProgress?) {
    val now = System.currentTimeMillis()
    val status = progress?.status(now) ?: SkillStatus.NEW
    val statusResource = when (status) {
        SkillStatus.NEW -> R.string.state_new
        SkillStatus.LEARNING -> R.string.state_learning
        SkillStatus.PRACTICING -> R.string.state_practicing
        SkillStatus.NEEDS_REVIEW -> R.string.state_needs_review
        SkillStatus.MASTERED -> R.string.state_mastered
    }
    val attempts = progress?.attempts ?: 0
    val accuracy = progress?.accuracyPercent ?: 0
    val skillName = CurriculumCatalog.lessons.firstOrNull { it.id == skillId }
        ?.title?.forLanguage(state.preferences.languageCode).orEmpty()
    Text(
        stringResource(R.string.activity_skill_label, formatNumerals(state, skillName)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        stringResource(R.string.activity_skill_status, stringResource(statusResource)),
        style = MaterialTheme.typography.labelLarge,
        color = if (status == SkillStatus.MASTERED) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
    )
    Text(
        stringResource(R.string.activity_skill_attempts, formatNumber(state, attempts), formatNumber(state, accuracy)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (progress != null && progress.dueAtMillis <= now && progress.attempts > 0) {
        Text(stringResource(R.string.activity_skill_due), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ActivityModelVisual(state: AppUiState, task: ActivityTask, taskIndex: Int) {
    val a = task.challenge.first
    val b = task.challenge.second
    LearningCard {
        Text(stringResource(R.string.activity_model_title), style = MaterialTheme.typography.titleMedium)
        when (task.activity.model) {
            LessonModel.EQUAL_GROUPS -> EqualGroupsBuilder(state, task, taskIndex)
            LessonModel.ARRAY_COMMUTATIVE, LessonModel.AREA_GRID -> ArrayArchitect(state, task, taskIndex)
            LessonModel.NUMBER_LINE -> NumberLineExplorer(state, task, taskIndex)
            LessonModel.DOUBLING -> DoublingMachine(state, task, taskIndex)
            LessonModel.NINE_METHODS -> if (task.activity.id == "finger-nine-challenge") {
                FingerNineVisual(state, b)
            } else {
                NinePatternVisual(state, b)
            }
            LessonModel.ELEVEN_CARRY -> ElevenBuilderVisual(state, a)
            LessonModel.DISTRIBUTIVE, LessonModel.PARTIAL_PRODUCTS -> PartialProductsVisual(state, task)
            LessonModel.COMPENSATION -> CompensationVisual(state, task)
            LessonModel.AREA_BOX -> AreaBoxVisual(state, task)
            LessonModel.STANDARD_ALGORITHM -> StandardAlgorithmVisual(state, task)
            LessonModel.STANDARD_AND_INTERSECTION -> IntersectionVisual(state, task)
            LessonModel.REAL_LIFE -> Text(
                formatNumerals(state, task.prompt.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyLarge,
            )
            LessonModel.ZERO_ONE -> EquationDisplay(
                "${formatNumber(state, a)} × ${formatNumber(state, b)} = ${formatNumberLong(state, task.correctAnswer)}",
            )
            LessonModel.FIVE_FROM_TEN -> EquationDisplay(
                "${formatNumber(state, a)} × ${formatNumber(state, 10)} ÷ ${formatNumber(state, 2)} = ${formatNumberLong(state, task.correctAnswer)}",
            )
            LessonModel.PLACE_VALUE_TEN -> Text(
                stringResource(
                    R.string.activity_place_value_tens,
                    formatNumber(state, a),
                    formatNumber(state, a),
                    formatNumberLong(state, task.correctAnswer),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            LessonModel.DOUBLE_TWICE -> DoublingMachine(state, task, taskIndex)
            LessonModel.TRIPLE_DOUBLING -> DoublingMachine(state, task, taskIndex)
            LessonModel.BUILD_FROM_FACTS -> EquationDisplay(
                "${formatNumber(state, a)} × ${formatNumber(state, b)} = ${formatNumber(state, a - 1)} × ${formatNumber(state, b)} + ${formatNumber(state, b)}",
            )
            LessonModel.TWELVE_DECOMPOSE -> EquationDisplay(
                "${formatNumber(state, 12)} × ${formatNumber(state, b)} = ${formatNumber(state, 10)} × ${formatNumber(state, b)} + ${formatNumber(state, 2)} × ${formatNumber(state, b)}",
            )
            LessonModel.PLACE_VALUE_HUNDRED -> {
                val hundredsPerGroup = b / 100
                val totalHundreds = MultiplicationEngine.wholeNumberProduct(a, hundredsPerGroup)
                Text(
                    stringResource(
                        R.string.activity_hundred_groups,
                        formatNumber(state, a),
                        formatNumber(state, hundredsPerGroup),
                        formatNumberLong(state, totalHundreds),
                        formatNumberLong(state, task.correctAnswer),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.testTag("activity_hundred_groups"),
                )
                EquationDisplay(
                    "${formatNumber(state, a)} × ${formatNumber(state, b)} = " +
                        "${formatNumber(state, a)} × ${formatNumber(state, hundredsPerGroup)} × ${formatNumber(state, 100)} = " +
                        "${formatNumberLong(state, totalHundreds)} × ${formatNumber(state, 100)} = ${formatNumberLong(state, task.correctAnswer)}",
                )
            }
            LessonModel.FACT_FAMILY -> EquationDisplay(
                "${formatNumber(state, a)} × ${formatNumber(state, b)} = ${formatNumberLong(state, task.correctAnswer)}; " +
                    "${formatNumberLong(state, task.correctAnswer)} ÷ ${formatNumber(state, a)} = ${formatNumber(state, b)}",
            )
            LessonModel.STRATEGY_CHOICE -> StrategyChoiceVisual(state, task, taskIndex)
            LessonModel.SPACED_REVIEW -> SpacedReviewVisual(state, task)
        }
    }
}

private data class StrategyFactorSplit(
    val splitsFirstFactor: Boolean,
    val parts: List<Int>,
)

@Composable
private fun StrategyChoiceVisual(state: AppUiState, task: ActivityTask, taskIndex: Int) {
    var selectedStrategy by rememberSaveable(task.activity.id, taskIndex) { mutableIntStateOf(0) }
    val splitLabel = stringResource(R.string.activity_strategy_split)
    val compensationLabel = stringResource(R.string.activity_strategy_compensation)
    Text(stringResource(R.string.activity_strategy_choose), style = MaterialTheme.typography.bodyMedium)
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedStrategy == 0,
            onClick = { selectedStrategy = 0 },
            label = { Text(splitLabel) },
            modifier = Modifier.testTag("strategy_choice_split"),
        )
        FilterChip(
            selected = selectedStrategy == 1,
            onClick = { selectedStrategy = 1 },
            label = { Text(compensationLabel) },
            modifier = Modifier.testTag("strategy_choice_compensation"),
        )
    }

    val first = task.challenge.first
    val second = task.challenge.second
    if (selectedStrategy == 0) {
        val split = strategyFactorSplit(first, second)
        val otherFactor = if (split.splitsFirstFactor) second else first
        val parts = split.parts.joinToString(" + ") { formatNumber(state, it) }
        val products = split.parts.joinToString(" + ") { part ->
            val left = if (split.splitsFirstFactor) part else first
            val right = if (split.splitsFirstFactor) second else part
            formatNumberLong(state, MultiplicationEngine.wholeNumberProduct(left, right))
        }
        val expandedFactor = if (split.splitsFirstFactor) {
            "($parts) × ${formatNumber(state, otherFactor)}"
        } else {
            "${formatNumber(state, otherFactor)} × ($parts)"
        }
        EquationDisplay(
            "${formatNumber(state, first)} × ${formatNumber(state, second)} = $expandedFactor = $products = ${formatNumberLong(state, task.correctAnswer)}",
            modifier = Modifier.testTag("strategy_choice_equation"),
        )
        Text(
            stringResource(R.string.activity_strategy_split_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        val friendly = ((first + 5) / 10) * 10
        val trace = MultiplicationEngine.compensate(first, second, friendly)
        val correctionSymbol = if (trace.correction >= 0L) "+" else "−"
        val correctionAmount = if (trace.correction >= 0L) trace.correction else -trace.correction
        EquationDisplay(
            "${formatNumber(state, friendly)} × ${formatNumber(state, second)} $correctionSymbol ${formatNumberLong(state, correctionAmount)} = ${formatNumberLong(state, trace.result)}",
            modifier = Modifier.testTag("strategy_choice_equation"),
        )
        Text(
            stringResource(R.string.activity_compensation_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun strategyFactorSplit(first: Int, second: Int): StrategyFactorSplit {
    val firstParts = MultiplicationEngine.placeValueParts(first)
    val secondParts = MultiplicationEngine.placeValueParts(second)
    val splitFirst = when {
        firstParts.size > 1 -> true
        secondParts.size > 1 -> false
        first >= 4 -> true
        second >= 4 -> false
        first > 1 -> true
        else -> false
    }
    val factor = if (splitFirst) first else second
    val placeParts = if (splitFirst) firstParts else secondParts
    val parts = if (placeParts.size > 1) placeParts else when {
        factor >= 4 -> listOf(factor - 2, 2)
        factor >= 2 -> listOf(factor - 1, 1)
        else -> listOf(factor)
    }
    return StrategyFactorSplit(splitFirst, parts)
}

@Composable
private fun SpacedReviewVisual(state: AppUiState, task: ActivityTask) {
    val now = System.currentTimeMillis()
    val dueSkills = CurriculumCatalog.lessons.count { lesson ->
        CurriculumCatalog.stageUnlocked(lesson.stage, state.skills) &&
            state.skills[lesson.id]?.let { it.attempts > 0 && it.dueAtMillis <= now } == true
    }
    Text(
        formatNumerals(state, task.hint.forLanguage(state.preferences.languageCode)),
        style = MaterialTheme.typography.bodyLarge,
    )
    Text(
        stringResource(R.string.activity_spaced_review_tip, formatNumber(state, dueSkills)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    EquationDisplay(
        "${formatNumber(state, task.challenge.first)} × ${formatNumber(state, task.challenge.second)} = ?",
    )
}

@Composable
private fun EqualGroupsBuilder(state: AppUiState, task: ActivityTask, taskIndex: Int) {
    val maxGroups = task.challenge.first
    val maxItems = task.challenge.second
    var groups by rememberSaveable(task.activity.id, taskIndex) { mutableIntStateOf(0) }
    var items by rememberSaveable(task.activity.id, taskIndex) { mutableIntStateOf(0) }
    CounterControl(
        state = state,
        label = stringResource(R.string.activity_groups_label),
        value = groups,
        maximum = maxGroups,
        tagPrefix = "activity_groups",
        onDecrement = { groups = (groups - 1).coerceAtLeast(0) },
        onIncrement = { groups = (groups + 1).coerceAtMost(maxGroups) },
    )
    CounterControl(
        state = state,
        label = stringResource(R.string.activity_items_per_group),
        value = items,
        maximum = maxItems,
        tagPrefix = "activity_items",
        onDecrement = { items = (items - 1).coerceAtLeast(0) },
        onIncrement = { items = (items + 1).coerceAtMost(maxItems) },
    )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(groups) {
            Column(
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(items) {
                    Box(Modifier.size(11.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                }
            }
        }
    }
    Text(
        stringResource(R.string.activity_builder_total, formatNumber(state, groups), formatNumber(state, items), formatNumber(state, groups * items)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun CounterControl(
    state: AppUiState,
    label: String,
    value: Int,
    maximum: Int,
    tagPrefix: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val decreaseLabel = stringResource(R.string.activity_decrease, label)
    val increaseLabel = stringResource(R.string.activity_increase, label)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = onDecrement,
            enabled = value > 0,
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = decreaseLabel }
                .testTag("${tagPrefix}_decrease"),
        ) {
            Text("−", fontSize = 20.sp)
        }
        Text(formatNumber(state, value), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 12.dp))
        OutlinedButton(
            onClick = onIncrement,
            enabled = value < maximum,
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = increaseLabel }
                .testTag("${tagPrefix}_increase"),
        ) {
            Text("+", fontSize = 20.sp)
        }
    }
}

@Composable
private fun ArrayArchitect(state: AppUiState, task: ActivityTask, taskIndex: Int) {
    var turned by rememberSaveable(task.activity.id, taskIndex) { mutableStateOf(false) }
    val rows = if (turned) task.challenge.second else task.challenge.first
    val columns = if (turned) task.challenge.first else task.challenge.second
    Text(
        stringResource(R.string.activity_array_caption, formatNumber(state, rows), formatNumber(state, columns)),
        style = MaterialTheme.typography.bodyMedium,
    )
    Column(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(columns) {
                    Box(
                        Modifier.size(22.dp).clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    )
                }
            }
        }
    }
    TextButton(onClick = { turned = !turned }, modifier = Modifier.testTag("array_rotate")) {
        Text(stringResource(R.string.activity_turn_array))
    }
    Text(
        stringResource(R.string.activity_array_total, formatNumberLong(state, task.correctAnswer)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun NumberLineExplorer(state: AppUiState, task: ActivityTask, taskIndex: Int) {
    var jumpsTaken by rememberSaveable(task.activity.id, taskIndex) { mutableIntStateOf(0) }
    val targetJumps = task.challenge.first
    val positions = MultiplicationEngine.numberLine(task.challenge.second, jumpsTaken)
    Text(
        stringResource(R.string.activity_number_line_caption, formatNumber(state, jumpsTaken), formatNumber(state, targetJumps)),
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        positions.forEachIndexed { index, point ->
            Text(
                formatNumber(state, point),
                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer).padding(10.dp),
                style = MaterialTheme.typography.labelLarge,
            )
            if (index < positions.lastIndex) Text("→", color = MaterialTheme.colorScheme.primary)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = { jumpsTaken = (jumpsTaken + 1).coerceAtMost(targetJumps) },
            enabled = jumpsTaken < targetJumps,
            modifier = Modifier.weight(1f),
        ) { Text(stringResource(R.string.activity_next_jump)) }
        TextButton(onClick = { jumpsTaken = 0 }, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.activity_reset_jumps))
        }
    }
}

@Composable
private fun DoublingMachine(state: AppUiState, task: ActivityTask, taskIndex: Int) {
    val doubles = when (task.challenge.second) { 8 -> 3; 4 -> 2; else -> 1 }
    var stepsShown by rememberSaveable(task.activity.id, taskIndex) { mutableIntStateOf(0) }
    val chain = MultiplicationEngine.doublingChain(task.challenge.first.toLong(), stepsShown)
    Text(
        stringResource(R.string.activity_doubling_steps, formatNumber(state, stepsShown), formatNumber(state, doubles)),
        style = MaterialTheme.typography.bodyMedium,
    )
    EquationDisplay(equation = chain.joinToString(" → ") { formatNumberLong(state, it) })
    OutlinedButton(
        onClick = { stepsShown = (stepsShown + 1).coerceAtMost(doubles) },
        enabled = stepsShown < doubles,
        modifier = Modifier.fillMaxWidth().testTag("doubling_step"),
    ) { Text(stringResource(R.string.activity_double_next)) }
}

@Composable
private fun FingerNineVisual(state: AppUiState, multiplier: Int) {
    val trace = ActivityEngine.fingerNine(multiplier)
    Text(stringResource(R.string.activity_finger_hint), style = MaterialTheme.typography.bodyMedium)
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(10) { index ->
            val fingerNumber = index + 1
            val folded = fingerNumber == trace.foldedFinger
            val accessibilityLabel = stringResource(
                if (folded) R.string.activity_folded_finger else R.string.activity_open_finger,
                formatNumber(state, fingerNumber),
            )
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape)
                    .background(if (folded) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer)
                    .semantics { contentDescription = accessibilityLabel },
                contentAlignment = Alignment.Center,
            ) {
                Text(formatNumber(state, fingerNumber), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    Text(
        stringResource(
            R.string.activity_fingers_formula,
            formatNumber(state, trace.fingersToLeft),
            formatNumber(state, trace.fingersToRight),
            formatNumber(state, trace.result),
        ),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun NinePatternVisual(state: AppUiState, multiplier: Int) {
    Text(stringResource(R.string.activity_nine_pattern_limit), style = MaterialTheme.typography.bodySmall)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        (1..9).forEach { n ->
            val pattern = ActivityEngine.nineDigitPattern(n)
            Text(
                text = "${if (n == multiplier) "▶ " else "  "}${formatNumber(state, n)} × 9 = ${formatNumber(state, pattern.displayedProduct)}   ${formatNumber(state, pattern.tensDigit)} + ${formatNumber(state, pattern.onesDigit)} = ${formatNumber(state, pattern.sumOfDigits)}",
                style = MaterialTheme.typography.bodySmall,
                color = if (n == multiplier) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ElevenBuilderVisual(state: AppUiState, number: Int) {
    val trace = MultiplicationEngine.multiplyByEleven(number)
    Text(stringResource(R.string.activity_eleven_carry_note), style = MaterialTheme.typography.bodyMedium)
    EquationDisplay(
        equation = "${formatNumber(state, trace.leftDigit)} | ${formatNumber(state, trace.digitSum)} | ${formatNumber(state, number % 10)}",
    )
    Text(
        stringResource(
            R.string.activity_eleven_trace,
            formatNumber(state, trace.digitSum),
            formatNumber(state, trace.middleDigit),
            formatNumber(state, trace.carry),
            formatNumber(state, trace.result),
        ),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun PartialProductsVisual(state: AppUiState, task: ActivityTask) {
    val terms = MultiplicationEngine.partialProducts(task.challenge.first, task.challenge.second)
    terms.forEach { term ->
        EquationDisplay(
            equation = "${formatNumber(state, term.firstPart)} × ${formatNumber(state, term.secondPart)} = ${formatNumberLong(state, term.product)}",
        )
    }
    Text(
        stringResource(R.string.activity_partial_total, formatNumberLong(state, task.correctAnswer)),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun CompensationVisual(state: AppUiState, task: ActivityTask) {
    val friendly = ((task.challenge.first + 5) / 10) * 10
    val trace = MultiplicationEngine.compensate(task.challenge.first, task.challenge.second, friendly)
    val correctionSymbol = if (trace.correction >= 0L) "+" else "−"
    val correctionAmount = if (trace.correction >= 0L) trace.correction else -trace.correction
    EquationDisplay(
        equation = "${formatNumber(state, friendly)} × ${formatNumber(state, task.challenge.second)} $correctionSymbol ${formatNumberLong(state, correctionAmount)} = ${formatNumberLong(state, trace.result)}",
    )
    Text(stringResource(R.string.activity_compensation_note), style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun AreaBoxVisual(state: AppUiState, task: ActivityTask) {
    val terms = MultiplicationEngine.partialProducts(task.challenge.first, task.challenge.second)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        terms.take(2).forEachIndexed { index, term ->
            PartialProductBox(state, term.firstPart, term.secondPart, term.product, index, Modifier.weight(1f))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        terms.drop(2).forEachIndexed { index, term ->
            PartialProductBox(state, term.firstPart, term.secondPart, term.product, index + 2, Modifier.weight(1f))
        }
    }
    Text(stringResource(R.string.activity_area_box_note), style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun PartialProductBox(
    state: AppUiState,
    first: Int,
    second: Int,
    product: Long,
    index: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.activity_box_number, formatNumber(state, index + 1)), style = MaterialTheme.typography.labelSmall)
        Text("${formatNumber(state, first)} × ${formatNumber(state, second)}", style = MaterialTheme.typography.bodySmall)
        Text(formatNumberLong(state, product), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun StandardAlgorithmVisual(state: AppUiState, task: ActivityTask) {
    val trace = MultiplicationEngine.writtenMultiplication(task.challenge.first, task.challenge.second)
    Text(stringResource(R.string.activity_written_algorithm_note), style = MaterialTheme.typography.bodyMedium)
    trace.rows.forEach { row ->
        Text(
            stringResource(
                R.string.activity_written_row,
                formatNumber(state, row.digit),
                formatNumber(state, row.placeValue),
                formatNumberLong(state, row.partialProduct),
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    EquationDisplay(
        equation = trace.rows.joinToString(" + ") { formatNumberLong(state, it.partialProduct) } +
            " = ${formatNumberLong(state, trace.result)}",
    )
}

@Composable
private fun IntersectionVisual(state: AppUiState, task: ActivityTask) {
    val trace = MultiplicationEngine.lineIntersection(task.challenge.first, task.challenge.second)
    Text(stringResource(R.string.activity_intersection_limitation), style = MaterialTheme.typography.bodySmall)
    trace.diagonals.forEach { diagonal ->
        IntersectionDiagonalRow(state, diagonal)
    }
    Text(
        stringResource(R.string.activity_intersection_total, formatNumber(state, trace.result)),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun IntersectionDiagonalRow(state: AppUiState, diagonal: IntersectionDiagonal) {
    LearningCard(modifier = Modifier.testTag("intersection_place_${diagonal.place}")) {
        Text(
            stringResource(R.string.activity_diagonal_place, formatNumber(state, diagonal.place)),
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            stringResource(
                R.string.activity_diagonal_work,
                formatNumber(state, diagonal.intersections),
                formatNumber(state, diagonal.incomingCarry),
                formatNumber(state, diagonal.total),
                formatNumber(state, diagonal.digit),
                formatNumber(state, diagonal.outgoingCarry),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
