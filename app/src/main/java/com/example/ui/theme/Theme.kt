package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = Color.White,
    primaryContainer = SkyPrimaryContainer,
    onPrimaryContainer = SkyPrimaryDeep,
    secondary = SkySecondary,
    onSecondary = Color.White,
    secondaryContainer = SkySecondaryContainer,
    onSecondaryContainer = SkyPrimaryDeep,
    tertiary = SkyTertiary,
    onTertiary = Color.White,
    background = SkyBackground,
    onBackground = SkyOnBackground,
    surface = SkySurface,
    onSurface = SkyOnBackground,
    surfaceVariant = SkySurfaceVariant,
    onSurfaceVariant = SkyOnSurfaceVariant,
    outline = SkyOutline,
    outlineVariant = Color(0xFFDCEBFF),
    error = DangerRose,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF031936),
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = Color(0xFFD2E6FF),
    secondary = NightSecondary,
    onSecondary = Color(0xFF022030),
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = Color(0xFFC9EEFF),
    tertiary = NightTertiary,
    onTertiary = Color(0xFF041C3A),
    background = NightBackground,
    onBackground = NightOnBackground,
    surface = NightSurface,
    onSurface = NightOnBackground,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    outline = NightOutline,
    outlineVariant = Color(0xFF172844),
    error = Color(0xFFF87171),
    onError = Color(0xFF3F0A0A)
)

private val NouningoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
private fun animateThemeColor(target: Color): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "themeColorTransition"
    )
    return color
}

@Composable
private fun ColorScheme.animated(): ColorScheme = copy(
    primary = animateThemeColor(primary),
    onPrimary = animateThemeColor(onPrimary),
    primaryContainer = animateThemeColor(primaryContainer),
    onPrimaryContainer = animateThemeColor(onPrimaryContainer),
    secondary = animateThemeColor(secondary),
    onSecondary = animateThemeColor(onSecondary),
    secondaryContainer = animateThemeColor(secondaryContainer),
    onSecondaryContainer = animateThemeColor(onSecondaryContainer),
    tertiary = animateThemeColor(tertiary),
    onTertiary = animateThemeColor(onTertiary),
    background = animateThemeColor(background),
    onBackground = animateThemeColor(onBackground),
    surface = animateThemeColor(surface),
    onSurface = animateThemeColor(onSurface),
    surfaceVariant = animateThemeColor(surfaceVariant),
    onSurfaceVariant = animateThemeColor(onSurfaceVariant),
    outline = animateThemeColor(outline),
    outlineVariant = animateThemeColor(outlineVariant),
    error = animateThemeColor(error),
    onError = animateThemeColor(onError)
)

@Composable
fun NouningoTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val targetScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val animatedScheme = targetScheme.animated()

    MaterialTheme(
        colorScheme = animatedScheme,
        typography = NouningoTypography,
        shapes = NouningoShapes,
        content = content
    )
}
