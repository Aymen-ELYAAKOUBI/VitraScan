package com.tintcheck.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryCyan,
    background = Color(0xFFF5F7FA),
    surface = Color(0xFFFFFFFF),
    secondary = Color(0xFF5A6B7C),
    onPrimary = Color(0xFF0B0F14),
    onBackground = Color(0xFF0B0F14),
    onSurface = Color(0xFF0B0F14),
    onSecondary = Color(0xFFFFFFFF),
    error = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryCyan,
    background = DarkBackground,
    surface = SurfaceDark,
    secondary = SecondarySilver,
    onPrimary = DarkBackground,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onSecondary = DarkBackground,
    error = ErrorRed
)

@Composable
fun VitraScanTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
