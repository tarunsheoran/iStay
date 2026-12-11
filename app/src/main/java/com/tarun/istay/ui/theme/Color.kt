package com.tarun.istay.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * iStay colour palette, inspired by Apple's design language:
 * soft grey backgrounds, pure white cards, near-black text and ONE strong brand colour.
 */

// Brand (matches the app icon)
val BrandTeal = Color(0xFF0E7C66)
val BrandTealLight = Color(0xFF14B8A6)
val BrandMint = Color(0xFF5EEAD4)

// Light theme
val LightBackground = Color(0xFFF5F5F7)       // Apple's signature light grey
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEDEDF0)
val LightText = Color(0xFF1D1D1F)             // Apple's near-black
val LightTextSecondary = Color(0xFF6E6E73)
val LightOutline = Color(0xFFD2D2D7)
val LightPrimaryContainer = Color(0xFFD5F5EC)
val LightOnPrimaryContainer = Color(0xFF00382C)

// Dark theme
val DarkBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF1C1C1E)           // Apple's elevated dark grey
val DarkSurfaceVariant = Color(0xFF2C2C2E)
val DarkText = Color(0xFFF5F5F7)
val DarkTextSecondary = Color(0xFF98989F)
val DarkOutline = Color(0xFF38383A)
val DarkPrimary = Color(0xFF4FD1AE)
val DarkPrimaryContainer = Color(0xFF0F4D40)
val DarkOnPrimaryContainer = Color(0xFFB8F2E0)

// Status colours
val Amber = Color(0xFFF59E0B)
val AmberContainerLight = Color(0xFFFFF1D6)
val AmberContainerDark = Color(0xFF3D2A05)
val Red = Color(0xFFE5484D)
val RedContainerLight = Color(0xFFFDE4E4)
val RedContainerDark = Color(0xFF3B1214)

/** Rich gradients for hero cards. They look good in both light and dark mode. */
object Gradients {
    val brand = Brush.linearGradient(listOf(Color(0xFF0B6B58), Color(0xFF0E9F84), Color(0xFF22C3A6)))
    val paid = Brush.linearGradient(listOf(Color(0xFF0B6B58), Color(0xFF12A37F), Color(0xFF34D399)))
    val due = Brush.linearGradient(listOf(Color(0xFF1E2A78), Color(0xFF3B4CCA), Color(0xFF6366F1)))
    val overdue = Brush.linearGradient(listOf(Color(0xFF9F1239), Color(0xFFE11D48), Color(0xFFFB7185)))
    val receipts = Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFFBBF24)))
    val agreement = Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF374151), Color(0xFF4B5563)))
}
