package com.example.kaproject.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BrandYellow,
    secondary = BrandOrange,
    tertiary = BrandOrange,
    background = DarkBackground,
    surface = DarkBackground,
    onPrimary = TextPrimary,
    onSecondary = CardBackground,
    onTertiary = CardBackground,
    onBackground = CardBackground,
    onSurface = CardBackground
)

private val LightColorScheme = lightColorScheme(
    primary = BrandOrange,
    secondary = BrandYellow,
    tertiary = BrandOrange,
    background = LightBackground,
    surface = CardBackground,
    onPrimary = CardBackground,
    onSecondary = TextPrimary,
    onTertiary = CardBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun KaprojectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}