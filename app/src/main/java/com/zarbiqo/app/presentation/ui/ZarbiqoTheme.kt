package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.domain.PresentationStyle
import com.zarbiqo.app.domain.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF2EC),
    onPrimaryContainer = Color(0xFF103D3B),
    secondary = Color(0xFFB34B3D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0DB),
    onSecondaryContainer = Color(0xFF4B201B),
    tertiary = Color(0xFF6F5600),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECB4),
    onTertiaryContainer = Color(0xFF3D2D00),
    background = Color(0xFFF6FAFB),
    onBackground = Color(0xFF17324D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17324D),
    surfaceVariant = Color(0xFFE3EFF1),
    onSurfaceVariant = Color(0xFF405765),
    outline = Color(0xFF647A85),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF54D6C7),
    onPrimary = Color(0xFF073B3A),
    primaryContainer = Color(0xFF145B55),
    onPrimaryContainer = Color(0xFFC5F7F1),
    secondary = Color(0xFFFF9B8F),
    onSecondary = Color(0xFF4B1B17),
    secondaryContainer = Color(0xFF752E2A),
    onSecondaryContainer = Color(0xFFFFDAD5),
    tertiary = Color(0xFFFFD36C),
    onTertiary = Color(0xFF3B2A00),
    tertiaryContainer = Color(0xFF594400),
    onTertiaryContainer = Color(0xFFFFE9A8),
    background = Color(0xFF0E1D2C),
    onBackground = Color(0xFFE6EEF4),
    surface = Color(0xFF142638),
    onSurface = Color(0xFFE6EEF4),
    surfaceVariant = Color(0xFF304557),
    onSurfaceVariant = Color(0xFFC0D1DE),
    outline = Color(0xFF8DA3B3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

internal val LocalFriendlyPresentation = staticCompositionLocalOf { false }

@Composable
internal fun ZarbiqoTheme(
    mode: ThemeMode,
    presentationStyle: PresentationStyle,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val typography = MaterialTheme.typography.copy(
        displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
        headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 34.sp),
        titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 29.sp),
        titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
        bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 17.sp, lineHeight = 26.sp),
        bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 23.sp),
        labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp),
    )
    CompositionLocalProvider(
        LocalFriendlyPresentation provides (presentationStyle == PresentationStyle.FRIENDLY),
    ) {
        MaterialTheme(
            colorScheme = if (useDarkTheme) DarkColors else LightColors,
            typography = typography,
            content = content,
        )
    }
}
