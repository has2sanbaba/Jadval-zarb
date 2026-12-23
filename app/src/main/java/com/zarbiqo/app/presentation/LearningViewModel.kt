package com.zarbiqo.app.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.zarbiqo.app.data.LearningRepository
import com.zarbiqo.app.data.SharedPreferencesLearningRepository
import com.zarbiqo.app.domain.ActivityCatalog
import com.zarbiqo.app.domain.ActivityEngine
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.AnswerNormalizer
import com.zarbiqo.app.domain.CurriculumCatalog
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.MultiplicationEngine
import com.zarbiqo.app.domain.NumberStyle
import com.zarbiqo.app.domain.PracticePlanner
import com.zarbiqo.app.domain.PresentationStyle
import com.zarbiqo.app.domain.Question
import com.zarbiqo.app.domain.QuestionFormat
import com.zarbiqo.app.domain.QuestionGenerator
import com.zarbiqo.app.domain.SkillReviewPlanner
import com.zarbiqo.app.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

internal class LearningViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val repository: LearningRepository = SharedPreferencesLearningRepository(application)
    private val questionGenerator = QuestionGenerator(Random.Default)
    private val mutableState = MutableStateFlow(AppUiState.from(repository.snapshot()))
    val state: StateFlow<AppUiState> = mutableState

    fun showTab(destination: Destination) {
        require(destination in TOP_LEVEL_DESTINATIONS)
        val current = mutableState.value
        mutableState.value = current.copy(
            destination = destination,
            backStack = emptyList(),
            practiceSession = if (destination == Destination.PRACTICE) null else current.practiceSession,
        )
    }

    fun openSettings() = navigate(Destination.SETTINGS)
    fun openAbout() = navigate(Destination.ABOUT)

    fun completeOnboarding() {
        updatePreferences { copy(onboardingComplete = true) }
        mutableState.value = mutableState.value.copy(destination = Destination.HOME, backStack = emptyList())
    }
    fun openLearningPath() = showTab(Destination.LEARNING_PATH)
    fun openTable() = showTab(Destination.TABLE)
    fun openPracticeHub() = showTab(Destination.PRACTICE)
    fun openProgress() = showTab(Destination.PROGRESS)
    fun openActivities() {
        val current = mutableState.value
        val nextStack = when (current.destination) {
            Destination.ACTIVITY -> if (current.backStack.lastOrNull() == Destination.ACTIVITY_HUB) {
                current.backStack.dropLast(1)
            } else {
                current.backStack
            }
            Destination.ACTIVITY_HUB -> current.backStack
            else -> current.backStack + current.destination
        }
        mutableState.value = current.copy(
            destination = Destination.ACTIVITY_HUB,
            backStack = nextStack,
            activitySession = null,
        )
    }

    fun openLesson(level: Int) {
        require(level in CurriculumCatalog.stages.indices)
        val current = mutableState.value
        val target = if (CurriculumCatalog.stageUnlocked(level, current.skills)) {
            level
        } else {
            CurriculumCatalog.stages.indices.firstOrNull { CurriculumCatalog.stageUnlocked(it, current.skills) } ?: 0
        }
        updatePreferences { copy(lastLessonLevel = target, lastLessonStep = 0) }
        navigate(Destination.LESSON) { copy(lessonLevel = target, lessonStep = 0) }
    }

    fun resumeLesson() {
        val current = mutableState.value
        val remembered = current.preferences.lastLessonLevel
        val target = if (CurriculumCatalog.stageUnlocked(remembered, current.skills)) {
            remembered
        } else {
            CurriculumCatalog.stages.indices.firstOrNull { CurriculumCatalog.stageUnlocked(it, current.skills) } ?: 0
        }
        navigate(Destination.LESSON) {
            copy(lessonLevel = target, lessonStep = current.preferences.lastLessonStep)
        }
    }

    fun openLessonActivity() {
        val current = mutableState.value
        val lesson = CurriculumCatalog.lesson(current.lessonLevel, current.lessonStep)
        val activity = ActivityCatalog.forLesson(lesson.id).firstOrNull()
        if (activity == null) openActivities() else openActivity(activity.id)
    }

    fun openActivity(activityId: String) {
        val activity = requireNotNull(ActivityCatalog.get(activityId)) { "Unknown activity: $activityId" }
        val lesson = CurriculumCatalog.lessons.single { it.id == activity.lessonId }
        val current = mutableState.value
        if (!CurriculumCatalog.stageUnlocked(lesson.stage, current.skills)) return
        navigate(Destination.ACTIVITY) {
            copy(
                activitySession = ActivitySession(activityId = activityId),
                practiceSession = null,
            )
        }
    }

    fun restartActivity() {
        val id = mutableState.value.activitySession?.activityId ?: return
        openActivity(id)
    }

    fun openRecommendedSkillReview() {
        val current = mutableState.value
        val now = System.currentTimeMillis()
        val unlockedIds = CurriculumCatalog.lessons
            .filter { CurriculumCatalog.stageUnlocked(it.stage, current.skills) }
            .map { it.id }
        val hasDueSkill = unlockedIds.any { id ->
            val progress = current.skills[id]
            progress != null && progress.attempts > 0 && progress.dueAtMillis <= now
        }
        if (!hasDueSkill) return
        val lessonId = SkillReviewPlanner.nextSkill(unlockedIds, current.skills, now) ?: return
        val activity = ActivityCatalog.forLesson(lessonId).firstOrNull() ?: return
        openActivity(activity.id)
    }

    fun revealActivityHint() {
        val current = mutableState.value
        val session = current.activitySession ?: return
        if (session.completed || session.selectedAnswer != null) return
        mutableState.value = current.copy(
            activitySession = session.copy(hintUsed = true, hintRevealed = true),
        )
    }

    fun submitActivityAnswer(answer: Long) {
        val current = mutableState.value
        val session = current.activitySession ?: return
        if (session.completed || session.selectedAnswer != null) return
        val task = ActivityEngine.task(session.activityId, session.taskIndex)
        val wasCorrect = answer == task.correctAnswer
        val challenge = task.challenge
        if (challenge.first <= MultiplicationEngine.EXPANDED_MAX_FACTOR &&
            challenge.second <= MultiplicationEngine.EXPANDED_MAX_FACTOR
        ) {
            recordAttempt(Fact(challenge.first, challenge.second), wasCorrect, session.hintUsed)
        }
        val refreshed = mutableState.value
        val updatedSkill = repository.recordSkillAttempt(
            skillId = task.activity.lessonId,
            wasCorrect = wasCorrect,
            usedHint = session.hintUsed,
            nowMillis = System.currentTimeMillis(),
        )
        val latest = mutableState.value
        mutableState.value = latest.copy(
            skills = latest.skills + (task.activity.lessonId to updatedSkill),
            activitySession = (refreshed.activitySession ?: session).copy(
                selectedAnswer = answer,
                wasCorrect = wasCorrect,
                correctCount = session.correctCount + if (wasCorrect) 1 else 0,
            ),
        )
    }

    fun advanceActivity() {
        val current = mutableState.value
        val session = current.activitySession ?: return
        if (session.selectedAnswer == null || session.completed) return
        val activity = ActivityCatalog.get(session.activityId) ?: return
        if (session.taskIndex + 1 >= activity.challenges.size) {
            mutableState.value = current.copy(
                activitySession = session.copy(completed = true),
            )
            return
        }
        mutableState.value = current.copy(
            activitySession = session.copy(
                taskIndex = session.taskIndex + 1,
                selectedAnswer = null,
                wasCorrect = null,
                hintUsed = false,
                hintRevealed = false,
            ),
        )
    }

    fun nextLessonStep() = setLessonStep((mutableState.value.lessonStep + 1).coerceAtMost(3))

    fun previousLessonStep() = setLessonStep((mutableState.value.lessonStep - 1).coerceAtLeast(0))

    private fun setLessonStep(step: Int) {
        val current = mutableState.value
        if (step == current.lessonStep) return
        val updatedPreferences = current.preferences.copy(lastLessonStep = step)
        repository.savePreferences(updatedPreferences)
        mutableState.value = current.copy(lessonStep = step, preferences = updatedPreferences)
    }

    fun selectTableFact(fact: Fact) {
        mutableState.value = mutableState.value.copy(selectedTableFact = fact.canonical)
    }

    fun togglePracticeGroup(group: Int) {
        val current = mutableState.value
        if (group !in 0..current.preferences.maxFactor) return
        val groups = current.selectedGroups.toMutableSet()
        if (!groups.add(group)) groups.remove(group)
        mutableState.value = current.copy(selectedGroups = groups)
    }

    fun selectAllPracticeGroups() {
        val current = mutableState.value
        mutableState.value = current.copy(selectedGroups = (0..current.preferences.maxFactor).toSet())
    }

    fun setPracticeFormat(format: QuestionFormat) {
        mutableState.value = mutableState.value.copy(practiceFormat = format)
    }

    fun startPractice() {
        val current = mutableState.value
        val groups = current.selectedGroups.takeIf { it.isNotEmpty() }
            ?: (0..current.preferences.maxFactor).toSet()
        beginSession(
            destination = Destination.PRACTICE,
            groups = groups,
            maxFactor = current.preferences.maxFactor,
            format = current.practiceFormat,
            diagnostic = false,
            recommendedOnly = false,
        )
    }

    fun startTimedPractice() {
        val current = mutableState.value
        val attempts = current.progress.values.sumOf(FactProgress::attempts)
        val correct = current.progress.values.sumOf(FactProgress::correct)
        if (attempts < TIMED_PRACTICE_MIN_ATTEMPTS || correct.toDouble() / attempts < TIMED_PRACTICE_MIN_ACCURACY) return
        beginSession(
            destination = Destination.PRACTICE,
            groups = current.selectedGroups.takeIf { it.isNotEmpty() }
                ?: (0..current.preferences.maxFactor).toSet(),
            maxFactor = current.preferences.maxFactor,
            format = QuestionFormat.MIXED,
            diagnostic = false,
            recommendedOnly = false,
            timed = true,
        )
    }

    fun startRecommendedReview() {
        val current = mutableState.value
        beginSession(
            destination = Destination.PRACTICE,
            groups = (0..current.preferences.maxFactor).toSet(),
            maxFactor = current.preferences.maxFactor,
            format = QuestionFormat.MIXED,
            diagnostic = false,
            recommendedOnly = true,
        )
    }

    fun startDiagnostic() {
        beginSession(
            destination = Destination.DIAGNOSTIC,
            groups = (0..MultiplicationEngine.DEFAULT_MAX_FACTOR).toSet(),
            maxFactor = MultiplicationEngine.DEFAULT_MAX_FACTOR,
            format = QuestionFormat.MIXED,
            diagnostic = true,
            recommendedOnly = false,
        )
    }

    fun practiceGroup(group: Int) {
        val current = mutableState.value
        beginSession(
            destination = Destination.PRACTICE,
            groups = setOf(group.coerceIn(0, current.preferences.maxFactor)),
            maxFactor = current.preferences.maxFactor,
            format = QuestionFormat.MIXED,
            diagnostic = false,
            recommendedOnly = false,
        )
    }

    fun updateAnswerText(text: String) {
        val current = mutableState.value
        val session = current.practiceSession ?: return
        if (session.completed || session.feedback == AnswerFeedback.CORRECT) return
        mutableState.value = current.copy(
            practiceSession = session.copy(answerText = text.take(8), feedback = null),
        )
    }

    fun submitTextAnswer() {
        val current = mutableState.value
        val session = current.practiceSession ?: return
        val answer = AnswerNormalizer.parseNonNegativeInt(session.answerText)
        if (answer == null) {
            mutableState.value = current.copy(
                practiceSession = session.copy(feedback = AnswerFeedback.INVALID),
            )
            return
        }
        gradeAnswer(numberAnswer = answer)
    }

    fun submitChoiceAnswer(answer: Int) = gradeAnswer(numberAnswer = answer)

    fun submitTrueFalseAnswer(answer: Boolean) = gradeAnswer(booleanAnswer = answer)

    fun revealHint() {
        val current = mutableState.value
        val session = current.practiceSession ?: return
        if (session.completed || session.feedback == AnswerFeedback.CORRECT) return
        mutableState.value = current.copy(
            practiceSession = session.copy(hintUsed = true, hintRevealed = true, feedback = null),
        )
    }

    fun retryQuestion() {
        val current = mutableState.value
        val session = current.practiceSession ?: return
        if (session.feedback != AnswerFeedback.INCORRECT) return
        mutableState.value = current.copy(
            practiceSession = session.copy(
                answerText = "",
                feedback = null,
                hintRevealed = false,
            ),
        )
    }

    fun advanceQuestion() {
        val current = mutableState.value
        val session = current.practiceSession ?: return
        if (session.completed) return
        if (session.questionNumber >= session.totalQuestions) {
            mutableState.value = current.copy(
                practiceSession = session.copy(
                    completed = true,
                    feedback = null,
                    recommendedLessonLevel = if (session.diagnostic) {
                        diagnosticSuggestedLessonLevel(session.correctCount)
                    } else {
                        null
                    },
                ),
            )
            return
        }
        val next = createQuestion(
            candidates = session.candidates,
            progress = current.progress,
            maxFactor = current.preferences.maxFactor,
            format = session.requestedFormat,
            seenFactKeys = session.seenFactKeys,
            nowMillis = System.currentTimeMillis(),
        )
        mutableState.value = current.copy(
            practiceSession = session.copy(
                question = next.first,
                questionNumber = session.questionNumber + 1,
                answerText = "",
                feedback = null,
                wrongAlreadyRecorded = false,
                hintUsed = false,
                hintRevealed = false,
                seenFactKeys = next.second,
            ),
        )
    }

    fun startFlashcards() {
        val current = mutableState.value
        val maxFactor = current.preferences.maxFactor
        val candidates = candidateFacts((0..maxFactor).toSet(), maxFactor)
        val first = PracticePlanner.nextFact(candidates, current.progress, System.currentTimeMillis())
        val card = FlashcardState(
            fact = first,
            candidates = candidates,
            seenFactKeys = setOf(first.key),
            position = 1,
            total = 10,
        )
        navigate(Destination.FLASHCARDS) { copy(flashcard = card) }
    }

    fun revealFlashcard() {
        val current = mutableState.value
        val flashcard = current.flashcard ?: return
        mutableState.value = current.copy(flashcard = flashcard.copy(revealed = true))
    }

    fun rateFlashcard(remembered: Boolean) {
        val current = mutableState.value
        val flashcard = current.flashcard ?: return
        if (!flashcard.revealed || flashcard.completed) return
        recordAttempt(flashcard.fact, remembered, usedHint = false)
        val refreshed = mutableState.value
        if (flashcard.position >= flashcard.total) {
            mutableState.value = refreshed.copy(
                flashcard = flashcard.copy(revealed = false, completed = true),
            )
            return
        }
        val nextFact = PracticePlanner.nextFact(
            candidates = flashcard.candidates,
            progress = refreshed.progress,
            nowMillis = System.currentTimeMillis(),
            seenFactKeys = flashcard.seenFactKeys,
        )
        mutableState.value = refreshed.copy(
            flashcard = flashcard.copy(
                fact = nextFact,
                seenFactKeys = flashcard.seenFactKeys + nextFact.key,
                position = flashcard.position + 1,
                revealed = false,
            ),
        )
    }

    fun startMemoryGame() {
        val current = mutableState.value
        val maxFactor = current.preferences.maxFactor
        val candidates = candidateFacts((0..maxFactor).toSet(), maxFactor)
            .filter { it.product > 0 }
            .distinctBy(Fact::product)
        val selected = candidates.shuffled().take(4)
        val cards = selected.flatMap { fact ->
            listOf(
                MemoryCard(id = 0, fact = fact, showsEquation = true),
                MemoryCard(id = 0, fact = fact, showsEquation = false),
            )
        }.mapIndexed { index, card -> card.copy(id = index) }.shuffled()
            .mapIndexed { index, card -> card.copy(id = index) }
        val game = MemoryGameState(cards = cards)
        navigate(Destination.MEMORY_GAME) { copy(memoryGame = game) }
    }

    fun selectMemoryCard(cardId: Int) {
        val current = mutableState.value
        val game = current.memoryGame ?: return
        if (game.completed || game.mismatchPending || game.selectedCardIds.size >= 2) return
        val card = game.cards.firstOrNull { it.id == cardId } ?: return
        if (card.faceUp || card.matched) return
        val flipped = game.cards.map { if (it.id == cardId) it.copy(faceUp = true) else it }
        val selectedIds = game.selectedCardIds + cardId
        if (selectedIds.size == 1) {
            mutableState.value = current.copy(
                memoryGame = game.copy(cards = flipped, selectedCardIds = selectedIds),
            )
            return
        }

        val pair = selectedIds.mapNotNull { id -> flipped.firstOrNull { it.id == id } }
        val isMatch = pair.size == 2 &&
            pair[0].fact.key == pair[1].fact.key &&
            pair[0].showsEquation != pair[1].showsEquation
        if (isMatch) {
            val matchedCards = flipped.map { item ->
                if (item.id in selectedIds) item.copy(matched = true) else item
            }
            recordAttempt(pair.first().fact, wasCorrect = true, usedHint = false)
            val updatedState = mutableState.value
            val matchedPairs = game.matchedPairs + 1
            mutableState.value = updatedState.copy(
                memoryGame = game.copy(
                    cards = matchedCards,
                    selectedCardIds = emptyList(),
                    matchedPairs = matchedPairs,
                    completed = matchedPairs == game.cards.size / 2,
                ),
            )
        } else {
            mutableState.value = current.copy(
                memoryGame = game.copy(
                    cards = flipped,
                    selectedCardIds = selectedIds,
                    mismatches = game.mismatches + 1,
                    mismatchPending = true,
                ),
            )
        }
    }

    fun continueMemoryGame() {
        val current = mutableState.value
        val game = current.memoryGame ?: return
        if (!game.mismatchPending) return
        val cards = game.cards.map { card ->
            if (card.id in game.selectedCardIds && !card.matched) card.copy(faceUp = false) else card
        }
        mutableState.value = current.copy(
            memoryGame = game.copy(cards = cards, selectedCardIds = emptyList(), mismatchPending = false),
        )
    }

    fun restartMemoryGame() = startMemoryGame()

    fun setLanguage(languageCode: String) = updatePreferences {
        copy(languageCode = languageCode)
    }

    fun setNumberStyle(style: NumberStyle) = updatePreferences { copy(numberStyle = style) }
    fun setThemeMode(mode: ThemeMode) = updatePreferences { copy(themeMode = mode) }
    fun setPresentationStyle(style: PresentationStyle) = updatePreferences { copy(presentationStyle = style) }

    fun setExpandedTable(expanded: Boolean) {
        updatePreferences { copy(expandedTable = expanded) }
        val current = mutableState.value
        mutableState.value = current.copy(
            selectedGroups = if (expanded) {
                current.selectedGroups + (13..20).toSet()
            } else {
                current.selectedGroups.filterTo(mutableSetOf()) { it <= 12 }
            },
        )
    }

    fun clearLearningProgress() {
        repository.clearLearningProgress()
        mutableState.value = mutableState.value.copy(
            progress = emptyMap(),
            skills = emptyMap(),
            practiceSession = null,
            flashcard = null,
            memoryGame = null,
            activitySession = null,
            selectedTableFact = null,
        )
    }

    fun navigateBack() {
        val current = mutableState.value
        val previous = current.backStack.lastOrNull() ?: Destination.HOME
        mutableState.value = current.copy(
            destination = previous,
            backStack = current.backStack.dropLast(1),
        )
    }

    private fun gradeAnswer(numberAnswer: Int? = null, booleanAnswer: Boolean? = null) {
        val current = mutableState.value
        val session = current.practiceSession ?: return
        if (session.completed || session.feedback == AnswerFeedback.CORRECT) return
        val wasCorrect = session.question.isCorrect(numberAnswer, booleanAnswer)
        if (wasCorrect) {
            recordAttempt(session.question.fact, wasCorrect = true, usedHint = session.hintUsed)
            val refreshed = mutableState.value
            mutableState.value = refreshed.copy(
                practiceSession = session.copy(
                    correctCount = session.correctCount + 1,
                    feedback = AnswerFeedback.CORRECT,
                    hintRevealed = false,
                ),
            )
        } else {
            if (!session.wrongAlreadyRecorded) {
                recordAttempt(session.question.fact, wasCorrect = false, usedHint = session.hintUsed)
            }
            val refreshed = mutableState.value
            mutableState.value = refreshed.copy(
                practiceSession = session.copy(
                    missedCount = session.missedCount + if (session.wrongAlreadyRecorded) 0 else 1,
                    wrongAlreadyRecorded = true,
                    feedback = AnswerFeedback.INCORRECT,
                    hintRevealed = true,
                ),
            )
        }
    }

    private fun recordAttempt(fact: Fact, wasCorrect: Boolean, usedHint: Boolean) {
        val updated = repository.recordAttempt(
            fact = fact,
            wasCorrect = wasCorrect,
            usedHint = usedHint,
            nowMillis = System.currentTimeMillis(),
        )
        val current = mutableState.value
        mutableState.value = current.copy(progress = current.progress + (fact.canonical.key to updated))
    }

    private fun beginSession(
        destination: Destination,
        groups: Set<Int>,
        maxFactor: Int,
        format: QuestionFormat,
        diagnostic: Boolean,
        recommendedOnly: Boolean,
        timed: Boolean = false,
    ) {
        val current = mutableState.value
        val now = System.currentTimeMillis()
        val dueFacts = if (recommendedOnly) {
            current.progress.filterValues { it.attempts > 0 && it.dueAtMillis <= now }
                .keys.mapNotNull(Fact::parseKey)
        } else {
            emptyList()
        }
        val candidates = dueFacts.ifEmpty { candidateFacts(groups, maxFactor) }
        val first = createQuestion(
            candidates = candidates,
            progress = current.progress,
            maxFactor = maxFactor,
            format = format,
            seenFactKeys = emptySet(),
            nowMillis = now,
        )
        val totalQuestions = if (diagnostic) 5 else PRACTICE_SESSION_LENGTH
        val session = PracticeSession(
            question = first.first,
            candidates = candidates,
            requestedFormat = format,
            totalQuestions = totalQuestions,
            seenFactKeys = first.second,
            diagnostic = diagnostic,
            timedStartedAtMillis = if (timed) now else null,
        )
        navigate(destination) {
            copy(
                practiceSession = session,
                flashcard = null,
            )
        }
    }

    private fun createQuestion(
        candidates: List<Fact>,
        progress: Map<String, FactProgress>,
        maxFactor: Int,
        format: QuestionFormat,
        seenFactKeys: Set<String>,
        nowMillis: Long,
    ): Pair<Question, Set<String>> {
        val safeCandidates = candidates.ifEmpty { candidateFacts((0..maxFactor).toSet(), maxFactor) }
        val chosen = PracticePlanner.nextFact(
            candidates = safeCandidates,
            progress = progress,
            nowMillis = nowMillis,
            seenFactKeys = seenFactKeys,
        )
        return questionGenerator.forFact(chosen, format) to (seenFactKeys + chosen.key)
    }

    private fun candidateFacts(groups: Set<Int>, maxFactor: Int): List<Fact> =
        groups.asSequence()
            .filter { it in 0..maxFactor }
            .flatMap { first -> (0..maxFactor).asSequence().map { second -> Fact(first, second) } }
            .map(Fact::canonical)
            .distinctBy(Fact::key)
            .toList()
            .ifEmpty { MultiplicationEngine.factFamilies(maxFactor) }

    private fun updatePreferences(transform: AppPreferences.() -> AppPreferences) {
        val updated = mutableState.value.preferences.transform()
        repository.savePreferences(updated)
        mutableState.value = mutableState.value.copy(preferences = updated)
    }

    private fun navigate(
        destination: Destination,
        transform: AppUiState.() -> AppUiState = { this },
    ) {
        val current = mutableState.value
        val updated = current.transform()
        val nextStack = if (current.destination == destination) current.backStack else current.backStack + current.destination
        mutableState.value = updated.copy(destination = destination, backStack = nextStack)
    }

    companion object {
        private const val PRACTICE_SESSION_LENGTH = 10
        private const val TIMED_PRACTICE_MIN_ATTEMPTS = 10
        private const val TIMED_PRACTICE_MIN_ACCURACY = 0.8
        private val TOP_LEVEL_DESTINATIONS = setOf(
            Destination.HOME,
            Destination.LEARNING_PATH,
            Destination.TABLE,
            Destination.PRACTICE,
            Destination.PROGRESS,
        )
    }
}
