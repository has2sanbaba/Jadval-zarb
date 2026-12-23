package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.Question
import com.zarbiqo.app.domain.QuestionFormat
import com.zarbiqo.app.presentation.AnswerFeedback
import com.zarbiqo.app.presentation.AppUiState
import com.zarbiqo.app.presentation.Destination
import com.zarbiqo.app.presentation.LearningViewModel
import com.zarbiqo.app.presentation.PracticeSession
import kotlinx.coroutines.delay

@Composable
internal fun PracticeHubOrSession(
    state: AppUiState,
    viewModel: LearningViewModel,
    modifier: Modifier = Modifier,
) {
    val session = state.practiceSession
    if (session == null) {
        PracticeHubScreen(
            state = state,
            onToggleGroup = viewModel::togglePracticeGroup,
            onSelectAll = viewModel::selectAllPracticeGroups,
            onSetFormat = viewModel::setPracticeFormat,
            onStart = viewModel::startPractice,
            onStartTimed = viewModel::startTimedPractice,
            onReview = viewModel::startRecommendedReview,
            onFlashcards = viewModel::startFlashcards,
            onMemory = viewModel::startMemoryGame,
            modifier = modifier,
        )
    } else {
        PracticeSessionScreen(
            state = state,
            session = session,
            viewModel = viewModel,
            modifier = modifier,
        )
    }
}

@Composable
private fun PracticeHubScreen(
    state: AppUiState,
    onToggleGroup: (Int) -> Unit,
    onSelectAll: () -> Unit,
    onSetFormat: (QuestionFormat) -> Unit,
    onStart: () -> Unit,
    onStartTimed: () -> Unit,
    onReview: () -> Unit,
    onFlashcards: () -> Unit,
    onMemory: () -> Unit,
    modifier: Modifier,
) {
    val maxFactor = state.preferences.maxFactor
    val nowMillis = System.currentTimeMillis()
    val dueCount = state.progress.values.count { it.attempts > 0 && it.dueAtMillis <= nowMillis }
    val recordedAttempts = state.progress.values.sumOf { it.attempts }
    val recordedCorrect = state.progress.values.sumOf { it.correct }
    val timedPracticeReady = recordedAttempts >= 10 && recordedCorrect.toDouble() / recordedAttempts >= 0.8
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.practice_title),
            subtitle = stringResource(R.string.practice_subtitle),
        )

        LearningCard {
            Text(stringResource(R.string.practice_choose_groups), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.practice_group_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.practice_selected_groups, formatNumber(state, state.selectedGroups.size)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).testTag("practice_groups"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (group in 0..maxFactor) {
                    val groupDescription = stringResource(
                        if (group in state.selectedGroups) R.string.selected_group_accessibility
                        else R.string.unselected_group_accessibility,
                        formatNumber(state, group),
                    )
                    FilterChip(
                        selected = group in state.selectedGroups,
                        onClick = { onToggleGroup(group) },
                        label = { Text(formatNumber(state, group)) },
                        modifier = Modifier
                            .testTag("practice_group_$group")
                            .semantics { contentDescription = groupDescription },
                    )
                }
            }
            TextButton(onClick = onSelectAll, modifier = Modifier.testTag("practice_select_all")) {
                Text(stringResource(R.string.action_select_all))
            }
        }

        LearningCard {
            Text(stringResource(R.string.practice_choose_format), style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).testTag("practice_formats"),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                QuestionFormat.entries.forEach { format ->
                    FilterChip(
                        selected = state.practiceFormat == format,
                        onClick = { onSetFormat(format) },
                        label = { Text(stringResource(formatLabel(format))) },
                        modifier = Modifier.testTag("practice_format_${format.name.lowercase()}"),
                    )
                }
            }
        }

        PrimaryAction(
            label = stringResource(R.string.action_start_practice),
            onClick = onStart,
            modifier = Modifier.testTag("practice_start"),
        )

        LearningCard {
            Text(stringResource(R.string.timed_practice_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(if (timedPracticeReady) R.string.timed_practice_ready else R.string.timed_practice_locked),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SecondaryAction(
                label = stringResource(R.string.timed_practice_start),
                onClick = onStartTimed,
                enabled = timedPracticeReady,
                modifier = Modifier.testTag("practice_start_timed"),
            )
        }

        LearningCard {
            Text(stringResource(R.string.practice_review_due), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(if (dueCount > 0) R.string.practice_review_due_body else R.string.home_no_due),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryAction(
                label = stringResource(R.string.action_review),
                onClick = onReview,
                enabled = dueCount > 0,
                modifier = Modifier.testTag("practice_review_due"),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickPracticeCard(
                title = stringResource(R.string.practice_flashcards_title),
                description = stringResource(R.string.practice_flashcards_body),
                onClick = onFlashcards,
                modifier = Modifier.weight(1f).testTag("practice_flashcards"),
            )
            QuickPracticeCard(
                title = stringResource(R.string.practice_memory_title),
                description = stringResource(R.string.practice_memory_body),
                onClick = onMemory,
                modifier = Modifier.weight(1f).testTag("practice_memory"),
            )
        }
    }
}

@Composable
private fun QuickPracticeCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.sizeIn(minHeight = 150.dp),
        shape = ZarbiqoTokens.cardShape(LocalFriendlyPresentation.current),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun PracticeSessionRoute(
    state: AppUiState,
    viewModel: LearningViewModel,
    modifier: Modifier = Modifier,
) {
    val session = state.practiceSession
    if (session == null) {
        PageContent(modifier = modifier) {
            LearningCard {
                SectionTitle(
                    title = stringResource(R.string.diagnostic_title),
                    subtitle = stringResource(R.string.diagnostic_subtitle),
                )
                PrimaryAction(
                    label = stringResource(R.string.diagnostic_start),
                    onClick = viewModel::startDiagnostic,
                    modifier = Modifier.testTag("diagnostic_start"),
                )
                SecondaryAction(
                    label = stringResource(R.string.diagnostic_skip),
                    onClick = { viewModel.openLesson(0) },
                    modifier = Modifier.testTag("diagnostic_skip"),
                )
            }
        }
    } else {
        PracticeSessionScreen(state = state, session = session, viewModel = viewModel, modifier = modifier)
    }
}

@Composable
private fun PracticeSessionScreen(
    state: AppUiState,
    session: PracticeSession,
    viewModel: LearningViewModel,
    modifier: Modifier,
) {
    val question = session.question
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val submitTextAnswer: () -> Unit = {
        viewModel.submitTextAnswer()
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    LaunchedEffect(session.feedback) {
        if (session.feedback == AnswerFeedback.CORRECT) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }
    val isDiagnostic = session.diagnostic || state.destination == Destination.DIAGNOSTIC
    val header = if (isDiagnostic) R.string.diagnostic_title else R.string.practice_title
    val progressLabel = stringResource(
        R.string.practice_question_number,
        formatNumber(state, session.questionNumber),
        formatNumber(state, session.totalQuestions),
    )
    val correctExpected = expectedAnswer(question)

    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(if (session.completed) {
                if (isDiagnostic) R.string.practice_diagnostic_complete else R.string.practice_session_complete
            } else header),
            subtitle = if (session.completed) null else progressLabel,
        )
        if (!session.completed) {
            ProgressLine(
                progress = session.questionNumber.toFloat() / session.totalQuestions,
                label = progressLabel,
            )
            TimedPracticeTimer(state = state, session = session)
            LearningCard {
                QuestionPrompt(state = state, question = question)

                if (session.hintRevealed) {
                    Text(
                        text = explanationFor(question.fact, state),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("practice_hint"),
                    )
                }

                when (question.format) {
                    QuestionFormat.MULTIPLE_CHOICE -> {
                        Text(stringResource(R.string.practice_pick_answer), style = MaterialTheme.typography.bodyMedium)
                        question.choices.chunked(2).forEachIndexed { rowIndex, rowChoices ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                rowChoices.forEachIndexed { index, choice ->
                                    val choiceLabel = formatNumber(state, choice)
                                    Button(
                                        onClick = { viewModel.submitChoiceAnswer(choice) },
                                        enabled = session.feedback != AnswerFeedback.CORRECT,
                                        modifier = Modifier
                                            .weight(1f)
                                            .sizeIn(minHeight = 54.dp)
                                            .testTag("practice_choice_${rowIndex * 2 + index}"),
                                    ) {
                                        Text(choiceLabel, style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                                if (rowChoices.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    QuestionFormat.TRUE_FALSE -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            SecondaryAction(
                                label = stringResource(R.string.practice_statement_false),
                                onClick = { viewModel.submitTrueFalseAnswer(false) },
                                enabled = session.feedback != AnswerFeedback.CORRECT,
                                modifier = Modifier.weight(1f).testTag("practice_false"),
                            )
                            PrimaryAction(
                                label = stringResource(R.string.practice_statement_true),
                                onClick = { viewModel.submitTrueFalseAnswer(true) },
                                enabled = session.feedback != AnswerFeedback.CORRECT,
                                modifier = Modifier.weight(1f).testTag("practice_true"),
                            )
                        }
                    }
                    else -> {
                        if (session.feedback != AnswerFeedback.CORRECT) {
                            OutlinedTextField(
                                value = session.answerText,
                                onValueChange = viewModel::updateAnswerText,
                                modifier = Modifier.fillMaxWidth().testTag("practice_answer"),
                                label = { Text(stringResource(R.string.practice_answer_placeholder)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { submitTextAnswer() }),
                            )
                            PrimaryAction(
                                label = stringResource(R.string.action_done),
                                onClick = submitTextAnswer,
                                modifier = Modifier.testTag("practice_submit"),
                            )
                        }
                    }
                }

                if (session.feedback == null || session.feedback == AnswerFeedback.INVALID) {
                    SecondaryAction(
                        label = stringResource(R.string.action_show_hint),
                        onClick = viewModel::revealHint,
                        modifier = Modifier.testTag("practice_hint_button"),
                    )
                }

                when (session.feedback) {
                    AnswerFeedback.CORRECT -> {
                        Text(
                            stringResource(R.string.practice_feedback_correct),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("practice_feedback_correct"),
                        )
                        PrimaryAction(
                            label = stringResource(if (session.questionNumber < session.totalQuestions) R.string.action_next_question else R.string.action_finish),
                            onClick = viewModel::advanceQuestion,
                            modifier = Modifier.testTag("practice_next"),
                        )
                    }
                    AnswerFeedback.INCORRECT -> {
                        Text(
                            stringResource(R.string.practice_feedback_incorrect),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.testTag("practice_feedback_incorrect"),
                        )
                        Text(
                            stringResource(R.string.practice_correct_answer, formatNumber(state, correctExpected)),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            explanationFor(question.fact, state),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            SecondaryAction(
                                label = stringResource(R.string.action_try_again),
                                onClick = viewModel::retryQuestion,
                                modifier = Modifier.weight(1f).testTag("practice_retry"),
                            )
                            PrimaryAction(
                                label = stringResource(R.string.action_next_question),
                                onClick = viewModel::advanceQuestion,
                                modifier = Modifier.weight(1f).testTag("practice_skip_question"),
                            )
                        }
                    }
                    AnswerFeedback.INVALID -> Text(
                        stringResource(R.string.practice_invalid_answer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("practice_invalid"),
                    )
                    null -> Unit
                }
            }
        } else {
            LearningCard {
                Text(
                    text = if (isDiagnostic) {
                        stringResource(R.string.practice_diagnostic_summary)
                    } else {
                        stringResource(
                            R.string.practice_session_summary,
                            formatNumber(state, session.correctCount),
                            formatNumber(state, session.totalQuestions),
                        )
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (session.missedCount > 0 && !isDiagnostic) {
                    Text(
                        stringResource(R.string.practice_missed_summary, formatNumber(state, session.missedCount)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                StatValue(
                    "${formatNumber(state, if (session.totalQuestions == 0) 0 else session.correctCount * 100 / session.totalQuestions)}%",
                    stringResource(R.string.progress_accuracy),
                )
            }
            if (isDiagnostic) {
                val recommendedLevel = session.recommendedLessonLevel ?: 0
                val levelTitle = stringResource(diagnosticLevelTitle(recommendedLevel))
                LearningCard {
                    Text(
                        stringResource(R.string.diagnostic_recommendation_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        stringResource(R.string.diagnostic_recommendation_body, levelTitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrimaryAction(
                        label = stringResource(R.string.diagnostic_try_recommended_lesson),
                        onClick = { viewModel.openLesson(recommendedLevel) },
                        modifier = Modifier.testTag("diagnostic_recommended_lesson"),
                    )
                }
                SecondaryAction(
                    label = stringResource(R.string.diagnostic_explore_all_levels),
                    onClick = viewModel::openLearningPath,
                    modifier = Modifier.testTag("diagnostic_all_levels"),
                )
                SecondaryAction(
                    label = stringResource(R.string.diagnostic_retake),
                    onClick = viewModel::startDiagnostic,
                    modifier = Modifier.testTag("diagnostic_retake"),
                )
            } else {
                PrimaryAction(
                    label = stringResource(R.string.action_play_again),
                    onClick = viewModel::startPractice,
                    modifier = Modifier.testTag("practice_complete_action"),
                )
                SecondaryAction(
                    label = stringResource(R.string.action_done),
                    onClick = viewModel::openLearningPath,
                    modifier = Modifier.testTag("practice_complete_done"),
                )
            }
        }
    }
}

@Composable
private fun TimedPracticeTimer(state: AppUiState, session: PracticeSession) {
    val startedAt = session.timedStartedAtMillis ?: return
    var now by remember(startedAt) { mutableLongStateOf(System.currentTimeMillis()) }
    val endAt = startedAt + GENTLE_TIMER_MILLIS
    LaunchedEffect(startedAt, session.completed) {
        if (session.completed) return@LaunchedEffect
        while (System.currentTimeMillis() < endAt) {
            now = System.currentTimeMillis()
            delay(1_000L)
        }
        now = System.currentTimeMillis()
    }
    val remaining = (endAt - now).coerceAtLeast(0L)
    val timerLabel = if (remaining > 0L) {
        stringResource(R.string.timed_practice_countdown, formatNumber(state, ((remaining + 999L) / 1_000L).toInt()))
    } else {
        stringResource(R.string.timed_practice_finished)
    }
    LearningCard {
        Text(stringResource(R.string.timed_practice_title), style = MaterialTheme.typography.titleMedium)
        Text(
            timerLabel,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            stringResource(R.string.timed_practice_no_penalty),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("timed_practice_no_penalty"),
        )
    }
}

@Composable
private fun QuestionPrompt(state: AppUiState, question: Question) {
    when (question.format) {
        QuestionFormat.WORD_PROBLEM -> {
            val text = when (question.wordProblemKind % QuestionGeneratorCount) {
                0 -> R.string.practice_word_books
                1 -> R.string.practice_word_plants
                else -> R.string.practice_word_rounds
            }
            Text(
                stringResource(text, formatNumber(state, question.fact.first), formatNumber(state, question.fact.second)),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Start,
            )
            EquationDisplay(
                equation = equationText(state, question.fact, result = null),
                accessibilityLabel = questionAccessibility(state, question.fact),
            )
        }
        QuestionFormat.MISSING_FACTOR -> {
            val equation = if (question.missingFirstFactor) {
                stringResource(
                    R.string.equation_missing_first,
                    formatNumber(state, question.fact.second),
                    formatNumber(state, question.fact.product),
                )
            } else {
                stringResource(
                    R.string.equation_missing_second,
                    formatNumber(state, question.fact.first),
                    formatNumber(state, question.fact.product),
                )
            }
            EquationDisplay(
                equation = equation,
                accessibilityLabel = stringResource(
                    if (question.missingFirstFactor) R.string.practice_missing_first_accessibility
                    else R.string.practice_missing_second_accessibility,
                    formatNumber(state, question.fact.first),
                    formatNumber(state, question.fact.second),
                    formatNumber(state, question.fact.product),
                ),
            )
        }
        QuestionFormat.TRUE_FALSE -> {
            EquationDisplay(
                equation = stringResource(
                    R.string.equation_statement,
                    formatNumber(state, question.fact.first),
                    formatNumber(state, question.fact.second),
                    formatNumber(state, question.shownResult ?: question.fact.product),
                ),
                accessibilityLabel = stringResource(
                    R.string.practice_statement_accessibility,
                    formatNumber(state, question.fact.first),
                    formatNumber(state, question.fact.second),
                    formatNumber(state, question.shownResult ?: question.fact.product),
                ),
            )
        }
        else -> EquationDisplay(
            equation = equationText(state, question.fact, result = null),
            accessibilityLabel = questionAccessibility(state, question.fact),
        )
    }
}

@Composable
private fun questionAccessibility(state: AppUiState, fact: Fact): String = stringResource(
    R.string.practice_equation_accessibility,
    formatNumber(state, fact.first),
    formatNumber(state, fact.second),
)

private fun expectedAnswer(question: Question): Int = when (question.format) {
    QuestionFormat.MISSING_FACTOR -> if (question.missingFirstFactor) question.fact.first else question.fact.second
    else -> question.fact.product
}

private const val QuestionGeneratorCount = 3
private const val GENTLE_TIMER_MILLIS = 60_000L

@Composable
internal fun FlashcardsScreen(
    state: AppUiState,
    onReveal: () -> Unit,
    onRate: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onReturnToPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flashcard = state.flashcard
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.flashcards_title),
            subtitle = stringResource(R.string.flashcards_subtitle),
        )
        if (flashcard == null) {
            LearningCard { Text(stringResource(R.string.practice_no_facts_yet)) }
            PrimaryAction(stringResource(R.string.action_start_practice), onReturnToPractice)
        } else if (flashcard.completed) {
            LearningCard {
                Text(stringResource(R.string.flashcards_complete), style = MaterialTheme.typography.bodyLarge)
            }
            PrimaryAction(
                label = stringResource(R.string.action_play_again),
                onClick = onRestart,
                modifier = Modifier.testTag("flashcards_complete"),
            )
        } else {
            ProgressLine(
                progress = flashcard.position.toFloat() / flashcard.total,
                label = stringResource(
                    R.string.flashcards_position,
                    formatNumber(state, flashcard.position),
                    formatNumber(state, flashcard.total),
                ),
            )
            LearningCard {
                EquationDisplay(
                    equation = if (flashcard.revealed) equationText(state, flashcard.fact)
                    else equationText(state, flashcard.fact, result = null),
                    accessibilityLabel = if (flashcard.revealed) accessibleEquation(state, flashcard.fact)
                    else questionAccessibility(state, flashcard.fact),
                )
                if (flashcard.revealed) {
                    Text(
                        stringResource(R.string.practice_feedback_correct),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SecondaryAction(
                            label = stringResource(R.string.flashcards_again),
                            onClick = { onRate(false) },
                            modifier = Modifier.weight(1f).testTag("flashcard_again"),
                        )
                        PrimaryAction(
                            label = stringResource(R.string.flashcards_remembered),
                            onClick = { onRate(true) },
                            modifier = Modifier.weight(1f).testTag("flashcard_remembered"),
                        )
                    }
                } else {
                    PrimaryAction(
                        label = stringResource(R.string.flashcards_reveal),
                        onClick = onReveal,
                        modifier = Modifier.testTag("flashcard_reveal"),
                    )
                }
            }
        }
    }
}

@Composable
internal fun MemoryGameScreen(
    state: AppUiState,
    onSelectCard: (Int) -> Unit,
    onContinue: () -> Unit,
    onRestart: () -> Unit,
    onReturnToPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val game = state.memoryGame
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.memory_title),
            subtitle = stringResource(R.string.memory_subtitle),
        )
        if (game == null) {
            LearningCard { Text(stringResource(R.string.practice_no_facts_yet)) }
            PrimaryAction(stringResource(R.string.action_start_practice), onReturnToPractice)
        } else {
            LearningCard {
                Text(
                    stringResource(R.string.memory_pairs, formatNumber(state, game.matchedPairs), formatNumber(state, game.cards.size / 2)),
                    style = MaterialTheme.typography.titleMedium,
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = (
                        (maxWidth + ZarbiqoTokens.memoryGridSpacing) /
                            (ZarbiqoTokens.memoryCardMinWidth + ZarbiqoTokens.memoryGridSpacing)
                        ).toInt().coerceIn(1, ZarbiqoTokens.memoryGridMaxColumns)
                    Column(verticalArrangement = Arrangement.spacedBy(ZarbiqoTokens.memoryGridSpacing)) {
                        game.cards.chunked(columns).forEach { rowCards ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(ZarbiqoTokens.memoryGridSpacing),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                rowCards.forEach { card ->
                                    MemoryCardButton(
                                        state = state,
                                        cardId = card.id,
                                        fact = card.fact,
                                        showsEquation = card.showsEquation,
                                        faceUp = card.faceUp || card.matched,
                                        matched = card.matched,
                                        onClick = { onSelectCard(card.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(columns - rowCards.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                when {
                    game.mismatchPending -> Text(
                        stringResource(R.string.memory_not_match),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    game.matchedPairs > 0 && !game.completed -> Text(
                        stringResource(R.string.memory_match_found),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (game.mismatchPending) {
                    PrimaryAction(
                        label = stringResource(R.string.memory_continue),
                        onClick = onContinue,
                        modifier = Modifier.testTag("memory_continue"),
                    )
                }
                if (game.completed) {
                    Text(stringResource(R.string.memory_complete), style = MaterialTheme.typography.bodyLarge)
                    PrimaryAction(
                        label = stringResource(R.string.action_play_again),
                        onClick = onRestart,
                        modifier = Modifier.testTag("memory_play_again"),
                    )
                    SecondaryAction(stringResource(R.string.action_done), onReturnToPractice)
                }
            }
        }
    }
}

@Composable
private fun MemoryCardButton(
    state: AppUiState,
    cardId: Int,
    fact: Fact,
    showsEquation: Boolean,
    faceUp: Boolean,
    matched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = when {
        !faceUp -> stringResource(R.string.memory_card_hidden)
        showsEquation -> stringResource(
            R.string.memory_equation_card,
            formatNumber(state, fact.first),
            formatNumber(state, fact.second),
        )
        else -> stringResource(R.string.memory_product_card, formatNumber(state, fact.product))
    }
    Card(
        onClick = onClick,
        modifier = modifier
            .sizeIn(minHeight = ZarbiqoTokens.memoryCardMinHeight)
            .testTag("memory_card_$cardId")
            .semantics { contentDescription = label },
        enabled = !matched,
        shape = ZarbiqoTokens.cardShape(LocalFriendlyPresentation.current),
        colors = CardDefaults.cardColors(
            containerColor = if (faceUp) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = ZarbiqoTokens.memoryCardMinHeight).padding(8.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            Text(
                text = when {
                    !faceUp -> "?"
                    showsEquation -> equationText(state, fact, result = null).removeSurrounding("\u2066", "\u2069")
                    else -> formatNumber(state, fact.product)
                },
                style = when {
                    !faceUp -> MaterialTheme.typography.titleLarge
                    showsEquation -> MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr)
                    else -> MaterialTheme.typography.headlineSmall
                },
                textAlign = TextAlign.Center,
                color = if (faceUp) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun diagnosticLevelTitle(level: Int): Int = when (level.coerceIn(0, 2)) {
    0 -> R.string.level_0_title
    1 -> R.string.level_1_title
    else -> R.string.level_2_title
}

private fun formatLabel(format: QuestionFormat): Int = when (format) {
    QuestionFormat.MIXED -> R.string.format_mixed
    QuestionFormat.MULTIPLE_CHOICE -> R.string.format_multiple_choice
    QuestionFormat.DIRECT_ANSWER -> R.string.format_direct
    QuestionFormat.MISSING_FACTOR -> R.string.format_missing_factor
    QuestionFormat.TRUE_FALSE -> R.string.format_true_false
    QuestionFormat.WORD_PROBLEM -> R.string.format_word_problem
}
