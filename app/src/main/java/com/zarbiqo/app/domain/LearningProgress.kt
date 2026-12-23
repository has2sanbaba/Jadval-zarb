package com.zarbiqo.app.domain

import kotlin.math.roundToInt

private const val MINUTES: Long = 60_000L
private const val HOURS: Long = 60L * MINUTES

/** A transparent Leitner-style review record for one commutative fact family. */
data class FactProgress(
    val attempts: Int = 0,
    val correct: Int = 0,
    val incorrect: Int = 0,
    val hintsUsed: Int = 0,
    val reviewBox: Int = 0,
    val dueAtMillis: Long = 0L,
    val lastPracticedAtMillis: Long? = null,
    val successfulSessions: Int = 0,
    val lastEvidenceAtMillis: Long? = null,
) {
    init {
        require(attempts >= 0)
        require(correct >= 0)
        require(incorrect >= 0)
        require(hintsUsed >= 0)
        require(reviewBox in 0..5)
        require(successfulSessions >= 0)
        require(attempts == correct + incorrect)
        require(hintsUsed <= attempts)
        require(successfulSessions <= correct)
        require(dueAtMillis >= 0L)
        require(lastPracticedAtMillis == null || lastPracticedAtMillis >= 0L)
        require(lastEvidenceAtMillis == null || lastEvidenceAtMillis >= 0L)
    }

    val accuracy: Double
        get() = if (attempts == 0) 0.0 else correct.toDouble() / attempts

    val accuracyPercent: Int
        get() = (accuracy * 100).roundToInt()

    /** Three successful sessions separated by at least four hours, plus accuracy evidence. */
    val isMastered: Boolean
        get() = attempts >= 5 && successfulSessions >= 3 && accuracy >= 0.8

    fun status(nowMillis: Long): LearningStatus = when {
        attempts == 0 -> LearningStatus.NEW
        isMastered && dueAtMillis > nowMillis -> LearningStatus.MASTERED
        dueAtMillis <= nowMillis -> LearningStatus.NEEDS_REVIEW
        successfulSessions >= 2 -> LearningStatus.PRACTICING
        else -> LearningStatus.LEARNING
    }

    fun recordAttempt(
        wasCorrect: Boolean,
        usedHint: Boolean,
        nowMillis: Long,
    ): FactProgress {
        require(nowMillis >= 0L)
        val nextAttempts = attempts + 1
        val nextCorrect = correct + if (wasCorrect) 1 else 0
        val nextIncorrect = incorrect + if (wasCorrect) 0 else 1
        val nextHints = hintsUsed + if (usedHint) 1 else 0

        if (!wasCorrect) {
            return copy(
                attempts = nextAttempts,
                correct = nextCorrect,
                incorrect = nextIncorrect,
                hintsUsed = nextHints,
                reviewBox = 0,
                dueAtMillis = nowMillis + 15L * MINUTES,
                lastPracticedAtMillis = nowMillis,
            )
        }

        val nextBox = (reviewBox + 1).coerceAtMost(MAX_REVIEW_BOX)
        val hasSpacedEvidence = !usedHint && (lastEvidenceAtMillis == null ||
            (nowMillis >= lastEvidenceAtMillis && nowMillis - lastEvidenceAtMillis >= MIN_EVIDENCE_GAP_MILLIS))

        return copy(
            attempts = nextAttempts,
            correct = nextCorrect,
            incorrect = nextIncorrect,
            hintsUsed = nextHints,
            reviewBox = nextBox,
            dueAtMillis = nowMillis + INTERVALS_MILLIS[nextBox],
            lastPracticedAtMillis = nowMillis,
            successfulSessions = successfulSessions + if (hasSpacedEvidence) 1 else 0,
            lastEvidenceAtMillis = if (hasSpacedEvidence) nowMillis else lastEvidenceAtMillis,
        )
    }

    companion object {
        const val MAX_REVIEW_BOX = 5
        const val MIN_EVIDENCE_GAP_MILLIS = 4L * HOURS

        /** Product policy, not a claim that these are universally optimal intervals. */
        val INTERVALS_MILLIS = longArrayOf(
            15L * MINUTES,
            1L * 24L * HOURS,
            3L * 24L * HOURS,
            7L * 24L * HOURS,
            14L * 24L * HOURS,
            30L * 24L * HOURS,
        )
    }
}

enum class LearningStatus {
    NEW,
    LEARNING,
    PRACTICING,
    NEEDS_REVIEW,
    MASTERED,
}

data class LearningStats(
    val attempts: Int,
    val correct: Int,
    val accuracyPercent: Int,
    val masteredFacts: Int,
    val dueFacts: Int,
    val recordedFacts: Int,
    val totalFactFamilies: Int,
) {
    companion object {
        fun from(records: Map<String, FactProgress>, nowMillis: Long, maxFactor: Int): LearningStats {
            val attempts = records.values.sumOf(FactProgress::attempts)
            val correct = records.values.sumOf(FactProgress::correct)
            val mastered = records.values.count(FactProgress::isMastered)
            val due = records.values.count { it.attempts > 0 && it.dueAtMillis <= nowMillis }
            val rangeSize = maxFactor + 1
            val familyCount = rangeSize * (rangeSize + 1) / 2
            return LearningStats(
                attempts = attempts,
                correct = correct,
                accuracyPercent = if (attempts == 0) 0 else (correct * 100.0 / attempts).roundToInt(),
                masteredFacts = mastered,
                dueFacts = due,
                recordedFacts = records.size,
                totalFactFamilies = familyCount,
            )
        }
    }
}
