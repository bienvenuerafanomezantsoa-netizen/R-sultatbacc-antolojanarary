package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryViolet,
    onPrimary = SurfaceCard,
    primaryContainer = PrimaryVioletContainer,
    onPrimaryContainer = OnPrimaryVioletContainer,
    secondary = SecondarySlate,
    onSecondary = SurfaceCard,
    secondaryContainer = SecondarySlateContainer,
    onSecondaryContainer = OnSecondarySlateContainer,
    tertiary = AccentAmber,
    onTertiary = SurfaceCard,
    background = GeometricBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSection,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderLight,
    error = ErrorRed,
    onError = SurfaceCard,
    errorContainer = AlertContainer,
    onErrorContainer = AlertText
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryVioletLight,
    onPrimary = OnPrimaryVioletContainer,
    primaryContainer = PrimaryVioletDark,
    onPrimaryContainer = PrimaryVioletContainer,
    secondary = SecondarySlateLight,
    onSecondary = SurfaceCard,
    secondaryContainer = SecondarySlate,
    onSecondaryContainer = SecondarySlateContainer,
    tertiary = AccentAmberLight,
    onTertiary = TextPrimary,
    background = Color(0xFF1D1B1E),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF2B292D),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

