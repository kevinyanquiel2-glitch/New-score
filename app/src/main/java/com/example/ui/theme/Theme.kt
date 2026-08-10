package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.AppThemeMode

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

private val PinkColorScheme = lightColorScheme(
    primary = Color(0xFFE91E63),
    onPrimary = WhitePure,
    primaryContainer = Color(0xFFF8BBD0),
    onPrimaryContainer = Color(0xFF880E4F),
    secondary = Color(0xFFFF4081),
    onSecondary = WhitePure,
    background = Color(0xFFFFF0F5),
    onBackground = Color(0xFF4A148C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF880E4F),
    surfaceVariant = Color(0xFFFCE4EC),
    onSurfaceVariant = Color(0xFFC2185B)
)

private val BlueColorScheme = darkColorScheme(
    primary = Color(0xFF00B0FF),
    onPrimary = WhitePure,
    primaryContainer = Color(0xFF006064),
    onPrimaryContainer = Color(0xFFE0F7FA),
    secondary = Color(0xFF80D8FF),
    onSecondary = Color(0xFF002040),
    background = Color(0xFF051923),
    onBackground = WhitePure,
    surface = Color(0xFF0A2540),
    onSurface = WhitePure,
    surfaceVariant = Color(0xFF003554),
    onSurfaceVariant = Color(0xFFB2EBF2)
)

@Composable
fun BeautiScoreTheme(
    themeMode: AppThemeMode = AppThemeMode.OSCURO,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.OSCURO -> DarkColorScheme
        AppThemeMode.CLARO -> LightColorScheme
        AppThemeMode.ROSA -> PinkColorScheme
        AppThemeMode.AZUL -> BlueColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

