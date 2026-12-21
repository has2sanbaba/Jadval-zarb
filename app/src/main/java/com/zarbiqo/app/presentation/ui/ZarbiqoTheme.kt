package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.domain.PresentationStyle
import com.zarbiqo.app.domain.ThemeMode

/** Reusable visual tokens shared by screens, components, and adaptive layouts. */
internal object ZarbiqoTokens {
    val pageHorizontal = 16.dp
    val pageHorizontalWide = 24.dp
    val pageVertical = 20.dp
    val pageSpacing = 16.dp
    val cardPadding = 20.dp
    val compactCardPadding = 16.dp
    val cardSpacing = 10.dp
    val controlSpacing = 10.dp
    val quickActionMinHeight = 112.dp
    val touchTarget = 48.dp
    val primaryActionHeight = 54.dp
    val secondaryActionHeight = 52.dp
    val memoryGridSpacing = 8.dp
    val memoryCardMinWidth = 112.dp
    val memoryCardMinHeight = 88.dp
    val memoryGridMaxColumns = 4

    fun cardShape(friendly: Boolean) = RoundedCornerShape(if (friendly) 28.dp else 20.dp)
    val controlShape = RoundedCornerShape(16.dp)
    val tableCellShape = RoundedCornerShape(11.dp)
}

/** Brand hues are named centrally; text roles use contrast-safe tones in the schemes below. */
internal object ZarbiqoPalette {
    val teal = Color(0xFF16A394)
    val deepTeal = Color(0xFF0B766E)
    val navy = Color(0xFF17324D)
    val yellow = Color(0xFFFFC857)
    val coral = Color(0xFFF47765)
    val deepCoral = Color(0xFFB34B3D)
    val goldText = Color(0xFF6F5600)
    val canvas = Color(0xFFF6FAFB)
    val darkCanvas = Color(0xFF0E1D2C)
}

private val LightColors = lightColorScheme(
    primary = ZarbiqoPalette.deepTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF2EC),
    onPrimaryContainer = Color(0xFF103D3B),
    secondary = ZarbiqoPalette.deepCoral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0DB),
    onSecondaryContainer = Color(0xFF4B201B),
    tertiary = ZarbiqoPalette.goldText,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECB4),
    onTertiaryContainer = Color(0xFF3D2D00),
    background = ZarbiqoPalette.canvas,
    onBackground = ZarbiqoPalette.navy,
    surface = Color(0xFFFFFFFF),
    onSurface = ZarbiqoPalette.navy,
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
    background = ZarbiqoPalette.darkCanvas,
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
    val friendly = presentationStyle == PresentationStyle.FRIENDLY
    val typography = MaterialTheme.typography.copy(
        displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
        headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 34.sp),
        titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 29.sp),
        titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
        bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 17.sp, lineHeight = 26.sp),
        bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 23.sp),
        labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp),
    )
    CompositionLocalProvider(LocalFriendlyPresentation provides friendly) {
        MaterialTheme(
            colorScheme = if (useDarkTheme) DarkColors else LightColors,
            typography = typography,
            content = content,
        )
    }
}
