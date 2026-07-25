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
import com.example.data.model.AppThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = Color.Black,
    secondary = CyberEmerald,
    onSecondary = Color.Black,
    tertiary = CyberPurple,
    background = CyberDarkBackground,
    onBackground = CyberDarkTextPrimary,
    surface = CyberDarkSurface,
    onSurface = CyberDarkTextPrimary,
    surfaceVariant = CyberDarkSurfaceVariant,
    onSurfaceVariant = CyberDarkTextSecondary,
    outline = CyberDarkBorder,
    error = StatusHighRisk
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF008394),
    onPrimary = Color.White,
    secondary = Color(0xFF008351),
    onSecondary = Color.White,
    tertiary = Color(0xFF8C00A6),
    background = CyberLightBackground,
    onBackground = CyberLightTextPrimary,
    surface = CyberLightSurface,
    onSurface = CyberLightTextPrimary,
    surfaceVariant = CyberLightSurfaceVariant,
    onSurfaceVariant = CyberLightTextSecondary,
    outline = CyberLightBorder,
    error = StatusHighRisk
)

@Composable
fun SilentForensicsTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    accentHex: Long = 0xFF00E5FF,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.AMOLED -> true
    }

    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val accentColor = if (accentHex != 0L) Color(accentHex) else baseScheme.primary
    val customScheme = baseScheme.copy(
        primary = accentColor,
        secondary = if (accentHex == 0xFF00E676) CyberCyan else accentColor,
        background = if (themeMode == AppThemeMode.AMOLED) Color.Black else baseScheme.background,
        surface = if (themeMode == AppThemeMode.AMOLED) Color(0xFF090A0C) else baseScheme.surface
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = customScheme.background.toArgb()
                window.navigationBarColor = customScheme.surface.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = customScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    SilentForensicsTheme(
        themeMode = if (darkTheme) AppThemeMode.DARK else AppThemeMode.LIGHT,
        dynamicColor = dynamicColor,
        content = content
    )
}
