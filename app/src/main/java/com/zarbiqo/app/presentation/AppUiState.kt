package com.zarbiqo.app.presentation

import com.zarbiqo.app.data.LearningSnapshot
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.Question
import com.zarbiqo.app.domain.QuestionFormat
import com.zarbiqo.app.domain.SkillProgress

internal enum class Destination {
    WELCOME,
    HOME,
    LEARNING_PATH,
    TABLE,
    LESSON,
    PRACTICE,
    DIAGNOSTIC,
    FLASHCARDS,
    MEMORY_GAME,
    ACTIVITY_HUB,
    ACTIVITY,
    PROGRESS,
    SETTINGS,
    ABOUT,
}

internal enum class AnswerFeedback {
    CORRECT,
    INCORRECT,
    INVALID,
}

internal data class PracticeSession(
    val question: Question,
    val candidates: List<Fact>,
    val requestedFormat: QuestionFormat,
    val totalQuestions: Int,
    val questionNumber: Int = 1,
    val correctCount: Int = 0,
    val missedCount: Int = 0,
    val answerText: String = "",
    val feedback: AnswerFeedback? = null,
    val wrongAlreadyRecorded: Boolean = false,
    val hintUsed: Boolean = false,
    val hintRevealed: Boolean = false,
    val seenFactKeys: Set<String> = emptySet(),
    val completed: Boolean = false,
    val diagnostic: Boolean = false,
    val recommendedLessonLevel: Int? = null,
    val timedStartedAtMillis: Long? = null,
)

internal data class FlashcardState(
    val fact: Fact,
    val candidates: List<Fact>,
    val seenFactKeys: Set<String>,
    val position: Int,
    val total: Int,
    val revealed: Boolean = false,
    val completed: Boolean = false,
)

internal data class MemoryCard(
    val id: Int,
    val fact: Fact,
    val showsEquation: Boolean,
    val faceUp: Boolean = false,
    val matched: Boolean = false,
)

internal data class MemoryGameState(
    val cards: List<MemoryCard>,
    val selectedCardIds: List<Int> = emptyList(),
    val mismatches: Int = 0,
    val matchedPairs: Int = 0,
    val mismatchPending: Boolean = false,
    val completed: Boolean = false,
)

internal data class ActivitySession(
    val activityId: String,
    val taskIndex: Int = 0,
    val correctCount: Int = 0,
    val selectedAnswer: Long? = null,
    val wasCorrect: Boolean? = null,
    val hintUsed: Boolean = false,
    val hintRevealed: Boolean = false,
    val completed: Boolean = false,
)

internal data class AppUiState(
    val preferences: AppPreferences,
    val progress: Map<String, FactProgress>,
    val skills: Map<String, SkillProgress> = emptyMap(),
    val destination: Destination = Destination.HOME,
    val backStack: List<Destination> = emptyList(),
    val lessonLevel: Int = 0,
    val lessonStep: Int = 0,
    val selectedTableFact: Fact? = null,
    val selectedGroups: Set<Int> = (0..12).toSet(),
    val practiceFormat: QuestionFormat = QuestionFormat.MIXED,
    val practiceSession: PracticeSession? = null,
    val flashcard: FlashcardState? = null,
    val memoryGame: MemoryGameState? = null,
    val activitySession: ActivitySession? = null,
) {
    companion object {
        fun from(snapshot: LearningSnapshot) = AppUiState(
            preferences = snapshot.preferences,
            progress = snapshot.progress,
            skills = snapshot.skills,
            destination = if (snapshot.preferences.onboardingComplete) Destination.HOME else Destination.WELCOME,
            lessonLevel = snapshot.preferences.lastLessonLevel,
            lessonStep = snapshot.preferences.lastLessonStep,
            selectedGroups = (0..snapshot.preferences.maxFactor).toSet(),
        )
    }
}

/** A low-stakes starting suggestion for the five-question check; it never restricts access. */
internal fun diagnosticSuggestedLessonLevel(correctCount: Int): Int = when (correctCount.coerceIn(0, 5)) {
    in 0..1 -> 0
    in 2..3 -> 1
    else -> 2
}
