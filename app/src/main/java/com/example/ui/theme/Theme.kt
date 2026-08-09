package com.example.ui.theme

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
    primary = PurpleAccent,
    onPrimary = WhitePure,
    primaryContainer = PurplePrimaryDark,
    onPrimaryContainer = PurpleLight,
    secondary = PurpleLight,
    onSecondary = PurplePrimaryDark,
    background = PurpleBackground,
    onBackground = TextPrimaryLight,
    surface = Color(0xFF1E1035),
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFF2C1A4A),
    onSurfaceVariant = TextSecondaryLight
)

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = WhitePure,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = PurplePrimaryDark,
    secondary = PurpleAccent,
    onSecondary = WhitePure,
    background = OffWhite,
    onBackground = TextPrimaryDark,
    surface = WhitePure,
    onSurface = TextPrimaryDark,
    surfaceVariant = PurpleContainer,
    onSurfaceVariant = TextSecondaryDark
)

@Composable
fun BeautiScoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep signature purple & white look
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
