package com.example.financecompanion.ui.theme

import androidx.compose.ui.graphics.Color


// Primary — deep teal
val Primary         = Color(0xFF036785)
val PrimaryDim      = Color(0xFF005A75)
val OnPrimary       = Color(0xFFF3FAFF)
val PrimaryContainer    = Color(0xFF92DBFE)
val OnPrimaryContainer  = Color(0xFF164E63)

// Surface hierarchy — "stacked sheets of fine paper"
val Surface                 = Color(0xFFF8F9FA)   // Base canvas
val SurfaceContainerLow     = Color(0xFFF1F4F5)   // Layer 1  — content groupings
val SurfaceContainerLowest  = Color(0xFFFFFFFF)   // Layer 2  — cards / focused items
val SurfaceContainerHigh    = Color(0xFFE8ECEE)   // Input field backgrounds

// Text — never pure black
val OnSurface        = Color(0xFF2D3335)   // Primary text
val OnSurfaceVariant = Color(0xFF5A6062)   // Labels / metadata / placeholders

// Semantic
val Secondary   = Color(0xFF1C6D25).copy(0.5f)   // Positive cash flow / income  (Success Green)
val TertiaryVariant    = Color(0xFFBB1B21) // Expenses / alerts //

val Tertiary    = Color(0xFFFD5656) // Expenses / alerts //

// Outline — used only as accessibility fallback (15% opacity in practice)
val OutlineVariant = Color(0xFFC0C8CC)   // Apply .copy(alpha = 0.15f) at usage site

// Navigation / overlay backgrounds
val BottomNavBarBackground = Color(0xCCFFFFFF)   // Bottom nav  — white at 80% opacity
val TopBarBackground = Color(0xCCF8FAFB)   // Top bar     — surface at 80% opacity

object ChartPalette {

    val colorsList = listOf(
        Color(0xFF6366F1), // Indigo (Primary-like)
        Color(0xFFF43F5E), // Rose (Tertiary-like)
        Color(0xFFF59E0B), // Amber
        Color(0xFF10B981), // Emerald (Secondary-like)
        Color(0xFF8B5CF6), // Violet
        Color(0xFF06B6D4)  // Cyan
    )
}
