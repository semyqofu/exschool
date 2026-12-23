@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.semyqofu.exschool.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.semyqofu.exschool.data.auth.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFFB34E00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBC7),
    onPrimaryContainer = Color(0xFF3A1600),
    secondary = Color(0xFF00639B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE5FF),
    onSecondaryContainer = Color(0xFF001D33),
    tertiary = Color(0xFF5D5E2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE3E4A7),
    onTertiaryContainer = Color(0xFF1A1C00),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF221A15),
    onSurfaceVariant = Color(0xFF52443C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1EA),
    surfaceContainer = Color(0xFFFBEBE3),
    surfaceContainerHigh = Color(0xFFF5E5DD),
    surfaceContainerHighest = Color(0xFFEFDFD7),
    outline = Color(0xFF85746A),
    outlineVariant = Color(0xFFD7C2B8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB68B),
    onPrimary = Color(0xFF5B2500),
    primaryContainer = Color(0xFF803700),
    onPrimaryContainer = Color(0xFFFFDBC7),
    secondary = Color(0xFF94CCFF),
    onSecondary = Color(0xFF003354),
    secondaryContainer = Color(0xFF004B77),
    onSecondaryContainer = Color(0xFFCDE5FF),
    tertiary = Color(0xFFC7C88D),
    onTertiary = Color(0xFF2F3105),
    tertiaryContainer = Color(0xFF454619),
    onTertiaryContainer = Color(0xFFE3E4A7),
    surface = Color(0xFF19120E),
    onSurface = Color(0xFFEFDFD7),
    onSurfaceVariant = Color(0xFFD7C2B8),
    surfaceContainerLowest = Color(0xFF130D09),
    surfaceContainerLow = Color(0xFF221A15),
    surfaceContainer = Color(0xFF261E19),
    surfaceContainerHigh = Color(0xFF312823),
    surfaceContainerHighest = Color(0xFF3C332D),
    outline = Color(0xFFA08D83),
    outlineVariant = Color(0xFF52443C),
)

private val ExschoolShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val baseTypography = Typography()
private val ExschoolTypography = baseTypography.copy(
    headlineMedium = baseTypography.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = baseTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = baseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = baseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = baseTypography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = baseTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

data class GradePalette(
    val excellent: Color,
    val good: Color,
    val satisfactory: Color,
    val poor: Color,
    val neutral: Color,
)

private val LightGrades = GradePalette(
    excellent = Color(0xFF1B7E43),
    good = Color(0xFF00639B),
    satisfactory = Color(0xFFA86400),
    poor = Color(0xFFBA1A1A),
    neutral = Color(0xFF6B5E56),
)

private val DarkGrades = GradePalette(
    excellent = Color(0xFF6DD58C),
    good = Color(0xFF94CCFF),
    satisfactory = Color(0xFFFFC069),
    poor = Color(0xFFFFB4AB),
    neutral = Color(0xFFC4B6AD),
)

val LocalGradePalette = staticCompositionLocalOf { LightGrades }

@Composable
fun ExschoolTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColors
        else -> LightColors
    }
    val gradePalette = if (isDark) DarkGrades else LightGrades

    CompositionLocalProvider(LocalGradePalette provides gradePalette) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = ExschoolShapes,
            typography = ExschoolTypography,
            content = content,
        )
    }
}
