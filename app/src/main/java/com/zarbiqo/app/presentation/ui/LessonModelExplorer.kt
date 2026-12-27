package com.zarbiqo.app.presentation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.ActivityCatalog
import com.zarbiqo.app.domain.ActivityEngine
import com.zarbiqo.app.domain.CurriculumLesson
import com.zarbiqo.app.presentation.AppUiState

/** Shows the lesson's own worked example through the same model renderer used by its activity. */
@Composable
internal fun LessonModelExplorer(
    state: AppUiState,
    lesson: CurriculumLesson,
    onOpenActivity: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lessonActivities = ActivityCatalog.forLesson(lesson.id)
    val activity = lessonActivities.firstOrNull { it.model == lesson.model } ?: lessonActivities.firstOrNull()
    LearningCard(modifier = modifier.testTag("lesson_model_panel")) {
        Text(stringResource(R.string.curriculum_model_title), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.curriculum_model_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (activity == null) {
            Text(
                formatNumerals(state, lesson.workedExample.forLanguage(state.preferences.languageCode)),
                style = MaterialTheme.typography.bodyLarge,
            )
        } else {
            val activityTask = ActivityEngine.task(activity.id, 0)
            val lessonExampleTask = activityTask.copy(
                challenge = lesson.example,
                correctAnswer = lesson.example.answer,
            )
            ActivityModelVisual(
                state = state,
                task = lessonExampleTask,
                taskIndex = -lesson.step - 1,
                revealAnswer = true,
                showTryPrompt = false,
            )
            PrimaryAction(
                label = stringResource(R.string.curriculum_model_try_activity),
                onClick = onOpenActivity,
                modifier = Modifier.testTag("lesson_model_try_activity"),
            )
        }
    }
}
