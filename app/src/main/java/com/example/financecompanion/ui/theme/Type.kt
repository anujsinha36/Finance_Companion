package com.example.financecompanion.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.financecompanion.R

// Set of Material typography styles to start with

 val ManropeFamily = FontFamily(
     Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
     Font(R.font.manrope_bold,      FontWeight.Bold),
 )

 val InterFamily = FontFamily(
     Font(R.font.inter_variable)
 )

val Typography = Typography(

    // Hero balance display  — "$42,850.00"
    displayLarge = TextStyle(
        fontFamily    = ManropeFamily,
        fontWeight    = FontWeight.ExtraBold,
        fontSize      = 48.sp,
        lineHeight    = 52.sp,
        letterSpacing = (-1.2).sp
    ),

    // Page titles / editorial headlines  — "Your Savings Velocity"
    headlineLarge = TextStyle(
        fontFamily    = ManropeFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 28.sp,
        lineHeight    = 36.sp,
        letterSpacing = (-0.5).sp
    ),

    // App bar title  — "The Ledger"
    headlineMedium = TextStyle(
        fontFamily    = InterFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 20.sp,
        lineHeight    = 28.sp,
        letterSpacing = (-0.5).sp
    ),

    // Card section headings  — "Allocation", "Recent Ledger"
    headlineSmall = TextStyle(
        fontFamily    = ManropeFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 18.sp,
        lineHeight    = 28.sp,
        letterSpacing = 0.sp
    ),

    // Sub-section headings  — income/spend card amounts
    titleLarge = TextStyle(
        fontFamily    = ManropeFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 20.sp,
        lineHeight    = 28.sp,
        letterSpacing = 0.sp
    ),

    // Transaction amounts in lists  — "-$124.50"
    bodyLarge = TextStyle(
        fontFamily    = ManropeFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 16.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.sp
    ),

    // Transaction names, primary body text
    bodyMedium = TextStyle(
        fontFamily    = InterFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.sp
    ),

    // Dates, metadata, secondary info
    bodySmall = TextStyle(
        fontFamily    = InterFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.sp
    ),

    // Form field labels  — "Category", "Add Note"  (used uppercase at call-site)
    labelMedium = TextStyle(
        fontFamily    = InterFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.6.sp
    ),

    // Bottom nav labels, CTA overlines  — "HOME", "INSIGHTS"
    labelSmall = TextStyle(
        fontFamily    = InterFamily,
        fontWeight    = FontWeight.SemiBold,
        fontSize      = 11.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.55.sp
    )
)