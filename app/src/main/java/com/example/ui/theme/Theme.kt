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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.ThemeMode

data class LumoraExtendedColors(
    val hairlineBorder: Color,
    val elevatedSheet: Color,
    val secondaryText: Color,
    val actionBlue: Color,
    val likeRed: Color,
    val closeFriendsGreen: Color,
    val seenRing: Color,
    val isDark: Boolean,
)

val LocalLumoraColors = staticCompositionLocalOf {
    LumoraExtendedColors(
        hairlineBorder = DarkBorder,
        elevatedSheet = DarkElevated,
        secondaryText = DarkTextSecondary,
        actionBlue = LumoraBlue,
        likeRed = LumoraHeartRed,
        closeFriendsGreen = LumoraGreen,
        seenRing = SeenRingGray,
        isDark = true,
    )
}

private val LumoraDarkScheme = darkColorScheme(
    primary = LumoraBlue,
    onPrimary = PureWhite,
    primaryContainer = DarkElevated,
    onPrimaryContainer = DarkTextPrimary,
    secondary = AuroraIndigo,
    onSecondary = PureWhite,
    secondaryContainer = DarkElevated,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = AuroraMagenta,
    onTertiary = PureWhite,
    background = OledBlack,
    onBackground = DarkTextPrimary,
    surface = OledBlack,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = OledBlack,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkElevated,
    surfaceContainerHighest = DarkElevated,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = LumoraHeartRed,
    onError = PureWhite,
)

private val LumoraLightScheme = lightColorScheme(
    primary = LumoraBlue,
    onPrimary = PureWhite,
    primaryContainer = LightElevated,
    onPrimaryContainer = LightTextPrimary,
    secondary = AuroraIndigo,
    onSecondary = PureWhite,
    secondaryContainer = LightElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = AuroraMagenta,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = LightTextPrimary,
    surface = PureWhite,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightElevated,
    surfaceContainerHighest = LightElevated,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = LumoraHeartRed,
    onError = PureWhite,
)

val LumoraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LumoraTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) LumoraDarkScheme else LumoraLightScheme
    val extended = if (useDark) {
        LumoraExtendedColors(
            hairlineBorder = DarkBorder,
            elevatedSheet = DarkElevated,
            secondaryText = DarkTextSecondary,
            actionBlue = LumoraBlue,
            likeRed = LumoraHeartRed,
            closeFriendsGreen = LumoraGreen,
            seenRing = SeenRingGray,
            isDark = true,
        )
    } else {
        LumoraExtendedColors(
            hairlineBorder = LightBorder,
            elevatedSheet = LightElevated,
            secondaryText = LightTextSecondary,
            actionBlue = LumoraBlue,
            likeRed = LumoraHeartRed,
            closeFriendsGreen = LumoraGreen,
            seenRing = SeenRingGray,
            isDark = false,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalLumoraColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LumoraTypography,
            shapes = LumoraShapes,
            content = content,
        )
    }
}
