package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GarageLightColorScheme = lightColorScheme(
    primary = GarageNavy,
    onPrimary = Color.White,
    primaryContainer = GarageSoftBlue,
    onPrimaryContainer = GarageNavy,
    secondary = GarageOrange,
    onSecondary = GarageNavyDark,
    secondaryContainer = GarageSoftOrange,
    onSecondaryContainer = GarageWarningText,
    tertiary = GarageSuccess,
    onTertiary = Color.White,
    tertiaryContainer = GarageSoftGreen,
    onTertiaryContainer = GarageSuccess,
    background = GarageBackground,
    onBackground = GarageTextPrimary,
    surface = GarageSurface,
    onSurface = GarageTextPrimary,
    surfaceVariant = GarageSurfaceLow,
    onSurfaceVariant = GarageTextSecondary,
    outline = GarageBorder,
    outlineVariant = GarageDivider,
    error = GarageError,
    onError = Color.White,
    errorContainer = GarageSoftRed,
    onErrorContainer = GarageError
)

val GarageShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun GarageOSTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GarageLightColorScheme,
        typography = GarageTypography,
        shapes = GarageShapes,
        content = content
    )
}
