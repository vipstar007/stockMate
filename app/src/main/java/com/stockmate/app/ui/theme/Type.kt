package com.stockmate.app.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

/**
 * StockMate uses the Inter font family — clean, highly legible for financial data.
 *
 * To use Inter in the real project:
 *  1. Add Inter .ttf files to res/font/
 *  2. Uncomment the FontFamily declaration below
 *  3. Delete the fallback FontFamily.Default references
 *
 * With Compose 1.6+ you can also use the downloadable font API — see:
 * https://developer.android.com/develop/ui/compose/text/fonts
 */

// val InterFamily = FontFamily(
//     Font(R.font.inter_regular,    FontWeight.Normal),
//     Font(R.font.inter_medium,     FontWeight.Medium),
//     Font(R.font.inter_semibold,   FontWeight.SemiBold),
//     Font(R.font.inter_bold,       FontWeight.Bold),
//     Font(R.font.inter_extrabold,  FontWeight.ExtraBold)
// )

private val defaultFamily = FontFamily.Default  // swap for Inter when fonts are added

val StockMateTypography = Typography(
    // Large hero number — e.g. total portfolio value
    displayLarge = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize   = 48.sp,
        lineHeight = 56.sp
    ),
    // Screen title — e.g. "My Portfolio"
    headlineMedium = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.Bold,
        fontSize   = 24.sp,
        lineHeight = 32.sp
    ),
    // Card title — stock name
    titleLarge = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize   = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize   = 16.sp,
        lineHeight = 24.sp
    ),
    // Body text — trade reason, notes
    bodyLarge = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.Normal,
        fontSize   = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.Normal,
        fontSize   = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.Normal,
        fontSize   = 12.sp,
        lineHeight = 16.sp
    ),
    // Ticker symbol badge, chip labels
    labelMedium = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize   = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = defaultFamily,
        fontWeight = FontWeight.Medium,
        fontSize   = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)
