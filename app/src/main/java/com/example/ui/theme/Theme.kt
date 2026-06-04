package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SleekDarkPrimary,
    onPrimary = Color(0xFF022C22),
    primaryContainer = SleekDarkPrimaryContainer,
    onPrimaryContainer = SleekDarkOnPrimaryContainer,
    secondary = SleekPrimaryAccent,
    onSecondary = Color(0xFF022C22),
    tertiary = SleekAlertText,
    onTertiary = Color.White,
    background = SleekDarkBg,
    onBackground = SleekDarkTextPrimary,
    surface = SleekDarkSurface,
    onSurface = SleekDarkTextPrimary,
    surfaceVariant = SleekDarkSurfaceVariant,
    onSurfaceVariant = SleekDarkTextSecondary,
    error = Color(0xFFEF4444),
    onError = Color.White,
    outlineVariant = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = SleekPrimary,
    onPrimary = Color.White,
    primaryContainer = SleekPrimaryContainer,
    onPrimaryContainer = SleekPrimary,
    secondary = SleekPrimaryAccent,
    onSecondary = Color.White,
    tertiary = SleekAlertText,
    onTertiary = Color.White,
    background = SleekBg,
    onBackground = SleekTextPrimary,
    surface = SleekSurface,
    onSurface = SleekTextPrimary,
    surfaceVariant = SleekBorder,
    onSurfaceVariant = SleekTextSecondary,
    error = Color(0xFFEF4444),
    onError = Color.White,
    outlineVariant = SleekBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We suppress system dynamic scheme to enforce our gorgeous, custom branded Reptile care theme!
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
