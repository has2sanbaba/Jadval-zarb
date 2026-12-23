package com.zarbiqo.app.data

import android.content.Context
import android.content.SharedPreferences
import com.zarbiqo.app.domain.AppPreferences
import com.zarbiqo.app.domain.CurriculumCatalog
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.MultiplicationEngine
import com.zarbiqo.app.domain.NumberStyle
import com.zarbiqo.app.domain.PresentationStyle
import com.zarbiqo.app.domain.SkillProgress
import com.zarbiqo.app.domain.ThemeMode

/**
 * Offline-first storage for the app's small local learning profile. The versioned fact record
 * format is intentionally simple; malformed records are ignored instead of crashing startup.
 */
class SharedPreferencesLearningRepository(context: Context) : LearningRepository {
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Synchronized
    override fun snapshot(): LearningSnapshot = LearningSnapshot(
        preferences = readPreferences(),
        progress = readProgress(),
        skills = readSkillProgress(),
    )

    @Synchronized
    override fun savePreferences(preferences: AppPreferences) {
        this.preferences.edit()
            .putString(KEY_LANGUAGE, preferences.languageCode)
            .putString(KEY_NUMBER_STYLE, preferences.numberStyle.name)
            .putString(KEY_THEME, preferences.themeMode.name)
            .putString(KEY_PRESENTATION, preferences.presentationStyle.name)
            .putBoolean(KEY_EXPANDED_TABLE, preferences.expandedTable)
            .putBoolean(KEY_ONBOARDING_COMPLETE, preferences.onboardingComplete)
            .putInt(KEY_LAST_LESSON_LEVEL, preferences.lastLessonLevel)
            .putInt(KEY_LAST_LESSON_STEP, preferences.lastLessonStep)
            .putInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
            .apply()
    }

    @Synchronized
    override fun recordAttempt(
        fact: Fact,
        wasCorrect: Boolean,
        usedHint: Boolean,
        nowMillis: Long,
    ): FactProgress {
        val canonicalKey = fact.canonical.key
        val current = readProgress()[canonicalKey] ?: FactProgress()
        val updated = current.recordAttempt(wasCorrect, usedHint, nowMillis)
        preferences.edit()
            .putString(PROGRESS_PREFIX + canonicalKey, FactProgressCodec.encode(updated))
            .putInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
            .apply()
        return updated
    }

    @Synchronized
    override fun recordSkillAttempt(
        skillId: String,
        wasCorrect: Boolean,
        usedHint: Boolean,
        nowMillis: Long,
    ): SkillProgress {
        require(CurriculumCatalog.lessons.any { it.id == skillId }) { "Unknown curriculum skill: $skillId" }
        val current = readSkillProgress()[skillId] ?: SkillProgress()
        val updated = current.recordAttempt(wasCorrect, usedHint, nowMillis)
        preferences.edit()
            .putString(SKILL_PROGRESS_PREFIX + skillId, SkillProgressCodec.encode(updated))
            .putInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
            .apply()
        return updated
    }

    @Synchronized
    override fun clearLearningProgress() {
        val editor = preferences.edit()
        preferences.all.keys
            .filter { it.startsWith(PROGRESS_PREFIX) || it.startsWith(SKILL_PROGRESS_PREFIX) }
            .forEach(editor::remove)
        editor.apply()
    }

    private fun readProgress(): Map<String, FactProgress> {
        val schemaVersion = preferences.getInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
        if (schemaVersion != SCHEMA_VERSION) return emptyMap()
        return buildMap {
            preferences.all.forEach { (key, value) ->
                if (!key.startsWith(PROGRESS_PREFIX) || value !is String) return@forEach
                val factKey = key.removePrefix(PROGRESS_PREFIX)
                val fact = Fact.parseKey(factKey) ?: return@forEach
                if (fact.first > MultiplicationEngine.EXPANDED_MAX_FACTOR ||
                    fact.second > MultiplicationEngine.EXPANDED_MAX_FACTOR
                ) return@forEach
                FactProgressCodec.decode(value)?.let { put(fact.key, it) }
            }
        }
    }

    private fun readSkillProgress(): Map<String, SkillProgress> {
        val schemaVersion = preferences.getInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
        if (schemaVersion != SCHEMA_VERSION) return emptyMap()
        val knownSkills = CurriculumCatalog.lessons.mapTo(hashSetOf<String>()) { it.id }
        return buildMap {
            preferences.all.forEach { (key, value) ->
                if (!key.startsWith(SKILL_PROGRESS_PREFIX) || value !is String) return@forEach
                val skillId = key.removePrefix(SKILL_PROGRESS_PREFIX)
                if (skillId !in knownSkills) return@forEach
                SkillProgressCodec.decode(value)?.let { put(skillId, it) }
            }
        }
    }

    private fun readPreferences(): AppPreferences {
        val language = preferences.getString(KEY_LANGUAGE, null)
            ?.takeIf { it == "en" || it == "fa" } ?: "en"
        return AppPreferences(
            languageCode = language,
            numberStyle = enumValueOrDefault(
                preferences.getString(KEY_NUMBER_STYLE, null),
                NumberStyle.AUTOMATIC,
            ),
            themeMode = enumValueOrDefault(
                preferences.getString(KEY_THEME, null),
                ThemeMode.SYSTEM,
            ),
            presentationStyle = enumValueOrDefault(
                preferences.getString(KEY_PRESENTATION, null),
                PresentationStyle.FOCUSED,
            ),
            expandedTable = preferences.getBoolean(KEY_EXPANDED_TABLE, false),
            onboardingComplete = preferences.getBoolean(KEY_ONBOARDING_COMPLETE, false),
            lastLessonLevel = preferences.getInt(KEY_LAST_LESSON_LEVEL, 0).coerceIn(0, 5),
            lastLessonStep = preferences.getInt(KEY_LAST_LESSON_STEP, 0).coerceIn(0, 3),
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String?, default: T): T =
        value?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default

    companion object {
        const val PREFERENCES_NAME = "zarbiqo_local_profile"
        private const val PROGRESS_PREFIX = "fact_"
        private const val SKILL_PROGRESS_PREFIX = "skill_"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_NUMBER_STYLE = "number_style"
        private const val KEY_THEME = "theme"
        private const val KEY_PRESENTATION = "presentation"
        private const val KEY_EXPANDED_TABLE = "expanded_table"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_LAST_LESSON_LEVEL = "last_lesson_level"
        private const val KEY_LAST_LESSON_STEP = "last_lesson_step"
        private const val KEY_SCHEMA_VERSION = "schema_version"
        private const val SCHEMA_VERSION = 1
    }
}
