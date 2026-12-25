package com.gp.ancshield.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.gp.ancshield.data.MainNavTab

/**
 * Calm Clinical Daylight ColorScheme (#F6F8FA Cool Alabaster canvas, #FFFFFF card surfaces,
 * #0F6E6E Deep Medical Teal primary, #E6F4F1 Soft Mint Container, #E2E8F0 1.dp hairline border).
 */
private val ClinicalDaylightColorScheme = lightColorScheme(
    primary = MedicalTealPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = MedicalTealDark,
    secondary = StatusSafeText,
    onSecondary = Color.White,
    secondaryContainer = StatusSafeBg,
    onSecondaryContainer = StatusSafeText,
    tertiary = StatusAiText,
    onTertiary = Color.White,
    tertiaryContainer = StatusAiBg,
    onTertiaryContainer = StatusAiText,
    error = StatusCriticalText,
    onError = Color.White,
    errorContainer = StatusCriticalBg,
    onErrorContainer = StatusCriticalText,
    background = ClinicalAlabasterBg,
    onBackground = ClinicalPrimaryText,
    surface = ClinicalCardSurface,
    onSurface = ClinicalPrimaryText,
    surfaceVariant = ClinicalSubtleSurface,
    onSurfaceVariant = ClinicalSecondaryText,
    outline = ClinicalHairlineBorder,
    outlineVariant = ClinicalHairlineBorder
)

/**
 * Full AMOLED Dark Mode ColorScheme (#000000 true black canvas, #0B111E elevated card surface,
 * #1E293B hairline border, crisp luminous teal & semantic indicators).
 */
private val ClinicalAmoledDarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF0F3D3D),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF4ADE80),
    onSecondary = Color(0xFF052E16),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFDCFCE7),
    tertiary = Color(0xFF818CF8),
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = Color(0xFF312E81),
    onTertiaryContainer = Color(0xFFEEF2FF),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2),
    background = AmoledDarkBg,
    onBackground = AmoledDarkPrimaryText,
    surface = AmoledDarkCardSurface,
    onSurface = AmoledDarkPrimaryText,
    surfaceVariant = Color(0xFF111827),
    onSurfaceVariant = AmoledDarkSecondaryText,
    outline = AmoledDarkBorder,
    outlineVariant = AmoledDarkBorder
)

val LocalAmoledDarkMode = staticCompositionLocalOf { false }

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        ClinicalAmoledDarkColorScheme
    } else {
        ClinicalDaylightColorScheme
    }

    CompositionLocalProvider(LocalAmoledDarkMode provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun AncMorjadiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MyApplicationTheme(darkTheme = darkTheme, content = content)
}

/**
 * Calm Clinical Daylight Canvas (#F6F8FA Cool Alabaster in Light Mode, #000000 in AMOLED Dark Mode).
 * Replaces all rainbow background gradients and heavy dark-green blocks with a clean, distraction-free
 * medical-grade clinical surface.
 */
@Composable
fun LightDynamicAppBackground(
    activeTab: MainNavTab,
    activeFilter: String = "all",
    isDarkMode: Boolean = LocalAmoledDarkMode.current,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val canvasBackground = if (isDarkMode) AmoledDarkBg else ClinicalAlabasterBg
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBackground)
    ) {
        content()
    }
}
