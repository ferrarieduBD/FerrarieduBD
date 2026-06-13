package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CyberBlueDark,
    secondary = CyberTealDark,
    tertiary = CyberGoldDark,
    background = CyberBgDark,
    surface = CyberSurfaceDark,
    onPrimary = CyberBgDark,
    onSecondary = CyberBgDark,
    onTertiary = CyberBgDark,
    onBackground = CyberTextDark,
    onSurface = CyberTextDark
)

private val LightColorScheme = lightColorScheme(
    primary = CyberBlue,
    secondary = CyberTeal,
    tertiary = CyberGold,
    background = CyberBgLight,
    surface = CyberSurfaceLight,
    onPrimary = CyberSurfaceLight,
    onSecondary = CyberSurfaceLight,
    onTertiary = CyberSurfaceLight,
    onBackground = CyberTextLight,
    onSurface = CyberTextLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Turn off dynamicColor by default to enforce our premium customized Cosmic brand schema
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
