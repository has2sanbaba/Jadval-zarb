package com.zarbiqo.app.data

import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress

data class LearningSnapshot(
    val preferences: AppPreferences,
    val progress: Map<String, FactProgress>,
)

interface LearningRepository {
    fun snapshot(): LearningSnapshot
    fun savePreferences(preferences: AppPreferences)
    fun recordAttempt(fact: Fact, wasCorrect: Boolean, usedHint: Boolean, nowMillis: Long): FactProgress
    fun clearLearningProgress()
}
