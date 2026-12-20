package com.multiplywise.app.presentation.ui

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
import com.multiplywise.app.domain.PresentationStyle
import com.multiplywise.app.domain.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6470),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EEF0),
    onPrimaryContainer = Color(0xFF103D46),
    secondary = Color(0xFF9D531F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE1C9),
    onSecondaryContainer = Color(0xFF4D2507),
    tertiary = Color(0xFF4C6389),
    onTertiary = Color.White,
    background = Color(0xFFF5F7F5),
    onBackground = Color(0xFF1B2427),
    surface = Color(0xFFFFFEFB),
    onSurface = Color(0xFF1B2427),
    surfaceVariant = Color(0xFFE8EFEE),
    onSurfaceVariant = Color(0xFF465456),
    outline = Color(0xFF69787A),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8BD0D6),
    onPrimary = Color(0xFF00363D),
    primaryContainer = Color(0xFF174C54),
    onPrimaryContainer = Color(0xFFC6F0F2),
    secondary = Color(0xFFFFB881),
    onSecondary = Color(0xFF532500),
    secondaryContainer = Color(0xFF713B12),
    onSecondaryContainer = Color(0xFFFFDCC3),
    tertiary = Color(0xFFB7C9F1),
    onTertiary = Color(0xFF203659),
    background = Color(0xFF101719),
    onBackground = Color(0xFFE2E9E8),
    surface = Color(0xFF171F21),
    onSurface = Color(0xFFE2E9E8),
    surfaceVariant = Color(0xFF2C393B),
    onSurfaceVariant = Color(0xFFC0CECE),
    outline = Color(0xFF89989A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

internal val LocalFriendlyPresentation = staticCompositionLocalOf { false }

@Composable
internal fun MultiplyWiseTheme(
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
