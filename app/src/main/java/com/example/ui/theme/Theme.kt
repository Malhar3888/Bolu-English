package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BoluLightColorScheme = lightColorScheme(
    primary = BoluTeal,
    onPrimary = BoluWhite,
    primaryContainer = BoluTealContainer,
    onPrimaryContainer = BoluTealDark,
    secondary = BoluOrange,
    onSecondary = BoluWhite,
    secondaryContainer = BoluOrangeContainer,
    onSecondaryContainer = BoluOrange,
    tertiary = BoluSuccess,
    onTertiary = BoluWhite,
    background = BoluCream,
    onBackground = BoluTextPrimary,
    surface = BoluWhite,
    onSurface = BoluTextPrimary,
    surfaceVariant = BoluFieldBg,
    onSurfaceVariant = BoluTextSecondary,
    outline = BoluBorder,
    outlineVariant = BoluDivider,
    error = BoluError,
    onError = BoluWhite,
    errorContainer = BoluErrorContainer,
    onErrorContainer = BoluError
)

val BoluShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BoluEnglishTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BoluLightColorScheme,
        typography = BoluTypography,
        shapes = BoluShapes,
        content = content
    )
}
