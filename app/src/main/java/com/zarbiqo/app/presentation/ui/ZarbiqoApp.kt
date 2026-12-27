package com.zarbiqo.app.presentation.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.LANGUAGE_PERSIAN
import com.zarbiqo.app.presentation.AppUiState
import com.zarbiqo.app.presentation.Destination
import com.zarbiqo.app.presentation.LearningViewModel

@Composable
internal fun ZarbiqoApp(
    viewModel: LearningViewModel,
    onLanguageChanged: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val layoutDirection = if (state.preferences.languageCode == LANGUAGE_PERSIAN) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        ZarbiqoTheme(
            mode = state.preferences.themeMode,
            presentationStyle = state.preferences.presentationStyle,
        ) {
            val isLightTheme = MaterialTheme.colorScheme.background.luminance() >= 0.5f
            val view = LocalView.current
            SideEffect {
                view.context.findActivity()?.let { activity ->
                    WindowCompat.getInsetsController(activity.window, view).apply {
                        isAppearanceLightStatusBars = isLightTheme
                        isAppearanceLightNavigationBars = isLightTheme
                    }
                }
            }
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 600.dp
                val showNavigation = state.destination in MAIN_TABS
                BackHandler(
                    enabled = state.destination !in MAIN_TABS && state.destination != Destination.WELCOME,
                ) {
                    viewModel.navigateBack()
                }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (state.destination != Destination.WELCOME) {
                            AppTopBar(state = state, viewModel = viewModel)
                        }
                    },
                    bottomBar = {
                        if (!isWide && showNavigation) {
                            BottomNavigationBar(state = state, onSelect = viewModel::showTab)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { insets ->
                    Row(modifier = Modifier.fillMaxSize().padding(insets)) {
                        if (isWide && state.destination != Destination.WELCOME) {
                            SideNavigationRail(state = state, onSelect = viewModel::showTab)
                        }
                        ScreenContent(
                            state = state,
                            viewModel = viewModel,
                            onLanguageChanged = onLanguageChanged,
                            modifier = Modifier.weight(1f).fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(state: AppUiState, viewModel: LearningViewModel) {
    val isTopTab = state.destination in MAIN_TABS
    TopAppBar(
        title = {
            Text(
                text = stringResource(routeTitle(state.destination)),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        },
        navigationIcon = {
            if (isTopTab) {
                Image(
                    painter = painterResource(R.drawable.zarbiqo_mark),
                    contentDescription = null,
                    modifier = Modifier.padding(start = 16.dp, end = 12.dp).size(32.dp),
                )
            } else {
                val backLabel = stringResource(R.string.action_back)
                IconButton(
                    onClick = viewModel::navigateBack,
                    modifier = Modifier.testTag("back_button").semantics { contentDescription = backLabel },
                ) {
                    Text(
                        text = if (state.preferences.languageCode == LANGUAGE_PERSIAN) "→" else "←",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 23.sp,
                    )
                }
            }
        },
        actions = {
            if (state.destination != Destination.SETTINGS && state.destination != Destination.WELCOME) {
                val settingsLabel = stringResource(R.string.action_settings)
                IconButton(
                    onClick = viewModel::openSettings,
                    modifier = Modifier.testTag("settings_button").semantics {
                        contentDescription = settingsLabel
                    },
                ) {
                    Text("⚙", fontSize = 21.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
    )
}

@Composable
private fun BottomNavigationBar(
    state: AppUiState,
    onSelect: (Destination) -> Unit,
) {
    NavigationBar(
        modifier = Modifier.testTag("bottom_navigation"),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        NAV_ITEMS.forEach { item ->
            val label = stringResource(item.label)
            NavigationBarItem(
                selected = state.destination == item.destination,
                onClick = { onSelect(item.destination) },
                icon = {
                    Text(item.symbol, modifier = Modifier.clearAndSetSemantics { }, fontSize = 20.sp)
                },
                label = { Text(label) },
                modifier = Modifier.testTag(item.testTag),
            )
        }
    }
}

@Composable
private fun SideNavigationRail(
    state: AppUiState,
    onSelect: (Destination) -> Unit,
) {
    NavigationRail(
        modifier = Modifier.testTag("side_navigation"),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        NAV_ITEMS.forEach { item ->
            val label = stringResource(item.label)
            NavigationRailItem(
                selected = tabFor(state.destination) == item.destination,
                onClick = { onSelect(item.destination) },
                icon = {
                    Text(item.symbol, modifier = Modifier.clearAndSetSemantics { }, fontSize = 21.sp)
                },
                label = { Text(label) },
                alwaysShowLabel = true,
                modifier = Modifier.testTag(item.testTag),
            )
        }
    }
}

@Composable
private fun ScreenContent(
    state: AppUiState,
    viewModel: LearningViewModel,
    onLanguageChanged: () -> Unit,
    modifier: Modifier,
) {
    when (state.destination) {
        Destination.WELCOME -> WelcomeScreen(
            state = state,
            onLanguageSelected = { language ->
                viewModel.setLanguage(language)
                onLanguageChanged()
            },
            onStyleSelected = viewModel::setPresentationStyle,
            onBegin = viewModel::completeOnboarding,
            modifier = modifier,
        )
        Destination.HOME -> HomeScreen(
            state = state,
            onStartLesson = { viewModel.openLesson(0) },
            onContinueLearning = viewModel::resumeLesson,
            onStartPractice = viewModel::openPracticeHub,
            onActivities = viewModel::openActivities,
            onReview = viewModel::startRecommendedReview,
            onReviewSkills = viewModel::openRecommendedSkillReview,
            onDiagnostic = viewModel::startDiagnostic,
            onSkipDiagnostic = { viewModel.openLesson(0) },
            onTable = viewModel::openTable,
            onFlashcards = viewModel::startFlashcards,
            onMemory = viewModel::startMemoryGame,
            modifier = modifier,
        )
        Destination.LEARNING_PATH -> CurriculumLearningPathScreen(
            state = state,
            onOpenLesson = viewModel::openLesson,
            onOpenActivities = viewModel::openActivities,
            modifier = modifier,
        )
        Destination.TABLE -> MultiplicationTableScreen(
            state = state,
            onSelectFact = viewModel::selectTableFact,
            onPracticeGroup = viewModel::practiceGroup,
            modifier = modifier,
        )
        Destination.LESSON -> CurriculumLessonScreen(
            state = state,
            onPrevious = viewModel::previousLessonStep,
            onNext = viewModel::nextLessonStep,
            onOpenActivity = viewModel::openLessonActivity,
            onOpenActivities = viewModel::openActivities,
            modifier = modifier,
        )
        Destination.PRACTICE -> PracticeHubOrSession(
            state = state,
            viewModel = viewModel,
            modifier = modifier,
        )
        Destination.DIAGNOSTIC -> PracticeSessionRoute(
            state = state,
            viewModel = viewModel,
            modifier = modifier,
        )
        Destination.FLASHCARDS -> FlashcardsScreen(
            state = state,
            onReveal = viewModel::revealFlashcard,
            onRate = viewModel::rateFlashcard,
            onRestart = viewModel::startFlashcards,
            onReturnToPractice = viewModel::openPracticeHub,
            modifier = modifier,
        )
        Destination.MEMORY_GAME -> MemoryGameScreen(
            state = state,
            onSelectCard = viewModel::selectMemoryCard,
            onContinue = viewModel::continueMemoryGame,
            onRestart = viewModel::restartMemoryGame,
            onReturnToPractice = viewModel::openPracticeHub,
            modifier = modifier,
        )
        Destination.ACTIVITY_HUB -> ActivityHubScreen(
            state = state,
            onOpenActivity = viewModel::openActivity,
            onReviewSkills = viewModel::openRecommendedSkillReview,
            modifier = modifier,
        )
        Destination.ACTIVITY -> LearningActivityScreen(
            state = state,
            session = state.activitySession,
            onHint = viewModel::revealActivityHint,
            onAnswer = viewModel::submitActivityAnswer,
            onAdvance = viewModel::advanceActivity,
            onBackToActivities = viewModel::openActivities,
            onRestart = viewModel::restartActivity,
            modifier = modifier,
        )
        Destination.PROGRESS -> ProgressScreen(
            state = state,
            onReview = viewModel::startRecommendedReview,
            onReviewSkills = viewModel::openRecommendedSkillReview,
            onPractice = viewModel::openPracticeHub,
            onActivities = viewModel::openActivities,
            modifier = modifier,
        )
        Destination.SETTINGS -> SettingsScreen(
            state = state,
            onLanguage = { language ->
                viewModel.setLanguage(language)
                onLanguageChanged()
            },
            onNumberStyle = viewModel::setNumberStyle,
            onTheme = viewModel::setThemeMode,
            onPresentation = viewModel::setPresentationStyle,
            onExpandTable = viewModel::setExpandedTable,
            onDeleteProgress = viewModel::clearLearningProgress,
            onAbout = viewModel::openAbout,
            modifier = modifier,
        )
        Destination.ABOUT -> AboutScreen(modifier = modifier)
    }
}

private fun routeTitle(destination: Destination): Int = when (destination) {
    Destination.WELCOME -> R.string.app_name
    Destination.HOME -> R.string.topbar_title_home
    Destination.LEARNING_PATH -> R.string.topbar_title_learn
    Destination.TABLE -> R.string.topbar_title_table
    Destination.LESSON -> R.string.topbar_title_lesson
    Destination.PRACTICE -> R.string.topbar_title_practice
    Destination.DIAGNOSTIC -> R.string.topbar_title_diagnostic
    Destination.FLASHCARDS -> R.string.topbar_title_flashcards
    Destination.MEMORY_GAME -> R.string.topbar_title_memory
    Destination.ACTIVITY_HUB -> R.string.topbar_title_activities
    Destination.ACTIVITY -> R.string.topbar_title_activity
    Destination.PROGRESS -> R.string.topbar_title_progress
    Destination.SETTINGS -> R.string.topbar_title_settings
    Destination.ABOUT -> R.string.topbar_title_about
}

private data class NavItem(
    val destination: Destination,
    val label: Int,
    val symbol: String,
    val testTag: String,
)

private val NAV_ITEMS = listOf(
    NavItem(Destination.HOME, R.string.nav_home, "⌂", "nav_home"),
    NavItem(Destination.LEARNING_PATH, R.string.nav_learn, "◎", "nav_learn"),
    NavItem(Destination.TABLE, R.string.nav_table, "▦", "nav_table"),
    NavItem(Destination.PRACTICE, R.string.nav_practice, "×", "nav_practice"),
    NavItem(Destination.PROGRESS, R.string.nav_progress, "↗", "nav_progress"),
)

private val MAIN_TABS = setOf(
    Destination.HOME,
    Destination.LEARNING_PATH,
    Destination.TABLE,
    Destination.PRACTICE,
    Destination.PROGRESS,
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun tabFor(destination: Destination): Destination = when (destination) {
    Destination.LESSON, Destination.ACTIVITY_HUB, Destination.ACTIVITY -> Destination.LEARNING_PATH
    Destination.FLASHCARDS, Destination.MEMORY_GAME, Destination.DIAGNOSTIC -> Destination.PRACTICE
    Destination.SETTINGS, Destination.ABOUT -> Destination.HOME
    else -> destination
}
