package com.example.arogyanidhi.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = WarmPrimaryDark,
    secondary = WarmSecondaryDark,
    tertiary = WarmTertiaryDark,
    background = Color(0xFF1B1B1B),
    surface = Color(0xFF1B1B1B),
    onPrimary = Color(0xFF3E2723),
    onSecondary = Color(0xFF3E2723),
    onTertiary = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = WarmPrimary,
    secondary = WarmSecondary,
    tertiary = WarmTertiary,
    background = Color(0xFFFFFBF0), // Warm off-white/cream
    surface = Color(0xFFFFFBF0),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF2E2E2E),
    onSurface = Color(0xFF2E2E2E)
)

@Composable
fun ArogyaNidhiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is disabled by default to keep the custom warm theme consistent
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}