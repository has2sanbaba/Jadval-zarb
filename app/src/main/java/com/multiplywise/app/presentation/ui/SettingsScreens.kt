package com.multiplywise.app.presentation.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.multiplywise.app.R
import com.multiplywise.app.domain.NumberStyle
import com.multiplywise.app.domain.PresentationStyle
import com.multiplywise.app.domain.ThemeMode
import com.multiplywise.app.presentation.AppUiState

@Composable
internal fun SettingsScreen(
    state: AppUiState,
    onLanguage: (String) -> Unit,
    onNumberStyle: (NumberStyle) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onPresentation: (PresentationStyle) -> Unit,
    onExpandTable: (Boolean) -> Unit,
    onDeleteProgress: () -> Unit,
    onAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var deleted by rememberSaveable { mutableStateOf(false) }

    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_language_help),
        )

        LearningCard {
            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.settings_language_help),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ChoiceRow {
                Choice(
                    label = stringResource(R.string.settings_english),
                    selected = state.preferences.languageCode == "en",
                    onClick = { onLanguage("en") },
                    tag = "settings_language_en",
                )
                Choice(
                    label = stringResource(R.string.settings_persian),
                    selected = state.preferences.languageCode == "fa",
                    onClick = { onLanguage("fa") },
                    tag = "settings_language_fa",
                )
            }
        }

        LearningCard {
            Text(stringResource(R.string.settings_number_style), style = MaterialTheme.typography.titleLarge)
            ChoiceRow {
                Choice(
                    label = stringResource(R.string.settings_number_auto),
                    selected = state.preferences.numberStyle == NumberStyle.AUTOMATIC,
                    onClick = { onNumberStyle(NumberStyle.AUTOMATIC) },
                    tag = "settings_number_auto",
                )
                Choice(
                    label = stringResource(R.string.settings_number_latin),
                    selected = state.preferences.numberStyle == NumberStyle.LATIN,
                    onClick = { onNumberStyle(NumberStyle.LATIN) },
                    tag = "settings_number_latin",
                )
                Choice(
                    label = stringResource(R.string.settings_number_persian),
                    selected = state.preferences.numberStyle == NumberStyle.PERSIAN,
                    onClick = { onNumberStyle(NumberStyle.PERSIAN) },
                    tag = "settings_number_persian",
                )
            }
        }

        LearningCard {
            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleLarge)
            ChoiceRow {
                ThemeMode.entries.forEach { mode ->
                    Choice(
                        label = stringResource(themeLabel(mode)),
                        selected = state.preferences.themeMode == mode,
                        onClick = { onTheme(mode) },
                        tag = "settings_theme_${mode.name.lowercase()}",
                    )
                }
            }
        }

        LearningCard {
            Text(stringResource(R.string.settings_presentation), style = MaterialTheme.typography.titleLarge)
            ChoiceRow {
                Choice(
                    label = stringResource(R.string.settings_style_focused),
                    selected = state.preferences.presentationStyle == PresentationStyle.FOCUSED,
                    onClick = { onPresentation(PresentationStyle.FOCUSED) },
                    tag = "settings_style_focused",
                )
                Choice(
                    label = stringResource(R.string.settings_style_friendly),
                    selected = state.preferences.presentationStyle == PresentationStyle.FRIENDLY,
                    onClick = { onPresentation(PresentationStyle.FRIENDLY) },
                    tag = "settings_style_friendly",
                )
            }
            Text(
                stringResource(
                    if (state.preferences.presentationStyle == PresentationStyle.FRIENDLY) {
                        R.string.settings_style_friendly_help
                    } else R.string.settings_style_focused_help,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LearningCard {
            val expandLabel = stringResource(R.string.settings_expand_table)
            Text(stringResource(R.string.table_range), style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(stringResource(R.string.settings_expand_table), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.settings_expand_table_help),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.preferences.expandedTable,
                    onCheckedChange = onExpandTable,
                    modifier = Modifier
                        .testTag("settings_expand_table")
                        .semantics { contentDescription = expandLabel },
                )
            }
        }

        LearningCard {
            Text(stringResource(R.string.settings_privacy), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.privacy_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.privacy_storage),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LearningCard {
            Text(stringResource(R.string.settings_delete_progress), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.settings_delete_progress_help),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (deleted) {
                Text(
                    stringResource(R.string.settings_data_deleted),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("settings_deleted_message"),
                )
            }
            OutlinedButton(
                onClick = { confirmDelete = true; deleted = false },
                modifier = Modifier.fillMaxWidth().testTag("settings_delete_progress"),
            ) {
                Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
        }

        SecondaryAction(
            label = stringResource(R.string.settings_about),
            onClick = onAbout,
            modifier = Modifier.testTag("settings_about"),
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.settings_delete_confirm_title)) },
            text = { Text(stringResource(R.string.settings_delete_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProgress()
                        confirmDelete = false
                        deleted = true
                    },
                    modifier = Modifier.testTag("settings_confirm_delete"),
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }, modifier = Modifier.testTag("settings_cancel_delete")) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
internal fun AboutScreen(modifier: Modifier = Modifier) {
    PageContent(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.about_title),
            subtitle = stringResource(R.string.about_version),
        )
        LearningCard {
            Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyLarge)
        }
        LearningCard {
            Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.privacy_body), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.privacy_storage),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChoiceRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        content()
    }
}

@Composable
private fun Choice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.testTag(tag),
    )
}

private fun themeLabel(mode: ThemeMode): Int = when (mode) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}
