package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val WasaliLightColorScheme = lightColorScheme(
    primary = WasaliOrange,
    onPrimary = WasaliWhite,
    primaryContainer = WasaliPeach,
    onPrimaryContainer = WasaliOrangeDeep,
    secondary = WasaliNavy,
    onSecondary = WasaliWhite,
    secondaryContainer = WasaliPeach2,
    onSecondaryContainer = WasaliLocInk,
    tertiary = WasaliWhatsApp2,
    onTertiary = WasaliWhite,
    background = WasaliWhite,
    onBackground = WasaliInk,
    surface = WasaliWhite,
    onSurface = WasaliInk,
    surfaceVariant = WasaliPeach,
    onSurfaceVariant = WasaliGrey,
    outline = WasaliLine,
    outlineVariant = WasaliCardBorder,
)

@Composable
fun WasaliTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = WasaliLightColorScheme,
            typography = WasaliTypography,
            content = content,
        )
    }
}
