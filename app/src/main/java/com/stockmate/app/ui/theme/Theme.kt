package com.stockmate.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

// ── Dark theme tokens ─────────────────────────────────────────────────────────

private val DarkColorScheme = darkColorScheme(
    primary          = StockPrimary,
    onPrimary        = DarkBackground,
    primaryContainer = StockPrimaryDark,
    secondary        = StockSecondary,
    onSecondary      = DarkBackground,
    background       = DarkBackground,
    onBackground     = DarkOnBackground,
    surface          = DarkSurface,
    onSurface        = DarkOnSurface,
    surfaceVariant   = DarkSurfaceVar,
    error            = LossRed,
    onError          = DarkBackground
)

// ── Light theme tokens ────────────────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary          = StockPrimary,
    onPrimary        = LightBackground,
    primaryContainer = StockPrimaryDark,
    secondary        = StockSecondary,
    onSecondary      = LightBackground,
    background       = LightBackground,
    onBackground     = LightOnBackground,
    surface          = LightSurface,
    onSurface        = LightOnSurface,
    surfaceVariant   = LightSurfaceVar,
    error            = LossRed,
    onError          = LightBackground
)

// ── Theme composable ──────────────────────────────────────────────────────────

/**
 * StockMate Material3 theme.
 *
 * @param darkTheme  defaults to the system setting; pass `true` to force dark mode
 * @param content    composable content wrapped by the theme
 */
@Composable
fun StockMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content:   @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = StockMateTypography,
        content     = content
    )
}
