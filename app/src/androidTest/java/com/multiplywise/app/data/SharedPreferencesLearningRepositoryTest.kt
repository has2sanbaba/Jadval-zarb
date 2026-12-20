package com.multiplywise.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.multiplywise.app.domain.AppPreferences
import com.multiplywise.app.domain.Fact
import com.multiplywise.app.domain.FactProgress
import com.multiplywise.app.domain.NumberStyle
import com.multiplywise.app.domain.PresentationStyle
import com.multiplywise.app.domain.ThemeMode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesLearningRepositoryTest {
    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Before
    @After
    fun clearStore() {
        context.getSharedPreferences(SharedPreferencesLearningRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun preferencesAndFactHistorySurviveRepositoryRecreationAndCanBeDeletedSeparately() {
        val repository = SharedPreferencesLearningRepository(context)
        val preferences = AppPreferences(
            languageCode = "fa",
            numberStyle = NumberStyle.LATIN,
            themeMode = ThemeMode.DARK,
            presentationStyle = PresentationStyle.FRIENDLY,
            expandedTable = true,
            onboardingComplete = true,
            lastLessonLevel = 4,
            lastLessonStep = 2,
        )
        repository.savePreferences(preferences)
        repository.recordAttempt(Fact(4, 3), wasCorrect = true, usedHint = false, nowMillis = 1_000_000L)
        repository.recordAttempt(Fact(3, 4), wasCorrect = false, usedHint = true, nowMillis = 1_100_000L)
        context.getSharedPreferences(SharedPreferencesLearningRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("fact_999_2", FactProgressCodec.encode(FactProgress()))
            .commit()

        val restored = SharedPreferencesLearningRepository(context).snapshot()
        assertEquals(preferences, restored.preferences)
        assertEquals(1, restored.progress.size)
        assertEquals(2, restored.progress.getValue("3_4").attempts)
        assertEquals(1, restored.progress.getValue("3_4").correct)
        assertEquals(1, restored.progress.getValue("3_4").incorrect)
        assertEquals(1, restored.progress.getValue("3_4").hintsUsed)

        val beforeDelete = SharedPreferencesLearningRepository(context)
        beforeDelete.clearLearningProgress()
        val afterDelete = beforeDelete.snapshot()
        assertTrue(afterDelete.progress.isEmpty())
        assertEquals(preferences, afterDelete.preferences)
        assertFalse(afterDelete.preferences.languageCode == "en")
    }
}
