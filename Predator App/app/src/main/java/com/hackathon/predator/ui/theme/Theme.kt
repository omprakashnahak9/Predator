package com.hackathon.predator.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AccentPurple,
    secondary = AccentPink,
    tertiary = Pink80,
    background = GradientStart, // Will be overridden by gradient
    surface = DarkSurface,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

// Gradient brush for backgrounds - Blue gradient theme
val AppGradientBrush = Brush.verticalGradient(
    colors = listOf(
        GradientStart,    // #a3defa - Light blue
        GradientColor2,   // #56c2ff - Sky blue
        GradientColor3,   // #2095fc - Medium blue
        GradientColor4,   // #0257e2 - Deep blue
        GradientColor5,   // #0009c2 - Dark blue
        GradientEnd       // #0c00a7 - Darkest blue
    )
)

@Composable
fun PredatorTheme(
    darkTheme: Boolean = true, // Always use dark theme for security app aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
