package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueDark,
    onPrimary = Color(0xFF00174B),
    primaryContainer = Color(0xFF002A78),
    onPrimaryContainer = TrustBlueContainer,
    secondary = SecondaryBlueDark,
    onSecondary = Color(0xFF041B3C),
    secondaryContainer = SecondaryNavy,
    onSecondaryContainer = Color(0xFFEAF1FF),
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = SecondaryNavy,
    outlineVariant = Color(0xFF334155),
    error = Color(0xFFFF897E),
    onError = Color(0xFF410002)
)

private val LightColorScheme = lightColorScheme(
    primary = TrustBlue,
    onPrimary = Color.White,
    primaryContainer = TrustBlueContainer,
    onPrimaryContainer = OnTrustBlueContainer,
    secondary = PrimaryNavy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAF1FF),
    onSecondaryContainer = PrimaryNavy,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = BorderSoft,
    outlineVariant = OutlineVariantLight,
    error = RiskCritical,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
