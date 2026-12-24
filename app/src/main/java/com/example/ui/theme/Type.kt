package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Full Arabic + Latin static Cairo v31 font weights (verified cmap U+0648 + OS/2 usWeightClass).
 * Using static TTFs ensures crisp Cairo glyphs and true weight contrast across API 24-37.
 */
val CairoFontFamily = FontFamily(
    Font(resId = R.font.cairo_regular, weight = FontWeight.Normal),
    Font(resId = R.font.cairo_medium, weight = FontWeight.Medium),
    Font(resId = R.font.cairo_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.cairo_bold, weight = FontWeight.Bold),
    Font(resId = R.font.cairo_extrabold, weight = FontWeight.ExtraBold),
)

val NoPaddingPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

val TightLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun cairoStyle(
    weight: FontWeight,
    sizeSp: Float,
    lineHeightSp: Float,
    letterSpacingSp: Float = 0f,
): TextStyle = TextStyle(
    fontFamily = CairoFontFamily,
    fontWeight = weight,
    fontSize = sizeSp.sp,
    lineHeight = lineHeightSp.sp,
    letterSpacing = letterSpacingSp.sp,
    platformStyle = NoPaddingPlatformTextStyle,
    lineHeightStyle = TightLineHeightStyle,
)

val WasaliTypography = Typography(
    displayLarge = cairoStyle(FontWeight.ExtraBold, 30f, 42f, 0f),
    headlineMedium = cairoStyle(FontWeight.ExtraBold, 24f, 34f, 0f),
    titleLarge = cairoStyle(FontWeight.ExtraBold, 20f, 25f),
    titleMedium = cairoStyle(FontWeight.ExtraBold, 14f, 20f),
    titleSmall = cairoStyle(FontWeight.Bold, 12f, 16f),
    bodyLarge = cairoStyle(FontWeight.Medium, 15f, 22f),
    bodyMedium = cairoStyle(FontWeight.Normal, 12f, 18f),
    bodySmall = cairoStyle(FontWeight.Normal, 10f, 15f),
    labelLarge = cairoStyle(FontWeight.ExtraBold, 13f, 18f),
    labelMedium = cairoStyle(FontWeight.SemiBold, 11f, 14f),
    labelSmall = cairoStyle(FontWeight.SemiBold, 9.5f, 12f),
)
