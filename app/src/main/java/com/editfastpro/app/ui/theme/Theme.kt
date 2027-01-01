package com.editfastpro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val EditFastDarkColorScheme = darkColorScheme(
    primary = BrandViolet,
    onPrimary = TextPrimary,
    primaryContainer = SurfaceCardHover,
    onPrimaryContainer = BrandVioletLight,
    secondary = BrandCyan,
    onSecondary = BgObsidian,
    tertiary = BrandPink,
    onTertiary = TextPrimary,
    background = BgObsidian,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = StatusError,
    onError = TextPrimary
)

@Composable
fun EditFastProTheme(
    forceRtl: Boolean = true,
    content: @Composable () -> Unit
) {
    val direction = if (forceRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = EditFastDarkColorScheme,
            typography = EditFastTypography,
            content = content
        )
    }
}
