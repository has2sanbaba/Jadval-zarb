package com.zarbiqo.app.data

import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.SkillProgress

data class LearningSnapshot(
    val preferences: AppPreferences,
    val progress: Map<String, FactProgress>,
    val skills: Map<String, SkillProgress> = emptyMap(),
)

interface LearningRepository {
    fun snapshot(): LearningSnapshot
    fun savePreferences(preferences: AppPreferences)
    fun recordAttempt(fact: Fact, wasCorrect: Boolean, usedHint: Boolean, nowMillis: Long): FactProgress
    fun recordSkillAttempt(skillId: String, wasCorrect: Boolean, usedHint: Boolean, nowMillis: Long): SkillProgress
    fun clearLearningProgress()
}
