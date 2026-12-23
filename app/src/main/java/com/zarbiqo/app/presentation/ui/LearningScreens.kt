package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.LearningStatus
import com.zarbiqo.app.presentation.AppUiState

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
        .sizeIn(minWidth = ZarbiqoTokens.touchTarget, minHeight = ZarbiqoTokens.touchTarget)
        .width(50.dp)
        .height(50.dp)
        .clip(ZarbiqoTokens.tableCellShape)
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

@Composable
private fun statusResource(progress: FactProgress?, nowMillis: Long): Int = when {
    progress == null || progress.attempts == 0 -> R.string.state_new
    progress.status(nowMillis) == LearningStatus.NEEDS_REVIEW -> R.string.state_needs_review
    progress.status(nowMillis) == LearningStatus.MASTERED -> R.string.state_mastered
    progress.status(nowMillis) == LearningStatus.PRACTICING -> R.string.state_practicing
    else -> R.string.state_learning
}
