package com.azim.deutsch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.azim.deutsch.data.ThemeMode

/* ---------- Palettes: calm, low-glare colours for long study sessions ---------- */

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2F5D50),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E8DF),
    onPrimaryContainer = Color(0xFF0E2A22),
    secondary = Color(0xFF8A6A2F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2E4C4),
    onSecondaryContainer = Color(0xFF2C1F05),
    tertiary = Color(0xFF4E5F8A),
    tertiaryContainer = Color(0xFFDDE3F6),
    onTertiaryContainer = Color(0xFF14203E),
    background = Color(0xFFFAF9F6),
    onBackground = Color(0xFF23221F),
    surface = Color(0xFFFAF9F6),
    onSurface = Color(0xFF23221F),
    surfaceVariant = Color(0xFFECE9E2),
    onSurfaceVariant = Color(0xFF5B5852),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F3EE),
    surfaceContainer = Color(0xFFF0EDE7),
    surfaceContainerHigh = Color(0xFFEAE7E0),
    surfaceContainerHighest = Color(0xFFE4E1D9),
    outline = Color(0xFFB4AFA5),
    outlineVariant = Color(0xFFDAD5CB),
    error = Color(0xFFB3261E),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8CC7B3),
    onPrimary = Color(0xFF0B3328),
    primaryContainer = Color(0xFF244A3F),
    onPrimaryContainer = Color(0xFFCDEBDF),
    secondary = Color(0xFFE0C38C),
    onSecondary = Color(0xFF3A2A08),
    secondaryContainer = Color(0xFF4A3A1C),
    onSecondaryContainer = Color(0xFFF2E1BE),
    tertiary = Color(0xFFB5C3EC),
    tertiaryContainer = Color(0xFF34406A),
    onTertiaryContainer = Color(0xFFDDE3F6),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE3E0D8),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE3E0D8),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFB9B5AC),
    surfaceContainerLowest = Color(0xFF0D0D0D),
    surfaceContainerLow = Color(0xFF181818),
    surfaceContainer = Color(0xFF1E1E1E),
    surfaceContainerHigh = Color(0xFF252525),
    surfaceContainerHighest = Color(0xFF2D2D2D),
    outline = Color(0xFF6E6B65),
    outlineVariant = Color(0xFF3A3936),
    error = Color(0xFFF2B8B5),
)

private val SepiaScheme = lightColorScheme(
    primary = Color(0xFF7A4E2D),
    onPrimary = Color(0xFFFBF5E8),
    primaryContainer = Color(0xFFE7D2B3),
    onPrimaryContainer = Color(0xFF3A2410),
    secondary = Color(0xFF5E6B3A),
    onSecondary = Color(0xFFFBF5E8),
    secondaryContainer = Color(0xFFDCDDB8),
    onSecondaryContainer = Color(0xFF242A0E),
    tertiary = Color(0xFF6A5A7E),
    tertiaryContainer = Color(0xFFE2D6DE),
    onTertiaryContainer = Color(0xFF2B2036),
    background = Color(0xFFF4ECD8),
    onBackground = Color(0xFF3E3529),
    surface = Color(0xFFF4ECD8),
    onSurface = Color(0xFF3E3529),
    surfaceVariant = Color(0xFFE7DBC0),
    onSurfaceVariant = Color(0xFF6A5C48),
    surfaceContainerLowest = Color(0xFFF9F3E5),
    surfaceContainerLow = Color(0xFFF0E6CE),
    surfaceContainer = Color(0xFFEBE0C5),
    surfaceContainerHigh = Color(0xFFE5D8BA),
    surfaceContainerHighest = Color(0xFFDED0AF),
    outline = Color(0xFFB09D7B),
    outlineVariant = Color(0xFFD6C6A3),
    error = Color(0xFFA33A2A),
)

/** Colours Material 3 does not have: right/wrong feedback. */
@Immutable
data class ExtraColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color,
    val isDark: Boolean,
)

private val LightExtra = ExtraColors(
    success = Color(0xFF2E7D4F), successContainer = Color(0xFFD7EEDC), onSuccessContainer = Color(0xFF0D3B20),
    wrong = Color(0xFFB3261E), wrongContainer = Color(0xFFF7DCD8), onWrongContainer = Color(0xFF4A0E09),
    isDark = false,
)
private val SepiaExtra = ExtraColors(
    success = Color(0xFF3F7240), successContainer = Color(0xFFDCE5C4), onSuccessContainer = Color(0xFF1C3A1C),
    wrong = Color(0xFFA33A2A), wrongContainer = Color(0xFFF0D3C3), onWrongContainer = Color(0xFF4A160C),
    isDark = false,
)
private val DarkExtra = ExtraColors(
    success = Color(0xFF7FCB98), successContainer = Color(0xFF1F3A29), onSuccessContainer = Color(0xFFCDEED7),
    wrong = Color(0xFFF2A59E), wrongContainer = Color(0xFF4A2220), onWrongContainer = Color(0xFFF9DAD6),
    isDark = true,
)

val LocalExtraColors = staticCompositionLocalOf { LightExtra }

object AppColors {
    val extra: ExtraColors
        @Composable get() = LocalExtraColors.current
}

private fun typography(): Typography {
    val base = Typography()
    val f = FontFamily.SansSerif // Roboto on Android; drop Inter .ttf files into res/font to switch.
    return base.copy(
        displaySmall = base.displaySmall.copy(fontFamily = f),
        headlineLarge = base.headlineLarge.copy(fontFamily = f),
        headlineMedium = base.headlineMedium.copy(fontFamily = f),
        headlineSmall = base.headlineSmall.copy(fontFamily = f),
        titleLarge = base.titleLarge.copy(fontFamily = f),
        titleMedium = base.titleMedium.copy(fontFamily = f),
        titleSmall = base.titleSmall.copy(fontFamily = f),
        bodyLarge = base.bodyLarge.copy(fontFamily = f, fontSize = 17.sp, lineHeight = 27.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = f, fontSize = 15.sp, lineHeight = 23.sp),
        bodySmall = base.bodySmall.copy(fontFamily = f),
        labelLarge = base.labelLarge.copy(fontFamily = f),
        labelMedium = base.labelMedium.copy(fontFamily = f),
        labelSmall = base.labelSmall.copy(fontFamily = f),
    )
}

private val AppTypography = typography()

fun schemeFor(mode: ThemeMode, systemDark: Boolean): ColorScheme = when {
    mode == ThemeMode.SEPIA -> SepiaScheme
    mode.isDark(systemDark) -> DarkScheme
    else -> LightScheme
}

@Composable
fun DeutschTheme(mode: ThemeMode, fontScale: Float, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val extra = when {
        mode == ThemeMode.SEPIA -> SepiaExtra
        mode.isDark(systemDark) -> DarkExtra
        else -> LightExtra
    }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalExtraColors provides extra,
        LocalDensity provides Density(density.density, density.fontScale * fontScale),
    ) {
        val scheme = schemeFor(mode, systemDark)
        MaterialTheme(colorScheme = scheme, typography = AppTypography) {
            // Default text/icon colour for everything not inside a Surface (fixes dark-on-dark text).
            CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
        }
    }
}
