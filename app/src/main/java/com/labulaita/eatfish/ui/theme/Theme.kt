package com.labulaita.eatfish.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Coral,
    onPrimary = SystemCard,
    primaryContainer = CoralLight,
    secondary = AppleBlue,
    secondaryContainer = SystemGray6,
    tertiary = AppleOrange,
    tertiaryContainer = SystemGray6,
    error = AppleRed,
    errorContainer = Color(0xFFFFF0EB),
    background = SystemBackground,
    onBackground = TextPrimary,
    surface = SystemCard,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = SystemGray5,
    outlineVariant = SystemGray4,
    surfaceVariant = SystemGray6,
)

// Apple-style typography: larger titles, clean hierarchy
val AppleTypography = Typography(
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    bodyLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Normal, color = TextPrimary),
    bodyMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, color = TextSecondary),
    bodySmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = TextSecondary),
    labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextTertiary),
)

@Composable
fun EatFishTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as Activity).window.run {
                statusBarColor = SystemBackground.toArgb()
            }
            WindowCompat.getInsetsController((view.context as Activity).window, view)
                .isAppearanceLightStatusBars = true
        }
    }
    MaterialTheme(colorScheme = LightColors, typography = AppleTypography, content = content)
}
