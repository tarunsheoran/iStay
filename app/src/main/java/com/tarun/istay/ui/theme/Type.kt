package com.tarun.istay.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.tarun.istay.R

/**
 * Inter: a free font very close to Apple's SF Pro (bundled in res/font).
 * Apple-style typography = big, bold headings with slightly tighter letter spacing,
 * and calm, readable body text.
 */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private fun style(size: Int, weight: FontWeight, lineHeight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.em
)

val Typography = Typography(
    // Big numbers (rent amount on the hero card)
    displayLarge = style(52, FontWeight.Bold, 58, -0.035),
    displayMedium = style(44, FontWeight.Bold, 50, -0.03),
    displaySmall = style(36, FontWeight.Bold, 42, -0.025),

    // headlineMedium is used by LargeTopAppBar's expanded title (iOS "large title")
    headlineLarge = style(34, FontWeight.Bold, 40, -0.022),
    headlineMedium = style(32, FontWeight.Bold, 38, -0.022),
    headlineSmall = style(24, FontWeight.Bold, 30, -0.015),

    // titleLarge is used by the collapsed top bar title
    titleLarge = style(20, FontWeight.SemiBold, 26, -0.01),
    titleMedium = style(17, FontWeight.SemiBold, 22, -0.005),
    titleSmall = style(15, FontWeight.SemiBold, 20),

    bodyLarge = style(17, FontWeight.Normal, 24, -0.005),
    bodyMedium = style(15, FontWeight.Normal, 21),
    bodySmall = style(13, FontWeight.Normal, 18),

    labelLarge = style(15, FontWeight.SemiBold, 20),
    labelMedium = style(13, FontWeight.Medium, 16),
    labelSmall = style(11, FontWeight.SemiBold, 14, 0.06)   // small caps-style labels
)
