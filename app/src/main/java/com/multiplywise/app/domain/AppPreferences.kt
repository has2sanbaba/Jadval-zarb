package com.multiplywise.app.domain

const val LANGUAGE_ENGLISH = "en"
const val LANGUAGE_PERSIAN = "fa"

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class PresentationStyle {
    FOCUSED,
    FRIENDLY,
}

data class AppPreferences(
    val languageCode: String = LANGUAGE_ENGLISH,
    val numberStyle: NumberStyle = NumberStyle.AUTOMATIC,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val presentationStyle: PresentationStyle = PresentationStyle.FOCUSED,
    val expandedTable: Boolean = false,
    val onboardingComplete: Boolean = false,
    val lastLessonLevel: Int = 0,
    val lastLessonStep: Int = 0,
) {
    val maxFactor: Int get() = if (expandedTable) 20 else 12

    init {
        require(languageCode == LANGUAGE_ENGLISH || languageCode == LANGUAGE_PERSIAN)
        require(lastLessonLevel in 0..5)
        require(lastLessonStep in 0..3)
    }
}
