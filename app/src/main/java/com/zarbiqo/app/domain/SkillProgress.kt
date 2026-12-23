package com.zarbiqo.app.domain

import kotlin.math.roundToInt

private const val SKILL_MINUTE = 60_000L
private const val SKILL_HOUR = 60L * SKILL_MINUTE

private fun incrementExact(value: Int): Int {
    if (value == Int.MAX_VALUE) throw ArithmeticException("integer overflow")
    return value + 1
}

private fun addDurationExact(timestamp: Long, duration: Long): Long {
    require(timestamp >= 0L && duration >= 0L)
    if (timestamp > Long.MAX_VALUE - duration) throw ArithmeticException("long overflow")
    return timestamp + duration
}

/** Persistent, auditable progress for one curriculum skill (not a fact family). */
data class SkillProgress(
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
        require(attempts >= 0 && correct >= 0 && incorrect >= 0 && hintsUsed >= 0)
        require(attempts == correct + incorrect)
        require(hintsUsed <= attempts)
        require(reviewBox in 0..MAX_REVIEW_BOX)
        require(successfulSessions >= 0 && successfulSessions <= correct)
        require(dueAtMillis >= 0L)
        require(lastPracticedAtMillis == null || lastPracticedAtMillis >= 0L)
        require(lastEvidenceAtMillis == null || lastEvidenceAtMillis >= 0L)
    }

    val accuracy: Double get() = if (attempts == 0) 0.0 else correct.toDouble() / attempts
    val accuracyPercent: Int get() = (accuracy * 100).roundToInt()

    /** Mastery is evidence, not a score badge: at least five tries and three spaced, unhinted successes. */
    val isMastered: Boolean
        get() = attempts >= MIN_MASTERY_ATTEMPTS && successfulSessions >= REQUIRED_SESSIONS && accuracy >= MIN_MASTERY_ACCURACY

    fun status(nowMillis: Long): SkillStatus = when {
        attempts == 0 -> SkillStatus.NEW
        isMastered && dueAtMillis > nowMillis -> SkillStatus.MASTERED
        dueAtMillis <= nowMillis -> SkillStatus.NEEDS_REVIEW
        successfulSessions >= 2 -> SkillStatus.PRACTICING
        else -> SkillStatus.LEARNING
    }

    fun recordAttempt(wasCorrect: Boolean, usedHint: Boolean, nowMillis: Long): SkillProgress {
        require(nowMillis >= 0L)
        val nextAttempts = incrementExact(attempts)
        val nextCorrect = if (wasCorrect) incrementExact(correct) else correct
        val nextIncorrect = if (wasCorrect) incorrect else incrementExact(incorrect)
        val nextHints = if (usedHint) incrementExact(hintsUsed) else hintsUsed
        if (!wasCorrect) {
            return copy(
                attempts = nextAttempts,
                correct = nextCorrect,
                incorrect = nextIncorrect,
                hintsUsed = nextHints,
                reviewBox = 0,
                dueAtMillis = addDurationExact(nowMillis, INCORRECT_RETRY_MILLIS),
                lastPracticedAtMillis = nowMillis,
            )
        }

        val nextBox = (reviewBox + 1).coerceAtMost(MAX_REVIEW_BOX)
        val lastEvidence = lastEvidenceAtMillis
        val hasIndependentEvidence = !usedHint && (lastEvidence == null ||
            (nowMillis >= lastEvidence && nowMillis - lastEvidence >= MIN_EVIDENCE_GAP_MILLIS))
        return copy(
            attempts = nextAttempts,
            correct = nextCorrect,
            incorrect = nextIncorrect,
            hintsUsed = nextHints,
            reviewBox = nextBox,
            dueAtMillis = addDurationExact(nowMillis, INTERVALS_MILLIS[nextBox]),
            lastPracticedAtMillis = nowMillis,
            successfulSessions = successfulSessions + if (hasIndependentEvidence) 1 else 0,
            lastEvidenceAtMillis = if (hasIndependentEvidence) nowMillis else lastEvidenceAtMillis,
        )
    }

    companion object {
        const val MIN_MASTERY_ATTEMPTS = 5
        const val REQUIRED_SESSIONS = 3
        const val MAX_REVIEW_BOX = 5
        const val MIN_EVIDENCE_GAP_MILLIS = 4L * SKILL_HOUR
        const val INCORRECT_RETRY_MILLIS = 15L * SKILL_MINUTE
        const val MIN_MASTERY_ACCURACY = 0.8

        /** Product policy for review reminders; it is not a claim of optimal intervals. */
        val INTERVALS_MILLIS = longArrayOf(
            15L * SKILL_MINUTE,
            1L * 24L * SKILL_HOUR,
            3L * 24L * SKILL_HOUR,
            7L * 24L * SKILL_HOUR,
            14L * 24L * SKILL_HOUR,
            30L * 24L * SKILL_HOUR,
        )
    }
}

enum class SkillStatus {
    NEW,
    LEARNING,
    PRACTICING,
    NEEDS_REVIEW,
    MASTERED,
}

/** Due first; otherwise new skills, then lower-accuracy skills. */
object SkillReviewPlanner {
    fun nextSkill(
        candidateIds: List<String>,
        progress: Map<String, SkillProgress>,
        nowMillis: Long,
        seenIds: Set<String> = emptySet(),
    ): String? {
        val candidates = candidateIds.distinct()
        if (candidates.isEmpty()) return null
        val remaining = candidates.filterNot(seenIds::contains).ifEmpty { candidates }
        return remaining.filter { id ->
            val record = progress[id]
            record != null && record.attempts > 0 && record.dueAtMillis <= nowMillis
        }.minWithOrNull(compareBy<String> { progress[it]?.dueAtMillis ?: Long.MAX_VALUE }
            .thenBy { progress[it]?.accuracy ?: 1.0 })
            ?: remaining.firstOrNull { (progress[it]?.attempts ?: 0) == 0 }
            ?: remaining.filter { progress[it]?.isMastered != true }
                .minWithOrNull(compareBy<String> { progress[it]?.accuracy ?: 1.0 }
                    .thenByDescending { progress[it]?.incorrect ?: 0 })
            ?: remaining.first()
    }
}
