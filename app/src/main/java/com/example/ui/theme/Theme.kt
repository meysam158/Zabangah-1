package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZabangahLightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = PureWhiteSurface,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = ScholarlyIndigo,
    onSecondary = PureWhiteSurface,
    secondaryContainer = ScholarlyIndigoContainer,
    onSecondaryContainer = OnScholarlyIndigoContainer,
    tertiary = WarmOrangeAccent,
    onTertiary = PureWhiteSurface,
    tertiaryContainer = WarmOrangeContainer,
    onTertiaryContainer = OnWarmOrangeContainer,
    background = WarmIvoryBackground,
    onBackground = CharcoalText,
    surface = PureWhiteSurface,
    onSurface = CharcoalText,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = MutedSlateText,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorRed,
    onError = PureWhiteSurface,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

private val ZabangahDarkColorScheme = darkColorScheme(
    primary = DarkForestPrimary,
    onPrimary = DarkOnForestPrimary,
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = DarkOnForestContainer,
    secondary = DarkIndigoSecondary,
    onSecondary = DarkOnIndigoSecondary,
    secondaryContainer = DarkIndigoContainer,
    onSecondaryContainer = DarkOnIndigoContainer,
    tertiary = DarkOrangeTertiary,
    onTertiary = DarkOnOrangeTertiary,
    tertiaryContainer = DarkOrangeContainer,
    onTertiaryContainer = DarkOnOrangeContainer,
    background = DarkCanvasBackground,
    onBackground = DarkOnSurface,
    surface = DarkCardSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkCardSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

val ZabangahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ZabangahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZabangahDarkColorScheme else ZabangahLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZabangahTypography,
        shapes = ZabangahShapes,
        content = content
    )
}
