package com.multiplywise.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.multiplywise.app.data.SharedPreferencesLearningRepository
import com.multiplywise.app.presentation.LearningViewModel
import com.multiplywise.app.presentation.ui.MultiplyWiseApp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[LearningViewModel::class.java]
        setContent {
            MultiplyWiseApp(
                viewModel = viewModel,
                onLanguageChanged = { recreate() },
            )
        }
    }
}

private object AppLocale {
    fun wrap(base: Context): Context {
        val preferences = base.getSharedPreferences(
            SharedPreferencesLearningRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE,
        )
        val language = preferences.getString("language", "en")
            ?.takeIf { it == "en" || it == "fa" } ?: "en"
        val locale = Locale.forLanguageTag(language)
        val configuration = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return base.createConfigurationContext(configuration)
    }
}
