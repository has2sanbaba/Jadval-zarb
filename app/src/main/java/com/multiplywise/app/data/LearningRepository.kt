package com.multiplywise.app.data

import com.multiplywise.app.domain.AppPreferences
import com.multiplywise.app.domain.Fact
import com.multiplywise.app.domain.FactProgress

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
