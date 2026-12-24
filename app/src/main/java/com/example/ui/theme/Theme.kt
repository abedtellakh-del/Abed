package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemePreference

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = AmberOnSecondaryDark,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = AmberOnContainerDark,
    tertiary = TealTertiaryDark,
    tertiaryContainer = TealContainerDark,
    onTertiaryContainer = TealOnContainerDark,
    error = DeclineRedDark,
    onError = DeclineOnRedDark,
    errorContainer = DeclineContainerDark,
    onErrorContainer = DeclineOnContainerDark,
    background = AsphaltBgDark,
    onBackground = AsphaltOnSurfaceDark,
    surface = AsphaltSurfaceDark,
    onSurface = AsphaltOnSurfaceDark,
    surfaceVariant = AsphaltSurfaceContainerHighDark,
    onSurfaceVariant = AsphaltOnSurfaceVariantDark,
    surfaceContainerLow = AsphaltSurfaceContainerLowDark,
    surfaceContainer = AsphaltSurfaceContainerDark,
    surfaceContainerHigh = AsphaltSurfaceContainerHighDark,
    outline = AsphaltOutlineDark,
    outlineVariant = AsphaltOutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = AmberOnSecondaryLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = AmberOnContainerLight,
    tertiary = TealTertiaryLight,
    tertiaryContainer = TealContainerLight,
    onTertiaryContainer = TealOnContainerLight,
    error = DeclineRedLight,
    onError = DeclineOnRedLight,
    errorContainer = DeclineContainerLight,
    onErrorContainer = DeclineOnContainerLight,
    background = DaylightBgLight,
    onBackground = DaylightOnSurfaceLight,
    surface = DaylightSurfaceLight,
    onSurface = DaylightOnSurfaceLight,
    surfaceVariant = DaylightSurfaceContainerHighLight,
    onSurfaceVariant = DaylightOnSurfaceVariantLight,
    surfaceContainerLow = DaylightSurfaceContainerLowLight,
    surfaceContainer = DaylightSurfaceContainerLight,
    surfaceContainerHigh = DaylightSurfaceContainerHighLight,
    outline = DaylightOutlineLight,
    outlineVariant = DaylightOutlineVariantLight
)

val CaptainShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CaptainFilterTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = CaptainShapes,
            content = content
        )
    }
}
