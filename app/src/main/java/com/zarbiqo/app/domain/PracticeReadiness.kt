package com.zarbiqo.app.domain

/**
 * A timed fluency round is optional and stays behind both untimed accuracy evidence and
 * mastery of the first, concept-first stage. This prevents a timer from being the learner's
 * first experience of multiplication while keeping ordinary practice available at all times.
 */
object PracticeReadiness {
    const val MIN_TIMED_ATTEMPTS = 10L
    const val MIN_TIMED_ACCURACY = 0.8

    fun canStartTimedPractice(
        factProgress: Map<String, FactProgress>,
        skillProgress: Map<String, SkillProgress>,
    ): Boolean {
        val attempts = factProgress.values.sumOf { it.attempts.toLong() }
        if (attempts < MIN_TIMED_ATTEMPTS) return false
        val correct = factProgress.values.sumOf { it.correct.toLong() }
        if (correct.toDouble() / attempts < MIN_TIMED_ACCURACY) return false
        return CurriculumCatalog.stageUnlocked(stage = 1, progress = skillProgress)
    }
}
