package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.LearningStatus
import com.zarbiqo.app.presentation.AppUiState

private val LEVEL_TITLE_IDS = listOf(
    R.string.level_0_title,
    R.string.level_1_title,
    R.string.level_2_title,
    R.string.level_3_title,
    R.string.level_4_title,
    R.string.level_5_title,
)
private val LEVEL_DESCRIPTION_IDS = listOf(
    R.string.level_0_description,
    R.string.level_1_description,
    R.string.level_2_description,
    R.string.level_3_description,
    R.string.level_4_description,
    R.string.level_5_description,
)
private val LESSON_STEP_TITLE_IDS = listOf(
    R.string.lesson_concept_title,
    R.string.lesson_groups_title,
    R.string.lesson_strategy_title,
    R.string.lesson_array_title,
)

@Composable
internal fun WelcomeScreen(
    state: AppUiState,
    onLanguageSelected: (String) -> Unit,
    onStyleSelected: (com.zarbiqo.app.domain.PresentationStyle) -> Unit,
    onBegin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PageContent(modifier = modifier) {
        LearningCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.zarbiqo_mark),
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        stringResource(R.string.brand_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.brand_descriptor),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(stringResource(R.string.home_welcome), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.home_welcome_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(R.string.welcome_flexible), style = MaterialTheme.typography.titleMedium)
        }

        LearningCard {
            Text(stringResource(R.string.welcome_choose_language), style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.preferences.languageCode == "en",
                    onClick = { onLanguageSelected("en") },
                    label = { Text(stringResource(R.string.settings_english)) },
                    modifier = Modifier.testTag("welcome_language_en"),
                )
                FilterChip(
                    selected = state.preferences.languageCode == "fa",
                    onClick = { onLanguageSelected("fa") },
                    label = { Text(stringResource(R.string.settings_persian)) },
                    modifier = Modifier.testTag("welcome_language_fa"),
                )
            }
        }

        LearningCard {
            Text(stringResource(R.string.welcome_style_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.welcome_style_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.preferences.presentationStyle == com.zarbiqo.app.domain.PresentationStyle.FOCUSED,
                    onClick = { onStyleSelected(com.zarbiqo.app.domain.PresentationStyle.FOCUSED) },
                    label = { Text(stringResource(R.string.settings_style_focused)) },
                )
                FilterChip(
                    selected = state.preferences.presentationStyle == com.zarbiqo.app.domain.PresentationStyle.FRIENDLY,
                    onClick = { onStyleSelected(com.zarbiqo.app.domain.PresentationStyle.FRIENDLY) },
                    label = { Text(stringResource(R.string.settings_style_friendly)) },
                )
            }
        }
        PrimaryAction(
            label = stringResource(R.string.welcome_begin),
            onClick = onBegin,
            modifier = Modifier.testTag("welcome_begin"),
        )
    }
}

@Composable
internal fun LearningPathScreen(
    state: AppUiState,
    onOpenLesson: (Int) -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.learning_path_title),
            subtitle = stringResource(R.string.learning_path_subtitle),
        )
        LEVEL_TITLE_IDS.indices.forEach { level ->
            LearningCard(
                modifier = Modifier
                    .testTag("learning_level_$level")
                    .clickable(role = Role.Button) { onOpenLesson(level) },
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                    Text(
                        formatNumber(state, level),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(stringResource(LEVEL_TITLE_IDS[level]), style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(LEVEL_DESCRIPTION_IDS[level]),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                SecondaryAction(
                    label = stringResource(R.string.lesson_open),
                    onClick = { onOpenLesson(level) },
                    modifier = Modifier.testTag("lesson_start_$level"),
                )
            }
        }
        SecondaryAction(
            label = stringResource(R.string.nav_practice),
            onClick = onStartPractice,
        )
    }
}

@Composable
internal fun MultiplicationTableScreen(
    state: AppUiState,
    onSelectFact: (Fact) -> Unit,
    onPracticeGroup: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var answersVisible by rememberSaveable { mutableStateOf(true) }
    val maxFactor = state.preferences.maxFactor
    val selected = state.selectedTableFact ?: Fact(4, 3)
    val now = System.currentTimeMillis()
    val scrollState = rememberScrollState()

    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.table_title),
            subtitle = stringResource(R.string.table_subtitle),
        )
        LearningCard {
            Text(stringResource(R.string.table_range), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (maxFactor > 12) R.string.table_to_20 else R.string.table_to_12),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilterChip(
                selected = answersVisible,
                onClick = { answersVisible = !answersVisible },
                label = {
                    Text(stringResource(if (answersVisible) R.string.table_hide_answers else R.string.table_show_answers))
                },
                modifier = Modifier.testTag("table_toggle_answers"),
            )
            Column(Modifier.horizontalScroll(scrollState).testTag("multiplication_grid")) {
                Row {
                    TableCell(text = "×", isHeader = true)
                    for (column in 0..maxFactor) {
                        TableCell(
                            text = formatNumber(state, column),
                            isHeader = true,
                            onClick = { onPracticeGroup(column) },
                            accessibilityLabel = stringResource(R.string.table_practice_row, formatNumber(state, column)),
                        )
                    }
                }
                for (row in 0..maxFactor) {
                    Row {
                        TableCell(
                            text = formatNumber(state, row),
                            isHeader = true,
                            onClick = { onPracticeGroup(row) },
                            accessibilityLabel = stringResource(R.string.table_practice_row, formatNumber(state, row)),
                        )
                        for (column in 0..maxFactor) {
                            val fact = Fact(row, column)
                            val record = state.progress[fact.key]
                            val statusLabel = stringResource(statusResource(record, now))
                            val cellDescription = if (answersVisible) {
                                stringResource(
                                    R.string.table_cell_accessibility,
                                    formatNumber(state, row),
                                    formatNumber(state, column),
                                    formatNumber(state, fact.product),
                                    statusLabel,
                                )
                            } else {
                                stringResource(
                                    R.string.table_hidden_cell_accessibility,
                                    formatNumber(state, row),
                                    formatNumber(state, column),
                                    statusLabel,
                                )
                            }
                            val marker = when {
                                record == null -> ""
                                record.status(now) == LearningStatus.MASTERED -> "✓"
                                record.status(now) == LearningStatus.NEEDS_REVIEW -> "!"
                                record.attempts > 0 -> "•"
                                else -> ""
                            }
                            val content = if (!answersVisible) "·" else formatNumber(state, fact.product)
                            TableCell(
                                text = if (marker.isEmpty()) content else "$content $marker",
                                isSelected = selected.key == fact.key,
                                isDifficult = record?.status(now) == LearningStatus.NEEDS_REVIEW,
                                onClick = { onSelectFact(fact) },
                                accessibilityLabel = cellDescription,
                                testTag = "table_cell_${row}_${column}",
                            )
                        }
                    }
                }
            }
        }
        LearningCard {
            Text(stringResource(R.string.table_selected_fact), style = MaterialTheme.typography.titleMedium)
            EquationDisplay(
                equation = equationText(state, selected),
                accessibilityLabel = accessibleEquation(state, selected),
            )
            Text(stringResource(R.string.table_related_strategy), style = MaterialTheme.typography.labelLarge)
            Text(
                explanationFor(selected, state),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FactStatusText(state.progress[selected.key], now, state)
            PrimaryAction(
                label = stringResource(R.string.table_practice_row, formatNumber(state, selected.first)),
                onClick = { onPracticeGroup(selected.first) },
                modifier = Modifier.testTag("table_practice_group"),
            )
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    isHeader: Boolean = false,
    isSelected: Boolean = false,
    isDifficult: Boolean = false,
    onClick: (() -> Unit)? = null,
    accessibilityLabel: String? = null,
    testTag: String? = null,
) {
    val background = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        isDifficult -> MaterialTheme.colorScheme.errorContainer
        isHeader -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        isDifficult -> MaterialTheme.colorScheme.onErrorContainer
        isHeader -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    val cellModifier = Modifier
        .padding(2.dp)
        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
        .width(50.dp)
        .height(50.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(background)
        .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
        .then(if (accessibilityLabel != null) Modifier.semantics { contentDescription = accessibilityLabel } else Modifier)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    Box(
        modifier = cellModifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHeader || isSelected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
internal fun LessonScreen(
    state: AppUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPractice: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = state.lessonLevel.coerceIn(0, 5)
    val step = state.lessonStep.coerceIn(0, 3)
    val fact = when (level) {
        0 -> Fact(4, 3)
        1 -> Fact(5, 8)
        2 -> Fact(6, 7)
        3 -> Fact(7, 8)
        4 -> Fact(7, 8)
        else -> Fact(4, 6)
    }
    val body = when (step) {
        0 -> if (level == 0) stringResource(R.string.lesson_concept_body)
            else stringResource(LEVEL_DESCRIPTION_IDS[level])
        1 -> stringResource(
            R.string.lesson_groups_body,
            formatNumber(state, fact.first),
            formatNumber(state, fact.second),
        )
        2 -> stringResource(R.string.lesson_strategy_body)
        else -> stringResource(
            R.string.lesson_array_body,
            formatNumber(state, fact.first),
            formatNumber(state, fact.second),
            formatNumber(state, fact.product),
        )
    }

    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(LEVEL_TITLE_IDS[level]),
            subtitle = stringResource(R.string.lesson_step_label, formatNumber(state, step + 1), formatNumber(state, 4)),
        )
        ProgressLine(progress = (step + 1) / 4f, label = stringResource(LEVEL_DESCRIPTION_IDS[level]))
        LearningCard {
            Text(stringResource(LESSON_STEP_TITLE_IDS[step]), style = MaterialTheme.typography.titleLarge)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (step) {
                0 -> VisualGroups(groups = fact.first, itemsPerGroup = fact.second, state = state)
                1 -> EquationDisplay(
                    equation = repeatedAdditionEquation(state, fact),
                    accessibilityLabel = stringResource(
                        R.string.lesson_repeated_addition_accessibility,
                        formatNumber(state, fact.first),
                        formatNumber(state, fact.second),
                        formatNumber(state, fact.product),
                    ),
                )
                2 -> {
                    EquationDisplay(
                        equation = strategyEquation(state, fact),
                        accessibilityLabel = accessibleEquation(state, fact),
                    )
                    Text(
                        text = explanationFor(fact, state),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                else -> {
                    ArrayDiagram(rows = fact.first, columns = fact.second, state = state)
                    NumberLineDiagram(groups = fact.first, jumpSize = fact.second, state = state)
                }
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
                label = stringResource(if (step < 3) R.string.action_next else R.string.lesson_practice_this),
                onClick = { if (step < 3) onNext() else onPractice(fact.first) },
                modifier = Modifier.weight(1f).testTag("lesson_next"),
            )
        }
    }
}

@Composable
private fun VisualGroups(groups: Int, itemsPerGroup: Int, state: AppUiState) {
    val label = stringResource(
        R.string.lesson_visual_groups,
        formatNumber(state, groups),
        formatNumber(state, itemsPerGroup),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .semantics(mergeDescendants = true) { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(groups) { groupIndex ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(15.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 9.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                repeat(itemsPerGroup) {
                    Box(
                        Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Text(
                    formatNumber(state, groupIndex + 1),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun ArrayDiagram(rows: Int, columns: Int, state: AppUiState) {
    val label = stringResource(
        R.string.lesson_array_description,
        formatNumber(state, rows),
        formatNumber(state, columns),
        formatNumber(state, rows * columns),
    )
    val color = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        if (rows <= 0 || columns <= 0) return@Canvas
        val cellWidth = size.width / columns
        val cellHeight = size.height / rows
        val radius = (minOf(cellWidth, cellHeight) * 0.24f).coerceAtMost(7.dp.toPx())
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset((column + 0.5f) * cellWidth, (row + 0.5f) * cellHeight),
                )
            }
        }
    }
}

@Composable
private fun NumberLineDiagram(groups: Int, jumpSize: Int, state: AppUiState) {
    val total = groups * jumpSize
    val label = stringResource(
        R.string.lesson_number_line_description,
        formatNumber(state, groups),
        formatNumber(state, jumpSize),
        formatNumber(state, total),
    )
    val color = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = label
        },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Canvas(Modifier.fillMaxWidth().height(74.dp)) {
            val left = 12.dp.toPx()
            val right = size.width - 12.dp.toPx()
            val baseline = size.height * 0.72f
            val tickStep = (right - left) / groups.coerceAtLeast(1)
            drawLine(color, Offset(left, baseline), Offset(right, baseline), strokeWidth = 3.dp.toPx())
            for (index in 0..groups) {
                val x = left + tickStep * index
                drawLine(color, Offset(x, baseline - 7.dp.toPx()), Offset(x, baseline + 7.dp.toPx()), strokeWidth = 2.dp.toPx())
                if (index < groups) {
                    val start = x + 4.dp.toPx()
                    val end = x + tickStep - 4.dp.toPx()
                    val top = 19.dp.toPx()
                    drawLine(color.copy(alpha = 0.75f), Offset(start, top), Offset(end, top), strokeWidth = 2.dp.toPx())
                    val arrow = Path().apply {
                        moveTo(end - 7.dp.toPx(), top - 5.dp.toPx())
                        lineTo(end, top)
                        lineTo(end - 7.dp.toPx(), top + 5.dp.toPx())
                    }
                    drawPath(arrow, color.copy(alpha = 0.75f), style = Stroke(width = 2.dp.toPx()))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            for (index in 0..groups) {
                Text(
                    formatNumber(state, index * jumpSize),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun explanationFor(fact: Fact, state: AppUiState): String {
    val a = fact.first
    val b = fact.second
    val simple = listOf(a, b).minOrNull() ?: a
    val other = if (simple == a) b else a
    val small = minOf(a, b)
    val large = maxOf(a, b)
    return when {
        a == 0 || b == 0 -> stringResource(R.string.strategy_zero)
        a == 1 || b == 1 -> stringResource(R.string.strategy_one, formatNumber(state, other))
        a == 2 || b == 2 -> stringResource(R.string.strategy_two, formatNumber(state, other), formatNumber(state, other * 2))
        a == 4 || b == 4 -> stringResource(R.string.strategy_four, formatNumber(state, other), formatNumber(state, other * 2), formatNumber(state, other * 4))
        a == 5 || b == 5 -> stringResource(R.string.strategy_five, formatNumber(state, other), formatNumber(state, other * 10), formatNumber(state, other * 5))
        a == 6 || b == 6 -> stringResource(R.string.strategy_six, formatNumber(state, other), formatNumber(state, other * 5), formatNumber(state, fact.product))
        a == 8 || b == 8 -> stringResource(R.string.strategy_eight, formatNumber(state, other), formatNumber(state, other * 4), formatNumber(state, fact.product))
        a == 9 || b == 9 -> stringResource(R.string.strategy_nine, formatNumber(state, other), formatNumber(state, other * 10), formatNumber(state, fact.product))
        a == 10 || b == 10 -> stringResource(R.string.strategy_ten, formatNumber(state, other), formatNumber(state, fact.product))
        a == 12 || b == 12 -> stringResource(R.string.strategy_twelve, formatNumber(state, other), formatNumber(state, other * 10), formatNumber(state, other * 2), formatNumber(state, fact.product))
        large > 1 -> stringResource(
            R.string.strategy_decompose,
            formatNumber(state, small),
            formatNumber(state, large - 1),
            formatNumber(state, small),
            formatNumber(state, fact.product),
        )
        else -> stringResource(R.string.strategy_generic, formatNumber(state, a), formatNumber(state, b))
    }
}

private fun repeatedAdditionEquation(state: AppUiState, fact: Fact): String {
    if (fact.first == 0) return "${formatNumber(state, 0)} = ${formatNumber(state, 0)}"
    val repeatedGroups = List(fact.first) { formatNumber(state, fact.second) }
    return "${repeatedGroups.joinToString(" + ")} = ${formatNumber(state, fact.product)}"
}

private fun strategyEquation(state: AppUiState, fact: Fact): String {
    val a = fact.first
    val b = fact.second
    return when {
        a == 7 && b == 8 || a == 8 && b == 7 -> "\u2066${formatNumber(state, 7)} × ${formatNumber(state, 4)} × 2 = ${formatNumber(state, 56)}\u2069"
        a == 9 || b == 9 -> "\u2066${formatNumber(state, 10)} × ${formatNumber(state, if (a == 9) b else a)} − ${formatNumber(state, if (a == 9) b else a)} = ${formatNumber(state, fact.product)}\u2069"
        a == 12 || b == 12 -> "\u2066${formatNumber(state, 10)} × ${formatNumber(state, if (a == 12) b else a)} + 2 × ${formatNumber(state, if (a == 12) b else a)} = ${formatNumber(state, fact.product)}\u2069"
        else -> equationText(state, fact)
    }
}

@Composable
private fun statusResource(progress: FactProgress?, nowMillis: Long): Int = when {
    progress == null || progress.attempts == 0 -> R.string.state_new
    progress.status(nowMillis) == LearningStatus.NEEDS_REVIEW -> R.string.state_needs_review
    progress.status(nowMillis) == LearningStatus.MASTERED -> R.string.state_mastered
    progress.status(nowMillis) == LearningStatus.PRACTICING -> R.string.state_practicing
    else -> R.string.state_learning
}
